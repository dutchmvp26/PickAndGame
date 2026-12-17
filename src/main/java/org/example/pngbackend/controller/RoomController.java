package org.example.pngbackend.controller;

import org.example.pngbackend.domain.ParticipantDomain;
import org.example.pngbackend.domain.RoomDomain;
import org.example.pngbackend.dto.CreateRoomRequest;
import org.example.pngbackend.dto.JoinRoomRequest;
import org.example.pngbackend.dto.UpdateRoomRequest;
import org.example.pngbackend.service.RoomService;


import jakarta.validation.Valid;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;


@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    @PostMapping
    public ResponseEntity<RoomDomain> createRoom(
            @Valid @RequestBody CreateRoomRequest request
    ) {
        RoomDomain room = roomService.createRoom(
                request.getName(),
                request.getDescription(),
                request.getActivityType(),
                request.getIcon(),
                request.getNumberOfPlayers()
        );

        return ResponseEntity.ok(room);
    }

    @DeleteMapping("/{roomCode}")
    public ResponseEntity<Void> roomDelete(@PathVariable String roomCode) {
        roomService.deleteRoom(roomCode);

        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<List<RoomDomain>> getAllRooms() {
        List<RoomDomain> rooms = roomService.getAllRooms();
        return ResponseEntity.ok(rooms);
    }

    @GetMapping("/{roomCode}")
    public ResponseEntity<RoomDomain> getRoom(
            @PathVariable String roomCode
    ) {
        RoomDomain room = roomService.getRoom(roomCode);

        return ResponseEntity.ok(room);
    }

    @PutMapping("/{roomCode}")
    public ResponseEntity<RoomDomain> updateRoom(
            @PathVariable String roomCode,
            @Valid @RequestBody UpdateRoomRequest request
    ) {
        RoomDomain room = roomService.updateRoom(
                roomCode,
                request.getName(),
                request.getDescription(),
                request.getActivityType(),
                request.getIcon(),
                request.getNumberOfPlayers()
        );

        return ResponseEntity.ok(room);
    }


    @PostMapping("/join")
    public ResponseEntity<ParticipantDomain> joinRoom(
            @Valid @RequestBody JoinRoomRequest request,
            Authentication authentication
    ) {
        ParticipantDomain participant = roomService.joinRoom(
                request.getRoomCode(),
                request.getName(),
                authentication.getName()
        );

        return ResponseEntity.ok(participant);
    }
}