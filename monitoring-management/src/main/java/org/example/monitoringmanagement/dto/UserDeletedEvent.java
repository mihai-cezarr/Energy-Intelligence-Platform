package org.example.monitoringmanagement.dto;

import java.util.UUID;

public record UserDeletedEvent(
        UUID userId
) {
}
