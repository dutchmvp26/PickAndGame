package org.example.pngbackend.repository;

import org.example.pngbackend.entity.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JpaChatMessageRepository
        extends JpaRepository<ChatMessage, Long> {

    List<ChatMessage> findByRoom_IdOrderByCreatedAtAsc(Long roomId);
}
