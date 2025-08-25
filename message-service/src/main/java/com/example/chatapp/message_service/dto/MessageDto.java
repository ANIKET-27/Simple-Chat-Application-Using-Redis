package com.example.chatapp.message_service.dto;

import java.time.Instant;

public record MessageDto(String roomId, String participant, String message, Instant timestamp) {
}
