package org.example.devicemanagement.dto;

import java.util.UUID;

public record DeviceDTO(        // response
        UUID id,
        String name,
        String description,
        Double maxConsumption,
        String address,
        UUID userId
) {
}
