package org.example.devicemanagement.service;

import org.example.devicemanagement.config.rabbitmq.RabbitMQConfig;
import org.example.devicemanagement.dto.UserSyncEvent;
import org.example.devicemanagement.entity.SynchronizedUser;
import org.example.devicemanagement.repository.SynchronizedUserRepository;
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

    private static final Logger log = LoggerFactory.getLogger(UserSyncConsumerService.class);

    private final SynchronizedUserRepository repository;
    private final DeviceService deviceService;

    public UserSyncConsumerService(SynchronizedUserRepository repository, DeviceService deviceService) {
        this.repository = repository;
        this.deviceService = deviceService;
    }

    @RabbitListener(queues = RabbitMQConfig.USER_SYNC_QUEUE)
    @Transactional
    public void synchronizeUser(UserSyncEvent event, @Header(AmqpHeaders.RECEIVED_ROUTING_KEY) String routingKey) {
        // based on the received routingKey from the USER_SYNC_QUEUE => we know which type of event it is USER_CREATED or USER_DELETED
        var usedId = event.userId();
        if (usedId == null) {
            throw new AmqpRejectAndDontRequeueException("Missing user ID !");
        }

        switch (routingKey) {
            case RabbitMQConfig.USER_CREATED -> {
                if (!repository.existsById(usedId)) {
                    repository.save(new SynchronizedUser(usedId));
                    log.info("Synchronized user {} created !", usedId);
                }
            }
            case RabbitMQConfig.USER_DELETED -> {
                deviceService.unassignAllFromUser(usedId);
                repository.deleteById(usedId);
                log.info("Removed user {} and deleted all its assigned devices !", usedId);
            }
            default -> throw new AmqpRejectAndDontRequeueException("Unknown routing key :" + routingKey);
        }
    }
}
