package com.nexora.nexora.digisolutions.controller;

import com.nexora.nexora.digisolutions.dto.ChatRequest;
import com.nexora.nexora.digisolutions.dto.ChatResponse;
import com.nexora.nexora.digisolutions.service.ChatRateLimiter;
import com.nexora.nexora.digisolutions.service.OpenAiChatService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/chat")
public class ChatController {
    private final OpenAiChatService chatService;
    private final ChatRateLimiter rateLimiter;

    public ChatController(OpenAiChatService chatService, ChatRateLimiter rateLimiter) {
        this.chatService = chatService;
        this.rateLimiter = rateLimiter;
    }

    @PostMapping
    public ChatResponse respond(@Valid @RequestBody ChatRequest request, HttpServletRequest servletRequest) {
        if (!rateLimiter.tryAcquire(servletRequest.getRemoteAddr())) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Please wait before sending another message.");
        }
        return new ChatResponse(chatService.reply(request));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> invalidRequest() {
        return ResponseEntity.badRequest().body(Map.of(
                "message", "Please keep messages under 2000 characters and limit history to six turns."));
    }
}
