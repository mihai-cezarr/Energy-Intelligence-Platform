package org.example.authmanagement.service;

import lombok.RequiredArgsConstructor;
import org.example.authmanagement.config.rabbitmq.RabbitMQConfig;
import org.example.authmanagement.config.security.JwtUtils;
import org.example.authmanagement.controller.exceptionhandlers.UserAlreadyExistsException;
import org.example.authmanagement.dto.*;
import org.example.authmanagement.entity.Credentials;
import org.example.authmanagement.entity.Role;
import org.example.authmanagement.repository.CredentialsRepository;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CredentialsService {

    private final CredentialsRepository credentialsRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final RabbitTemplate rabbitTemplate;

    public JwtResponse register(RegisterRequest registerRequest) {
        if (credentialsRepository.existsByUsername(registerRequest.username())) {
            throw new UserAlreadyExistsException("Username '" + registerRequest.username() + "' is already taken !");
        }

        Role role = registerRequest.role() != null ? registerRequest.role() : Role.CLIENT;

        UserRegistrationCommand registerCommand = new UserRegistrationCommand(
                registerRequest.username(), registerRequest.email(),
                registerRequest.age() != null ? registerRequest.age() : 0,
                registerRequest.address() != null ? registerRequest.address() : "",
                role
        );  // create the registration command to send to the USER_REGISTRATION_QUEUE

        UserRegistrationReply registerReply = rabbitTemplate.convertSendAndReceiveAsType(
                "",
                RabbitMQConfig.USER_REGISTRATION_QUEUE,
                registerCommand,
                new ParameterizedTypeReference<UserRegistrationReply>() {
                }
        );  // send the register and wait for reply from the queue

        if (registerReply == null) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE, "User Management didn t reply !"
            );
        }
        if ("DUPLICATE_PROFILE".equals(registerReply.error())) {
            throw new UserAlreadyExistsException("Username '" + registerRequest.username() + "' is already taken !");
        }
        if (registerReply.userId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid user profile !");
        }

        UUID userId = registerReply.userId();   // else if the reply was fine => the user profile was created
        // so we store the credentials
        // we encrypt the password before saving the credentials
        Credentials credentials = Credentials.builder()
                .userId(userId)
                .username(registerRequest.username())
                .password(passwordEncoder.encode(registerRequest.password()))
                .role(role)
                .build();

        credentialsRepository.save(credentials);

        // we generate the token and return it
        String token = jwtUtils.generateToken(userId, credentials.getUsername(), credentials.getRole());

        return new JwtResponse(token, userId, credentials.getUsername(), credentials.getRole().name());
    }

    public JwtResponse login(LoginRequest loginRequest) {
        Credentials credentials = credentialsRepository.findByUsername(loginRequest.username())
                .orElseThrow(() -> new BadCredentialsException("Invalid username or password !"));

        if (!passwordEncoder.matches(loginRequest.password(), credentials.getPassword())) {
            throw new BadCredentialsException("Invalid username or password !");
        }

        String token = jwtUtils.generateToken(credentials.getUserId(), credentials.getUsername(), credentials.getRole());

        return new JwtResponse(token, credentials.getUserId(), credentials.getUsername(), credentials.getRole().name());
    }

    public boolean validateToken(String token) {
        return jwtUtils.validate(token);
    }

    public void deleteUserCredentials(UUID userID) {
        credentialsRepository.deleteByUserId(userID);
    }

    public void updateUserCredentials(UUID userId, UserDTO userDTO) {
        Credentials credentials = credentialsRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Credential not found for user " + userId));

        if (!credentials.getUsername().equals(userDTO.username()) && credentialsRepository.existsByUsername(userDTO.username())) {
            throw new UserAlreadyExistsException("Username " + userDTO.username() + " is already taken !");
        }

        credentials.setUsername(userDTO.username());
        if (userDTO.role() != null) {
            credentials.setRole(userDTO.role());
        }
        credentialsRepository.save(credentials);
    }

}
