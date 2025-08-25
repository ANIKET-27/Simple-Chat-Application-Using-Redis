package com.example.chatapp.message_service.dto;

public record SendMessageRequest(String roomId, String participant, String message) {
}
