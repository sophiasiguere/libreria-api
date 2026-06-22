package com.library.biblioteca.rs;

import org.springframework.boot.actuate.health.CompositeHealth;
import org.springframework.boot.actuate.health.HealthEndpoint;
import org.springframework.boot.actuate.health.HealthComponent;
import org.springframework.boot.actuate.health.Status;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.logging.Logger;
import java.util.logging.Level;

/**
 * Health Check Controller para Library API.
 * Proporciona endpoints de monitoreo y verificación de estado.
 */
@RestController
@RequestMapping("/health")
public class HealthCheckController {

    private static final Logger logger = Logger.getLogger(HealthCheckController.class.getName());
    private final HealthEndpoint healthEndpoint;

    public HealthCheckController(HealthEndpoint healthEndpoint) {
        this.healthEndpoint = healthEndpoint;
    }

    /**
     * GET /health - Basic health check
     */
    @GetMapping
    public ResponseEntity<HealthResponse> health() {
        try {
            HealthComponent health = healthEndpoint.health();
            Status status = health.getStatus();

            if (status.equals(Status.UP)) {
                logger.info("Health check: UP");
                return ResponseEntity.ok(new HealthResponse(
                    "UP",
                    "Biblioteca Service is running",
                    LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                    getComponentStatus(health)
                ));
            } else if (status.equals(Status.OUT_OF_SERVICE) || status.equals(Status.UNKNOWN)) {
                logger.warning("Health check: DEGRADED");
                return ResponseEntity.status(HttpStatus.OK)
                    .body(new HealthResponse(
                        "DEGRADED",
                        "Biblioteca Service is running but with issues",
                        LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                        getComponentStatus(health)
                    ));
            } else {
                logger.severe("Health check: DOWN");
                return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(new HealthResponse(
                        "DOWN",
                        "Biblioteca Service is unavailable",
                        LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                        getComponentStatus(health)
                    ));
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Health check error", e);
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new HealthResponse(
                    "DOWN",
                    "Health check failed: " + e.getMessage(),
                    LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                    Collections.emptyMap()
                ));
        }
    }

    /**
     * GET /health/detailed - Detailed health information
     */
    @GetMapping("/detailed")
    public ResponseEntity<Map<String, Object>> detailed() {
        try {
            HealthComponent health = healthEndpoint.health();

            Map<String, Object> response = new LinkedHashMap<>();
            response.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
            response.put("status", health.getStatus().toString());
            response.put("components", getComponentStatus(health));

            logger.info("Detailed health check requested");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Detailed health check error", e);
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Collections.singletonMap("error", "Health check failed"));
        }
    }

    /**
     * GET /health/ready - Readiness probe (Kubernetes)
     */
    @GetMapping("/ready")
    public ResponseEntity<StatusResponse> ready() {
        HealthComponent health = healthEndpoint.health();
        Status status = health.getStatus();

        if (status.equals(Status.UP)) {
            return ResponseEntity.ok(new StatusResponse("READY", true));
        } else {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new StatusResponse("NOT_READY", false));
        }
    }

    /**
     * GET /health/live - Liveness probe (Kubernetes)
     */
    @GetMapping("/live")
    public ResponseEntity<StatusResponse> live() {
        try {
            HealthComponent health = healthEndpoint.health();
            Status status = health.getStatus();

            if (!status.equals(Status.DOWN)) {
                return ResponseEntity.ok(new StatusResponse("ALIVE", true));
            } else {
                return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(new StatusResponse("DEAD", false));
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new StatusResponse("DEAD", false));
        }
    }

    private Map<String, Object> getComponentStatus(HealthComponent health) {
        Map<String, Object> components = new LinkedHashMap<>();
        if (health instanceof CompositeHealth composite && composite.getComponents() != null) {
            composite.getComponents().forEach((name, component) ->
                components.put(name, component.getStatus().toString()));
        }
        return components;
    }

    public static class HealthResponse {
        private String status;
        private String message;
        private String timestamp;
        private Map<String, Object> components;

        public HealthResponse(String status, String message, String timestamp, Map<String, Object> components) {
            this.status = status;
            this.message = message;
            this.timestamp = timestamp;
            this.components = components;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public String getTimestamp() {
            return timestamp;
        }

        public void setTimestamp(String timestamp) {
            this.timestamp = timestamp;
        }

        public Map<String, Object> getComponents() {
            return components;
        }

        public void setComponents(Map<String, Object> components) {
            this.components = components;
        }

        @Override
        public String toString() {
            return "HealthResponse{" +
                    "status='" + status + '\'' +
                    ", message='" + message + '\'' +
                    ", timestamp='" + timestamp + '\'' +
                    ", components=" + components +
                    '}';
        }
    }

    public static class StatusResponse {
        private String status;
        private boolean healthy;

        public StatusResponse(String status, boolean healthy) {
            this.status = status;
            this.healthy = healthy;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public boolean isHealthy() {
            return healthy;
        }

        public void setHealthy(boolean healthy) {
            this.healthy = healthy;
        }

        @Override
        public String toString() {
            return "StatusResponse{" +
                    "status='" + status + '\'' +
                    ", healthy=" + healthy +
                    '}';
        }
    }
}
