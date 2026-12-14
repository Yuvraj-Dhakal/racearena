package com.racinggame.backend.repository;

import com.racinggame.backend.entity.Match;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MatchRepository extends JpaRepository<Match, Long> {
    List<Match> findAllByOrderByCompletedAtDesc();
}
