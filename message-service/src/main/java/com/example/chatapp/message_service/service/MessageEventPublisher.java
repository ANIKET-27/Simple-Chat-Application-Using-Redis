package com.example.chatapp.message_service.service;

import com.example.chatapp.message_service.dto.MessageDto;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class MessageEventPublisher {
    // A single, central channel for all new message events across the system.
    public static final String NEW_MESSAGE_CHANNEL = "chat-messages";
    private final RedisTemplate<String, Object> redisTemplate;

    public MessageEventPublisher(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Async
    public void publish(MessageDto message) {
        // Publishes the message object to the central channel.
        redisTemplate.convertAndSend(NEW_MESSAGE_CHANNEL, message);
    }
}