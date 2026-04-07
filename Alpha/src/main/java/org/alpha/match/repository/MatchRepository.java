package org.alpha.match.repository;

import org.alpha.match.entity.Match;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface MatchRepository extends JpaRepository<Match, Long> {

    List<Match> findByGroup_Id(Long groupId);

    List<Match> findByGroup_TournamentCategory_Id(Long tournamentCategoryId);

    List<Match> findByGroup_TournamentCategory_Tournament_Id(Long tournamentId);

    void deleteByGroup_TournamentCategory_Id(Long tournamentCategoryId);

    @Query("SELECT m FROM Match m WHERE m.court.id = :courtId AND m.scheduledTime BETWEEN :start AND :end")
    List<Match> findByCourtAndTimeRange(@Param("courtId") Long courtId,
                                        @Param("start") LocalDateTime start,
                                        @Param("end") LocalDateTime end);
}
