package org.alpha.registration.repository;

import org.alpha.registration.entity.Registration;
import org.alpha.tournament.entity.TournamentCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RegistrationRepository extends JpaRepository<Registration, Long> {
    List<Registration> findByTournamentCategory(TournamentCategory category);
    List<Registration> findByTournamentCategoryAndStatus(TournamentCategory category, Registration.Status status);
    List<Registration> findByTournamentCategory_Tournament_Id(Long tournamentId);
    boolean existsByPlayer_IdAndTournamentCategory_Id(Long playerId, Long categoryId);
    long countByTournamentCategoryAndStatus(TournamentCategory category, Registration.Status status);
}
