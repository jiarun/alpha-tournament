package org.alpha.court.repository;

import org.alpha.court.entity.Court;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CourtRepository extends JpaRepository<Court, Long> {
    List<Court> findByTournament_Id(Long tournamentId);
}
