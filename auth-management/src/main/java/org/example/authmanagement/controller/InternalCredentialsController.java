package org.example.authmanagement.controller;

import org.example.authmanagement.dto.UserDTO;
import org.example.authmanagement.service.CredentialsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/internal/credentials")    // internal endpoints for synchronizing the auth_db with the user_db
public class InternalCredentialsController {   // when ADMIN does CRUD on users

    private final CredentialsService credentialsService;

    public InternalCredentialsController(CredentialsService credentialsService) {
        this.credentialsService = credentialsService;
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> deleteUserCredentials(@PathVariable UUID userId) {
        credentialsService.deleteUserCredentials(userId);   // delete the credentials for the given userId
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{userId}")
    public ResponseEntity<Void> updateUserCredentials(@PathVariable UUID userId, @RequestBody UserDTO userDTO) {
        credentialsService.updateUserCredentials(userId, userDTO);  // send the updated username and role to auth_db
        return ResponseEntity.noContent().build();
    }

}
