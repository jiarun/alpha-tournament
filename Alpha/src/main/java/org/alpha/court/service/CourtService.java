package org.alpha.court.service;

import lombok.RequiredArgsConstructor;
import org.alpha.court.dto.CourtDto;
import org.alpha.court.entity.CategoryCourtAllocation;
import org.alpha.court.entity.Court;
import org.alpha.court.repository.CategoryCourtAllocationRepository;
import org.alpha.court.repository.CourtRepository;
import org.alpha.tournament.entity.Tournament;
import org.alpha.tournament.entity.TournamentCategory;
import org.alpha.tournament.repository.TournamentCategoryRepository;
import org.alpha.tournament.repository.TournamentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CourtService {

    private final CourtRepository courtRepository;
    private final CategoryCourtAllocationRepository allocationRepository;
    private final TournamentRepository tournamentRepository;
    private final TournamentCategoryRepository tournamentCategoryRepository;

    @Transactional
    public CourtDto.CourtResponse createCourt(CourtDto.CreateRequest request) {
        Tournament tournament = tournamentRepository.findById(request.getTournamentId())
                .orElseThrow(() -> new IllegalArgumentException("Tournament not found: " + request.getTournamentId()));
        Court court = new Court();
        court.setName(request.getName());
        court.setTournament(tournament);
        return toCourtResponse(courtRepository.save(court));
    }

    public List<CourtDto.CourtResponse> getCourtsByTournament(Long tournamentId) {
        return courtRepository.findByTournament_Id(tournamentId).stream()
                .map(this::toCourtResponse).toList();
    }

    @Transactional
    public CourtDto.AllocationResponse allocate(CourtDto.AllocationRequest request) {
        TournamentCategory category = tournamentCategoryRepository.findById(request.getTournamentCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("Category not found: " + request.getTournamentCategoryId()));

        CategoryCourtAllocation allocation = allocationRepository
                .findByTournamentCategory_Id(request.getTournamentCategoryId())
                .orElse(new CategoryCourtAllocation());

        allocation.setTournamentCategory(category);
        allocation.setCourtsAllocated(request.getCourtsAllocated());
        allocation.setHoursPerDay(request.getHoursPerDay());
        allocation.setMatchDurationMins(request.getMatchDurationMins());

        return toAllocationResponse(allocationRepository.save(allocation));
    }

    public CategoryCourtAllocation findAllocationOrThrow(Long tournamentCategoryId) {
        return allocationRepository.findByTournamentCategory_Id(tournamentCategoryId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No court allocation found for category: " + tournamentCategoryId +
                        ". Please set up court allocation first."));
    }

    public List<Court> findCourtsByTournament(Long tournamentId) {
        return courtRepository.findByTournament_Id(tournamentId);
    }

    private CourtDto.CourtResponse toCourtResponse(Court c) {
        CourtDto.CourtResponse res = new CourtDto.CourtResponse();
        res.setId(c.getId());
        res.setName(c.getName());
        res.setTournamentId(c.getTournament().getId());
        return res;
    }

    private CourtDto.AllocationResponse toAllocationResponse(CategoryCourtAllocation a) {
        CourtDto.AllocationResponse res = new CourtDto.AllocationResponse();
        res.setId(a.getId());
        res.setTournamentCategoryId(a.getTournamentCategory().getId());
        res.setCategoryName(a.getTournamentCategory().getCategory().name());
        res.setCourtsAllocated(a.getCourtsAllocated());
        res.setHoursPerDay(a.getHoursPerDay());
        res.setMatchDurationMins(a.getMatchDurationMins());
        return res;
    }
}
