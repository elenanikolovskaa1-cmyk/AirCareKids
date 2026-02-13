package com.aircare.backend.parser;

import com.aircare.backend.dto.PulseSensorRawDTO;
import com.aircare.backend.entity.AirMeasurement;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PulseDataParserTest {

    private PulseDataParser parser;

    @BeforeEach
    void setUp() {
        parser = new PulseDataParser();
    }

    @Test
    void parse_validDto_returnsMappedEntity() {
        PulseSensorRawDTO dto = new PulseSensorRawDTO("sensor1", "2024-01-15T12:00:00Z", "pm25", "42.0,21.4", "35.5");

        AirMeasurement result = parser.parse(dto);

        assertThat(result).isNotNull();
        assertThat(result.getSensorId()).isEqualTo("sensor1");
        assertThat(result.getPollutantType()).isEqualTo("pm25");
        assertThat(result.getValue()).isEqualTo(35.5);
        assertThat(result.getLatitude()).isEqualTo(42.0);
        assertThat(result.getLongitude()).isEqualTo(21.4);
        assertThat(result.getTimestamp()).isNotNull();
        assertThat(result.getCity()).isEqualTo("skopje");
    }

    @Test
    void parse_nullDto_returnsNull() {
        assertThat(parser.parse(null)).isNull();
    }

    @Test
    void parse_invalidPosition_singleValue_returnsNull() {
        PulseSensorRawDTO dto = new PulseSensorRawDTO("s1", "2024-01-15T12:00:00Z", "pm25", "42.0", "10");
        assertThat(parser.parse(dto)).isNull();
    }

    @Test
    void parse_invalidPosition_nonNumeric_returnsNull() {
        PulseSensorRawDTO dto = new PulseSensorRawDTO("s1", "2024-01-15T12:00:00Z", "pm25", "abc,def", "10");
        assertThat(parser.parse(dto)).isNull();
    }

    @Test
    void parse_invalidValue_nonNumeric_returnsNull() {
        PulseSensorRawDTO dto = new PulseSensorRawDTO("s1", "2024-01-15T12:00:00Z", "pm25", "42.0,21.4", "notANumber");
        assertThat(parser.parse(dto)).isNull();
    }

    @Test
    void parse_invalidTimestamp_returnsNull() {
        PulseSensorRawDTO dto = new PulseSensorRawDTO("s1", "not-a-timestamp", "pm25", "42.0,21.4", "10");
        assertThat(parser.parse(dto)).isNull();
    }

    @Test
    void parse_unknownType_returnsNull() {
        PulseSensorRawDTO dto = new PulseSensorRawDTO("s1", "2024-01-15T12:00:00Z", "xyz", "42.0,21.4", "10");
        assertThat(parser.parse(dto)).isNull();
    }

    @Test
    void parse_outOfBoundsLatitude_returnsNull() {
        // lat 50.0 is outside Skopje bounds (41.90–42.10)
        PulseSensorRawDTO dto = new PulseSensorRawDTO("s1", "2024-01-15T12:00:00Z", "pm25", "50.0,21.4", "10");
        assertThat(parser.parse(dto)).isNull();
    }

    @Test
    void parse_outOfBoundsLongitude_returnsNull() {
        // lng 30.0 is outside Skopje bounds (21.30–21.60)
        PulseSensorRawDTO dto = new PulseSensorRawDTO("s1", "2024-01-15T12:00:00Z", "pm25", "42.0,30.0", "10");
        assertThat(parser.parse(dto)).isNull();
    }

    @Test
    void parse_offsetTimestamp_parsesCorrectly() {
        PulseSensorRawDTO dto = new PulseSensorRawDTO("s1", "2024-01-15T12:00:00+00:00", "pm10", "42.0,21.4", "20");

        AirMeasurement result = parser.parse(dto);

        assertThat(result).isNotNull();
        assertThat(result.getTimestamp()).isNotNull();
    }

    @Test
    void parse_normalizesTypeToLowercase() {
        PulseSensorRawDTO dto = new PulseSensorRawDTO("s1", "2024-01-15T12:00:00Z", "PM25", "42.0,21.4", "10");

        AirMeasurement result = parser.parse(dto);

        assertThat(result).isNotNull();
        assertThat(result.getPollutantType()).isEqualTo("pm25");
    }
}
