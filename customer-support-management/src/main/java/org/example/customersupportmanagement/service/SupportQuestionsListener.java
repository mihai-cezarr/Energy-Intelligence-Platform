package org.example.customersupportmanagement.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.customersupportmanagement.config.SupportRabbitConfig;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.UUID;

@Service
public class SupportQuestionsListener {

    private final RabbitTemplate rabbitTemplate;
    private final CustomerSupportBot customerSupportBot;

    public SupportQuestionsListener(RabbitTemplate rabbitTemplate, ObjectMapper objectMapper, CustomerSupportBot customerSupportBot) {
        this.rabbitTemplate = rabbitTemplate;
        this.customerSupportBot = customerSupportBot;
    }

    @RabbitListener(queues = SupportRabbitConfig.QUESTIONS_QUEUE)
    public void answerQuestion(SupportQuestion question) {
        if (question == null || question.requestId() == null || question.userId() == null || question.sessionId() == null || question.sessionId.isBlank()) {
            throw new AmqpRejectAndDontRequeueException("Missing support routing fields !");
        }

        SupportReply reply = new SupportReply(
                question.requestId(),
                question.userId(),
                question.sessionId(),
                customerSupportBot.answer(question.question())
        );

        rabbitTemplate.convertAndSend(SupportRabbitConfig.REPLIES_QUEUE, reply);

    }

    private record SupportQuestion(UUID requestId, UUID userId, String sessionId, String question) {

    }

    private record SupportReply(UUID requestId, UUID userId, String sessionId, String reply) {

    }

}
