package com.racinggame.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "room_players",
    uniqueConstraints = @UniqueConstraint(
        columnNames = {"room_id", "player_id"}
    )
)
public class RoomPlayer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "room_id")
    private RaceRoom room;

    @ManyToOne(optional = false)
    @JoinColumn(name = "player_id")
    private Player player;

    private LocalDateTime joinedAt = LocalDateTime.now();

    public RoomPlayer() {}

    public Long getId() {
        return id;
    }

    public RaceRoom getRoom() {
        return room;
    }

    public void setRoom(RaceRoom room) {
        this.room = room;
    }

    public Player getPlayer() {
        return player;
    }

    public void setPlayer(Player player) {
        this.player = player;
    }

    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }
}
