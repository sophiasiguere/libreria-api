package kafka

import (
	"context"
	"sync"

	"go.uber.org/zap"
)

// EventListener escucha eventos de Kafka en un goroutine.
type EventListener struct {
	consumer   *Consumer
	logger     *zap.Logger
	stopCh    chan struct{}
	wg        sync.WaitGroup
}

// NewEventListener crea un nuevo listener de eventos.
func NewEventListener(consumer *Consumer, logger *zap.Logger) *EventListener {
	return &EventListener{
		consumer: consumer,
		logger:   logger,
		stopCh:   make(chan struct{}),
	}
}

// Start comienza a escuchar eventos de Kafka.
// Corre en un goroutine separado.
func (el *EventListener) Start(ctx context.Context, handler func(context.Context, *BookAvailabilityEvent) error) {
	el.wg.Add(1)
	go el.listen(ctx, handler)
	el.logger.Info("event listener started")
}

// Stop detiene el listener.
func (el *EventListener) Stop() error {
	close(el.stopCh)
	el.wg.Wait()
	el.logger.Info("event listener stopped")
	return el.consumer.Close()
}

// listen es el loop interno que procesa mensajes.
func (el *EventListener) listen(ctx context.Context, handler func(context.Context, *BookAvailabilityEvent) error) {
	defer el.wg.Done()

	for {
		select {
		case <-el.stopCh:
			return
		case <-ctx.Done():
			return
		default:
		}

		event, err := el.consumer.ReadMessage(ctx)
		if err != nil {
			el.logger.Error("failed to read event", zap.Error(err))
			continue
		}

		if err := handler(ctx, event); err != nil {
			el.logger.Error("failed to handle event",
				zap.String("book_id", event.BookID),
				zap.Error(err),
			)
			// Continuar procesando otros eventos incluso si uno falla
			continue
		}

		el.logger.Info("event processed successfully",
			zap.String("book_id", event.BookID),
			zap.Int("available", event.Available),
		)
	}
}

// Ejemplo de cómo usar:
/*
func main() {
    consumer, err := kafka.NewConsumer(
        []string{"localhost:9092"},
        "loan-service-group",
        "book.availability.updated",
        logger,
    )
    if err != nil {
        log.Fatal(err)
    }

    listener := kafka.NewEventListener(consumer, logger)

    // Handler que procesa eventos de disponibilidad
    handler := func(ctx context.Context, event *kafka.BookAvailabilityEvent) error {
        logger.Info("received availability update",
            zap.String("book_id", event.BookID),
            zap.Int("available", event.Available),
        )
        // Aquí actualizar cache o notificar a usuarios esperando
        return nil
    }

    listener.Start(context.Background(), handler)

    // Esperar señal de shutdown
    sigch := make(chan os.Signal, 1)
    signal.Notify(sigch, syscall.SIGINT, syscall.SIGTERM)
    <-sigch

    listener.Stop()
}
*/
