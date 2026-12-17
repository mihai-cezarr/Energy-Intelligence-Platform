package org.example.authmanagement.dto;

import java.util.UUID;

public record UserRegistrationReply(
        UUID userId,
        String error
) {
}
