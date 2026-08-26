package com.example.constructionsite;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

/**
 * Sends the contact form as an email. The recipient address comes from
 * application.properties ("contact.recipient-email") - that single
 * property is the "routing": change it there to redirect where every
 * submission goes, no code changes needed.
 */
@Service
public class MailService {

    private final JavaMailSender mailSender;

    @Value("info@izzygradnja.com")
    private String recipientEmail;

    public MailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendContactMessage(String senderName, String senderEmail, String message,
                                    List<UploadedAttachment> attachments) throws MessagingException {

        MimeMessage mimeMessage = mailSender.createMimeMessage();
        // "true" enables multipart mode, required for attachments
        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true);

        helper.setTo(recipientEmail);
        helper.setSubject("New contact form message from " + senderName);
        helper.setText("From: " + senderName + " <" + senderEmail + ">\n\n" + message);
        helper.setReplyTo(senderEmail); // lets you hit "Reply" and answer the customer directly

        for (UploadedAttachment attachment : attachments) {
            helper.addAttachment(
                    attachment.fileName(),
                    new ByteArrayResource(attachment.data()),
                    attachment.mimeType());
        }

        mailSender.send(mimeMessage);
    }

    /** One uploaded picture, held in memory until the email is sent. */
    public record UploadedAttachment(String fileName, String mimeType, byte[] data) {}
}