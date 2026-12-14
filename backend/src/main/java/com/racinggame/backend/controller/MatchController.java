package com.racinggame.backend.controller;

import com.racinggame.backend.entity.Match;
import com.racinggame.backend.repository.MatchRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/matches")
@CrossOrigin(origins = "http://localhost:5173")
public class MatchController {

    private final MatchRepository matchRepository;

    public MatchController(MatchRepository matchRepository) {
        this.matchRepository = matchRepository;
    }

    @GetMapping
    public List<Match> getMatchHistory() {
        return matchRepository.findAllByOrderByCompletedAtDesc();
    }
}
