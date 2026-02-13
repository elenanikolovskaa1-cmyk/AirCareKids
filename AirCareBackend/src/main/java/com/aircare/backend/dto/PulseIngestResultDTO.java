package com.aircare.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PulseIngestResultDTO {

    private int total;
    private int saved;
    private int skippedInvalid;
    private int skippedDuplicate;
}
