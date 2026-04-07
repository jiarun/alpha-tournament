package org.alpha.court.repository;

import org.alpha.court.entity.CategoryCourtAllocation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CategoryCourtAllocationRepository extends JpaRepository<CategoryCourtAllocation, Long> {
    Optional<CategoryCourtAllocation> findByTournamentCategory_Id(Long tournamentCategoryId);
}
