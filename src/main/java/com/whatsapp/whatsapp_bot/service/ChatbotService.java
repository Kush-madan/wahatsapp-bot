package com.whatsapp.whatsapp_bot.service;

import java.time.Instant;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedDeque;

import org.springframework.stereotype.Service;

import com.whatsapp.whatsapp_bot.dto.ChatbotResponse;
import com.whatsapp.whatsapp_bot.dto.WhatsappMessageRequest;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class ChatbotService {

    private static final String BOT_NAME = "WhatsAppBot";
    private static final int MAX_HISTORY = 10;
    private static final String DEFAULT_REPLY = "Thanks for reaching out! A team member will respond shortly.";

    private final Deque<ChatbotResponse> interactionHistory = new ConcurrentLinkedDeque<>();

    public ChatbotResponse processIncomingMessage(WhatsappMessageRequest request) {
        log.info("Incoming message from {} at {} => {}", request.getFrom(), request.getTimestamp(), request.getMessage());

        String reply = determineReply(request.getMessage());
        ChatbotResponse response = ChatbotResponse.builder()
                .from(BOT_NAME)
                .to(request.getFrom())
                .message(reply)
                .timestamp(Instant.now())
                .originalMessage(request.getMessage())
                .build();

        log.info("Outgoing message to {} => {}", response.getTo(), response.getMessage());
        recordInteraction(response);
        return response;
    }

    public List<ChatbotResponse> getRecentInteractions() {
        return List.copyOf(interactionHistory);
    }

    private String determineReply(String message) {
        String normalized = message == null ? "" : message.trim().toLowerCase();
        return switch (normalized) {
            case "hi" -> "Hello";
            case "bye" -> "Goodbye";
            default -> DEFAULT_REPLY;
        };
    }

    private void recordInteraction(ChatbotResponse response) {
        interactionHistory.addFirst(response);
        while (interactionHistory.size() > MAX_HISTORY) {
            interactionHistory.removeLast();
        }
    }
}
