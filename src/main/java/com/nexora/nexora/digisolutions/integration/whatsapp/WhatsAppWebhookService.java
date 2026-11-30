package com.nexora.nexora.digisolutions.integration.whatsapp;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nexora.nexora.digisolutions.dto.EnquiryRequest;
import com.nexora.nexora.digisolutions.entity.WhatsAppMessage;
import com.nexora.nexora.digisolutions.repository.WhatsAppMessageRepository;
import com.nexora.nexora.digisolutions.service.EnquiryService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
public class WhatsAppWebhookService {
    private final WhatsAppMessageRepository messageRepository;
    private final EnquiryService enquiryService;
    @Value("${nexora.whatsapp.access-token:}") private String accessToken;
    @Value("${nexora.whatsapp.phone-number-id:}") private String phoneNumberId;
    @Value("${nexora.whatsapp.api-version:v22.0}") private String apiVersion;

    public WhatsAppWebhookService(WhatsAppMessageRepository messageRepository, EnquiryService enquiryService,
                                  ObjectMapper objectMapper) {
        this.messageRepository = messageRepository;
        this.enquiryService = enquiryService;
    }

    public void process(JsonNode payload) {
        try {
            JsonNode entries = payload.path("entry");
            for (JsonNode entry : entries) {
                for (JsonNode change : entry.path("changes")) {
                    JsonNode value = change.path("value");
                    JsonNode messages = value.path("messages");
                    for (JsonNode message : messages) {
                        JsonNode text = message.path("text");
                        if (!text.isMissingNode() && text.path("body").isTextual()) {
                            String from = message.path("from").asText();
                            String body = text.path("body").asText();
                            String id = message.path("id").asText();
                            WhatsAppMessage stored = new WhatsAppMessage();
                            stored.setPhoneNumber(from); stored.setMessage(body); stored.setWhatsappMessageId(id);
                            messageRepository.save(stored);
                            EnquiryRequest request = new EnquiryRequest();
                            request.setFullName("WhatsApp Lead");
                            request.setPhoneNumber(from);
                            request.setEmailAddress("not-provided@whatsapp.local");
                            request.setServiceRequired("WhatsApp Enquiry");
                            request.setMessage(body);
                            enquiryService.create(request, "WHATSAPP");
                            sendWelcome(from);
                        }
                    }
                }
            }
        } catch (Exception ex) {
            throw new IllegalArgumentException("Invalid WhatsApp webhook payload", ex);
        }
    }

    public void sendWelcome(String to) {
        if (accessToken.isBlank() || phoneNumberId.isBlank()) return;
        String url = "https://graph.facebook.com/" + apiVersion + "/" + phoneNumberId + "/messages";
        Map<String, Object> body = Map.of(
                "messaging_product", "whatsapp",
                "to", to,
                "type", "text",
                "text", Map.of("body", "Hello! Welcome to Nexora DigiSolutions Private Limited.\n\nThank you for contacting us!\n\nWe provide:\n- Website Development\n- Digital Marketing\n- SEO\n- Social Media Marketing\n- Google Ads\n- Facebook and Instagram Ads\nPlease share your name and service requirement. Our team will contact you shortly."));
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);
        headers.setContentType(MediaType.APPLICATION_JSON);
        new RestTemplate().postForEntity(url, new HttpEntity<>(body, headers), String.class);
    }
}
