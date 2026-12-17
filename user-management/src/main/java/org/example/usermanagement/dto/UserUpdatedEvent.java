package org.example.usermanagement.dto;

import org.example.usermanagement.entity.Role;

import java.util.UUID;

public record UserUpdatedEvent(
        UUID userId,
        String username,
        Role role
) {
}
