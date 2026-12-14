package com.racinggame.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "race_progress")
public class RaceProgress {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "room_id")
    private RaceRoom room;

    @ManyToOne(optional = false)
    @JoinColumn(name = "player_id")
    private Player player;

    private Integer currentLap = 0;

    private Double distanceTravelled = 0.0;

    private Boolean finished = false;

    private LocalDateTime finishedAt;

    public RaceProgress() {}

    public Long getId() { return id; }

    public RaceRoom getRoom() { return room; }

    public void setRoom(RaceRoom room) { this.room = room; }

    public Player getPlayer() { return player; }

    public void setPlayer(Player player) { this.player = player; }

    public Integer getCurrentLap() { return currentLap; }

    public void setCurrentLap(Integer currentLap) { this.currentLap = currentLap; }

    public Double getDistanceTravelled() { return distanceTravelled; }

    public void setDistanceTravelled(Double distanceTravelled) {
        this.distanceTravelled = distanceTravelled;
    }

    public Boolean getFinished() { return finished; }

    public void setFinished(Boolean finished) { this.finished = finished; }

    public LocalDateTime getFinishedAt() { return finishedAt; }

    public void setFinishedAt(LocalDateTime finishedAt) {
        this.finishedAt = finishedAt;
    }
}
