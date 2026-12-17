package org.example.authmanagement.config.rabbitmq;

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

    public static final String AUTH_USER_SYNC_QUEUE = "sync.auth.users";
    public static final String SYNC_EXCHANGE = "synchronization";
    public static final String USER_DELETED = "user.deleted";
    public static final String USER_UPDATED = "user.updated";
    public static final String USER_REGISTRATION_QUEUE = "rpc.users.register";

    @Bean
    public TopicExchange syncExchange() {
        return new TopicExchange(SYNC_EXCHANGE, true, false);
    }

    @Bean
    public Jackson2JsonMessageConverter rabbitMessageConverter(ObjectMapper objectMapper) {
        return new Jackson2JsonMessageConverter(objectMapper);
    }

    @Bean
    public Queue authUserSyncQueue(){
        return new Queue(AUTH_USER_SYNC_QUEUE, true);
    }

    @Bean
    public Binding authUserDeletedBinding(){
        return BindingBuilder.bind(authUserSyncQueue())
                .to(syncExchange())
                .with(USER_DELETED);
    }

    @Bean
    public Binding authUserUpdatedBinding(){
        return BindingBuilder.bind(authUserSyncQueue())
                .to(syncExchange())
                .with(USER_UPDATED);
    }

}
