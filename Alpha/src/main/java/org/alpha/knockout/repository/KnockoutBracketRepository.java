package org.alpha.knockout.repository;

import org.alpha.knockout.entity.KnockoutBracket;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface KnockoutBracketRepository extends JpaRepository<KnockoutBracket, Long> {
    Optional<KnockoutBracket> findByTournamentCategory_Id(Long tournamentCategoryId);
    void deleteByTournamentCategory_Id(Long tournamentCategoryId);
}
