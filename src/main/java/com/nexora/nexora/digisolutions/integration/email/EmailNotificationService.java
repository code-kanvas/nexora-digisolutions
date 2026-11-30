package com.nexora.nexora.digisolutions.integration.email;

import com.nexora.nexora.digisolutions.entity.CustomerEnquiry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailNotificationService {
    private final JavaMailSender mailSender;
    private final String recipient;

    public EmailNotificationService(JavaMailSender mailSender,
                                    @Value("${nexora.email.recipient:nexoradigisolutions07@gmail.com}") String recipient) {
        this.mailSender = mailSender;
        this.recipient = recipient;
    }

    public void send(CustomerEnquiry enquiry) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(recipient);
        message.setSubject("New Nexora enquiry - " + enquiry.getCustomerName());
        message.setText("""
                New customer enquiry

                Name: %s
                Phone: %s
                Email: %s
                Service: %s
                Message: %s
                Source: %s
                Date/Time: %s
                """.formatted(enquiry.getCustomerName(), enquiry.getPhoneNumber(),
                enquiry.getEmail(), enquiry.getServiceRequired(), enquiry.getMessage(),
                enquiry.getEnquirySource(), enquiry.getCreatedAt()));
        mailSender.send(message);
    }
}
