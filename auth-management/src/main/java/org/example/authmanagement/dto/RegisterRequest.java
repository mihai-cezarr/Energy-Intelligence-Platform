package org.example.authmanagement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.example.authmanagement.entity.Role;

public record RegisterRequest(
        @NotBlank(message = "Username is required !")
        @Size(min = 4, max = 20, message = "Username must be between 4 and 20 characters")
        @Pattern(regexp = "^[a-zA-Z0-9._]+$", message = "Username may contain letters, digits and \".\" or \"_\"")
        String username,

        @NotBlank(message = "Email is required !")
        @Pattern(regexp = "^[a-zA-Z0-9_!#$%&'*+/=?`{|}~.-]+@[a-zA-Z0-9.-]+$", message = "Email must follow the standard format !")
        String email,

        @NotBlank(message = "Password is required !")
        @Size(min = 12, message = "Password must be at least 12 characters !")
        @Pattern(regexp = ".*\\d.*", message = "Password must contain at least 1 digit !")
        String password,

        Integer age,
        String address,
        Role role
) {
}
