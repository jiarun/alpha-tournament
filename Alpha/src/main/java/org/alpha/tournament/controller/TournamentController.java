package org.alpha.tournament.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.alpha.tournament.dto.TournamentDto;
import org.alpha.tournament.service.TournamentService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tournaments")
@RequiredArgsConstructor
public class TournamentController {

    private final TournamentService tournamentService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TournamentDto.TournamentResponse> create(@Valid @RequestBody TournamentDto.CreateRequest request) {
        return ResponseEntity.ok(tournamentService.create(request));
    }

    @GetMapping
    public ResponseEntity<List<TournamentDto.TournamentResponse>> getAll() {
        return ResponseEntity.ok(tournamentService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TournamentDto.TournamentResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(tournamentService.getById(id));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TournamentDto.TournamentResponse> updateStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        return ResponseEntity.ok(tournamentService.updateStatus(id, status));
    }
}
