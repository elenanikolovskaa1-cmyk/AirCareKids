package com.aircare.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RiskForecastDTO {

    private Long id;
    private String neighborhood;
    private Instant forecastTime;
    private Double riskScore;
    private String riskLevel;
    private Instant createdAt;
}
