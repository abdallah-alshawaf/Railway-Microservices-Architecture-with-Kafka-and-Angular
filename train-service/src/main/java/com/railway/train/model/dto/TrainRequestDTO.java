package com.railway.train.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * TrainRequestDTO - Data Transfer Object for creating/updating train information.
 * Validates input from the API layer before passing to the service.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TrainRequestDTO {

    @NotBlank(message = "Train number cannot be blank")
    private String trainNumber;

    @NotBlank(message = "Train name cannot be blank")
    private String trainName;

    @NotBlank(message = "Source cannot be blank")
    private String source;

    @NotBlank(message = "Destination cannot be blank")
    private String destination;

    @NotNull(message = "Total seats cannot be null")
    @Positive(message = "Total seats must be positive")
    private Integer totalSeats;

    @NotBlank(message = "Train type cannot be blank")
    private String trainType;

    @JsonProperty(value = "isActive", defaultValue = "true")
    private Boolean isActive = true;
}
