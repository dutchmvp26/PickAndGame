package org.example.pngbackend.controller;

import org.example.pngbackend.dto.ChatMessageRequest;
import org.example.pngbackend.dto.ChatMessageResponse;
import org.example.pngbackend.service.ChatService;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

import jakarta.validation.Valid;

@Controller
@Validated
public class ChatController {

    private final ChatService chatService;
    private final SimpMessagingTemplate messagingTemplate;

    public ChatController(
            ChatService chatService,
            SimpMessagingTemplate messagingTemplate
    ) {
        this.chatService = chatService;
        this.messagingTemplate = messagingTemplate;
    }

    @GetMapping("/api/chat/history")
    public ResponseEntity<List<ChatMessageResponse>> getChatHistory(
            @RequestParam String roomCode,
            Authentication authentication
    ) {
        List<ChatMessageResponse> messages = chatService.getChatHistory(
                roomCode.trim().toUpperCase(),
                authentication.getName()
        );

        return ResponseEntity.ok(messages);
    }

    @MessageMapping("/chat.send")
    public void sendMessage(
            @Valid @Payload ChatMessageRequest request,
            Authentication authentication
    ) {
        ChatMessageResponse response = chatService.sendMessage(
                request.getRoomCode().trim().toUpperCase(),
                authentication.getName(),
                request.getContent().trim()
        );

        messagingTemplate.convertAndSend(
                "/topic/rooms/" + response.getRoomCode(),
                response
        );
    }
}
