package com.racinggame.backend.controller;

import com.racinggame.backend.entity.RaceRoom;
import com.racinggame.backend.repository.RaceRoomRepository;
import com.racinggame.backend.repository.RoomPlayerRepository;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/rooms")
@CrossOrigin(origins = "http://localhost:5173")
public class RaceStartController {

    private final RaceRoomRepository roomRepository;
    private final RoomPlayerRepository roomPlayerRepository;

    public RaceStartController(
        RaceRoomRepository roomRepository,
        RoomPlayerRepository roomPlayerRepository
    ) {
        this.roomRepository = roomRepository;
        this.roomPlayerRepository = roomPlayerRepository;
    }

    @PostMapping("/{roomCode}/start")
    @Transactional
    public RaceRoom startRace(
        @PathVariable String roomCode,
        @RequestParam String username
    ) {
        RaceRoom room = roomRepository.findByRoomCode(roomCode.toUpperCase())
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Room not found"
            ));

        if (!room.getHostUsername().equals(username)) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN, "Only the host can start the race"
            );
        }

        if (!"WAITING".equals(room.getStatus())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Race cannot be started"
            );
        }

        if (roomPlayerRepository.countByRoomId(room.getId()) < 2) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "At least 2 players are required"
            );
        }

        room.setStatus("IN_PROGRESS");
        return roomRepository.save(room);
    }
}
