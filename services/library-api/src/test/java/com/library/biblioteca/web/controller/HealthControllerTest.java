package com.library.biblioteca.web.controller;

import com.library.biblioteca.web.controller.HealthController.HealthResponse;
import com.library.biblioteca.web.controller.HealthController.ServiceInfo;
import com.library.biblioteca.web.controller.HealthController.StatusResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthEndpoint;
import org.springframework.boot.actuate.health.Status;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Tests para HealthController.
 */
@ExtendWith(MockitoExtension.class)
class HealthControllerTest {

    @Mock
    private HealthEndpoint healthEndpoint;

    @InjectMocks
    private HealthController healthController;

    private Health mockHealthUp;
    private Health mockHealthDown;
    private Health mockHealthDegraded;

    @BeforeEach
    void setUp() {
        // Mock Health responses
        mockHealthUp = Health.up().build();
        mockHealthDown = Health.down().build();
        mockHealthDegraded = Health.degraded().build();
    }

    // ========== Tests para /health ==========

    @Test
    void testHealth_WhenUp_ShouldReturn200() {
        // Given
        when(healthEndpoint.health()).thenReturn(mockHealthUp);

        // When
        ResponseEntity<HealthController.HealthResponse> response = healthController.health();

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("UP", response.getBody().getStatus());
        assertTrue(response.getBody().getMessage().contains("running"));
    }

    @Test
    void testHealth_WhenDown_ShouldReturn503() {
        // Given
        when(healthEndpoint.health()).thenReturn(mockHealthDown);

        // When
        ResponseEntity<HealthController.HealthResponse> response = healthController.health();

        // Then
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("DOWN", response.getBody().getStatus());
    }

    @Test
    void testHealth_WhenDegraded_ShouldReturn200() {
        // Given
        when(healthEndpoint.health()).thenReturn(mockHealthDegraded);

        // When
        ResponseEntity<HealthController.HealthResponse> response = healthController.health();

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("DEGRADED", response.getBody().getStatus());
    }

    @Test
    void testHealth_ResponseHasTimestamp() {
        // Given
        when(healthEndpoint.health()).thenReturn(mockHealthUp);

        // When
        ResponseEntity<HealthResponse> response = healthController.health();

        // Then
        assertNotNull(response.getBody().getTimestamp());
        assertFalse(response.getBody().getTimestamp().isEmpty());
    }

    // ========== Tests para /health/detailed ==========

    @Test
    void testDetailed_ShouldReturnDetailedComponents() {
        // Given
        Map<String, Object> components = new LinkedHashMap<>();
        components.put("db", "UP");
        components.put("kafka", "UP");

        Health healthWithComponents = Health.up()
                .withDetails(components)
                .build();

        when(healthEndpoint.health()).thenReturn(healthWithComponents);

        // When
        ResponseEntity<Map<String, Object>> response = healthController.detailed();

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().containsKey("timestamp"));
        assertTrue(response.getBody().containsKey("status"));
        assertTrue(response.getBody().containsKey("components"));
    }

    // ========== Tests para /health/info ==========

    @Test
    void testInfo_ShouldReturnServiceInfo() {
        // When
        ResponseEntity<ServiceInfo> response = healthController.info();

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Biblioteca Service", response.getBody().getName());
        assertEquals("1.0.0", response.getBody().getVersion());
        assertNotNull(response.getBody().getStartupTime());
    }

    // ========== Tests para /health/ready ==========

    @Test
    void testReady_WhenHealthUp_ShouldReturn200() {
        // Given
        when(healthEndpoint.health()).thenReturn(mockHealthUp);

        // When
        ResponseEntity<StatusResponse> response = healthController.ready();

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isHealthy());
        assertEquals("READY", response.getBody().getStatus());
    }

    @Test
    void testReady_WhenHealthDown_ShouldReturn503() {
        // Given
        when(healthEndpoint.health()).thenReturn(mockHealthDown);

        // When
        ResponseEntity<StatusResponse> response = healthController.ready();

        // Then
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, response.getStatusCode());
        assertFalse(response.getBody().isHealthy());
        assertEquals("NOT_READY", response.getBody().getStatus());
    }

    @Test
    void testReady_WhenHealthDegraded_ShouldReturn503() {
        // Given
        when(healthEndpoint.health()).thenReturn(mockHealthDegraded);

        // When
        ResponseEntity<StatusResponse> response = healthController.ready();

        // Then
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, response.getStatusCode());
        assertFalse(response.getBody().isHealthy());
    }

    // ========== Tests para /health/live ==========

    @Test
    void testLive_WhenHealthUp_ShouldReturn200() {
        // Given
        when(healthEndpoint.health()).thenReturn(mockHealthUp);

        // When
        ResponseEntity<StatusResponse> response = healthController.live();

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isHealthy());
        assertEquals("ALIVE", response.getBody().getStatus());
    }

    @Test
    void testLive_WhenHealthDegraded_ShouldReturn200() {
        // Given
        when(healthEndpoint.health()).thenReturn(mockHealthDegraded);

        // When
        ResponseEntity<StatusResponse> response = healthController.live();

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isHealthy());
        assertEquals("ALIVE", response.getBody().getStatus());
    }

    @Test
    void testLive_WhenHealthDown_ShouldReturn503() {
        // Given
        when(healthEndpoint.health()).thenReturn(mockHealthDown);

        // When
        ResponseEntity<StatusResponse> response = healthController.live();

        // Then
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, response.getStatusCode());
        assertFalse(response.getBody().isHealthy());
        assertEquals("DEAD", response.getBody().getStatus());
    }

    // ========== Error handling tests ==========

    @Test
    void testHealth_WhenException_ShouldReturnServiceUnavailable() {
        // Given
        when(healthEndpoint.health()).thenThrow(new RuntimeException("Health check error"));

        // When
        ResponseEntity<HealthResponse> response = healthController.health();

        // Then
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, response.getStatusCode());
        assertEquals("DOWN", response.getBody().getStatus());
        assertTrue(response.getBody().getMessage().contains("failed"));
    }
}
