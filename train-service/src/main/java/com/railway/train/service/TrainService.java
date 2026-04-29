package com.railway.train.service;

import com.railway.train.model.dto.TrainRequestDTO;
import com.railway.train.model.dto.TrainResponseDTO;

import java.util.List;

/**
 * TrainService - Interface defining business logic for train operations.
 * Clean Code Principle: Separating interface from implementation enables
 * easier unit testing through mocking and maintains dependency inversion.
 */
public interface TrainService {

    /**
     * Create a new train in the system.
     */
    TrainResponseDTO createTrain(TrainRequestDTO request);

    /**
     * Search for trains by source and destination.
     */
    List<TrainResponseDTO> searchTrains(String source, String destination);

    /**
     * Get details of a specific train by ID.
     */
    TrainResponseDTO getTrainDetails(Long id);

    /**
     * Get all active trains.
     */
    List<TrainResponseDTO> getAllActiveTrains();

    /**
     * Update train availability after booking.
     */
    void updateAvailableSeats(Long trainId, Integer seatsBooked);

    /**
     * Check if a train has at least the requested number of seats available.
     */
    boolean checkAvailability(Long trainId, Integer seatsRequested);
}
