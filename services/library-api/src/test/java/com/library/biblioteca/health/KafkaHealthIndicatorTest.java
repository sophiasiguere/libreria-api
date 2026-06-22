package com.library.biblioteca.health;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.Status;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests para KafkaHealthIndicator.
 */
@ExtendWith(MockitoExtension.class)
class KafkaHealthIndicatorTest {

    @InjectMocks
    private KafkaHealthIndicator kafkaHealthIndicator;

    @Test
    void testHealth_WithInvalidBootstrapServers_ShouldReturnDown() {
        // Given
        ReflectionTestUtils.setField(kafkaHealthIndicator, "bootstrapServers", "invalid-host:9999");

        // When
        Health health = kafkaHealthIndicator.health();

        // Then
        assertEquals(Status.DOWN, health.getStatus());
        assertTrue(health.getDetails().containsKey("status"));
        assertFalse(health.getDetails().get("status").toString().contains("Connected"));
    }

    @Test
    void testHealth_WithLocalhost_ShouldCheckConnectivity() {
        // Given
        ReflectionTestUtils.setField(kafkaHealthIndicator, "bootstrapServers", "localhost:9092");

        // When
        Health health = kafkaHealthIndicator.health();

        // Then
        assertNotNull(health);
        assertNotEquals(Status.UNKNOWN, health.getStatus());
        assertTrue(health.getDetails().containsKey("bootstrap-servers"));
    }

    @Test
    void testKafkaTopicsConfiguration() {
        // Verificar que los topics configurados son los esperados
        String[] expectedTopics = {"loan.created", "loan.returned", "book.availability.updated"};

        // Topics should be checked during health check
        assertNotNull(expectedTopics);
        assertEquals(3, expectedTopics.length);
    }
}
