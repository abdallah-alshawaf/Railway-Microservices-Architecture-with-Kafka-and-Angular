package com.railway.booking.service.impl;

import java.time.Instant;
import java.util.List;

import com.railway.booking.client.TrainClient;
import com.railway.booking.dto.BookingRequest;
import com.railway.booking.dto.BookingResponse;
import com.railway.booking.kafka.BookingProducer;
import com.railway.booking.model.Booking;
import com.railway.booking.model.BookingStatus;
import com.railway.booking.repository.BookingRepository;
import com.railway.booking.service.BookingService;
import com.railway.common.events.BookingEvent;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookingServiceImpl implements BookingService {
    private final TrainClient trainClient;
    private final BookingRepository bookingRepository;
    private final BookingProducer bookingProducer;

    @Value("${booking.payment.enabled:false}")
    private boolean paymentEnabled;

    @Override
    @Transactional
    public BookingResponse createBooking(BookingRequest request) {
        boolean available = trainClient.checkAvailability(request.getTrainId(), request.getSeatsBooked());
        if (!available) {
            throw new IllegalStateException("Not enough seats available for this train");
        }

        Booking booking = Booking.builder()
                .trainId(request.getTrainId())
                .userEmail(request.getUserEmail())
                .seatsBooked(request.getSeatsBooked())
                .amount(request.getAmount())
                .status(BookingStatus.PENDING)
                .createdAt(Instant.now())
                .build();

        Booking saved = bookingRepository.save(booking);

        if (paymentEnabled) {
            boolean paid = processPayment(saved.getId());
            if (!paid) {
                saved.setStatus(BookingStatus.FAILED);
                bookingRepository.save(saved);
            }
        }

        BookingEvent event = BookingEvent.builder()
                .bookingId(saved.getId())
                .trainId(saved.getTrainId())
                .userEmail(saved.getUserEmail())
                .seatsBooked(saved.getSeatsBooked())
                .amount(saved.getAmount())
                .status(saved.getStatus().name())
                .createdAt(saved.getCreatedAt())
                .build();

        bookingProducer.sendBookingNotification(event);

        return BookingResponse.builder()
                .bookingId(saved.getId())
                .trainId(saved.getTrainId())
                .userEmail(saved.getUserEmail())
                .seatsBooked(saved.getSeatsBooked())
                .amount(saved.getAmount())
                .status(saved.getStatus())
                .createdAt(saved.getCreatedAt())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookingResponse> getAllBookings() {
        return bookingRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public void updateBookingStatus(Long bookingId, String statusString) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found: " + bookingId));

        try {
            BookingStatus newStatus = BookingStatus.valueOf(statusString);
            booking.setStatus(newStatus);
            bookingRepository.save(booking);
            log.info("Booking {} status updated to {}", bookingId, newStatus);
        } catch (IllegalArgumentException e) {
            log.error("Invalid booking status: {}", statusString, e);
            throw new IllegalArgumentException("Invalid booking status: " + statusString, e);
        }
    }

    private BookingResponse toResponse(Booking booking) {
        return BookingResponse.builder()
                .bookingId(booking.getId())
                .trainId(booking.getTrainId())
                .userEmail(booking.getUserEmail())
                .seatsBooked(booking.getSeatsBooked())
                .amount(booking.getAmount())
                .status(booking.getStatus())
                .createdAt(booking.getCreatedAt())
                .build();
    }

    @CircuitBreaker(name = "payment", fallbackMethod = "paymentFallback")
    protected boolean processPayment(Long bookingId) {
        // Placeholder: this is where you'd call a real payment-service via Feign/REST.
        log.info("Payment enabled but no payment-service integrated; simulating success for bookingId={}", bookingId);
        return true;
    }

    protected boolean paymentFallback(Long bookingId, Throwable ex) {
        log.warn("Payment call failed for bookingId={} (fallback)", bookingId, ex);
        return false;
    }
}

