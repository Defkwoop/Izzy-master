package com.example.constructionsite;

import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

/**
 * Sends contact-form submissions through Resend's HTTPS API.
 */
@Service
public class MailService {

    private final RestClient resendClient;
    private final String apiKey;
    private final String fromEmail;
    private final String recipientEmail;

    public MailService(
            RestClient.Builder restClientBuilder,
            @Value("${resend.api-key:}") String apiKey,
            @Value("${resend.from-email:}") String fromEmail,
            @Value("${contact.recipient-email:}") String recipientEmail
    ) {
        this.apiKey = apiKey;
        this.fromEmail = fromEmail;
        this.recipientEmail = recipientEmail;

        SimpleClientHttpRequestFactory requestFactory
                = new SimpleClientHttpRequestFactory();

        requestFactory.setConnectTimeout(5000);
        requestFactory.setReadTimeout(10000);

        this.resendClient = restClientBuilder
                .requestFactory(requestFactory)
                .baseUrl("https://api.resend.com")
                .defaultHeader(
                        HttpHeaders.AUTHORIZATION,
                        "Bearer " + apiKey
                )
                .build();
    }

    public void sendContactMessage(
            String senderName,
            String senderEmail,
            String message,
            List<UploadedAttachment> attachments
    ) {
        if (apiKey.isBlank()
                || fromEmail.isBlank()
                || recipientEmail.isBlank()) {
            throw new IllegalStateException(
                    "Contact email service is not configured."
            );
        }

        String safeName = senderName
                .replace('\r', ' ')
                .replace('\n', ' ')
                .trim();

        Map<String, Object> request = new HashMap<>();
        request.put("from", fromEmail);
        request.put("to", List.of(recipientEmail));
        request.put("reply_to", senderEmail);
        request.put(
                "subject",
                "New contact form message from " + safeName
        );
        request.put(
                "text",
                "From: "
                + safeName
                + " <"
                + senderEmail
                + ">\n\n"
                + message
        );

        if (attachments != null && !attachments.isEmpty()) {
            List<Map<String, String>> encodedAttachments
                    = attachments.stream()
                            .map(attachment -> Map.of(
                                    "filename",
                                    attachment.fileName(),
                                    "content",
                                    Base64.getEncoder().encodeToString(
                                            attachment.data()
                                    )
                            ))
                            .toList();

            request.put("attachments", encodedAttachments);
        }

        resendClient.post()
                .uri("/emails")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .toBodilessEntity();
    }

    public record UploadedAttachment(
            String fileName,
            String mimeType,
            byte[] data
            ) {

    }
}
