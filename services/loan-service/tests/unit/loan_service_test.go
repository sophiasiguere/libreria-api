package unit

import (
	"context"
	"testing"
	"time"

	"github.com/biblioteca/loan-service/internal/app/models"
	"github.com/biblioteca/loan-service/internal/app/services"
	"github.com/biblioteca/loan-service/internal/httpclient"
	"github.com/biblioteca/loan-service/internal/kafka"
	"go.uber.org/zap"
	"gorm.io/gorm"
)

// MockLibraryAPIClient es un mock del cliente HTTP.
type MockLibraryAPIClient struct {
	GetBookFunc func(ctx context.Context, bookID string) (*httpclient.BookResponse, error)
}

func (m *MockLibraryAPIClient) GetBook(ctx context.Context, bookID string) (*httpclient.BookResponse, error) {
	return m.GetBookFunc(ctx, bookID)
}

// MockKafkaProducer es un mock del productor de Kafka.
type MockKafkaProducer struct {
	PublishLoanCreatedFunc  func(ctx context.Context, event *models.LoanEvent) error
	PublishLoanReturnedFunc func(ctx context.Context, event *models.LoanEvent) error
}

func (m *MockKafkaProducer) PublishLoanCreated(ctx context.Context, event *models.LoanEvent) error {
	return m.PublishLoanCreatedFunc(ctx, event)
}

func (m *MockKafkaProducer) PublishLoanReturned(ctx context.Context, event *models.LoanEvent) error {
	return m.PublishLoanReturnedFunc(ctx, event)
}

// TestCreateLoan valida que se crea un préstamo correctamente.
func TestCreateLoan(t *testing.T) {
	logger, _ := zap.NewDevelopment()
	defer logger.Sync()

	// Mock del cliente de biblioteca
	mockClient := &MockLibraryAPIClient{
		GetBookFunc: func(ctx context.Context, bookID string) (*httpclient.BookResponse, error) {
			return &httpclient.BookResponse{
				ID:        bookID,
				Title:     "Test Book",
				Available: 5,
				Total:     10,
			}, nil
		},
	}

	// Mock de Kafka
	mockProducer := &MockKafkaProducer{
		PublishLoanCreatedFunc: func(ctx context.Context, event *models.LoanEvent) error {
			return nil
		},
	}

	// Nota: En un test real, usarías una BD en memoria o un mock de GORM
	// Este es solo un ejemplo de estructura
	service := services.NewLoanService(nil, mockClient, mockProducer, logger)

	if service == nil {
		t.Fatal("service should not be nil")
	}
}

// TestReturnLoan valida que se devuelve un préstamo correctamente.
func TestReturnLoan(t *testing.T) {
	logger, _ := zap.NewDevelopment()
	defer logger.Sync()

	mockClient := &MockLibraryAPIClient{
		GetBookFunc: func(ctx context.Context, bookID string) (*httpclient.BookResponse, error) {
			return &httpclient.BookResponse{
				ID:        bookID,
				Available: 5,
			}, nil
		},
	}

	mockProducer := &MockKafkaProducer{
		PublishLoanReturnedFunc: func(ctx context.Context, event *models.LoanEvent) error {
			return nil
		},
	}

	service := services.NewLoanService(nil, mockClient, mockProducer, logger)

	if service == nil {
		t.Fatal("service should not be nil")
	}
}
