package org.alpha.knockout.repository;

import org.alpha.knockout.entity.KnockoutMatch;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface KnockoutMatchRepository extends JpaRepository<KnockoutMatch, Long> {
    List<KnockoutMatch> findByBracket_IdOrderByRoundDescPositionAsc(Long bracketId);
    List<KnockoutMatch> findByBracket_IdAndRound(Long bracketId, int round);
    Optional<KnockoutMatch> findByBracket_IdAndRoundAndPosition(Long bracketId, int round, int position);
    List<KnockoutMatch> findByBracket_IdAndThirdPlace(Long bracketId, boolean thirdPlace);
}
