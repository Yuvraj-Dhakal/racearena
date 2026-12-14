package com.racinggame.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "matches")
public class Match {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "room_id")
    private RaceRoom room;

    private String winnerUsername;

    private Integer totalPlayers;

    private LocalDateTime completedAt = LocalDateTime.now();

    public Match() {}

    public Long getId() { return id; }

    public RaceRoom getRoom() { return room; }

    public void setRoom(RaceRoom room) { this.room = room; }

    public String getWinnerUsername() { return winnerUsername; }

    public void setWinnerUsername(String winnerUsername) {
        this.winnerUsername = winnerUsername;
    }

    public Integer getTotalPlayers() { return totalPlayers; }

    public void setTotalPlayers(Integer totalPlayers) {
        this.totalPlayers = totalPlayers;
    }

    public LocalDateTime getCompletedAt() { return completedAt; }
}
