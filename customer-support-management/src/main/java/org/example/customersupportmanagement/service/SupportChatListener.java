package org.example.customersupportmanagement.service;

import org.example.customersupportmanagement.config.SupportRabbitConfig;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class SupportChatListener {

    private final RabbitTemplate rabbitTemplate;
    private final Set<UUID> clientAdminConversations = ConcurrentHashMap.newKeySet();   // set which doesn t allow duplicates

    // for the client-admin chats
    public SupportChatListener(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public record ChatCommand(UUID senderId, String senderRole, UUID clientId, String text) {
    }

    public record ChatEvent(UUID messageId, UUID clientId, UUID senderId, String senderRole, String text) {
    }

    @RabbitListener(queues = SupportRabbitConfig.CHAT_COMMANDS_QUEUE)
    public void routeConversation(ChatCommand command) {
        if (command == null || command.senderId() == null || command.text() == null || command.text().isBlank() || command.text().length() > 2000) {
            throw new AmqpRejectAndDontRequeueException("Invalid chat message !");
        }

        // here we set the roles of the sender and the client based on the senderRole field from the ChatCommand
        // we take the clientId from the sender or the clientId field of the command
        UUID clientId;
        if("CLIENT".equals(command.senderRole())) {
            clientId = command.senderId();
            clientAdminConversations.add(clientId);
        } else if("ADMIN".equals(command.senderRole()) && command.clientId() != null && clientAdminConversations.contains(command.clientId())) {
            clientId = command.clientId();
        } else{
            throw new AmqpRejectAndDontRequeueException("Invalid chat conversation !");
        }

        // here we are sending the chat event to the chat events queue to manage in which direction the message goes
        rabbitTemplate.convertAndSend(
                SupportRabbitConfig.CHAT_EVENTS_QUEUE,
                new ChatEvent(UUID.randomUUID(), clientId, command.senderId(), command.senderRole(), command.text().strip())
        );
    }
}
