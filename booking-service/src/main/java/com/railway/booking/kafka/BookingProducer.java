package com.railway.booking.kafka;

import com.railway.common.events.BookingEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BookingProducer {
    public static final String TOPIC = "booking-notifications";

    private final KafkaTemplate<String, BookingEvent> kafkaTemplate;

    public void sendBookingNotification(BookingEvent event) {
        kafkaTemplate.send(TOPIC, String.valueOf(event.getBookingId()), event);
    }
}

