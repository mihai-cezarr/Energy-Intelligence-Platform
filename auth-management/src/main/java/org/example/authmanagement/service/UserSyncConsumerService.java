package org.example.authmanagement.service;

import org.example.authmanagement.config.rabbitmq.RabbitMQConfig;
import org.example.authmanagement.dto.UserDTO;
import org.example.authmanagement.dto.UserDeletedEvent;
import org.example.authmanagement.dto.UserUpdatedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserSyncConsumerService {

    private final CredentialsService credentialsService;
    private static final Logger log = LoggerFactory.getLogger(UserSyncConsumerService.class);

    public UserSyncConsumerService(CredentialsService credentialsService) {
        this.credentialsService = credentialsService;
    }

    @RabbitListener(queues = RabbitMQConfig.AUTH_USER_SYNC_QUEUE)
    @Transactional
    public void synchronizeUser(UserUpdatedEvent event, @Header(AmqpHeaders.RECEIVED_ROUTING_KEY) String routingKey) {
        // based on the received routingKey from the AUTH_USER_SYNC_QUEUE => we know which type of event it is USER_UPDATED or USER_DELETED
        if (event.userId() == null) {
            throw new AmqpRejectAndDontRequeueException("Missing user ID !");
        }

        switch (routingKey) {
            case RabbitMQConfig.USER_UPDATED -> {
                if(event.username()==null || event.username().isBlank()) {
                    throw new AmqpRejectAndDontRequeueException("Missing username !");
                }
                credentialsService.updateUserCredentials(
                        event.userId(),
                        new UserDTO(event.username(), event.role())
                );
                log.info("Updated user {} !", event.userId());
            }
            case RabbitMQConfig.USER_DELETED -> {
                credentialsService.deleteUserCredentials(event.userId());
                log.info("Removed user {} and deleted its credentials !", event.userId());
            }
            default -> throw new AmqpRejectAndDontRequeueException("Unknown routing key :" + routingKey);
        }
    }

}
