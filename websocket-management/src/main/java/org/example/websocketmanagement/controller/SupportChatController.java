package org.example.websocketmanagement.controller;

import org.example.websocketmanagement.security.SessionUser;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.user.SimpUserRegistry;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.util.UUID;

@Controller
public class SupportChatController {

    private static final String CHAT_DESTINATION = "/queue/support-chat";

    private final RabbitTemplate rabbitTemplate;
    private final SimpMessagingTemplate messagingTemplate;
    private final SimpUserRegistry userRegistry;

    public SupportChatController(RabbitTemplate rabbitTemplate, SimpMessagingTemplate messagingTemplate, SimpUserRegistry userRegistry) {
        this.rabbitTemplate = rabbitTemplate;
        this.messagingTemplate = messagingTemplate;
        this.userRegistry = userRegistry;
    }

    @MessageMapping("/support/chat")
    public void sendMessageCommand(BrowserChatMessage request, Principal principal) {
        if (!(principal instanceof SessionUser sender)) {
            throw new IllegalArgumentException("Authenticated session required to send a message !");
        }

        // if the user who want to send the message is an ADMIN => the clientId is in the command's clientId field
        // else we take the clientId from the sender.userId()
        UUID clientId = "ADMIN".equals(sender.role()) ? request.clientId() : sender.userId();
        rabbitTemplate.convertAndSend(
                "support.chat.commands",
                new ChatCommand(sender.userId(), sender.role(), clientId, request.text())
        );

    }

    @RabbitListener(queues = "support.chat.events")
    public void deliverMessageToFrontend(ChatEvent event) {
        if (event == null || event.messageId() == null || event.clientId() == null
                || event.senderId() == null || event.text() == null
                || (!"CLIENT".equals(event.senderRole()) && !"ADMIN".equals(event.senderRole()))) {
            throw new AmqpRejectAndDontRequeueException("Invalid support chat event");
        }

        messagingTemplate.convertAndSendToUser(
                event.clientId().toString(), CHAT_DESTINATION, event
        );

        for(var user : userRegistry.getUsers()) {
            if(user.getPrincipal() instanceof SessionUser session && "ADMIN".equals(session.role())) {
                messagingTemplate.convertAndSendToUser(
                        user.getName(), CHAT_DESTINATION, event
                );  // we also send the message from the client to all the ADMIN users
            }
        }
    }

    public record BrowserChatMessage(UUID clientId, String text) {
    }

    public record ChatCommand(UUID senderId, String senderRole, UUID clientId, String text) {
    }

    public record ChatEvent(UUID messageId, UUID clientId, UUID senderId, String senderRole, String text) {
    }
}
