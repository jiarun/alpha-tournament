package org.alpha.match.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.alpha.match.dto.MatchDto;
import org.alpha.match.service.MatchService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/matches")
@RequiredArgsConstructor
public class MatchController {

    private final MatchService matchService;

    @PostMapping("/generate/{tournamentCategoryId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<MatchDto.MatchResponse>> generate(@PathVariable Long tournamentCategoryId) {
        return ResponseEntity.ok(matchService.generateMatches(tournamentCategoryId));
    }

    @GetMapping("/category/{tournamentCategoryId}")
    public ResponseEntity<List<MatchDto.MatchResponse>> getByCategory(@PathVariable Long tournamentCategoryId) {
        return ResponseEntity.ok(matchService.getByCategory(tournamentCategoryId));
    }

    @GetMapping("/tournament/{tournamentId}")
    public ResponseEntity<List<MatchDto.MatchResponse>> getByTournament(@PathVariable Long tournamentId) {
        return ResponseEntity.ok(matchService.getByTournament(tournamentId));
    }

    @PatchMapping("/{matchId}/court")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<MatchDto.MatchResponse> overrideCourt(
            @PathVariable Long matchId,
            @Valid @RequestBody MatchDto.OverrideCourtRequest request) {
        return ResponseEntity.ok(matchService.overrideCourt(matchId, request));
    }

    @PatchMapping("/{matchId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<MatchDto.MatchResponse> updateStatus(
            @PathVariable Long matchId,
            @Valid @RequestBody MatchDto.UpdateStatusRequest request) {
        return ResponseEntity.ok(matchService.updateStatus(matchId, request));
    }
}
