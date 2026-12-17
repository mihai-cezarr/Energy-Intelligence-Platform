package org.example.monitoringmanagement.dto;

import java.util.UUID;

public record DeviceNameDTO(
        UUID deviceId,
        String name
) {

    @Override
    public String toString() {
        return name == null || name.isBlank()
                ? deviceId.toString()
                : name + " (" + deviceId + ")";
    }

}
