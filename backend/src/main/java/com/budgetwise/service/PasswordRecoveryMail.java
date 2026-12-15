package com.budgetwise.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class PasswordRecoveryMail {
    private final JavaMailSender sender;
    private final String from;
    private final String origin;

    public PasswordRecoveryMail(JavaMailSender sender,
            @Value("${app.mail.from:no-reply@budgetwise.local}") String from,
            @Value("${app.client.origin:http://localhost:5173}") String origin) {
        this.sender = sender;
        this.from = from;
        this.origin = origin.replaceAll("/+$", "");
    }

    public void send(String email, String token) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(email);
        message.setSubject("BudgetWise password reset");
        // A fragment keeps the secret out of HTTP request URLs and referrer headers.
        message.setText("A password reset was requested for your BudgetWise account.\n\n"
            + "Open this one-time link within 15 minutes:\n" + origin + "/reset-password#token=" + token
            + "\n\nIf you did not request this, ignore this email. Never share this link.");
        sender.send(message);
    }
}
