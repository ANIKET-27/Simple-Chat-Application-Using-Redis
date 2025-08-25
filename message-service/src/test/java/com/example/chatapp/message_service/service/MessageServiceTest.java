package com.example.chatapp.message_service.service;

import com.example.chatapp.message_service.dto.MessageDto;
import com.example.chatapp.message_service.dto.SendMessageRequest;
import com.example.chatapp.message_service.repository.MessageRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class MessageServiceTest {

    @Mock
    private MessageRepository messageRepository;

    @Mock
    private MessageEventPublisher eventPublisher;

    @InjectMocks
    private MessageService messageService;

    @Test
    void sendMessage_shouldSaveMessageAndPublishEvent() {
        SendMessageRequest request = new SendMessageRequest("general", "user1", "Hello!");
        ArgumentCaptor<MessageDto> messageDtoCaptor = ArgumentCaptor.forClass(MessageDto.class);

        messageService.sendMessage(request);

        verify(messageRepository, times(1)).saveMessage(messageDtoCaptor.capture());

        verify(eventPublisher, times(1)).publish(messageDtoCaptor.capture());

        MessageDto capturedMessage = messageDtoCaptor.getValue();
        assertThat(capturedMessage.roomId()).isEqualTo("general");
        assertThat(capturedMessage.participant()).isEqualTo("user1");
        assertThat(capturedMessage.message()).isEqualTo("Hello!");
        assertThat(capturedMessage.timestamp()).isNotNull();
    }
}