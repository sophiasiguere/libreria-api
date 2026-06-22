package services

import (
	"context"
	stderrors "errors"
	"time"

	"github.com/biblioteca/loan-service/internal/app/errors"
	"github.com/biblioteca/loan-service/internal/app/models"
	"github.com/biblioteca/loan-service/internal/httpclient"
	"github.com/biblioteca/loan-service/internal/kafka"
	"github.com/google/uuid"
	"go.uber.org/zap"
	"gorm.io/gorm"
)

type LoanService struct {
	db              *gorm.DB
	libraryClient   *httpclient.LibraryAPIClient
	kafkaProducer   *kafka.Producer
	logger          *zap.Logger
}

func NewLoanService(
	db *gorm.DB,
	libraryClient *httpclient.LibraryAPIClient,
	kafkaProducer *kafka.Producer,
	logger *zap.Logger,
) *LoanService {
	return &LoanService{
		db:            db,
		libraryClient: libraryClient,
		kafkaProducer: kafkaProducer,
		logger:        logger,
	}
}

// CreateLoan crea un nuevo préstamo en estado PENDING y publica evento a Kafka.
// Java (library-api) será quien procese el evento asincronamente.
// Esto permite que Go sea simple (publish-only) y Java maneje la lógica compleja.
func (s *LoanService) CreateLoan(ctx context.Context, userID, bookID string) (*models.Loan, error) {
	s.logger.Info("creating loan",
		zap.String("user_id", userID),
		zap.String("book_id", bookID),
	)

	loan := &models.Loan{
		ID:       uuid.New(),
		UserID:   userID,
		BookID:   bookID,
		LoanDate: time.Now(),
		DueDate:  time.Now().AddDate(0, 0, models.DefaultLoanDays),
		Status:   models.StatusPending,
	}

	if result := s.db.WithContext(ctx).Create(loan); result.Error != nil {
		s.logger.Error("failed to create loan in database",
			zap.Error(result.Error),
		)
		return nil, errors.NewAppError(errors.ErrDatabaseError, result.Error)
	}

	s.logger.Info("loan created in PENDING state",
		zap.String("loan_id", loan.ID.String()),
		zap.String("book_id", bookID),
	)

	// Publicar evento a Kafka para que Java lo procese
	event := &models.LoanEvent{
		EventID:   uuid.New().String(),
		EventType: "loan.created",
		LoanID:    loan.ID.String(),
		UserID:    userID,
		BookID:    bookID,
		Timestamp: time.Now(),
	}

	if err := s.kafkaProducer.PublishLoanCreated(ctx, event); err != nil {
		s.logger.Warn("failed to publish loan.created event",
			zap.String("loan_id", loan.ID.String()),
			zap.Error(err),
		)
	}

	return loan, nil
}

// ReturnLoan marca un préstamo como RETURN_PENDING y publica a Kafka.
// La actualización final a RETURNED ocurre asincronamente en el LoanReturnConsumer.
// Esto permite que el HTTP POST sea rápido incluso si library-api está caída.
func (s *LoanService) ReturnLoan(ctx context.Context, loanID string) (*models.Loan, error) {
	s.logger.Info("processing loan return", zap.String("loan_id", loanID))

	// 1. Obtener el préstamo
	loan := &models.Loan{}
	if result := s.db.WithContext(ctx).Where("id = ?", loanID).First(loan); result.Error != nil {
		if stderrors.Is(result.Error, gorm.ErrRecordNotFound) {
			return nil, errors.ErrLoanNotFound
		}
		s.logger.Error("failed to fetch loan",
			zap.String("loan_id", loanID),
			zap.Error(result.Error),
		)
		return nil, errors.NewAppError(errors.ErrDatabaseError, result.Error)
	}

	// 2. Validar que está activo
	if loan.Status != models.StatusActive {
		return nil, errors.ErrInvalidLoanStatus
	}

	// Cambiar estado a RETURN_PENDING
	now := time.Now()
	loan.ReturnDate = &now
	loan.Status = models.StatusReturnPending

	if result := s.db.WithContext(ctx).Save(loan); result.Error != nil {
		s.logger.Error("failed to update loan to return_pending",
			zap.String("loan_id", loanID),
			zap.Error(result.Error),
		)
		return nil, errors.NewAppError(errors.ErrDatabaseError, result.Error)
	}

	s.logger.Info("loan marked as RETURN_PENDING",
		zap.String("loan_id", loanID),
		zap.String("book_id", loan.BookID),
	)

	// Publicar evento a Kafka para que Java lo procese
	event := &models.LoanEvent{
		EventID:    uuid.New().String(),
		EventType:  "loan.returned",
		LoanID:     loan.ID.String(),
		UserID:     loan.UserID,
		BookID:     loan.BookID,
		ReturnDate: loan.ReturnDate,
		Timestamp:  time.Now(),
	}

	if err := s.kafkaProducer.PublishLoanReturned(ctx, event); err != nil {
		s.logger.Warn("failed to publish loan.returned event",
			zap.String("loan_id", loan.ID.String()),
			zap.Error(err),
		)
	}

	return loan, nil
}

func (s *LoanService) GetLoanByID(ctx context.Context, loanID string) (*models.Loan, error) {
	loan := &models.Loan{}
	if result := s.db.WithContext(ctx).Where("id = ?", loanID).First(loan); result.Error != nil {
		if stderrors.Is(result.Error, gorm.ErrRecordNotFound) {
			return nil, errors.ErrLoanNotFound
		}
		return nil, errors.NewAppError(errors.ErrDatabaseError, result.Error)
	}
	return loan, nil
}

func (s *LoanService) GetUserLoans(ctx context.Context, userID string, activeOnly bool) ([]models.Loan, error) {
	var loans []models.Loan
	query := s.db.WithContext(ctx).Where("user_id = ?", userID)

	if activeOnly {
		query = query.Where("status = ?", models.StatusActive)
	}

	if result := query.Find(&loans); result.Error != nil {
		return nil, errors.NewAppError(errors.ErrDatabaseError, result.Error)
	}

	return loans, nil
}

func (s *LoanService) GetLoanHistory(ctx context.Context, userID string) ([]models.Loan, error) {
	var loans []models.Loan
	if result := s.db.WithContext(ctx).Where("user_id = ?", userID).Find(&loans); result.Error != nil {
		return nil, errors.NewAppError(errors.ErrDatabaseError, result.Error)
	}
	return loans, nil
}

// UpdateLoanStatus actualiza el status de un préstamo.
// Llamado por library-api (Java) después de procesar el evento de Kafka.
// Los statuses permitidos son: "pending", "active", "return_pending", "returned"
func (s *LoanService) UpdateLoanStatus(ctx context.Context, loanID, status string) (*models.Loan, error) {
	s.logger.Info("updating loan status",
		zap.String("loan_id", loanID),
		zap.String("new_status", status),
	)

	// Obtener el préstamo
	loan := &models.Loan{}
	if result := s.db.WithContext(ctx).Where("id = ?", loanID).First(loan); result.Error != nil {
		if stderrors.Is(result.Error, gorm.ErrRecordNotFound) {
			return nil, errors.ErrLoanNotFound
		}
		s.logger.Error("failed to fetch loan",
			zap.String("loan_id", loanID),
			zap.Error(result.Error),
		)
		return nil, errors.NewAppError(errors.ErrDatabaseError, result.Error)
	}

	// Actualizar status
	loan.Status = status

	if result := s.db.WithContext(ctx).Save(loan); result.Error != nil {
		s.logger.Error("failed to update loan status",
			zap.String("loan_id", loanID),
			zap.String("status", status),
			zap.Error(result.Error),
		)
		return nil, errors.NewAppError(errors.ErrDatabaseError, result.Error)
	}

	s.logger.Info("loan status updated successfully",
		zap.String("loan_id", loanID),
		zap.String("status", status),
	)

	return loan, nil
}
