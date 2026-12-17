package org.example.authmanagement.dto;

import java.util.UUID;

public record JwtResponse(
        String token,
        UUID userId,
        String username,
        String role
) {

}
