package org.example.usermanagement.dto;

import java.util.UUID;

public record UserDeletedEvent(
        UUID userId
) {
}
