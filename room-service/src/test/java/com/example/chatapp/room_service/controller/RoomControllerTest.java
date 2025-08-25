package com.example.chatapp.room_service.controller;

import com.example.chatapp.room_service.dto.CreateRoomRequest;
import com.example.chatapp.room_service.dto.JoinRoomRequest;
import com.example.chatapp.room_service.service.RoomService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Unit tests for the RoomController class
 */
@WebMvcTest(controllers = RoomController.class,
        excludeAutoConfiguration = {RedisAutoConfiguration.class})
class RoomControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private RoomService roomService;

    @Test
    void createRoom_shouldReturnCreated() throws Exception {

        CreateRoomRequest request = new CreateRoomRequest("general");
        doNothing().when(roomService).createRoom("general");

        mockMvc.perform(post("/api/chatapp/chatrooms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.roomId").value("general"));
    }

    @Test
    void joinRoom_shouldReturnOk() throws Exception {
        JoinRoomRequest request = new JoinRoomRequest("user1");
        String roomId = "general";
        doNothing().when(roomService).joinRoom(roomId, "user1");

        mockMvc.perform(post("/api/chatapp/chatrooms/{roomId}/join", roomId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"));
    }

    @Test
    void checkRoomExists_whenRoomExists_shouldReturnTrue() throws Exception {
        String roomId = "existing-room";
        when(roomService.doesRoomExist(roomId)).thenReturn(true);

        mockMvc.perform(get("/api/chatapp/chatrooms/{roomId}/exists", roomId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.exists").value(true));
    }
}