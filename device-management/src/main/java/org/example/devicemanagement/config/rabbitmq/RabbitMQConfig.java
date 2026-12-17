package org.example.devicemanagement.config.rabbitmq;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String SYNC_EXCHANGE = "synchronization";
    public static final String DEVICE_CREATED = "device.created";
    public static final String DEVICE_DETAILS_CHANGED = "device.details.changed";
    public static final String DEVICE_OWNER_CHANGED = "device.owner.changed";
    public static final String USER_SYNC_QUEUE = "sync.device.users";   // queue used for synchronization between user registration and storing its ID in device_db
    // as the assignment specifies
    public static final String USER_CREATED = "user.created";
    public static final String USER_DELETED = "user.deleted";

    @Bean
    public TopicExchange syncExchange() {
        return new TopicExchange(SYNC_EXCHANGE, true, false);
    }

    @Bean
    public Jackson2JsonMessageConverter rabbitMessageConverter(ObjectMapper objectMapper) {
        return new Jackson2JsonMessageConverter(objectMapper);
    }

    @Bean
    public Queue userSyncQueue() {
        return new Queue(USER_SYNC_QUEUE, true);
    }

    @Bean
    public Binding userCreatedBinding() {
        return BindingBuilder.bind(userSyncQueue())
                .to(syncExchange())
                .with(USER_CREATED);
    }

    @Bean
    public Binding userDeletedBinding() {
        return BindingBuilder.bind(userSyncQueue())
                .to(syncExchange())
                .with(USER_DELETED);
    }

}
