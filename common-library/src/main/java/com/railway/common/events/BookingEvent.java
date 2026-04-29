package com.railway.common.events;

import java.math.BigDecimal;
import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingEvent {
    private Long bookingId;
    private Long trainId;
    private String userEmail;
    private Integer seatsBooked;
    private BigDecimal amount;
    private String status; // e.g. "PENDING", "CONFIRMED", "FAILED"
    private Instant createdAt;
}

