package com.example.chatapp.message_service.repository;

import com.example.chatapp.message_service.dto.MessageDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.stream.Collectors;

@Repository
public class MessageRepository {
    private static final String ROOM_MESSAGES_KEY_PREFIX = "room:%s:messages";
    private final RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    public MessageRepository(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void saveMessage(MessageDto message) {
        String key = String.format(ROOM_MESSAGES_KEY_PREFIX, message.roomId());
        redisTemplate.opsForList().leftPush(key, message);
    }

    public List<MessageDto> getMessages(String roomId, int limit) {
        String key = String.format(ROOM_MESSAGES_KEY_PREFIX, roomId);
        List<Object> items = redisTemplate.opsForList().range(key, 0, limit - 1);
        if (items == null) return List.of();

        return items.stream()
                .map(item -> objectMapper.convertValue(item, MessageDto.class))
                .toList();
    }
}
