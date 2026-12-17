package org.example.usermanagement.service;

import org.example.usermanagement.config.rabbitmq.RabbitMQConfig;
import org.example.usermanagement.controller.exceptionhandlers.DuplicateResourceException;
import org.example.usermanagement.controller.exceptionhandlers.ResourceNotFoundException;
import org.example.usermanagement.dto.*;
import org.example.usermanagement.dto.builder.UserBuilder;
import org.example.usermanagement.entity.User;
import org.example.usermanagement.repository.UserRepository;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final RabbitTemplate rabbitTemplate;
    private final ApplicationEventPublisher eventPublisher;

    public UserService(UserRepository userRepository, RabbitTemplate rabbitTemplate, ApplicationEventPublisher eventPublisher) {
        this.userRepository = userRepository;
        this.rabbitTemplate = rabbitTemplate;
        this.eventPublisher = eventPublisher;
    }

    public List<UserDTO> findAll() {
        return userRepository.findAll().stream()
                .map(UserBuilder::toUserDTO)
                .collect(Collectors.toList());
    }

    public UserDTO findById(UUID id) {
        return userRepository.findById(id)
                .map(UserBuilder::toUserDTO)
                .orElseThrow(() -> new ResourceNotFoundException("User with id " + id + " not found !"));
    }

    public UUID create(UserDetailsDTO userDetailsDTO) {

        if (userRepository.existsByUsername(userDetailsDTO.username())) {
            throw new DuplicateResourceException("User with username " + userDetailsDTO.username() + " already exists !");
        }
        if (userRepository.existsByEmail(userDetailsDTO.email())) {
            throw new DuplicateResourceException("User with email " + userDetailsDTO.email() + " already exists !");
        }
        User savedUser = userRepository.save(UserBuilder.toUser(userDetailsDTO));
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.SYNC_EXCHANGE,
                RabbitMQConfig.USER_CREATED,
                new UserCreatedEvent((savedUser.getId()))
        );
        return savedUser.getId();
    }

    @Transactional
    public UserDTO update(UUID id, UserDetailsDTO userDetailsDTO) {
        User user = userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User with id " + id + " not found !"));
        // check if the user exists

        // update fields
        user.setUsername(userDetailsDTO.username());
        user.setEmail(userDetailsDTO.email());
        user.setAge(userDetailsDTO.age());
        user.setAddress(userDetailsDTO.address());
        if (userDetailsDTO.role() != null) {
            user.setRole(userDetailsDTO.role());
        }

        // save the updated user in user_db
        User updatedUser = userRepository.save(user);

        eventPublisher.publishEvent(new UserUpdatedEvent(
                updatedUser.getId(),    // publish the user.updated event to rabbitMQ
                updatedUser.getUsername(),
                updatedUser.getRole()
        ));

        return UserBuilder.toUserDTO(updatedUser);
    }

    @Transactional      // either all the operations succeed or none of them gets to be executed
    public void delete(UUID id) {
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("User with id " + id + " not found !");
        }

        // when we delete a user we want to also delete its credentials from the auth_db and unassign its devices
        // from devices_db => synchronized user_db - auth_db - devices_db

        // delete the user from user_db
        userRepository.deleteById(id);

        // publish user.deleted message in the rabbitMQ to delete its credentials in auth_db and unassign its devices
        eventPublisher.publishEvent(new UserDeletedEvent(id));

    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    // delays the RabbitMQ until the user has been deleted
    public void publishUserDeleted(UserDeletedEvent event) {
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.SYNC_EXCHANGE,
                RabbitMQConfig.USER_DELETED,
                event
        );
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    // delays the RabbitMQ until the user has been deleted
    public void publishUserUpdated(UserUpdatedEvent event) {
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.SYNC_EXCHANGE,
                RabbitMQConfig.USER_UPDATED,
                event
        );
    }
}
