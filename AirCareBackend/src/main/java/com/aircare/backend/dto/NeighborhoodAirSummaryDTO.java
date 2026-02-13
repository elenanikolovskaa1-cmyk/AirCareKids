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
public class NeighborhoodAirSummaryDTO {

    private String neighborhood;
    private Double avgPm25;
    private Double avgPm10;
    private Integer measurementCount;
    private Instant calculatedAt;
}
