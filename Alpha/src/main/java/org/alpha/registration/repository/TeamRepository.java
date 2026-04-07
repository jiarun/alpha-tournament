package org.alpha.registration.repository;

import org.alpha.registration.entity.Registration;
import org.alpha.registration.entity.Team;
import org.alpha.tournament.entity.TournamentCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TeamRepository extends JpaRepository<Team, Long> {
    List<Team> findByTournamentCategory_Tournament_Id(Long tournamentId);
    long countByTournamentCategoryAndStatus(TournamentCategory category, Registration.Status status);
    boolean existsByPlayerOne_IdAndTournamentCategory_Id(Long playerId, Long categoryId);
    boolean existsByPlayerTwo_IdAndTournamentCategory_Id(Long playerId, Long categoryId);
}
