package org.example.usermanagement.dto;

import org.example.usermanagement.entity.Role;

import java.util.UUID;

public record UserDTO(UUID id,      // used as response => what the users see
                      String username,
                      String email,
                      Integer age,
                      String address,
                      Role role) {
}
