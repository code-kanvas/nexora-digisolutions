package com.nexora.nexora.digisolutions.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.nexora.nexora.digisolutions.integration.whatsapp.WhatsAppWebhookService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/whatsapp")
public class WhatsAppController {
    private final WhatsAppWebhookService service;
    @Value("${nexora.whatsapp.verify-token}")
    private String verifyToken;

    public WhatsAppController(WhatsAppWebhookService service) { this.service = service; }

    @GetMapping("/webhook")
    public ResponseEntity<?> verify(@RequestParam("hub.mode") String mode,
                                    @RequestParam("hub.verify_token") String token,
                                    @RequestParam("hub.challenge") String challenge) {
        if ("subscribe".equals(mode) && verifyToken.equals(token)) return ResponseEntity.ok(challenge);
        return ResponseEntity.status(403).body("Verification failed");
    }

    @PostMapping("/webhook")
    public ResponseEntity<String> incoming(@RequestBody JsonNode payload) {
        service.process(payload);
        return ResponseEntity.ok("EVENT_RECEIVED");
    }
}
