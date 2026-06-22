package models

import (
	"time"

	"github.com/google/uuid"
)

// Loan representa un préstamo de libro.
type Loan struct {
	ID        uuid.UUID  `gorm:"type:uuid;primaryKey" json:"id"`
	UserID    string     `gorm:"index" json:"user_id"`
	BookID    string     `gorm:"index" json:"book_id"`
	LoanDate  time.Time  `json:"loan_date"`
	DueDate   time.Time  `json:"due_date"`
	ReturnDate *time.Time `json:"return_date"`
	Status    string     `gorm:"type:varchar(20);index" json:"status"` // active, returned, overdue
	CreatedAt time.Time  `json:"created_at"`
	UpdatedAt time.Time  `json:"updated_at"`
}

const (
	StatusPending       = "pending"
	StatusActive        = "active"
	StatusReturnPending = "return_pending"
	StatusReturned      = "returned"
	StatusOverdue       = "overdue"
	StatusFailed        = "failed"
	DefaultLoanDays     = 14
)

// LoanEvent para Kafka - evento cuando se crea/devuelve un préstamo.
type LoanEvent struct {
	EventID    string    `json:"event_id"`
	EventType  string    `json:"event_type"` // loan.created, loan.returned
	LoanID     string    `json:"loan_id"`
	UserID     string    `json:"user_id"`
	BookID     string    `json:"book_id"`
	ReturnDate *time.Time `json:"return_date"`
	Timestamp  time.Time `json:"timestamp"`
}

// CreateLoanRequest DTO para crear un préstamo.
type CreateLoanRequest struct {
	UserID string `json:"user_id" binding:"required"`
	BookID string `json:"book_id" binding:"required"`
}

// ReturnLoanRequest DTO para devolver un préstamo.
type ReturnLoanRequest struct {
	LoanID string `json:"loan_id" binding:"required"`
}
