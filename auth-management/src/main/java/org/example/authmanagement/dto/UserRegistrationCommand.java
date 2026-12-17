package org.example.authmanagement.dto;

import org.example.authmanagement.entity.Role;

public record UserRegistrationCommand(
        String username,
        String email,
        Integer age,
        String address,
        Role role
) {
}