package com.example.chatapp.message_service.service;

import com.example.chatapp.message_service.dto.*;
import com.example.chatapp.message_service.repository.MessageRepository;
import org.springframework.stereotype.Service;
import java.time.Instant;

@Service
public class MessageService {
    private final MessageRepository messageRepository;
    private final MessageEventPublisher eventPublisher;

    public MessageService(MessageRepository messageRepository, MessageEventPublisher eventPublisher) {
        this.messageRepository = messageRepository;
        this.eventPublisher = eventPublisher;
    }

    public void sendMessage(SendMessageRequest request) {
        // Create the full message object.
        MessageDto message = new MessageDto(request.roomId(), request.participant(), request.message(), Instant.now());

        // 1. Save the message to the history.
        messageRepository.saveMessage(message);

        // 2. Publish an event to notify other services.
        eventPublisher.publish(message);
    }

    public ChatHistoryResponse getHistory(String roomId, int limit) {
        return new ChatHistoryResponse(messageRepository.getMessages(roomId, limit));
    }
}