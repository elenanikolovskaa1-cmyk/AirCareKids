package com.aircare.backend.service;

import com.aircare.backend.dto.PulseIngestResultDTO;
import com.aircare.backend.dto.PulseSensorRawDTO;
import com.aircare.backend.entity.AirMeasurement;
import com.aircare.backend.parser.PulseDataParser;
import com.aircare.backend.repository.AirMeasurementRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PulseIngestionServiceTest {

    @Mock
    private PulseDataParser pulseDataParser;

    @Mock
    private AirMeasurementRepository airMeasurementRepository;

    @InjectMocks
    private PulseIngestionService pulseIngestionService;

    private PulseSensorRawDTO validDto;
    private PulseSensorRawDTO invalidDto;
    private PulseSensorRawDTO duplicateDto;
    private AirMeasurement validMeasurement;
    private AirMeasurement duplicateMeasurement;

    @BeforeEach
    void setUp() {
        validDto = new PulseSensorRawDTO("s1", "2024-01-15T12:00:00Z", "pm25", "42.0,21.4", "35.5");
        invalidDto = new PulseSensorRawDTO("s2", "bad-stamp", "pm25", "42.0,21.4", "10");
        duplicateDto = new PulseSensorRawDTO("s3", "2024-01-15T13:00:00Z", "pm10", "42.0,21.4", "20");

        validMeasurement = AirMeasurement.builder()
                .sensorId("s1")
                .pollutantType("pm25")
                .value(35.5)
                .latitude(42.0)
                .longitude(21.4)
                .timestamp(Instant.parse("2024-01-15T12:00:00Z"))
                .city("skopje")
                .build();

        duplicateMeasurement = AirMeasurement.builder()
                .sensorId("s3")
                .pollutantType("pm10")
                .value(20.0)
                .latitude(42.0)
                .longitude(21.4)
                .timestamp(Instant.parse("2024-01-15T13:00:00Z"))
                .city("skopje")
                .build();
    }

    @Test
    void ingest_mixedValidInvalidDuplicate_returnsCorrectCounts() {
        // valid -> parsed OK, not duplicate -> saved
        when(pulseDataParser.parse(validDto)).thenReturn(validMeasurement);
        when(airMeasurementRepository.findBySensorIdAndPollutantTypeAndTimestamp(
                "s1", "pm25", Instant.parse("2024-01-15T12:00:00Z")))
                .thenReturn(Optional.empty());

        // invalid -> parser returns null -> skippedInvalid
        when(pulseDataParser.parse(invalidDto)).thenReturn(null);

        // duplicate -> parsed OK, but already exists -> skippedDuplicate
        when(pulseDataParser.parse(duplicateDto)).thenReturn(duplicateMeasurement);
        when(airMeasurementRepository.findBySensorIdAndPollutantTypeAndTimestamp(
                "s3", "pm10", Instant.parse("2024-01-15T13:00:00Z")))
                .thenReturn(Optional.of(duplicateMeasurement));

        PulseIngestResultDTO result = pulseIngestionService.ingest(List.of(validDto, invalidDto, duplicateDto));

        assertThat(result.getTotal()).isEqualTo(3);
        assertThat(result.getSaved()).isEqualTo(1);
        assertThat(result.getSkippedInvalid()).isEqualTo(1);
        assertThat(result.getSkippedDuplicate()).isEqualTo(1);

        verify(airMeasurementRepository, times(1)).save(validMeasurement);
        verify(airMeasurementRepository, never()).save(duplicateMeasurement);
    }

    @Test
    void ingest_emptyList_returnsZeroCounts() {
        PulseIngestResultDTO result = pulseIngestionService.ingest(Collections.emptyList());

        assertThat(result.getTotal()).isEqualTo(0);
        assertThat(result.getSaved()).isEqualTo(0);
        assertThat(result.getSkippedInvalid()).isEqualTo(0);
        assertThat(result.getSkippedDuplicate()).isEqualTo(0);

        verify(airMeasurementRepository, never()).save(any());
    }

    @Test
    void ingest_nullList_returnsZeroCounts() {
        PulseIngestResultDTO result = pulseIngestionService.ingest(null);

        assertThat(result.getTotal()).isEqualTo(0);
        assertThat(result.getSaved()).isEqualTo(0);

        verify(airMeasurementRepository, never()).save(any());
    }
}
