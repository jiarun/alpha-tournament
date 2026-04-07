package org.alpha.scoring.repository;

import org.alpha.scoring.entity.ScoringConfig;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ScoringConfigRepository extends JpaRepository<ScoringConfig, Long> {
    Optional<ScoringConfig> findByTournamentCategory_Id(Long tournamentCategoryId);
}
