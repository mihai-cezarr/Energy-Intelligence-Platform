package org.example.websocketmanagement.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record OverConsumptionAlert(
        UUID deviceId,
        String deviceName,
        UUID userId,
        LocalDate consumptionDate,
        int hourOfDay,
        BigDecimal totalKwh,    // the kwh consumed by a device in an hour
        BigDecimal limitKwh     // the limit for which we generate an alert for the device if it exceeds it in an hour
) {
}
