package com.racinggame.backend.controller;

import com.racinggame.backend.entity.RaceRoom;
import com.racinggame.backend.repository.RaceRoomRepository;
import org.springframework.web.bind.annotation.*;

import java.security.SecureRandom;
import java.util.List;

@RestController
@RequestMapping("/api/rooms")
@CrossOrigin(origins = "http://localhost:5173")
public class RaceRoomController {

    private final RaceRoomRepository roomRepository;
    private final SecureRandom random = new SecureRandom();
    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

    public RaceRoomController(RaceRoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    private String generateRoomCode() {
        String code;

        do {
            StringBuilder builder = new StringBuilder(6);

            for (int i = 0; i < 6; i++) {
                builder.append(CHARACTERS.charAt(random.nextInt(CHARACTERS.length())));
            }

            code = builder.toString();
        } while (roomRepository.existsByRoomCode(code));

        return code;
    }

    @PostMapping
    public RaceRoom createRoom(@RequestBody RaceRoom room) {
        room.setRoomCode(generateRoomCode());
        room.setStatus("WAITING");

        if (room.getMaxPlayers() < 2 || room.getMaxPlayers() > 4) {
            room.setMaxPlayers(4);
        }

        return roomRepository.save(room);
    }

    @GetMapping
    public List<RaceRoom> getAllRooms() {
        return roomRepository.findAll();
    }

    @GetMapping("/{roomCode}")
    public RaceRoom getRoom(@PathVariable String roomCode) {
        return roomRepository.findByRoomCode(roomCode)
                .orElseThrow(() -> new RuntimeException("Room not found"));
    }
}
