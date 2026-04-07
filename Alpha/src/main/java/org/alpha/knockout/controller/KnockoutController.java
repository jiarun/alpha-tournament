package org.alpha.knockout.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.alpha.knockout.dto.KnockoutDto;
import org.alpha.knockout.service.KnockoutService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/knockout")
@RequiredArgsConstructor
public class KnockoutController {

    private final KnockoutService knockoutService;

    @PostMapping("/generate/{tournamentCategoryId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<KnockoutDto.BracketResponse> generate(
            @PathVariable Long tournamentCategoryId,
            @RequestBody(required = false) KnockoutDto.GenerateRequest request) {
        return ResponseEntity.ok(knockoutService.generate(tournamentCategoryId,
                request != null ? request : new KnockoutDto.GenerateRequest()));
    }

    @GetMapping("/category/{tournamentCategoryId}")
    public ResponseEntity<KnockoutDto.BracketResponse> getBracket(
            @PathVariable Long tournamentCategoryId) {
        return ResponseEntity.ok(knockoutService.getBracket(tournamentCategoryId));
    }

    @PostMapping("/match/{matchId}/scores")
    @PreAuthorize("hasAnyRole('ADMIN', 'SCORER')")
    public ResponseEntity<KnockoutDto.KnockoutMatchResponse> submitScores(
            @PathVariable Long matchId,
            @Valid @RequestBody KnockoutDto.SubmitScoresRequest request) {
        return ResponseEntity.ok(knockoutService.submitScores(matchId, request));
    }

    @PatchMapping("/match/{matchId}/court")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<KnockoutDto.KnockoutMatchResponse> overrideCourt(
            @PathVariable Long matchId,
            @Valid @RequestBody KnockoutDto.OverrideCourtRequest request) {
        return ResponseEntity.ok(knockoutService.overrideCourt(matchId, request));
    }

    @GetMapping("/category/{tournamentCategoryId}/podium")
    public ResponseEntity<KnockoutDto.PodiumResponse> getPodium(
            @PathVariable Long tournamentCategoryId) {
        return ResponseEntity.ok(knockoutService.getPodium(tournamentCategoryId));
    }
}
