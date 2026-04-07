package org.alpha.scoring.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.alpha.scoring.dto.ScoringDto;
import org.alpha.scoring.service.ScoringService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/scoring")
@RequiredArgsConstructor
public class ScoringController {

    private final ScoringService scoringService;

    @PostMapping("/config/{tournamentCategoryId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ScoringDto.ConfigResponse> saveConfig(
            @PathVariable Long tournamentCategoryId,
            @Valid @RequestBody ScoringDto.ConfigRequest request) {
        return ResponseEntity.ok(scoringService.saveConfig(tournamentCategoryId, request));
    }

    @GetMapping("/config/{tournamentCategoryId}")
    public ResponseEntity<ScoringDto.ConfigResponse> getConfig(@PathVariable Long tournamentCategoryId) {
        return ResponseEntity.ok(scoringService.getConfig(tournamentCategoryId));
    }

    @PostMapping("/match/{matchId}/games")
    @PreAuthorize("hasAnyRole('ADMIN', 'SCORER')")
    public ResponseEntity<ScoringDto.MatchScoreResponse> submitScores(
            @PathVariable Long matchId,
            @Valid @RequestBody ScoringDto.SubmitScoresRequest request) {
        return ResponseEntity.ok(scoringService.submitScores(matchId, request));
    }

    @GetMapping("/match/{matchId}")
    public ResponseEntity<ScoringDto.MatchScoreResponse> getMatchScores(@PathVariable Long matchId) {
        return ResponseEntity.ok(scoringService.getMatchScores(matchId));
    }
}
