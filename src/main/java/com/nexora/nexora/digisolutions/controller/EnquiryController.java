package com.nexora.nexora.digisolutions.controller;

import com.nexora.nexora.digisolutions.dto.EnquiryRequest;
import com.nexora.nexora.digisolutions.entity.CustomerEnquiry;
import com.nexora.nexora.digisolutions.service.EnquiryService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/enquiries")
public class EnquiryController {
    private final EnquiryService service;
    public EnquiryController(EnquiryService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<?> submit(@Valid @RequestBody EnquiryRequest request, BindingResult errors) {
        if (errors.hasErrors()) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Please check your details."));
        }
        CustomerEnquiry saved = service.create(request, "CONTACT_FORM");
        return ResponseEntity.ok(Map.of("success", true, "message",
                "Thank you! Your enquiry has been received.", "enquiryId", saved.getId()));
    }
}
