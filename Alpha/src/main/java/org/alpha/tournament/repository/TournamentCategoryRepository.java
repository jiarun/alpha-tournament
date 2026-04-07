package org.alpha.tournament.repository;

import org.alpha.tournament.entity.TournamentCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TournamentCategoryRepository extends JpaRepository<TournamentCategory, Long> {
    List<TournamentCategory> findByTournament_Id(Long tournamentId);
}
