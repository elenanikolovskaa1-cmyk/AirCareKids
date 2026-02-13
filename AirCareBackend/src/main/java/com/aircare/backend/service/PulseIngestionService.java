package com.aircare.backend.service;

import com.aircare.backend.dto.PulseIngestResultDTO;
import com.aircare.backend.dto.PulseSensorRawDTO;
import com.aircare.backend.entity.AirMeasurement;
import com.aircare.backend.parser.PulseDataParser;
import com.aircare.backend.repository.AirMeasurementRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PulseIngestionService {

    private static final Logger log = LoggerFactory.getLogger(PulseIngestionService.class);

    private final PulseDataParser pulseDataParser;
    private final AirMeasurementRepository airMeasurementRepository;

    public PulseIngestionService(PulseDataParser pulseDataParser,
                                 AirMeasurementRepository airMeasurementRepository) {
        this.pulseDataParser = pulseDataParser;
        this.airMeasurementRepository = airMeasurementRepository;
    }

    // TODO: Future — use saveAll() for batch saving optimization
    // TODO: Future — add @Async for async ingestion
    // TODO: Future — add caching layer for recent readings

    public PulseIngestResultDTO ingest(List<PulseSensorRawDTO> rawData) {
        if (rawData == null || rawData.isEmpty()) {
            return PulseIngestResultDTO.builder()
                    .total(0).saved(0).skippedInvalid(0).skippedDuplicate(0)
                    .build();
        }
        int total = rawData.size();
        int saved = 0;
        int skippedInvalid = 0;
        int skippedDuplicate = 0;

        for (PulseSensorRawDTO dto : rawData) {
            AirMeasurement measurement = pulseDataParser.parse(dto);
            if (measurement == null) {
                skippedInvalid++;
                continue;
            }

            // Dedup: check if (sensorId, pollutantType, timestamp) already exists
            Optional<AirMeasurement> existing = airMeasurementRepository
                    .findBySensorIdAndPollutantTypeAndTimestamp(
                            measurement.getSensorId(),
                            measurement.getPollutantType(),
                            measurement.getTimestamp()
                    );

            if (existing.isPresent()) {
                log.debug("Duplicate measurement skipped: sensorId={}, type={}, timestamp={}",
                        measurement.getSensorId(), measurement.getPollutantType(), measurement.getTimestamp());
                skippedDuplicate++;
                continue;
            }

            airMeasurementRepository.save(measurement);
            saved++;
        }

        log.info("Ingestion complete — total: {}, saved: {}, skipped (invalid): {}, skipped (duplicate): {}",
                total, saved, skippedInvalid, skippedDuplicate);

        return PulseIngestResultDTO.builder()
                .total(total)
                .saved(saved)
                .skippedInvalid(skippedInvalid)
                .skippedDuplicate(skippedDuplicate)
                .build();
    }
}

