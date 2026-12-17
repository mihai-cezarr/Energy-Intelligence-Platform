package org.example.authmanagement.dto;

import org.example.authmanagement.entity.Role;

public record UserDTO(String username, Role role) {

    // used to update the username and role fields in the auth_db
    // to synchronize the user_db and auth_db when updating a user profile

}
