package com.campusconnect.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;
    private final boolean mailEnabled;
    private final String fromAddress;

    public EmailService(
            @Autowired(required = false) JavaMailSender mailSender,
            @Value("${campusconnect.mail.enabled:false}") boolean mailEnabled,
            @Value("${campusconnect.mail.from:noreply@campusconnect.edu}") String fromAddress) {
        this.mailSender = mailSender;
        this.mailEnabled = mailEnabled;
        this.fromAddress = fromAddress;
    }

    @Async
    public void sendRegistrationConfirmation(String to, String studentName, String eventTitle, String registrationCode, String venue, String dateTime) {
        if (!mailEnabled || mailSender == null) {
            log.debug("Email disabled. Skipping registration email to {} for {}", to, eventTitle);
            return;
        }
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setFrom(fromAddress);
            msg.setTo(to);
            msg.setSubject("CampusConnect Ticket Confirmed: " + eventTitle);
            msg.setText(String.format(
                    "Hi %s,\n\nYour registration for \"%s\" is confirmed!\n\nRegistration Code: %s\nDate & Time: %s\nVenue: %s\n\nPlease show your QR ticket at the event entrance.\n\nRegards,\nCampusConnect Team",
                    studentName, eventTitle, registrationCode, dateTime, venue));
            mailSender.send(msg);
        } catch (Exception ex) {
            log.warn("Failed to send confirmation email to {}: {}", to, ex.getMessage());
        }
    }
}
