package com.railway.booking.dto;

import java.math.BigDecimal;
import java.time.Instant;

import com.railway.booking.model.BookingStatus;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class BookingResponse {
    Long bookingId;
    Long trainId;
    String userEmail;
    Integer seatsBooked;
    BigDecimal amount;
    BookingStatus status;
    Instant createdAt;
}

