package org.example.authmanagement.dto;

import org.example.authmanagement.entity.Role;

import java.util.UUID;

public record UserUpdatedEvent(
        UUID userId,
        String username,
        Role role
) {
}
