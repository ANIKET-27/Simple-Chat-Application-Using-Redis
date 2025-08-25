package com.example.chatapp.message_service.dto;

import java.util.List;

public record ChatHistoryResponse(List<MessageDto> message) {
}
