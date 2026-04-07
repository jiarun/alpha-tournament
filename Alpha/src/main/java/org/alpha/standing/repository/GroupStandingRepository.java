package org.alpha.standing.repository;

import org.alpha.standing.entity.GroupStanding;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface GroupStandingRepository extends JpaRepository<GroupStanding, Long> {
    List<GroupStanding> findByGroup_IdOrderByWinsDescGamesWonDesc(Long groupId);
    List<GroupStanding> findByGroup_TournamentCategory_Id(Long tournamentCategoryId);
    Optional<GroupStanding> findByGroup_IdAndPlayer_Id(Long groupId, Long playerId);
    Optional<GroupStanding> findByGroup_IdAndTeam_Id(Long groupId, Long teamId);
    void deleteByGroup_Id(Long groupId);
}
