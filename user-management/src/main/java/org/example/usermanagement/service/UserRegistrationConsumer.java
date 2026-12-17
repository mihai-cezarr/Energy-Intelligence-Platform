package org.example.usermanagement.service;

import jakarta.validation.Validator;
import org.example.usermanagement.config.rabbitmq.RabbitMQConfig;
import org.example.usermanagement.controller.exceptionhandlers.DuplicateResourceException;
import org.example.usermanagement.dto.UserDetailsDTO;
import org.example.usermanagement.dto.UserRegistrationCommand;
import org.example.usermanagement.dto.UserRegistrationReply;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
public class UserRegistrationConsumer {

    private final UserService userService;
    private final Validator validator;

    public UserRegistrationConsumer(UserService userService, Validator validator) {
        this.userService = userService;
        this.validator = validator;
    }

    @RabbitListener(queues = RabbitMQConfig.USER_REGISTRATION_QUEUE)
    public UserRegistrationReply register(UserRegistrationCommand command){
        var details = new UserDetailsDTO(
                command.username(), command.email(), command.age(), command.address(),
                command.role()
        );

        if(!validator.validate(details).isEmpty()){
            return new UserRegistrationReply(null, "INVALID_PROFILE");
        }

        try{
            return new UserRegistrationReply(userService.create(details), null);
        }catch( DuplicateResourceException exception){
            return new UserRegistrationReply(null, "DUPPLICATE_PROFILE");
        }
    }

}
