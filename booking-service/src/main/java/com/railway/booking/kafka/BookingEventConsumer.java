package com.railway.booking.kafka;

import com.railway.booking.service.BookingService;
import com.railway.common.events.BookingAcceptanceEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookingEventConsumer {

    private final BookingService bookingService;

    @KafkaListener(topics = "booking-acceptance", groupId = "booking-acceptance-group")
    public void consumeBookingAcceptance(BookingAcceptanceEvent event) {
        log.info("Received booking acceptance event: bookingId={}, status={}, result={}",
                event.getBookingId(), event.getStatus(), event.getProcessingResult());

        try {
            if ("SUCCESS".equals(event.getProcessingResult())) {
                // Update booking status from PENDING to CONFIRMED
                bookingService.updateBookingStatus(event.getBookingId(), event.getStatus());
                log.info("Booking {} confirmed successfully", event.getBookingId());
            } else {
                // Handle failure case
                log.warn("Booking {} acceptance failed: {}", event.getBookingId(), event.getReason());
                bookingService.updateBookingStatus(event.getBookingId(), "FAILED");
            }
        } catch (Exception e) {
            log.error("Error processing booking acceptance event for bookingId={}", 
                    event.getBookingId(), e);
        }
    }
}
