package com.racinggame.backend.repository;

import com.racinggame.backend.entity.RaceProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface RaceProgressRepository extends JpaRepository<RaceProgress, Long> {

    List<RaceProgress> findByRoomIdOrderByDistanceTravelledDesc(Long roomId);

    Optional<RaceProgress> findByRoomIdAndPlayerId(Long roomId, Long playerId);
}
