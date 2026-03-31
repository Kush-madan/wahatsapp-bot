package com.whatsapp.whatsapp_bot.dto;

import java.time.Instant;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WhatsappMessageRequest {

    @NotBlank(message = "Sender phone number is required")
    private String from;

    @NotBlank(message = "Message content is required")
    private String message;

    @NotNull(message = "Timestamp is required")
    private Instant timestamp;
}
