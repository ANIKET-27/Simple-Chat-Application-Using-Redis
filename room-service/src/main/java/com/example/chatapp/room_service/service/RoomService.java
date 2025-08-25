package com.example.chatapp.room_service.service;

import com.example.chatapp.room_service.exception.DuplicateRoomException;
import com.example.chatapp.room_service.exception.RoomNotFoundException;
import com.example.chatapp.room_service.repository.RoomRepository;
import org.springframework.stereotype.Service;

@Service
public class RoomService {
    private final RoomRepository roomRepository;

    public RoomService(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    public void createRoom(String roomName) {
        if (roomRepository.roomExists(roomName)) {
            throw new DuplicateRoomException("Chat room '" + roomName + "' already exists.");
        }
        roomRepository.createRoom(roomName);
    }

    public void joinRoom(String roomName, String participant) {
        if (!roomRepository.roomExists(roomName)) {
            throw new RoomNotFoundException("Chat room '" + roomName + "' not found.");
        }
        roomRepository.addParticipant(roomName, participant);
    }

    public boolean doesRoomExist(String roomName) {
        return roomRepository.roomExists(roomName);
    }
}