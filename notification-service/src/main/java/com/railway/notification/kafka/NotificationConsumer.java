package com.railway.notification.kafka;

import com.railway.common.events.BookingEvent;
import com.railway.common.events.BookingAcceptanceEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationConsumer {

    private final BookingEventProducer bookingEventProducer;

    @KafkaListener(topics = "booking-notifications", groupId = "notification-group")
    public void consume(BookingEvent event) {
        log.info("Notification received for Booking: bookingId={}, email={}, status={}",
                event.getBookingId(), event.getUserEmail(), event.getStatus());

        try {
            // Simulate processing (e.g., sending email, SMS, etc.)
            processNotification(event);

            // Send acceptance event back to Kafka - marks booking as CONFIRMED
            BookingAcceptanceEvent acceptanceEvent = BookingAcceptanceEvent.builder()
                    .bookingId(event.getBookingId())
                    .status("CONFIRMED")
                    .processingResult("SUCCESS")
                    .processedAt(Instant.now())
                    .build();

            log.info("Sending booking acceptance event for bookingId={}", event.getBookingId());
            bookingEventProducer.sendBookingAcceptance(acceptanceEvent);

        } catch (Exception e) {
            log.error("Error processing booking notification for bookingId={}", event.getBookingId(), e);

            // Send failure event back to Kafka
            BookingAcceptanceEvent failureEvent = BookingAcceptanceEvent.builder()
                    .bookingId(event.getBookingId())
                    .status("FAILED")
                    .processingResult("FAILURE")
                    .reason(e.getMessage())
                    .processedAt(Instant.now())
                    .build();

            bookingEventProducer.sendBookingAcceptance(failureEvent);
        }
    }

    private void processNotification(BookingEvent event) {
        // Simulate notification processing (e.g., email, SMS, etc.)
        log.info("Processing notification: Sending email to {} for booking {}",
                event.getUserEmail(), event.getBookingId());

        // In a real system, you'd call an email service here
        // emailService.sendBookingConfirmation(event.getUserEmail(), event);

        // Simulate some work
        try {
            Thread.sleep(500); // Simulate processing time
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Notification processing interrupted", e);
        }

        log.debug("Notification sent successfully for booking {}", event.getBookingId());
    }
}

