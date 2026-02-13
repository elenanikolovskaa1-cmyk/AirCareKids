package com.aircare.backend.config;

// TODO: Enable scheduling when cron-based Pulse.eco fetch is ready
// @EnableScheduling

import org.springframework.context.annotation.Configuration;

/**
 * Placeholder scheduler configuration.
 * Scheduling is intentionally NOT enabled.
 * When ready, uncomment @EnableScheduling and add @Scheduled methods
 * for periodic Pulse.eco data fetching.
 */
@Configuration
public class SchedulerConfig {
    // TODO: Add @Scheduled method for cron-based Pulse.eco fetch
    // Example: @Scheduled(cron = "0 */15 * * * *") — every 15 minutes
}
