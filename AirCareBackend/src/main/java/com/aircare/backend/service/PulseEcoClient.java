package com.aircare.backend.service;

import com.aircare.backend.dto.PulseSensorRawDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.List;

@Service
public class PulseEcoClient {

    private static final Logger log = LoggerFactory.getLogger(PulseEcoClient.class);

    private static final String PULSE_ECO_URL = "https://skopje.pulse.eco/rest/current";

    private final RestTemplate restTemplate;

    public PulseEcoClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * Fetches current measurement data from Pulse.eco Skopje API.
     * Returns an empty list on HTTP errors instead of crashing.
     */
    public List<PulseSensorRawDTO> fetchCurrentData() {
        try {
            ResponseEntity<List<PulseSensorRawDTO>> response = restTemplate.exchange(
                    PULSE_ECO_URL,
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<List<PulseSensorRawDTO>>() {}
            );

            List<PulseSensorRawDTO> data = response.getBody();
            if (data == null) {
                log.warn("Pulse.eco returned null body");
                return Collections.emptyList();
            }

            log.info("Fetched {} raw measurements from Pulse.eco", data.size());
            return data;

        } catch (RestClientException e) {
            log.error("Failed to fetch data from Pulse.eco: {}", e.getMessage());
            return Collections.emptyList();
        }
    }
}
