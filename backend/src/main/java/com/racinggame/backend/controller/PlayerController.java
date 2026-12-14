package com.racinggame.backend.controller;

import com.racinggame.backend.entity.Player;
import com.racinggame.backend.repository.PlayerRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/players")
@CrossOrigin(origins = "http://localhost:5173")
public class PlayerController {

    private final PlayerRepository playerRepository;

    public PlayerController(PlayerRepository playerRepository) {
        this.playerRepository = playerRepository;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Player createPlayer(@RequestBody Player player) {
        if (player.getUsername() == null || player.getUsername().isBlank()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Username is required"
            );
        }

        if (playerRepository.existsByUsername(player.getUsername())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Username already exists"
            );
        }

        return playerRepository.save(player);
    }

    @GetMapping
    public List<Player> getAllPlayers() {
        return playerRepository.findAll();
    }

    @GetMapping("/{id}")
    public Player getPlayerById(@PathVariable Long id) {
        return playerRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Player not found"
            ));
    }
}
