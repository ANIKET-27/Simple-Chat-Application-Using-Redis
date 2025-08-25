package com.example.chatapp.message_service.controller;

import com.example.chatapp.message_service.dto.*;
import com.example.chatapp.message_service.service.MessageService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chatapp/messages")
public class MessageController {
    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    @PostMapping
    public ResponseEntity<GenericResponse> sendMessage(@RequestBody SendMessageRequest request) {
        messageService.sendMessage(request);
        return ResponseEntity.ok(new GenericResponse("success", "Message sent and event published."));
    }

    @GetMapping("/{roomId}")
    public ResponseEntity<ChatHistoryResponse> getMessages(@PathVariable String roomId, @RequestParam(defaultValue = "50") int limit) {
        return ResponseEntity.ok(messageService.getHistory(roomId, limit));
    }
}