package com.example.chatapp.room_service.exception;

import com.example.chatapp.room_service.dto.GenericResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(DuplicateRoomException.class)
    public ResponseEntity<GenericResponse> handleDuplicateRoom(DuplicateRoomException ex) {
        return new ResponseEntity<>(
                new GenericResponse("error", ex.getMessage()),
                HttpStatus.CONFLICT
        );
    }

    @ExceptionHandler(RoomNotFoundException.class)
    public ResponseEntity<GenericResponse> handleRoomNotFound(RoomNotFoundException ex) {
        return new ResponseEntity<>(
                new GenericResponse("error", ex.getMessage()),
                HttpStatus.NOT_FOUND
        );
    }
}
