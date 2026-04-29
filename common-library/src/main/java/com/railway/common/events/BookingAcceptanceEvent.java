package com.railway.common.events;

import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingAcceptanceEvent {
    private Long bookingId;
    private String status; // e.g. "CONFIRMED", "ACCEPTED"
    private String processingResult; // "SUCCESS", "FAILURE"
    private String reason; // Optional: failure reason
    private Instant processedAt;
}
