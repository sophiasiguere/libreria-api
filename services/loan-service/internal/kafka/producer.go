package kafka

import (
	"context"
	"encoding/json"
	"fmt"

	"github.com/biblioteca/loan-service/internal/app/models"
	"github.com/segmentio/kafka-go"
	"go.uber.org/zap"
)

type Producer struct {
	writer *kafka.Writer
	logger *zap.Logger
}

// NewProducer crea un nuevo productor de Kafka.
func NewProducer(brokers []string, logger *zap.Logger) (*Producer, error) {
	writer := &kafka.Writer{
		Addr:     kafka.TCP(brokers...),
		Balancer: &kafka.LeastBytes{},
	}

	return &Producer{
		writer: writer,
		logger: logger,
	}, nil
}

// PublishLoanCreated publica un evento de préstamo creado.
func (p *Producer) PublishLoanCreated(ctx context.Context, event *models.LoanEvent) error {
	return p.publishEvent(ctx, "loan.created", event)
}

// PublishLoanReturned publica un evento de préstamo devuelto.
func (p *Producer) PublishLoanReturned(ctx context.Context, event *models.LoanEvent) error {
	return p.publishEvent(ctx, "loan.returned", event)
}

// publishEvent es un método auxiliar para publicar eventos.
func (p *Producer) publishEvent(ctx context.Context, topic string, event *models.LoanEvent) error {
	payload, err := json.Marshal(event)
	if err != nil {
		p.logger.Error("failed to marshal event", zap.Error(err))
		return err
	}

	msg := kafka.Message{
		Topic: topic,
		Key:   []byte(fmt.Sprintf("%s-%s", event.LoanID, event.EventType)),
		Value: payload,
	}

	if err := p.writer.WriteMessages(ctx, msg); err != nil {
		p.logger.Error("failed to publish message to Kafka",
			zap.String("topic", topic),
			zap.String("event_id", event.EventID),
			zap.Error(err),
		)
		return err
	}

	p.logger.Info("event published",
		zap.String("topic", topic),
		zap.String("event_id", event.EventID),
		zap.String("event_type", event.EventType),
	)

	return nil
}

// Close cierra el escritor de Kafka.
func (p *Producer) Close() error {
	return p.writer.Close()
}
