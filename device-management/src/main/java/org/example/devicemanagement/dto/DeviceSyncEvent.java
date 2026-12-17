package org.example.devicemanagement.dto;

import java.util.UUID;

public record DeviceSyncEvent(
        UUID deviceId,
        UUID assignedUserId,     // used for publishing the device creation message to rabbitMQ
        String name,
        Double maxConsumption
) {
}
