package com.library.biblioteca.kafka;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class LoanEventDeserializerTest {

    private LoanEventDeserializer deserializer;

    @BeforeEach
    void setUp() {
        deserializer = new LoanEventDeserializer();
    }

    @Test
    void testDeserializeGoLoanEvent() {
        String json = "{" +
                "\"event_id\": \"evt-123\"," +
                "\"event_type\": \"loan.created\"," +
                "\"loan_id\": \"loan-456\"," +
                "\"user_id\": \"user-789\"," +
                "\"book_id\": \"book-999\"," +
                "\"return_date\": \"2026-07-05T00:00:00Z\"," +
                "\"timestamp\": \"2026-06-21T10:30:00Z\"" +
                "}";

        LoanEvent event = deserializer.deserialize("loan.created", json.getBytes());

        assertNotNull(event);
        assertEquals("evt-123", event.getEventId());
        assertEquals("loan.created", event.getEventType());
        assertEquals("loan-456", event.getLoanId());
        assertEquals("user-789", event.getUserId());
        assertEquals("book-999", event.getBookId());
        assertNotNull(event.getTimestamp());
        assertNotNull(event.getReturnDate());
    }

    @Test
    void testDeserializeWithNullReturnDate() {
        String json = "{" +
                "\"event_id\": \"evt-123\"," +
                "\"event_type\": \"loan.returned\"," +
                "\"loan_id\": \"loan-456\"," +
                "\"user_id\": \"user-789\"," +
                "\"book_id\": \"book-999\"," +
                "\"return_date\": null," +
                "\"timestamp\": \"2026-06-21T10:30:00Z\"" +
                "}";

        LoanEvent event = deserializer.deserialize("loan.returned", json.getBytes());

        assertNotNull(event);
        assertNull(event.getReturnDate());
        assertNotNull(event.getTimestamp());
    }

    @Test
    void testDeserializeNullData() {
        LoanEvent event = deserializer.deserialize("loan.created", null);
        assertNull(event);
    }
}
