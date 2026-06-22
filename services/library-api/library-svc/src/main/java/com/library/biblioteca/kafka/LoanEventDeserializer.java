package com.library.biblioteca.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.apache.kafka.common.serialization.Deserializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;

/**
 * Deserializador custom para LoanEvent que maneja fechas RFC3339 de Go.
 */
public class LoanEventDeserializer implements Deserializer<LoanEvent> {

    private static final Logger logger = LoggerFactory.getLogger(LoanEventDeserializer.class);
    private final ObjectMapper objectMapper;

    public LoanEventDeserializer() {
        this.objectMapper = new ObjectMapper();
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    @Override
    public void configure(java.util.Map<String, ?> configs, boolean isKey) {
        // No necesita configuración adicional
    }

    @Override
    public LoanEvent deserialize(String topic, byte[] data) {
        if (data == null) {
            logger.warn("Null data received for topic: {}", topic);
            return null;
        }

        try {
            String json = new String(data, StandardCharsets.UTF_8);
            logger.debug("Deserializing LoanEvent from topic {}: {}", topic, json);

            LoanEvent event = objectMapper.readValue(json, LoanEvent.class);
            logger.debug("Successfully deserialized LoanEvent: {}", event);
            return event;

        } catch (Exception e) {
            logger.error("Failed to deserialize LoanEvent from topic {}: {}", topic, e.getMessage(), e);
            throw new RuntimeException("Failed to deserialize LoanEvent", e);
        }
    }

    @Override
    public void close() {
        // No necesita limpieza
    }
}
