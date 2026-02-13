package com.aircare.backend.controller;

import com.aircare.backend.config.GlobalExceptionHandler;
import com.aircare.backend.dto.PulseIngestResultDTO;
import com.aircare.backend.parser.PulseDataParser;
import com.aircare.backend.service.NeighborhoodAggregationService;
import com.aircare.backend.service.PulseEcoClient;
import com.aircare.backend.service.PulseIngestionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PulseController.class)
@Import(GlobalExceptionHandler.class)
class PulseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PulseIngestionService pulseIngestionService;

    @MockitoBean
    private PulseEcoClient pulseEcoClient;

    @MockitoBean
    private PulseDataParser pulseDataParser;

    @MockitoBean
    private NeighborhoodAggregationService neighborhoodAggregationService;


    @Test
    void health_returns200WithExpectedBody() throws Exception {
        mockMvc.perform(get("/api/pulse/health"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("AirCare Backend Running")));
    }

    @Test
    void importData_validJson_returns200WithCounts() throws Exception {
        PulseIngestResultDTO mockResult = PulseIngestResultDTO.builder()
                .total(1).saved(1).skippedInvalid(0).skippedDuplicate(0)
                .build();
        when(pulseIngestionService.ingest(any())).thenReturn(mockResult);

        String validJson = "[{\"sensorId\":\"s1\",\"stamp\":\"2024-01-15T12:00:00Z\",\"type\":\"pm25\",\"position\":\"42.0,21.4\",\"value\":\"35.5\"}]";

        mockMvc.perform(post("/api/pulse/import")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.saved").value(1))
                .andExpect(jsonPath("$.skippedInvalid").value(0))
                .andExpect(jsonPath("$.skippedDuplicate").value(0));
    }

    @Test
    void importData_malformedJson_returns400WithMalformedMessage() throws Exception {
        mockMvc.perform(post("/api/pulse/import")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{not valid json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Malformed JSON"));
    }

    @Test
    void importData_blankFields_returns400WithValidationFailed() throws Exception {
        String blankFieldsJson = "[{\"sensorId\":\"\",\"stamp\":\"\",\"type\":\"\",\"position\":\"\",\"value\":\"\"}]";

        mockMvc.perform(post("/api/pulse/import")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(blankFieldsJson))
                .andExpect(status().isBadRequest());
    }
}
