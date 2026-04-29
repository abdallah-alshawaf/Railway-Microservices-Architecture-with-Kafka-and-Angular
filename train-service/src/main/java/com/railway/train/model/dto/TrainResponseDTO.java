package com.railway.train.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * TrainResponseDTO - Data Transfer Object for returning train information to the API client.
 * Decouples the API response from the internal database entity.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TrainResponseDTO {

    private Long id;

    private String trainNumber;

    private String trainName;

    private String source;

    private String destination;

    private Integer totalSeats;

    private Integer availableSeats;

    private String trainType;

    @JsonProperty("isActive")
    private Boolean isActive;
}
