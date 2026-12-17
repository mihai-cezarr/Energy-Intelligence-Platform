package org.example.usermanagement.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.example.usermanagement.dto.UserDTO;
import org.example.usermanagement.dto.UserDetailsDTO;
import org.example.usermanagement.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@CrossOrigin
@RequestMapping("/api/users")
@Tag(name = "User Controller", description = "Endpoints for managing user accounts and profile details")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // find all users method
    @Operation(summary = "Get all users", description = "Retrieves a list with all the registered users")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved list of users")
    })
    @GetMapping
    public ResponseEntity<List<UserDTO>> getAllUsers() {
        return ResponseEntity.ok(userService.findAll());
    }

    // find user by id method
    @Operation(summary = "Get user by id", description = "Retrieves the user with the specified unique UUID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User found and returned successfully"),
            @ApiResponse(responseCode = "404", description = "User with specified ID doesn't exist")
    })
    @GetMapping("/{id}")
    public ResponseEntity<UserDTO> getUserById(@Parameter(description = "UUID of the user to retrieve", required = true)
                                               @PathVariable UUID id) {
        return ResponseEntity.ok(userService.findById(id));
    }

    // create user method
    @Operation(summary = "Create user", description = "Registers a new user in the system with username, email," +
            " age, address and role")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "User successfully created (returns UUID)"),
            @ApiResponse(responseCode = "400", description = "Validation error in request body"),
            @ApiResponse(responseCode = "409", description = "Username or email already taken")
    })
    @PostMapping
    public ResponseEntity<UUID> createUser(@RequestBody @Valid UserDetailsDTO dto) {
        UUID id = userService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(id);
    }

    // update user method
    @Operation(summary = "Update user", description = "Updates details of an existing user by their UUID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User successfully updated "),
            @ApiResponse(responseCode = "400", description = "Validation error in request body"),
            @ApiResponse(responseCode = "404", description = "User with specified ID doesn't exist")
    })
    @PutMapping("/{id}")
    public ResponseEntity<UserDTO> updateUser(@Parameter(description = "UUID of the user to be updated", required = true)
                                              @PathVariable UUID id, @RequestBody @Valid UserDetailsDTO dto) {
        return ResponseEntity.ok(userService.update(id, dto));
    }

    // delete user method
    @Operation(summary = "Delete user", description = "Removes a user account from the system by their UUID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "User successfully deleted"),
            @ApiResponse(responseCode = "404", description = "User with specified ID doesn't exist")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@Parameter(description = "UUID of the user to delete", required = true)
                                           @PathVariable UUID id) {
        userService.delete(id);
        return ResponseEntity.noContent().build();
    }

}
