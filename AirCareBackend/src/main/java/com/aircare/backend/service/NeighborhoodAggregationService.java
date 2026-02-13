package com.aircare.backend.service;

import com.aircare.backend.dto.NeighborhoodAirSummaryDTO;
import com.aircare.backend.entity.AirMeasurement;
import com.aircare.backend.repository.AirMeasurementRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class NeighborhoodAggregationService {

    private static final Logger log = LoggerFactory.getLogger(NeighborhoodAggregationService.class);

    private final AirMeasurementRepository airMeasurementRepository;

    public NeighborhoodAggregationService(AirMeasurementRepository airMeasurementRepository) {
        this.airMeasurementRepository = airMeasurementRepository;
    }

    /**
     * Aggregates air measurement data by neighborhood from the database.
     */
    public List<NeighborhoodAirSummaryDTO> aggregate() {
        List<AirMeasurement> measurements = airMeasurementRepository.findAll();
        return aggregate(measurements);
    }

    /**
     * Aggregates air measurement data by neighborhood from the provided in-memory list.
     * Neighborhood is derived dynamically from latitude/longitude using 0.01° grid cells.
     */
    public List<NeighborhoodAirSummaryDTO> aggregate(List<AirMeasurement> measurements) {
        // Group measurements by neighborhood key
        Map<String, List<AirMeasurement>> grouped = new HashMap<>();
        for (AirMeasurement m : measurements) {
            String key = deriveNeighborhoodKey(m.getLatitude(), m.getLongitude());
            grouped.computeIfAbsent(key, k -> new ArrayList<>()).add(m);
        }

        Instant now = Instant.now();
        List<NeighborhoodAirSummaryDTO> results = new ArrayList<>();

        for (Map.Entry<String, List<AirMeasurement>> entry : grouped.entrySet()) {
            String neighborhoodKey = entry.getKey();
            List<AirMeasurement> group = entry.getValue();

            double pm25Sum = 0;
            int pm25Count = 0;
            double pm10Sum = 0;
            int pm10Count = 0;

            for (AirMeasurement m : group) {
                if ("pm25".equalsIgnoreCase(m.getPollutantType()) && m.getValue() != null) {
                    pm25Sum += m.getValue();
                    pm25Count++;
                } else if ("pm10".equalsIgnoreCase(m.getPollutantType()) && m.getValue() != null) {
                    pm10Sum += m.getValue();
                    pm10Count++;
                }
            }

            NeighborhoodAirSummaryDTO summary = NeighborhoodAirSummaryDTO.builder()
                    .neighborhood(neighborhoodKey)
                    .avgPm25(pm25Count > 0 ? pm25Sum / pm25Count : null)
                    .avgPm10(pm10Count > 0 ? pm10Sum / pm10Count : null)
                    .measurementCount(group.size())
                    .calculatedAt(now)
                    .build();

            results.add(summary);
        }

        log.info("Neighborhood aggregation complete — {} neighborhoods from {} measurements",
                results.size(), measurements.size());

        return results;
    }

    /**
     * Derives a neighborhood key from latitude/longitude using 0.01° grid cells.
     * Example: lat=42.005, lng=21.432 → "42.0_21.43"
     */
    private String deriveNeighborhoodKey(Double lat, Double lng) {
        if (lat == null || lng == null) {
            return "unknown";
        }
        double gridLat = Math.floor(lat * 100) / 100;
        double gridLng = Math.floor(lng * 100) / 100;
        return gridLat + "_" + gridLng;
    }
}
