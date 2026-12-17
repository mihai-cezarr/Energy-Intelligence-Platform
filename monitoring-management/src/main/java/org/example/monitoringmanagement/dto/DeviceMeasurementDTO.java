package org.example.monitoringmanagement.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.util.UUID;

public record DeviceMeasurementDTO(
        @JsonProperty("timestamp") Long timeStamp,
        @JsonProperty("device_id") UUID deviceId,
        @JsonProperty("measurement_value") BigDecimal measurementValue
) {
}
