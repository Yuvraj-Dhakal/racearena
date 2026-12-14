package com.racinggame.backend.controller;

import com.racinggame.backend.entity.Player;
import com.racinggame.backend.entity.RaceRoom;
import com.racinggame.backend.entity.RoomPlayer;
import com.racinggame.backend.repository.PlayerRepository;
import com.racinggame.backend.repository.RaceRoomRepository;
import com.racinggame.backend.repository.RoomPlayerRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@RestController
@RequestMapping("/api/rooms")
@CrossOrigin(origins = "http://localhost:5173")
public class RoomPlayerController {

    private final PlayerRepository playerRepository;
    private final RaceRoomRepository roomRepository;
    private final RoomPlayerRepository roomPlayerRepository;

    public RoomPlayerController(
        PlayerRepository playerRepository,
        RaceRoomRepository roomRepository,
        RoomPlayerRepository roomPlayerRepository
    ) {
        this.playerRepository = playerRepository;
        this.roomRepository = roomRepository;
        this.roomPlayerRepository = roomPlayerRepository;
    }

    @PostMapping("/{roomCode}/join/{playerId}")
    @Transactional
    public String joinRoom(
        @PathVariable String roomCode,
        @PathVariable Long playerId
    ) {
        RaceRoom room = roomRepository.findByRoomCode(roomCode.toUpperCase())
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Room not found"
            ));

        Player player = playerRepository.findById(playerId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Player not found"
            ));

        if (!"WAITING".equals(room.getStatus())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Room is not accepting players"
            );
        }

        if (roomPlayerRepository.existsByRoomIdAndPlayerId(
            room.getId(), playerId
        )) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Player already joined"
            );
        }

        if (roomPlayerRepository.countByRoomId(room.getId())
            >= room.getMaxPlayers()) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Room is full"
            );
        }

        RoomPlayer membership = new RoomPlayer();
        membership.setRoom(room);
        membership.setPlayer(player);
        roomPlayerRepository.save(membership);

        return "Player joined room successfully";
    }

    @GetMapping("/{roomCode}/players")
    public List<RoomPlayer> getRoomPlayers(@PathVariable String roomCode) {
        RaceRoom room = roomRepository.findByRoomCode(roomCode.toUpperCase())
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Room not found"
            ));

        return roomPlayerRepository.findByRoomId(room.getId());
    }
}
