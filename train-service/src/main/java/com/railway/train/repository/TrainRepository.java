package com.railway.train.repository;

import com.railway.train.model.entity.Train;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * TrainRepository - Spring Data JPA repository for Train entity.
 * Provides database abstraction and custom query methods.
 */
@Repository
public interface TrainRepository extends JpaRepository<Train, Long> {

    /**
     * Find a train by its train number.
     */
    Optional<Train> findByTrainNumber(String trainNumber);

    /**
     * Search trains by source and destination.
     */
    List<Train> findBySourceAndDestination(String source, String destination);

    /**
     * Custom query to find active trains by source and destination.
     */
    @Query("SELECT t FROM Train t WHERE t.source = :source AND t.destination = :destination AND t.isActive = true")
    List<Train> searchActiveTrains(@Param("source") String source, @Param("destination") String destination);

    /**
     * Find all active trains.
     */
    List<Train> findByIsActiveTrue();
}
