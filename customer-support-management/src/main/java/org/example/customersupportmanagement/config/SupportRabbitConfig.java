package org.example.customersupportmanagement.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SupportRabbitConfig {

    public static final String QUESTIONS_QUEUE = "support.questions";
    public static final String REPLIES_QUEUE = "support.replies";
    public static final String CHAT_COMMANDS_QUEUE = "support.chat.commands";   // used for the client-admin chat
    public static final String CHAT_EVENTS_QUEUE = "support.chat.events";

    @Bean
    public Queue supportQuestionsQueue() {
        return new Queue(QUESTIONS_QUEUE, true);
    }

    @Bean
    public Queue supportRepliesQueue() {
        return new Queue(REPLIES_QUEUE, true);
    }

    @Bean
    public Queue supportChatCommandsQueue() {
        return new Queue(CHAT_COMMANDS_QUEUE, true);
    }

    @Bean
    public Queue supportChatEventsQueue() {
        return new Queue(CHAT_EVENTS_QUEUE, true);
    }

    @Bean
    public Jackson2JsonMessageConverter supportMessageConverter(ObjectMapper objectMapper) {
        return new Jackson2JsonMessageConverter(objectMapper);
    }

}
