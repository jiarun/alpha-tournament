package org.alpha.group.repository;

import org.alpha.group.entity.Group;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GroupRepository extends JpaRepository<Group, Long> {
    List<Group> findByTournamentCategory_Id(Long tournamentCategoryId);
    void deleteByTournamentCategory_Id(Long tournamentCategoryId);
}
