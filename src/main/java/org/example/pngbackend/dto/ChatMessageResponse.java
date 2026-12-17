package org.example.pngbackend.dto;

import java.time.LocalDateTime;

public class ChatMessageResponse {

    private Long id;
    private String roomCode;
    private String sender;
    private String content;
    private LocalDateTime createdAt;

    public ChatMessageResponse() {
    }

    public ChatMessageResponse(
            Long id,
            String roomCode,
            String sender,
            String content,
            LocalDateTime createdAt
    ) {
        this.id = id;
        this.roomCode = roomCode;
        this.sender = sender;
        this.content = content;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getRoomCode() {
        return roomCode;
    }

    public String getSender() {
        return sender;
    }

    public String getContent() {
        return content;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
