package org.example.usermanagement.dto;

import java.util.UUID;

public record UserRegistrationReply(
        UUID userId,
        String error
) {
}
