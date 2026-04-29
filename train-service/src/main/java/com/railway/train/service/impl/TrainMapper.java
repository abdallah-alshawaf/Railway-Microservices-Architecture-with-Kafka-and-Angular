package com.railway.train.service.impl;

import com.railway.train.model.dto.TrainRequestDTO;
import com.railway.train.model.dto.TrainResponseDTO;
import com.railway.train.model.entity.Train;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * TrainMapper - MapStruct mapper for converting between Train entity and DTOs.
 * Automatically generates implementation at compile time.
 */
@Mapper(componentModel = "spring")
public interface TrainMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "availableSeats", ignore = true)
    Train toEntity(TrainRequestDTO dto);

    TrainResponseDTO toDTO(Train entity);
}
