package org.example.customersupportmanagement.controller;

import org.example.customersupportmanagement.service.CustomerSupportBot;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/support")
public class CustomerSupportController {

    private final CustomerSupportBot customerSupportBot;

    public CustomerSupportController(CustomerSupportBot customerSupportBot) {
        this.customerSupportBot = customerSupportBot;
    }

    public record SupportQuestion(String question) {
    }

    public record SupportReply(String reply) {
    }

    @PostMapping("/questions")
    public SupportReply answerQuestions(@RequestBody SupportQuestion request) {
        return new SupportReply(customerSupportBot.answer(request.question));
    }
}
