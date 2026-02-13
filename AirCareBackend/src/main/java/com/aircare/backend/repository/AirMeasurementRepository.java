package com.aircare.backend.repository;

import com.aircare.backend.entity.AirMeasurement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Optional;

public interface AirMeasurementRepository extends JpaRepository<AirMeasurement, Long> {

    Optional<AirMeasurement> findBySensorIdAndPollutantTypeAndTimestamp(
            String sensorId,
            String pollutantType,
            Instant timestamp
    );
}
