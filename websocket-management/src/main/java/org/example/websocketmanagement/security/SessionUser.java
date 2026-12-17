package org.example.websocketmanagement.security;

import java.security.Principal;
import java.util.UUID;

// used for the client-admin chat to obtain the identity of the logged user
public record SessionUser(UUID userId, String role) implements Principal {
    @Override
    public String getName() {
        return userId.toString();
    }
}
