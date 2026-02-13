package com.aircare.backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PulseSensorRawDTO {

    @NotBlank(message = "sensorId must not be blank")
    private String sensorId;

    @NotBlank(message = "stamp must not be blank")
    private String stamp;

    @NotBlank(message = "type must not be blank")
    private String type;

    @NotBlank(message = "position must not be blank")
    private String position;

    @NotBlank(message = "value must not be blank")
    private String value;
}
