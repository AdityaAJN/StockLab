
package com.stocklab.auth.controller;

import com.stocklab.auth.service.EmailService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/test")
public class EmailTestController {

    private final EmailService emailService;

    public EmailTestController(EmailService emailService) {
        this.emailService = emailService;
    }

    @PostMapping("/send-email")
    public String sendTestEmail(@RequestParam String email) {

        emailService.sendOtpEmail(email, "123456");

        return "Test email sent successfully!";
    }
}

