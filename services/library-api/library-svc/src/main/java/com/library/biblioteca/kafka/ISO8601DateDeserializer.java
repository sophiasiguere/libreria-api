package com.library.biblioteca.kafka;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class ISO8601DateDeserializer extends JsonDeserializer<LocalDateTime> {

    private static final Logger logger = LoggerFactory.getLogger(ISO8601DateDeserializer.class);

    @Override
    public LocalDateTime deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        String dateString = p.getValueAsString();

        if (dateString == null || dateString.isEmpty()) {
            return null;
        }

        try {
            Instant instant = Instant.parse(dateString);
            return LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
        } catch (Exception e) {
            logger.error("Failed to parse date: {}. Attempting alternative formats.", dateString, e);

            try {
                return LocalDateTime.parse(dateString, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
            } catch (Exception e2) {
                logger.error("All date parsing attempts failed for: {}", dateString);
                throw new IOException("Cannot deserialize date: " + dateString, e2);
            }
        }
    }
}
