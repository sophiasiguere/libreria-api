package errors

import "fmt"

// AppError es el tipo base para errores de la aplicación.
type AppError struct {
	Code    string
	Message string
	Status  int // HTTP status code
	Err     error
}

func (e *AppError) Error() string {
	if e.Err != nil {
		return fmt.Sprintf("%s: %s (%v)", e.Code, e.Message, e.Err)
	}
	return fmt.Sprintf("%s: %s", e.Code, e.Message)
}

// Errores predefinidos
var (
	ErrBookNotFound = &AppError{
		Code:    "BOOK_NOT_FOUND",
		Message: "Book not found in Library API",
		Status:  404,
	}
	ErrInsufficientCopies = &AppError{
		Code:    "INSUFFICIENT_COPIES",
		Message: "Book has no available copies",
		Status:  400,
	}
	ErrLoanNotFound = &AppError{
		Code:    "LOAN_NOT_FOUND",
		Message: "Loan not found",
		Status:  404,
	}
	ErrInvalidLoanStatus = &AppError{
		Code:    "INVALID_LOAN_STATUS",
		Message: "Loan is not in active status",
		Status:  400,
	}
	ErrLibraryAPIUnreachable = &AppError{
		Code:    "LIBRARY_API_UNREACHABLE",
		Message: "Cannot reach Library API",
		Status:  503,
	}
	ErrKafkaPublishFailed = &AppError{
		Code:    "KAFKA_PUBLISH_FAILED",
		Message: "Failed to publish event to Kafka",
		Status:  500,
	}
	ErrDatabaseError = &AppError{
		Code:    "DATABASE_ERROR",
		Message: "Database operation failed",
		Status:  500,
	}
)

// NewAppError crea un nuevo error con contexto.
func NewAppError(base *AppError, err error) *AppError {
	return &AppError{
		Code:    base.Code,
		Message: base.Message,
		Status:  base.Status,
		Err:     err,
	}
}

// IsAppError chequea si un error es de tipo AppError.
func IsAppError(err error) bool {
	_, ok := err.(*AppError)
	return ok
}

// GetStatus retorna el HTTP status code de un error.
func GetStatus(err error) int {
	if ae, ok := err.(*AppError); ok {
		return ae.Status
	}
	return 500
}

// GetCode retorna el código de error.
func GetCode(err error) string {
	if ae, ok := err.(*AppError); ok {
		return ae.Code
	}
	return "INTERNAL_ERROR"
}
