
package com.stocklab.auth.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendOtpEmail(String recipient, String otp) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(recipient);
        message.setSubject("StockLab - Email Verification OTP");

        message.setText(
            "Welcome to StockLab!\n\n" +
            "Your email verification OTP is: " + otp +
            "\n\nThis OTP is valid for 5 minutes." +
            "\n\nDo not share this OTP with anyone."
        );

        mailSender.send(message);
    }
}

