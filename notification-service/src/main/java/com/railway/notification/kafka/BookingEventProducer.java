package com.railway.notification.kafka;

import com.railway.common.events.BookingAcceptanceEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BookingEventProducer {
    public static final String TOPIC = "booking-acceptance";

    private final KafkaTemplate<String, BookingAcceptanceEvent> kafkaTemplate;

    public void sendBookingAcceptance(BookingAcceptanceEvent event) {
        kafkaTemplate.send(TOPIC, String.valueOf(event.getBookingId()), event);
    }
}
