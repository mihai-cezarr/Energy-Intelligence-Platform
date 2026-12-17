package org.example.websocketmanagement.controller;


import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessageType;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.user.SimpUserRegistry;
import org.springframework.stereotype.Controller;

import java.io.IOException;
import java.security.Principal;
import java.util.UUID;

@Controller
public class SupportMessageController {

    private final RabbitTemplate rabbitTemplate;
    private final SimpMessagingTemplate messagingTemplate;
    private final SimpUserRegistry userRegistry;

    public SupportMessageController(RabbitTemplate rabbitTemplate, ObjectMapper objectMapper, SimpMessagingTemplate messagingTemplate, SimpUserRegistry userRegistry) {
        this.rabbitTemplate = rabbitTemplate;
        this.messagingTemplate = messagingTemplate;
        this.userRegistry = userRegistry;
    }

    @MessageMapping("/support/question")
    public void askQuestion(BrowserQuestion message, Principal principal, @Header("simpSessionId") String sessionId) {
        var question = new SupportQuestion(
                UUID.randomUUID(),
                UUID.fromString(principal.getName()),
                sessionId,
                message.question()
        );
        rabbitTemplate.convertAndSend("support.questions", question);
    }

    @RabbitListener(queues = "support.replies")
    public void deliverReply(SupportReply reply) {
        if (reply == null || reply.requestId() == null || reply.userId() == null ||
                reply.sessionId() == null || reply.sessionId().isBlank() || reply.reply() == null) {
            throw new AmqpRejectAndDontRequeueException("Missing support reply fields !");
        }

        var user = userRegistry.getUser(reply.userId().toString());
        if (user == null || user.getSession(reply.sessionId()) == null) {
            return;
        }

        var headers = SimpMessageHeaderAccessor.create(SimpMessageType.MESSAGE);
        headers.setSessionId(reply.sessionId());
        headers.setLeaveMutable(true);

        messagingTemplate.convertAndSendToUser(
                reply.sessionId(),
                "/queue/customer-support-replies",
                new BrowserReply(reply.requestId(), reply.reply()),
                headers.getMessageHeaders()
        );
    }

    private record BrowserQuestion(String question) {
    }

    private record BrowserReply(UUID requestId, String reply) {
    }

    private record SupportQuestion(UUID requestId, UUID userId, String sessionId, String question) {
    }

    private record SupportReply(UUID requestId, UUID userId, String sessionId, String reply) {
    }

}
