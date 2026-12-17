package org.example.websocketmanagement.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.websocketmanagement.dto.OverConsumptionAlert;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
public class OverConsumptionAlertListener {

    private final ObjectMapper objectMapper;
    private final SimpMessagingTemplate messagingTemplate;

    public OverConsumptionAlertListener(ObjectMapper objectMapper, SimpMessagingTemplate messagingTemplate) {
        this.objectMapper = objectMapper;
        this.messagingTemplate = messagingTemplate;
    }

    @RabbitListener(queues = "alerts.overconsumption")
    public void forwardAlert(OverConsumptionAlert alert) {
        if (alert == null || alert.userId() == null) {
            throw new AmqpRejectAndDontRequeueException("Alert is missing the userId !");
        }

        messagingTemplate.convertAndSendToUser(alert.userId().toString(), "/queue/alerts", alert);
    }
}
