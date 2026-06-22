package com.library.biblioteca.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.library.biblioteca.client.LoanServiceClient;
import com.library.biblioteca.svc.LibroSvc;
import com.library.biblioteca.svc.dto.LibroDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Consumer de eventos Kafka para préstamos de libros.
 *
 * Procesa dos tipos de eventos:
 * - loan.created: Valida el libro y decrementa copias disponibles
 * - loan.returned: Incrementa copias disponibles y actualiza status
 *
 * Sin Lombok. Recibe ConsumerRecord y deserializa manualmente.
 */
@Service
public class LoanEventConsumer {

    private static final Logger logger = LoggerFactory.getLogger(LoanEventConsumer.class);

    private final LibroSvc libroSvc;
    private final LoanServiceClient loanServiceClient;
    private final ObjectMapper objectMapper;

    public LoanEventConsumer(LibroSvc libroSvc, LoanServiceClient loanServiceClient) {
        this.libroSvc = libroSvc;
        this.loanServiceClient = loanServiceClient;
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Consume eventos "loan.created" de Kafka.
     * Recibe String (JSON) y deserializa manualmente.
     */
    @KafkaListener(topics = "loan.created", groupId = "library-api-group",
                   containerFactory = "stringKafkaListenerContainerFactory")
    @Transactional
    public void consumeLoanCreated(String message) {
        try {
            logger.info("Received message from Kafka: {}", message);

            // Deserializar manualmente
            LoanEvent event = deserializeEvent(message);

            logger.info("Processing loan created event: loanId={}, bookId={}",
                    event.getLoanId(), event.getBookId());

            validateAndActivateLoan(event);
            logger.info("Loan activated successfully: {}", event.getLoanId());

        } catch (TemporaryException e) {
            logger.warn("Temporary error processing loan: {}. Will retry.",
                    e.getMessage());
            throw e;
        } catch (PermanentException e) {
            logger.error("Permanent error processing loan: {}. Sending to DLQ.",
                    e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Unexpected error processing loan", e);
            throw new RuntimeException("Failed to process loan created event", e);
        }
    }

    /**
     * Consume eventos "loan.returned" de Kafka.
     * Recibe String (JSON) y deserializa manualmente.
     */
    @KafkaListener(topics = "loan.returned", groupId = "library-api-group",
                   containerFactory = "stringKafkaListenerContainerFactory")
    @Transactional
    public void consumeLoanReturned(String message) {
        try {
            logger.info("Received message from Kafka: {}", message);

            // Deserializar manualmente
            LoanEvent event = deserializeEvent(message);

            logger.info("Processing loan returned event: loanId={}, bookId={}",
                    event.getLoanId(), event.getBookId());

            completeLoanReturn(event);
            logger.info("Loan returned successfully: {}", event.getLoanId());

        } catch (TemporaryException e) {
            logger.warn("Temporary error processing return: {}. Will retry.",
                    e.getMessage());
            throw e;
        } catch (PermanentException e) {
            logger.error("Permanent error processing return: {}. Sending to DLQ.",
                    e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Unexpected error processing return", e);
            throw new RuntimeException("Failed to process loan returned event", e);
        }
    }

    /**
     * Deserializa el JSON string a LoanEvent.
     */
    private LoanEvent deserializeEvent(String json) throws Exception {
        logger.debug("Deserializing event: {}", json);
        return objectMapper.readValue(json, LoanEvent.class);
    }

    /**
     * Valida y activa un préstamo.
     *
     * @throws TemporaryException si hay error de red o temporal
     * @throws PermanentException si hay error de validación (ej: libro no existe)
     */
    private void validateAndActivateLoan(LoanEvent event) throws Exception {
        Long bookId = Long.parseLong(event.getBookId());
        LibroDto libro = libroSvc.obtenerPorId(bookId);

        if (libro == null) {
            throw new PermanentException("Book not found: " + event.getBookId());
        }

        if (libro.getCantidadDisponible() <= 0) {
            throw new PermanentException(
                    "No copies available for book: " + event.getBookId());
        }

        try {
            libroSvc.decreaseAvailable(bookId);
            logger.debug("Decremented copies for book: {}", bookId);
        } catch (Exception e) {
            throw new TemporaryException(
                    "Failed to decrement copies: " + e.getMessage(), e);
        }

        try {
            loanServiceClient.updateLoanStatus(
                    event.getLoanId(),
                    "active"
            );
            logger.debug("Updated loan status to ACTIVE: {}", event.getLoanId());
        } catch (Exception e) {
            throw new TemporaryException(
                    "Failed to update loan status in Go: " + e.getMessage(), e);
        }
    }

    /**
     * Completa la devolución de un préstamo.
     *
     * @throws TemporaryException si hay error de red o temporal
     * @throws PermanentException si hay error de validación
     */
    private void completeLoanReturn(LoanEvent event) throws Exception {
        Long bookId = Long.parseLong(event.getBookId());

        try {
            libroSvc.increaseAvailable(bookId);
            logger.debug("Incremented copies for book: {}", bookId);
        } catch (Exception e) {
            throw new TemporaryException(
                    "Failed to increment copies: " + e.getMessage(), e);
        }

        try {
            loanServiceClient.updateLoanStatus(
                    event.getLoanId(),
                    "returned"
            );
            logger.debug("Updated loan status to RETURNED: {}", event.getLoanId());
        } catch (Exception e) {
            throw new TemporaryException(
                    "Failed to update loan status: " + e.getMessage(), e);
        }
    }

    /**
     * Excepciones personalizadas para control fino del retry.
     */
    public static class TemporaryException extends RuntimeException {
        public TemporaryException(String message) {
            super(message);
        }

        public TemporaryException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    public static class PermanentException extends RuntimeException {
        public PermanentException(String message) {
            super(message);
        }

        public PermanentException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
