package org.example.authmanagement.dto;

import java.util.UUID;

public record UserDeletedEvent(
        UUID userId
) {
}
