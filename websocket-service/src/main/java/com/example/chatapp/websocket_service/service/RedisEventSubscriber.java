package com.example.chatapp.websocket_service.service;

import com.example.chatapp.websocket_service.handler.ChatWebSocketHandler;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.stereotype.Service;
import java.io.IOException;

record MessageDto(String roomId, String participant, String message, java.time.Instant timestamp) {}

@Service
public class RedisEventSubscriber implements MessageListener {
    private static final Logger logger = LoggerFactory.getLogger(RedisEventSubscriber.class);
    public static final String NEW_MESSAGE_CHANNEL = "chat-messages";

    private final ChatWebSocketHandler webSocketHandler;
    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    public RedisEventSubscriber(ChatWebSocketHandler webSocketHandler) {
        this.webSocketHandler = webSocketHandler;
    }

    @Override
    public void onMessage(Message message, byte[] pattern) {
        try {
            MessageDto chatMessage = objectMapper.readValue(message.getBody(), MessageDto.class);
            logger.info("Received event for room {}: {}", chatMessage.roomId(), chatMessage.message());

            webSocketHandler.sendMessageToRoom(chatMessage.roomId(), chatMessage);
        } catch (IOException e) {
            logger.error("Could not deserialize or send message from Redis event", e);
        }
    }
}