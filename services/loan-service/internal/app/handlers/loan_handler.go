package handlers

import (
	"net/http"

	"github.com/biblioteca/loan-service/internal/app/errors"
	"github.com/biblioteca/loan-service/internal/app/models"
	"github.com/biblioteca/loan-service/internal/app/services"
	"github.com/gin-gonic/gin"
	"go.uber.org/zap"
)

type LoanHandler struct {
	loanService *services.LoanService
	logger      *zap.Logger
}

func NewLoanHandler(loanService *services.LoanService, logger *zap.Logger) *LoanHandler {
	return &LoanHandler{
		loanService: loanService,
		logger:      logger,
	}
}

func (h *LoanHandler) CreateLoan(c *gin.Context) {
	var req models.CreateLoanRequest

	if err := c.ShouldBindJSON(&req); err != nil {
		h.logger.Error("invalid request", zap.Error(err))
		c.JSON(http.StatusBadRequest, gin.H{"error": "invalid request"})
		return
	}

	loan, err := h.loanService.CreateLoan(c.Request.Context(), req.UserID, req.BookID)
	if err != nil {
		h.handleError(c, err)
		return
	}

	c.JSON(http.StatusCreated, loan)
}

func (h *LoanHandler) ReturnLoan(c *gin.Context) {
	loanID := c.Param("id")

	loan, err := h.loanService.ReturnLoan(c.Request.Context(), loanID)
	if err != nil {
		h.handleError(c, err)
		return
	}

	c.JSON(http.StatusOK, loan)
}

func (h *LoanHandler) GetLoan(c *gin.Context) {
	loanID := c.Param("id")

	loan, err := h.loanService.GetLoanByID(c.Request.Context(), loanID)
	if err != nil {
		h.handleError(c, err)
		return
	}

	c.JSON(http.StatusOK, loan)
}

func (h *LoanHandler) GetUserLoans(c *gin.Context) {
	userID := c.Param("userId")

	loans, err := h.loanService.GetUserLoans(c.Request.Context(), userID, true)
	if err != nil {
		h.handleError(c, err)
		return
	}

	c.JSON(http.StatusOK, loans)
}

func (h *LoanHandler) GetUserLoanHistory(c *gin.Context) {
	userID := c.Param("userId")

	loans, err := h.loanService.GetLoanHistory(c.Request.Context(), userID)
	if err != nil {
		h.handleError(c, err)
		return
	}

	c.JSON(http.StatusOK, loans)
}

// UpdateLoanStatus actualiza el status de un préstamo.
// PATCH /api/v1/loans/:id/status
// Usado por library-api (Java) para actualizar status después de procesar el evento de Kafka.
func (h *LoanHandler) UpdateLoanStatus(c *gin.Context) {
	loanID := c.Param("id")

	var req struct {
		Status string `json:"status" binding:"required"`
	}

	if err := c.ShouldBindJSON(&req); err != nil {
		h.logger.Error("invalid request", zap.Error(err))
		c.JSON(http.StatusBadRequest, gin.H{"error": "invalid request"})
		return
	}

	loan, err := h.loanService.UpdateLoanStatus(c.Request.Context(), loanID, req.Status)
	if err != nil {
		h.handleError(c, err)
		return
	}

	c.JSON(http.StatusOK, loan)
}

func (h *LoanHandler) handleError(c *gin.Context, err error) {
	status := errors.GetStatus(err)
	code := errors.GetCode(err)

	h.logger.Error("handler error",
		zap.Int("status", status),
		zap.String("code", code),
		zap.Error(err),
	)

	c.JSON(status, gin.H{
		"error": code,
		"message": err.Error(),
	})
}
