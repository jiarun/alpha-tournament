package org.alpha.scoring.repository;

import org.alpha.scoring.entity.GameScore;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GameScoreRepository extends JpaRepository<GameScore, Long> {
    List<GameScore> findByMatch_IdOrderByGameNumber(Long matchId);
    void deleteByMatch_Id(Long matchId);
}
