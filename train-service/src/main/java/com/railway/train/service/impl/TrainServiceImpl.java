package com.railway.train.service.impl;

import com.railway.train.exception.TrainNotFoundException;
import com.railway.train.exception.InvalidTrainDataException;
import com.railway.train.model.dto.TrainRequestDTO;
import com.railway.train.model.dto.TrainResponseDTO;
import com.railway.train.model.entity.Train;
import com.railway.train.repository.TrainRepository;
import com.railway.train.service.TrainService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * TrainServiceImpl - Implementation of TrainService.
 * Contains all business logic for train operations.
 * Marked @Transactional for database consistency.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class TrainServiceImpl implements TrainService {

    private final TrainRepository trainRepository;
    private final TrainMapper trainMapper;

    @Override
    public TrainResponseDTO createTrain(TrainRequestDTO request) {
        log.info("Creating train with number: {}", request.getTrainNumber());

        // Validation: Check if train already exists
        if (trainRepository.findByTrainNumber(request.getTrainNumber()).isPresent()) {
            throw new InvalidTrainDataException("Train with number " + request.getTrainNumber() + " already exists");
        }

        // Validation: Available seats should not exceed total seats
        if (request.getTotalSeats() <= 0) {
            throw new InvalidTrainDataException("Total seats must be greater than zero");
        }

        // Map DTO to Entity
        Train train = trainMapper.toEntity(request);
        train.setAvailableSeats(request.getTotalSeats()); // Initially, all seats are available

        // Save to database
        Train savedTrain = trainRepository.save(train);
        log.info("Train created successfully with ID: {}", savedTrain.getId());

        return trainMapper.toDTO(savedTrain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TrainResponseDTO> searchTrains(String source, String destination) {
        log.info("Searching trains from {} to {}", source, destination);

        List<Train> trains = trainRepository.searchActiveTrains(source, destination);

        if (trains.isEmpty()) {
            log.warn("No trains found from {} to {}", source, destination);
        }

        return trains.stream()
                .map(trainMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public TrainResponseDTO getTrainDetails(Long id) {
        log.info("Fetching train details for ID: {}", id);

        Train train = trainRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Train not found with ID: {}", id);
                    return new TrainNotFoundException("Train not found with ID: " + id);
                });

        return trainMapper.toDTO(train);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TrainResponseDTO> getAllActiveTrains() {
        log.info("Fetching all active trains");

        List<Train> trains = trainRepository.findByIsActiveTrue();
        return trains.stream()
                .map(trainMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public void updateAvailableSeats(Long trainId, Integer seatsBooked) {
        log.info("Updating available seats for train ID: {} by -{}", trainId, seatsBooked);

        Train train = trainRepository.findById(trainId)
                .orElseThrow(() -> {
                    log.error("Train not found with ID: {}", trainId);
                    return new TrainNotFoundException("Train not found with ID: " + trainId);
                });

        if (train.getAvailableSeats() < seatsBooked) {
            throw new InvalidTrainDataException("Not enough available seats for this train");
        }

        train.setAvailableSeats(train.getAvailableSeats() - seatsBooked);
        trainRepository.save(train);

        log.info("Available seats updated successfully. Remaining: {}", train.getAvailableSeats());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean checkAvailability(Long trainId, Integer seatsRequested) {
        Integer requested = (seatsRequested == null || seatsRequested <= 0) ? 1 : seatsRequested;

        Train train = trainRepository.findById(trainId)
                .orElseThrow(() -> new TrainNotFoundException("Train not found with ID: " + trainId));

        Integer available = train.getAvailableSeats() == null ? 0 : train.getAvailableSeats();
        return available >= requested;
    }
}
