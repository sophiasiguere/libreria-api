package com.library.biblioteca.kafka;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

import java.time.LocalDateTime;

public class LoanEvent {
    @JsonProperty("event_id")
    private String eventId;

    @JsonProperty("event_type")
    private String eventType;

    @JsonProperty("loan_id")
    private String loanId;

    @JsonProperty("user_id")
    private String userId;

    @JsonProperty("book_id")
    private String bookId;

    @JsonProperty("return_date")
    @JsonDeserialize(using = ISO8601DateDeserializer.class)
    private LocalDateTime returnDate;

    @JsonProperty("timestamp")
    @JsonDeserialize(using = ISO8601DateDeserializer.class)
    private LocalDateTime timestamp;

    public LoanEvent() {
    }

    public LoanEvent(String eventId, String eventType, String loanId, String userId,
                     String bookId, LocalDateTime returnDate, LocalDateTime timestamp) {
        this.eventId = eventId;
        this.eventType = eventType;
        this.loanId = loanId;
        this.userId = userId;
        this.bookId = bookId;
        this.returnDate = returnDate;
        this.timestamp = timestamp;
    }

    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public String getLoanId() {
        return loanId;
    }

    public void setLoanId(String loanId) {
        this.loanId = loanId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getBookId() {
        return bookId;
    }

    public void setBookId(String bookId) {
        this.bookId = bookId;
    }

    public LocalDateTime getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(LocalDateTime returnDate) {
        this.returnDate = returnDate;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    @Override
    public String toString() {
        return "LoanEvent{" +
                "eventId='" + eventId + '\'' +
                ", eventType='" + eventType + '\'' +
                ", loanId='" + loanId + '\'' +
                ", userId='" + userId + '\'' +
                ", bookId='" + bookId + '\'' +
                ", returnDate=" + returnDate +
                ", timestamp=" + timestamp +
                '}';
    }
}
