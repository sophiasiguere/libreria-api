package com.library.biblioteca.client;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

/**
 * Cliente HTTP para comunicarse con el servicio de Loan (Go).
 *
 * Implementa Circuit Breaker: si el servicio de Go falla consistentemente,
 * el circuito se abre y rechaza futuras llamadas sin intentar conectar.
 */
@Component
public class LoanServiceClient {

    private static final Logger logger = LoggerFactory.getLogger(LoanServiceClient.class);

    private final RestTemplate restTemplate;

    @Value("${loan-service.url:http://loan-service:8081}")
    private String loanServiceUrl;

    public LoanServiceClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * Actualiza el status de un loan en el servicio Go.
     *
     * Con Circuit Breaker: si Go falla consistentemente (>50% fallos),
     * el circuito se abre y fallará rápido sin intentar la conexión.
     *
     * @param loanId ID del préstamo
     * @param status Nuevo status (ej: "active", "returned")
     * @throws RuntimeException si el circuito está abierto o la llamada falla
     */
    @CircuitBreaker(
        name = "loanServiceClient",
        fallbackMethod = "updateLoanStatusFallback"
    )
    public void updateLoanStatus(String loanId, String status) {
        String url = loanServiceUrl + "/api/v1/loans/" + loanId + "/status";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String body = "{\"status\":\"" + status + "\"}";
        HttpEntity<String> request = new HttpEntity<>(body, headers);

        logger.debug("Calling Go service to update loan status: {} -> {}",
                loanId, status);

        try {
            restTemplate.patchForObject(url, request, Void.class);
            logger.debug("Successfully updated loan status in Go");
        } catch (Exception e) {
            logger.error("Failed to update loan status: {}", e.getMessage());
            throw e;
        }
    }

    /**
     * Fallback si el circuit breaker está abierto.
     * Se ejecuta cuando Go está siendo demasiado lento o rechazando conexiones.
     */
    public void updateLoanStatusFallback(String loanId, String status, Exception e) {
        logger.error("Circuit breaker OPEN! Cannot update loan {} to {}. " +
                "Go service is unavailable or too slow: {}",
                loanId, status, e.getMessage());
        throw new RuntimeException("Go service unavailable - circuit breaker open", e);
    }
}
