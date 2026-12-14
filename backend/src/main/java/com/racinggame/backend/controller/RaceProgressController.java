package com.racinggame.backend.controller;

import com.racinggame.backend.entity.*;
import com.racinggame.backend.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/races")
@CrossOrigin(origins = "http://localhost:5173")
public class RaceProgressController {

    private final RaceProgressRepository progressRepository;
    private final RaceRoomRepository roomRepository;
    private final PlayerRepository playerRepository;
    private final RoomPlayerRepository roomPlayerRepository;

    public RaceProgressController(
        RaceProgressRepository progressRepository,
        RaceRoomRepository roomRepository,
        PlayerRepository playerRepository,
        RoomPlayerRepository roomPlayerRepository
    ) {
        this.progressRepository = progressRepository;
        this.roomRepository = roomRepository;
        this.playerRepository = playerRepository;
        this.roomPlayerRepository = roomPlayerRepository;
    }

    @PostMapping("/{roomCode}/progress/{playerId}")
    @Transactional
    public RaceProgress updateProgress(
        @PathVariable String roomCode,
        @PathVariable Long playerId,
        @RequestParam Integer lap,
        @RequestParam Double distance
    ) {
        RaceRoom room = roomRepository.findByRoomCode(roomCode.toUpperCase())
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Room not found"
            ));

        Player player = playerRepository.findById(playerId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Player not found"
            ));

        if (!"IN_PROGRESS".equals(room.getStatus())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Race is not in progress"
            );
        }

        if (!roomPlayerRepository.existsByRoomIdAndPlayerId(
            room.getId(), playerId
        )) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN, "Player is not in this room"
            );
        }

        if (lap == null || lap < 0 || lap > 3 ||
            distance == null || !Double.isFinite(distance) ||
            distance < 0 || distance > 1000) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Invalid race progress"
            );
        }

        RaceProgress progress = progressRepository
            .findByRoomIdAndPlayerId(room.getId(), playerId)
            .orElseGet(() -> {
                RaceProgress newProgress = new RaceProgress();
                newProgress.setRoom(room);
                newProgress.setPlayer(player);
                return newProgress;
            });

        if (Boolean.TRUE.equals(progress.getFinished())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Player has already finished"
            );
        }

        if (lap < progress.getCurrentLap() ||
            (lap == progress.getCurrentLap() &&
             distance < progress.getDistanceTravelled())) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Progress cannot move backwards"
            );
        }

        progress.setCurrentLap(lap);
        progress.setDistanceTravelled(distance);

        if (lap == 3 && distance >= 1000) {
            progress.setFinished(true);
            progress.setFinishedAt(LocalDateTime.now());
        }

        return progressRepository.save(progress);
    }

    @GetMapping("/{roomCode}/leaderboard")
    public List<RaceProgress> getLeaderboard(
        @PathVariable String roomCode
    ) {
        RaceRoom room = roomRepository.findByRoomCode(roomCode.toUpperCase())
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Room not found"
            ));

        return progressRepository
            .findByRoomIdOrderByDistanceTravelledDesc(room.getId());
    }
}
