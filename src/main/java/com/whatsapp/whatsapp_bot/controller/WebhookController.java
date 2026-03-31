package com.whatsapp.whatsapp_bot.controller;

import java.time.Instant;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.whatsapp.whatsapp_bot.dto.ChatbotResponse;
import com.whatsapp.whatsapp_bot.dto.WhatsappMessageRequest;
import com.whatsapp.whatsapp_bot.service.ChatbotService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/webhook")
@RequiredArgsConstructor
@Validated
public class WebhookController {

    private final ChatbotService chatbotService;

    @PostMapping
    public ResponseEntity<ChatbotResponse> receiveMessage(@Valid @RequestBody WhatsappMessageRequest request) {
        ChatbotResponse response = chatbotService.processIncomingMessage(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "ok",
                "endpoint", "/webhook",
                "timestamp", Instant.now().toString()));
    }
}
