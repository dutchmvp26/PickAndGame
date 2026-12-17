package org.example.pngbackend.service;

import org.example.pngbackend.dto.ChatMessageResponse;
import org.example.pngbackend.entity.ChatMessage;
import org.example.pngbackend.entity.Participant;
import org.example.pngbackend.entity.Room;
import org.example.pngbackend.entity.User;
import org.example.pngbackend.repository.JpaChatMessageRepository;
import org.example.pngbackend.repository.JpaParticipantRepository;
import org.example.pngbackend.repository.JpaRoomRepository;
import org.example.pngbackend.repository.JpaUserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ChatService {

    private final JpaChatMessageRepository chatMessageRepository;
    private final JpaParticipantRepository participantRepository;
    private final JpaRoomRepository roomRepository;
    private final JpaUserRepository userRepository;

    public ChatService(
            JpaChatMessageRepository chatMessageRepository,
            JpaParticipantRepository participantRepository,
            JpaRoomRepository roomRepository,
            JpaUserRepository userRepository
    ) {
        this.chatMessageRepository = chatMessageRepository;
        this.participantRepository = participantRepository;
        this.roomRepository = roomRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public ChatMessageResponse sendMessage(
            String roomCode,
            String username,
            String content
    ) {
        Room room = roomRepository.findByRoomCode(roomCode)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Room not found."
                ));

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "User not found."
                ));

        Participant participant = participantRepository
                .findByRoom_IdAndUser_Id(room.getId(), user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "You are not a participant in this room."
                ));

        ChatMessage message = new ChatMessage();
        message.setRoom(room);
        message.setParticipant(participant);
        message.setContent(content);
        message.setCreatedAt(LocalDateTime.now());

        ChatMessage saved = chatMessageRepository.save(message);

        return new ChatMessageResponse(
                saved.getId(),
                room.getRoomCode(),
                participant.getName(),
                saved.getContent(),
                saved.getCreatedAt()
        );
    }

    @Transactional(readOnly = true)
    public List<ChatMessageResponse> getChatHistory(
            String roomCode,
            String username
    ) {
        Room room = roomRepository.findByRoomCode(roomCode)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Room not found."
                ));

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "User not found."
                ));

        Participant participant = participantRepository
                .findByRoom_IdAndUser_Id(room.getId(), user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "You are not a participant in this room."
                ));

        return chatMessageRepository
                .findByRoom_IdOrderByCreatedAtAsc(room.getId())
                .stream()
                .map(message -> new ChatMessageResponse(
                        message.getId(),
                        room.getRoomCode(),
                        message.getParticipant().getName(),
                        message.getContent(),
                        message.getCreatedAt()
                ))
                .toList();
    }
}
