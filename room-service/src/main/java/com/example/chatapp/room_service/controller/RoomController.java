package com.example.chatapp.room_service.controller;

import com.example.chatapp.room_service.dto.*;
import com.example.chatapp.room_service.service.RoomService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chatapp/chatrooms")
public class RoomController {
    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    @PostMapping
    public ResponseEntity<RoomCreationResponse> createRoom(@RequestBody CreateRoomRequest req) {
        roomService.createRoom(req.roomName());
        var response = new RoomCreationResponse("success", "Chat room '" + req.roomName() + "' created.", req.roomName());
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PostMapping("/{roomId}/join")
    public ResponseEntity<GenericResponse> joinRoom(@PathVariable String roomId, @RequestBody JoinRoomRequest req) {
        roomService.joinRoom(roomId, req.participant());
        var response = new GenericResponse("success", "User '" + req.participant() + "' joined room '" + roomId + "'.");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{roomId}/exists")
    public ResponseEntity<RoomExistsResponse> checkRoomExists(@PathVariable String roomId) {
        boolean exists = roomService.doesRoomExist(roomId);
        return ResponseEntity.ok(new RoomExistsResponse(exists));
    }
}