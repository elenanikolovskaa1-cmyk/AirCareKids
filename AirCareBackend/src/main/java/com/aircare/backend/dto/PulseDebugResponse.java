package com.aircare.backend.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PulseDebugResponse {

    private int totalRows;
    private int keptRows;
    private int groupCount;
    private List<NeighborhoodAirSummaryDTO> sampleGroups;

    // Optional ingest counts (populated when debug endpoint persists data)
    private Integer saved;
    private Integer skippedInvalid;
    private Integer skippedDuplicate;
}
