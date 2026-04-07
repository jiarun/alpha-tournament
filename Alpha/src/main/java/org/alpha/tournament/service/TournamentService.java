package org.alpha.tournament.service;

import lombok.RequiredArgsConstructor;
import org.alpha.tournament.dto.TournamentDto;
import org.alpha.tournament.entity.Tournament;
import org.alpha.tournament.entity.TournamentCategory;
import org.alpha.tournament.repository.TournamentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TournamentService {

    private final TournamentRepository tournamentRepository;

    @Transactional
    public TournamentDto.TournamentResponse create(TournamentDto.CreateRequest request) {
        Tournament tournament = new Tournament();
        tournament.setName(request.getName());
        tournament.setVenue(request.getVenue());
        tournament.setStartDate(request.getStartDate());
        tournament.setEndDate(request.getEndDate());

        request.getCategories().forEach(cat -> {
            TournamentCategory tc = new TournamentCategory();
            tc.setCategory(cat.getCategory());
            tc.setMaxPlayers(cat.getMaxPlayers());
            tc.setTournament(tournament);
            tournament.getCategories().add(tc);
        });

        return toResponse(tournamentRepository.save(tournament));
    }

    public List<TournamentDto.TournamentResponse> getAll() {
        return tournamentRepository.findAll().stream().map(this::toResponse).toList();
    }

    public TournamentDto.TournamentResponse getById(Long id) {
        return toResponse(findOrThrow(id));
    }

    @Transactional
    public TournamentDto.TournamentResponse updateStatus(Long id, String status) {
        Tournament tournament = findOrThrow(id);
        tournament.setStatus(Tournament.Status.valueOf(status.toUpperCase()));
        return toResponse(tournamentRepository.save(tournament));
    }

    private Tournament findOrThrow(Long id) {
        return tournamentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tournament not found: " + id));
    }

    private TournamentDto.TournamentResponse toResponse(Tournament t) {
        TournamentDto.TournamentResponse res = new TournamentDto.TournamentResponse();
        res.setId(t.getId());
        res.setName(t.getName());
        res.setVenue(t.getVenue());
        res.setStartDate(t.getStartDate());
        res.setEndDate(t.getEndDate());
        res.setStatus(t.getStatus().name());
        res.setCategories(t.getCategories().stream().map(tc -> {
            TournamentDto.CategoryResponse cr = new TournamentDto.CategoryResponse();
            cr.setId(tc.getId());
            cr.setCategory(tc.getCategory().name());
            cr.setMaxPlayers(tc.getMaxPlayers());
            return cr;
        }).toList());
        return res;
    }
}
