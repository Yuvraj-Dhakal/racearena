package com.racinggame.backend.repository;

import com.racinggame.backend.entity.RoomPlayer;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RoomPlayerRepository extends JpaRepository<RoomPlayer, Long> {
    List<RoomPlayer> findByRoomId(Long roomId);
    boolean existsByRoomIdAndPlayerId(Long roomId, Long playerId);
    long countByRoomId(Long roomId);
}
