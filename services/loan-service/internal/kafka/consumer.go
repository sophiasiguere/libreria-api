package kafka

import (
	"context"
	"encoding/json"
	"time"

	"github.com/segmentio/kafka-go"
	"go.uber.org/zap"
)

type Consumer struct {
	reader *kafka.Reader
	logger *zap.Logger
}

// BookAvailabilityEvent es el evento que recibimos del Servicio A.
type BookAvailabilityEvent struct {
	BookID    string `json:"book_id"`
	Available int    `json:"available"`
	Total     int    `json:"total"`
	Timestamp string `json:"timestamp"`
}

// NewConsumer crea un nuevo consumidor de Kafka con auto-commit.
// NOTA: Go no consume Kafka en esta arquitectura.
// Los consumers están en Java (library-api).
// Esta estructura se mantiene solo para referencia o uso futuro.
func NewConsumer(brokers []string, groupID, topic string, logger *zap.Logger) (*Consumer, error) {
	reader := kafka.NewReader(kafka.ReaderConfig{
		Brokers:     brokers,
		Topic:       topic,
		GroupID:     groupID,
		StartOffset: kafka.FirstOffset,
		CommitInterval: 1 * time.Second, // Auto-commit
	})

	return &Consumer{
		reader: reader,
		logger: logger,
	}, nil
}

// ReadMessage lee un mensaje de Kafka.
func (c *Consumer) ReadMessage(ctx context.Context) (*BookAvailabilityEvent, error) {
	msg, err := c.reader.ReadMessage(ctx)
	if err != nil {
		c.logger.Error("failed to read message from Kafka", zap.Error(err))
		return nil, err
	}

	var event BookAvailabilityEvent
	if err := json.Unmarshal(msg.Value, &event); err != nil {
		c.logger.Error("failed to unmarshal event", zap.Error(err))
		return nil, err
	}

	return &event, nil
}

// ReadRawMessage lee un mensaje raw de Kafka.
func (c *Consumer) ReadRawMessage(ctx context.Context) (kafka.Message, error) {
	return c.reader.ReadMessage(ctx)
}

// CommitMessage confirma un mensaje como procesado.
func (c *Consumer) CommitMessage(ctx context.Context, msg kafka.Message) error {
	return c.reader.CommitMessages(ctx, msg)
}

// Close cierra el lector de Kafka.
func (c *Consumer) Close() error {
	return c.reader.Close()
}
