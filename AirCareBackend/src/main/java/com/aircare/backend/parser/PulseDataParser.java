package com.aircare.backend.parser;

import com.aircare.backend.dto.PulseSensorRawDTO;
import com.aircare.backend.entity.AirMeasurement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.TemporalAccessor;
import java.util.Set;

@Component
public class PulseDataParser {

    private static final Logger log = LoggerFactory.getLogger(PulseDataParser.class);

    private static final Set<String> ALLOWED_TYPES = Set.of("pm25", "pm10", "temperature", "humidity");

    // Skopje bounding box (PRD rule R3)
    private static final double LAT_MIN = 41.90;
    private static final double LAT_MAX = 42.10;
    private static final double LNG_MIN = 21.30;
    private static final double LNG_MAX = 21.60;

    /**
     * Converts a PulseSensorRawDTO into an AirMeasurement entity.
     * Returns null if any field fails to parse, type is not allowed,
     * or coordinates are outside the Skopje bounding box (and logs the reason).
     */
    public AirMeasurement parse(PulseSensorRawDTO dto) {
        if (dto == null) {
            log.warn("Received null DTO, skipping");
            return null;
        }

        // Filter by allowed metric types (PRD rule R1)
        if (!isAllowedType(dto.getType())) {
            log.warn("Skipping unknown metric type '{}' for sensorId={}", dto.getType(), dto.getSensorId());
            return null;
        }

        // Parse position → latitude, longitude
        Double latitude;
        Double longitude;
        try {
            String[] parts = dto.getPosition().split(",");
            if (parts.length != 2) {
                log.warn("Invalid position format '{}' for sensorId={}, expected 'lat,lng'",
                        dto.getPosition(), dto.getSensorId());
                return null;
            }
            latitude = Double.parseDouble(parts[0].trim());
            longitude = Double.parseDouble(parts[1].trim());
        } catch (Exception e) {
            log.warn("Failed to parse position '{}' for sensorId={}: {}",
                    dto.getPosition(), dto.getSensorId(), e.getMessage());
            return null;
        }

        // Geographic bounding-box filter (PRD rule R3)
        if (!isWithinSkopjeBounds(latitude, longitude)) {
            log.warn("Sensor sensorId={} at ({}, {}) is outside Skopje bounds, skipping",
                    dto.getSensorId(), latitude, longitude);
            return null;
        }

        // Parse stamp → Instant (UTC), handle Z and +00:00 formats
        Instant timestamp;
        try {
            timestamp = Instant.parse(dto.getStamp());
        } catch (DateTimeParseException e) {
            // Fallback: try ISO_OFFSET_DATE_TIME for formats like +00:00
            try {
                TemporalAccessor ta = DateTimeFormatter.ISO_OFFSET_DATE_TIME.parse(dto.getStamp());
                timestamp = Instant.from(ta);
            } catch (Exception fallbackEx) {
                log.warn("Failed to parse timestamp '{}' for sensorId={}: {}",
                        dto.getStamp(), dto.getSensorId(), fallbackEx.getMessage());
                return null;
            }
        }

        // Parse value → Double
        Double value;
        try {
            value = Double.parseDouble(dto.getValue());
        } catch (NumberFormatException e) {
            log.warn("Failed to parse value '{}' for sensorId={}: {}",
                    dto.getValue(), dto.getSensorId(), e.getMessage());
            return null;
        }

        return AirMeasurement.builder()
                .sensorId(dto.getSensorId())
                .pollutantType(dto.getType().toLowerCase())
                .value(value)
                .latitude(latitude)
                .longitude(longitude)
                .timestamp(timestamp)
                .city("skopje")
                .build();
    }

    private boolean isAllowedType(String type) {
        return type != null && ALLOWED_TYPES.contains(type.toLowerCase());
    }

    private boolean isWithinSkopjeBounds(double lat, double lng) {
        return lat >= LAT_MIN && lat <= LAT_MAX && lng >= LNG_MIN && lng <= LNG_MAX;
    }
}

