package org.example.usermanagement.dto.builder;

import org.example.usermanagement.dto.UserDTO;
import org.example.usermanagement.dto.UserDetailsDTO;
import org.example.usermanagement.entity.Role;
import org.example.usermanagement.entity.User;

public class UserBuilder {      // mapper class
    // from DTO -> Entity and viceversa
    public static UserDTO toUserDTO(User user) {
        return new UserDTO(user.getId(), user.getUsername(), user.getEmail(), user.getAge(), user.getAddress(), user.getRole());
    }

    public static User toUser(UserDetailsDTO userDTO) {
        return User.builder()
                .username(userDTO.username())
                .email(userDTO.email())
                .age(userDTO.age())
                .address(userDTO.address())
                .role(userDTO.role() != null ? userDTO.role() : Role.CLIENT)    // new user => auto give the Client role
                .build();
    }
}
