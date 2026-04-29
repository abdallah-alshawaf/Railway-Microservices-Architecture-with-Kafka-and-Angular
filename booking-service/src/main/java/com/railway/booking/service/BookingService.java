package com.railway.booking.service;

import com.railway.booking.dto.BookingRequest;
import com.railway.booking.dto.BookingResponse;

import java.util.List;

public interface BookingService {
    BookingResponse createBooking(BookingRequest request);
    List<BookingResponse> getAllBookings();
    
    /**
     * Update booking status - used by saga pattern when acceptance event is received
     * @param bookingId the booking ID to update
     * @param status the new status to set (e.g. "CONFIRMED", "FAILED")
     */
    void updateBookingStatus(Long bookingId, String status);
}

