package com.railway.train.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.railway.train.exception.InvalidTrainDataException;
import com.railway.train.exception.TrainNotFoundException;
import com.railway.train.model.dto.TrainRequestDTO;
import com.railway.train.model.dto.TrainResponseDTO;
import com.railway.train.model.entity.Train;
import com.railway.train.repository.TrainRepository;
import com.railway.train.service.impl.TrainMapper;
import com.railway.train.service.impl.TrainServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * TrainServiceTest - Unit tests for TrainService using Mockito.
 * Tests business logic without database dependency.
 * Demonstrates clean code testing practices.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Train Service Tests")
class TrainServiceTest {

    @Mock
    private TrainRepository trainRepository;

    @Mock
    private TrainMapper trainMapper;

    @InjectMocks
    private TrainServiceImpl trainService;

    private Train mockTrain;
    private TrainRequestDTO trainRequest;
    private TrainResponseDTO trainResponse;

    @BeforeEach
    void setUp() {
        // Initialize test data
        mockTrain = Train.builder()
                .id(1L)
                .trainNumber("TR001")
                .trainName("Express Train")
                .source("New York")
                .destination("Boston")
                .totalSeats(100)
                .availableSeats(100)
                .trainType("EXPRESS")
                .isActive(true)
                .build();

        trainRequest = TrainRequestDTO.builder()
                .trainNumber("TR001")
                .trainName("Express Train")
                .source("New York")
                .destination("Boston")
                .totalSeats(100)
                .trainType("EXPRESS")
                .isActive(true)
                .build();

        trainResponse = TrainResponseDTO.builder()
                .id(1L)
                .trainNumber("TR001")
                .trainName("Express Train")
                .source("New York")
                .destination("Boston")
                .totalSeats(100)
                .availableSeats(100)
                .trainType("EXPRESS")
                .isActive(true)
                .build();
    }

    @Test
    @DisplayName("Should create a new train successfully")
    void testCreateTrainSuccess() {
        // Arrange
        when(trainRepository.findByTrainNumber(anyString())).thenReturn(Optional.empty());
        when(trainMapper.toEntity(any(TrainRequestDTO.class))).thenReturn(mockTrain);
        when(trainRepository.save(any(Train.class))).thenReturn(mockTrain);
        when(trainMapper.toDTO(any(Train.class))).thenReturn(trainResponse);

        // Act
        TrainResponseDTO result = trainService.createTrain(trainRequest);

        // Assert
        assertNotNull(result);
        assertEquals("TR001", result.getTrainNumber());
        assertEquals("Express Train", result.getTrainName());
        verify(trainRepository, times(1)).save(any(Train.class));
    }

    @Test
    @DisplayName("Should throw exception when creating duplicate train")
    void testCreateDuplicateTrain() {
        // Arrange
        when(trainRepository.findByTrainNumber(anyString()))
                .thenReturn(Optional.of(mockTrain));

        // Act & Assert
        InvalidTrainDataException exception = assertThrows(
                InvalidTrainDataException.class,
                () -> trainService.createTrain(trainRequest)
        );

        assertEquals("Train with number TR001 already exists", exception.getMessage());
        verify(trainRepository, never()).save(any(Train.class));
    }

    @Test
    @DisplayName("Should search trains by source and destination")
    void testSearchTrainsSuccess() {
        // Arrange
        List<Train> mockTrains = Arrays.asList(mockTrain);
        when(trainRepository.searchActiveTrains(anyString(), anyString()))
                .thenReturn(mockTrains);
        when(trainMapper.toDTO(any(Train.class)))
                .thenReturn(trainResponse);

        // Act
        List<TrainResponseDTO> results = trainService.searchTrains("New York", "Boston");

        // Assert
        assertNotNull(results);
        assertEquals(1, results.size());
        assertEquals("TR001", results.get(0).getTrainNumber());
        verify(trainRepository, times(1)).searchActiveTrains("New York", "Boston");
    }

    @Test
    @DisplayName("Should return empty list when no trains found")
    void testSearchTrainsNotFound() {
        // Arrange
        when(trainRepository.searchActiveTrains(anyString(), anyString()))
                .thenReturn(Arrays.asList());

        // Act
        List<TrainResponseDTO> results = trainService.searchTrains("Chicago", "Miami");

        // Assert
        assertNotNull(results);
        assertEquals(0, results.size());
    }

    @Test
    @DisplayName("Should get train details by ID")
    void testGetTrainDetailsSuccess() {
        // Arrange
        when(trainRepository.findById(1L))
                .thenReturn(Optional.of(mockTrain));
        when(trainMapper.toDTO(any(Train.class)))
                .thenReturn(trainResponse);

        // Act
        TrainResponseDTO result = trainService.getTrainDetails(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("TR001", result.getTrainNumber());
        verify(trainRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Should throw exception when train not found")
    void testGetTrainDetailsNotFound() {
        // Arrange
        when(trainRepository.findById(anyLong()))
                .thenReturn(Optional.empty());

        // Act & Assert
        TrainNotFoundException exception = assertThrows(
                TrainNotFoundException.class,
                () -> trainService.getTrainDetails(999L)
        );

        assertEquals("Train not found with ID: 999", exception.getMessage());
        verify(trainRepository, times(1)).findById(999L);
    }

    @Test
    @DisplayName("Should update available seats successfully")
    void testUpdateAvailableSeatsSuccess() {
        // Arrange
        when(trainRepository.findById(1L))
                .thenReturn(Optional.of(mockTrain));
        when(trainRepository.save(any(Train.class)))
                .thenReturn(mockTrain);

        // Act
        trainService.updateAvailableSeats(1L, 5);

        // Assert
        assertEquals(95, mockTrain.getAvailableSeats());
        verify(trainRepository, times(1)).save(any(Train.class));
    }

    @Test
    @DisplayName("Should throw exception when not enough seats available")
    void testUpdateAvailableSeatsInsufficientSeats() {
        // Arrange
        Train trainWithFewSeats = Train.builder()
                .id(1L)
                .trainNumber("TR001")
                .availableSeats(3)
                .build();
        when(trainRepository.findById(1L))
                .thenReturn(Optional.of(trainWithFewSeats));

        // Act & Assert
        InvalidTrainDataException exception = assertThrows(
                InvalidTrainDataException.class,
                () -> trainService.updateAvailableSeats(1L, 5)
        );

        assertEquals("Not enough available seats for this train", exception.getMessage());
        verify(trainRepository, never()).save(any(Train.class));
    }

    @Test
    @DisplayName("Should get all active trains")
    void testGetAllActiveTrainsSuccess() {
        // Arrange
        List<Train> mockTrains = Arrays.asList(mockTrain);
        when(trainRepository.findByIsActiveTrue())
                .thenReturn(mockTrains);
        when(trainMapper.toDTO(any(Train.class)))
                .thenReturn(trainResponse);

        // Act
        List<TrainResponseDTO> results = trainService.getAllActiveTrains();

        // Assert
        assertNotNull(results);
        assertEquals(1, results.size());
        verify(trainRepository, times(1)).findByIsActiveTrue();
    }
}
