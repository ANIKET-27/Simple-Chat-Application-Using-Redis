package com.example.chatapp.room_service.repository;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;
import java.time.Instant;
import java.util.Map;

@Repository
public class RoomRepository {
    private static final String GLOBAL_ROOMS_SET_KEY = "chatrooms";
    private static final String ROOM_METADATA_KEY_PREFIX = "room:%s:metadata";
    private static final String ROOM_PARTICIPANTS_KEY_PREFIX = "room:%s:participants";

    private final RedisTemplate<String, String> redisTemplate;

    public RoomRepository(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void createRoom(String roomId) {
        redisTemplate.opsForSet().add(GLOBAL_ROOMS_SET_KEY, roomId);

        String metadataKey = String.format(ROOM_METADATA_KEY_PREFIX, roomId);
        redisTemplate.opsForHash().putAll(metadataKey, Map.of("createdAt", Instant.now().toString()));
    }

    public boolean roomExists(String roomId) {
        return Boolean.TRUE.equals(redisTemplate.opsForSet().isMember(GLOBAL_ROOMS_SET_KEY, roomId));
    }

    public void addParticipant(String roomId, String participant) {
        String key = String.format(ROOM_PARTICIPANTS_KEY_PREFIX, roomId);
        redisTemplate.opsForSet().add(key, participant);
    }
}