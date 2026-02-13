package com.aircare.backend.controller;

import com.aircare.backend.dto.NeighborhoodAirSummaryDTO;
import com.aircare.backend.dto.PulseDebugResponse;
import com.aircare.backend.dto.PulseIngestResultDTO;
import com.aircare.backend.dto.PulseSensorRawDTO;
import com.aircare.backend.entity.AirMeasurement;
import com.aircare.backend.parser.PulseDataParser;
import com.aircare.backend.service.NeighborhoodAggregationService;
import com.aircare.backend.service.PulseEcoClient;
import com.aircare.backend.service.PulseIngestionService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/pulse")
@Validated
public class PulseController {

    private final PulseIngestionService pulseIngestionService;
    private final PulseEcoClient pulseEcoClient;
    private final PulseDataParser pulseDataParser;
    private final NeighborhoodAggregationService neighborhoodAggregationService;

    public PulseController(PulseIngestionService pulseIngestionService,
                           PulseEcoClient pulseEcoClient,
                           PulseDataParser pulseDataParser,
                           NeighborhoodAggregationService neighborhoodAggregationService) {
        this.pulseIngestionService = pulseIngestionService;
        this.pulseEcoClient = pulseEcoClient;
        this.pulseDataParser = pulseDataParser;
        this.neighborhoodAggregationService = neighborhoodAggregationService;
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("AirCare Backend Running");
    }

    @PostMapping("/import")
    public ResponseEntity<PulseIngestResultDTO> importData(@RequestBody @Valid List<PulseSensorRawDTO> rawData) {
        PulseIngestResultDTO result = pulseIngestionService.ingest(rawData);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/debug/fetch-current")
    public ResponseEntity<PulseDebugResponse> fetchCurrent() {
        List<PulseSensorRawDTO> rawData = pulseEcoClient.fetchCurrentData();
        int totalRows = rawData.size();

        // Persist valid rows via ingestion service
        PulseIngestResultDTO ingestResult = pulseIngestionService.ingest(rawData);

        // Parse in-memory to get kept measurements for aggregation
        List<AirMeasurement> kept = rawData.stream()
                .map(pulseDataParser::parse)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        // Aggregate from the same kept list (consistent with keptRows)
        List<NeighborhoodAirSummaryDTO> allGroups = neighborhoodAggregationService.aggregate(kept);
        List<NeighborhoodAirSummaryDTO> sampleGroups = allGroups.stream()
                .limit(3)
                .collect(Collectors.toList());

        PulseDebugResponse response = PulseDebugResponse.builder()
                .totalRows(totalRows)
                .keptRows(kept.size())
                .groupCount(allGroups.size())
                .sampleGroups(sampleGroups)
                .saved(ingestResult.getSaved())
                .skippedInvalid(ingestResult.getSkippedInvalid())
                .skippedDuplicate(ingestResult.getSkippedDuplicate())
                .build();

        return ResponseEntity.ok(response);
    }
}
