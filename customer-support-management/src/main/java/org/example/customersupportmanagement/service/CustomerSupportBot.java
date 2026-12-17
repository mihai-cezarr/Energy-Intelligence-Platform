package org.example.customersupportmanagement.service;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.regex.Pattern;

@Service
public class CustomerSupportBot {

    // integrate the AI model response when no matching happens for the rule-based bot responses
    private final AISupport geminiModel;

    public CustomerSupportBot(AISupport geminiModel) {
        this.geminiModel = geminiModel;
    }

    private static final String NO_MATCH_RESPONSE =
            "I couldn't match your question :( Try asking about your devices, "
                    + "consumption chart, or overconsumption alerts !";

    private static final List<Rule> RULES = List.of(
            new Rule("forgot (?:my)?password|reset (?:my)?password",
                    "Contact your administrator for help recovering access to your account."),
            new Rule("assign a device|assign devices|missing device|device missing",
                    "Ask an administrator to check whether the device is assigned to your account."),
            new Rule("rename a device|change device name",
                    "An administrator can edit the device name in Device Management."),
            new Rule("max consumption|consumption limit|hourly limit",
                    "The maximum consumption is the device's hourly energy limit in kWh. "
                            + "An administrator configures it in Device Management."),
            new Rule("overconsumption|alert|alerts",
                    "You receive an alert when one of your devices first exceeds "
                            + "its configured limit in an hourly bucket."),
            new Rule("previous readings|historical readings|history|past consumption",
                    "Open View energy consumption and select the date you want to inspect."),
            new Rule("consumption chart|energy chart|view energy consumption",
                    "Open My Devices and select View energy consumption."),
            new Rule("kwh|kilowatt hour|kilowatt-hour",
                    "A kilowatt-hour is a unit of energy. A 1 kW device running for one hour uses 1 kWh :)"),
            new Rule("my devices|assigned devices",
                    "The My Devices page lists the devices assigned to your account."),
            new Rule("log out|logout|sign out",
                    "Select Logout in the top-right corner of the dashboard.")
    );

    public String answer(String question) {
        if (question == null || question.isBlank()) {
            return "Please enter a question !";
        }

        for (Rule rule : RULES) {
            if (rule.pattern().matcher(question).find()) {
                return rule.reply();
            }
        }

        // if no match => we try to send the question to the AI model => worst scenario, we return the
        // initial NO_MATCH_RESPONSE
        return geminiModel.answer(question).orElse(NO_MATCH_RESPONSE);
    }

    private record Rule(Pattern pattern, String reply) {
        private Rule(String phrases, String reply) {
            this(Pattern.compile("\\b(?:" + phrases + ")\\b",
                    Pattern.CASE_INSENSITIVE), reply);
        }
    }

}
