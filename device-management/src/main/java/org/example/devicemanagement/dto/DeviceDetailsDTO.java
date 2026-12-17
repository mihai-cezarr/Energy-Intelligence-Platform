package org.example.devicemanagement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.UUID;

public record DeviceDetailsDTO(                 // request
        @NotBlank(message = "Device name is mandatory !")
        String name,
        String description,

        @NotNull(message = "Max consumption value is required !")
        @Positive(message = "Max consumption must be greater than 0 !")
        Double maxConsumption,
        String address,

        UUID userId // optional => can be assigned at creation or after
) {
}
