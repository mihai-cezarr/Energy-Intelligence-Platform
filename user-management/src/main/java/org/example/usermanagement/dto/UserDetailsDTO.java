package org.example.usermanagement.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.example.usermanagement.entity.Role;

public record UserDetailsDTO(
        @NotBlank String username,
        @NotBlank @Email String email,
        Integer age,
        String address,
        Role role
) {
}
