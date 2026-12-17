package org.example.monitoringmanagement.dto;

import java.util.UUID;

public record DeviceSyncEventDTO (
        UUID deviceId,
        UUID assignedUserId,
        String name,
        Double maxConsumption
){
}
