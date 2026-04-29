package com.railway.train.controller;

import com.railway.train.model.dto.TrainRequestDTO;
import com.railway.train.model.dto.TrainResponseDTO;
import com.railway.train.service.TrainService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * TrainController - REST API endpoints for train operations.
 * This is the entry point for API Gateway requests.
 * Uses @Valid for input validation and clean response structures.
 */
@RestController
@RequestMapping("/trains")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Train Management", description = "APIs for managing trains")
public class TrainController {

    private final TrainService trainService;

    /**
     * Create a new train.
     * POST /trains
     */
    @PostMapping
    @Operation(summary = "Create a new train", description = "Creates a new train in the system")
    public ResponseEntity<TrainResponseDTO> createTrain(@Valid @RequestBody TrainRequestDTO request) {
        log.info("POST /trains - Creating train: {}", request.getTrainNumber());

        TrainResponseDTO response = trainService.createTrain(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * Search trains by source and destination.
     * GET /trains/search?from=source&to=destination
     */
    @GetMapping("/search")
    @Operation(summary = "Search trains", description = "Search for available trains between source and destination")
    public ResponseEntity<List<TrainResponseDTO>> searchTrains(
            @RequestParam(name = "from") String source,
            @RequestParam(name = "to") String destination) {
        log.info("GET /trains/search - Searching from: {} to: {}", source, destination);

        List<TrainResponseDTO> trains = trainService.searchTrains(source, destination);
        return ResponseEntity.ok(trains);
    }

    /**
     * Get train details by ID.
     * GET /trains/{id}
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get train details", description = "Retrieve detailed information about a specific train")
    public ResponseEntity<TrainResponseDTO> getTrainDetails(@PathVariable Long id) {
        log.info("GET /trains/{} - Fetching train details", id);

        TrainResponseDTO train = trainService.getTrainDetails(id);
        return ResponseEntity.ok(train);
    }

    /**
     * Check seat availability for a train.
     * GET /trains/{id}/availability?seats=1
     */
    @GetMapping("/{id}/availability")
    @Operation(summary = "Check availability", description = "Check if a train has at least N seats available")
    public ResponseEntity<Boolean> checkAvailability(
            @PathVariable("id") Long id,
            @RequestParam("seats") Integer seats) {
        log.info("GET /trains/{}/availability - Checking seats >= {}", id, seats);
        return ResponseEntity.ok(trainService.checkAvailability(id, seats));
    }

    /**
     * Get all active trains.
     * GET /trains/all
     */
    @GetMapping("/all")
    @Operation(summary = "Get all active trains", description = "Retrieve all active trains in the system")
    public ResponseEntity<List<TrainResponseDTO>> getAllActiveTrains() {
        log.info("GET /trains/all - Fetching all active trains");

        List<TrainResponseDTO> trains = trainService.getAllActiveTrains();
        return ResponseEntity.ok(trains);
    }
}
