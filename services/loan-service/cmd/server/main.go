package main

import (
	"context"
	"fmt"
	"log"
	"os"
	"os/signal"
	"syscall"

	"github.com/biblioteca/loan-service/internal/app/handlers"
	"github.com/biblioteca/loan-service/internal/app/services"
	"github.com/biblioteca/loan-service/internal/config"
	"github.com/biblioteca/loan-service/internal/db"
	"github.com/biblioteca/loan-service/internal/httpclient"
	"github.com/biblioteca/loan-service/internal/kafka"
	"github.com/biblioteca/loan-service/internal/middleware"
	"github.com/gin-gonic/gin"
	"go.uber.org/zap"
)

func main() {
	cfg, err := config.Load()
	if err != nil {
		log.Fatalf("failed to load config: %v", err)
	}

	logger, err := setupLogger(cfg.LogLevel)
	if err != nil {
		log.Fatalf("failed to setup logger: %v", err)
	}
	defer logger.Sync()

	logger.Info("starting Loan Service",
		zap.String("env", cfg.Env),
		zap.Int("port", cfg.APIPort),
	)

	database, err := db.Connect(context.Background(), cfg)
	if err != nil {
		logger.Fatal("failed to connect to database", zap.Error(err))
	}

	producer, err := kafka.NewProducer(cfg.KafkaBrokers, logger)
	if err != nil {
		logger.Fatal("failed to create Kafka producer", zap.Error(err))
	}
	defer producer.Close()

	libraryClient := httpclient.NewLibraryAPIClient(cfg.LibraryAPIURL)
	loanService := services.NewLoanService(database, libraryClient, producer, logger)

	loanHandler := handlers.NewLoanHandler(loanService, logger)
	healthHandler := handlers.NewHealthHandler(database, logger)

	router := setupRouter(loanHandler, healthHandler, logger)

	go func() {
		sigch := make(chan os.Signal, 1)
		signal.Notify(sigch, syscall.SIGINT, syscall.SIGTERM)
		<-sigch

		logger.Info("shutting down...")
		os.Exit(0)
	}()

	addr := fmt.Sprintf(":%d", cfg.APIPort)
	logger.Info("server listening", zap.String("addr", addr))

	if err := router.Run(addr); err != nil {
		logger.Fatal("server error", zap.Error(err))
	}
}

func setupRouter(loanHandler *handlers.LoanHandler, healthHandler *handlers.HealthHandler, logger *zap.Logger) *gin.Engine {
	router := gin.Default()

	router.Use(middleware.LoggingMiddleware(logger))

	router.GET("/health", healthHandler.Health)

	api := router.Group("/api/v1")
	{
		api.POST("/loans", loanHandler.CreateLoan)
		api.GET("/loans/:id", loanHandler.GetLoan)
		api.POST("/loans/:id/return", loanHandler.ReturnLoan)
		api.PATCH("/loans/:id/status", loanHandler.UpdateLoanStatus)

		api.GET("/users/:userId/loans", loanHandler.GetUserLoans)
		api.GET("/users/:userId/loans/history", loanHandler.GetUserLoanHistory)
	}

	return router
}

func setupLogger(level string) (*zap.Logger, error) {
	var config zap.Config

	switch level {
	case "debug":
		config = zap.NewDevelopmentConfig()
	case "info", "warn", "error":
		config = zap.NewProductionConfig()
	default:
		config = zap.NewProductionConfig()
	}

	return config.Build()
}
