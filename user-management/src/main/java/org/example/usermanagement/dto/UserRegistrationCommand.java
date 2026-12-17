package org.example.usermanagement.dto;

import org.example.usermanagement.entity.Role;

public record UserRegistrationCommand(
        String username,
        String email,
        Integer age,
        String address,
        Role role
) {
}
