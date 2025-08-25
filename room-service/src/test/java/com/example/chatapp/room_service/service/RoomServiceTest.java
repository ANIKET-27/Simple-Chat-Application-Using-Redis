package com.example.chatapp.room_service.service;

import com.example.chatapp.room_service.exception.DuplicateRoomException;
import com.example.chatapp.room_service.exception.RoomNotFoundException;
import com.example.chatapp.room_service.repository.RoomRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

/**
 * Unit tests for the RoomService class.
 */
@ExtendWith(MockitoExtension.class)
class RoomServiceTest {

    @Mock
    private RoomRepository roomRepository;

    @InjectMocks
    private RoomService roomService;

    @Test
    void createRoom_whenRoomDoesNotExist_shouldCallRepository() {
        String roomName = "new-room";
        when(roomRepository.roomExists(roomName)).thenReturn(false);

        roomService.createRoom(roomName);

        verify(roomRepository, times(1)).createRoom(roomName);
    }

    @Test
    void createRoom_whenRoomAlreadyExists_shouldThrowDuplicateRoomException() {

        String roomName = "existing-room";
        when(roomRepository.roomExists(roomName)).thenReturn(true);

        assertThrows(DuplicateRoomException.class, () -> {
            roomService.createRoom(roomName);
        });

        verify(roomRepository, never()).createRoom(anyString());
    }

    @Test
    void joinRoom_whenRoomExists_shouldCallRepository() {
        String roomName = "general";
        String participant = "user1";
        when(roomRepository.roomExists(roomName)).thenReturn(true);

        roomService.joinRoom(roomName, participant);

        verify(roomRepository, times(1)).addParticipant(roomName, participant);
    }

    @Test
    void joinRoom_whenRoomDoesNotExist_shouldThrowRoomNotFoundException() {
        String roomName = "non-existent-room";
        String participant = "user1";
        when(roomRepository.roomExists(roomName)).thenReturn(false);

        assertThrows(RoomNotFoundException.class, () -> {
            roomService.joinRoom(roomName, participant);
        });
        verify(roomRepository, never()).addParticipant(anyString(), anyString());
    }

    @Test
    void doesRoomExist_whenRoomExists_shouldReturnTrue() {
        when(roomRepository.roomExists("existing-room")).thenReturn(true);

        boolean actual = roomService.doesRoomExist("existing-room");

        assertTrue(actual);
    }
}