package org.example.monitoringmanagement.dto;

import java.math.BigDecimal;

public record HourlyConsumptionDTO(
        Integer hourOfDay,
        BigDecimal totalKwh
) {
}
