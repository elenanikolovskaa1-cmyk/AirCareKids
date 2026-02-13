package com.aircare.backend.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class ForecastService {

    private static final Logger log = LoggerFactory.getLogger(ForecastService.class);

    /**
     * Placeholder for future ML-based risk forecasting.
     * Currently logs a message and returns immediately.
     */
    public void generateForecast() {
        log.info("Forecast not yet implemented");
    }
}
