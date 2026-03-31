package com.whatsapp.whatsapp_bot.dto;

import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatbotResponse {

    private String from;
    private String to;
    private String message;
    private Instant timestamp;
    private String originalMessage;
}
