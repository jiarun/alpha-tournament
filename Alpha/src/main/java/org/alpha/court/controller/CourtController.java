package org.alpha.court.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.alpha.court.dto.CourtDto;
import org.alpha.court.service.CourtService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/courts")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class CourtController {

    private final CourtService courtService;

    @PostMapping
    public ResponseEntity<CourtDto.CourtResponse> createCourt(@Valid @RequestBody CourtDto.CreateRequest request) {
        return ResponseEntity.ok(courtService.createCourt(request));
    }

    @GetMapping("/tournament/{tournamentId}")
    public ResponseEntity<List<CourtDto.CourtResponse>> getByTournament(@PathVariable Long tournamentId) {
        return ResponseEntity.ok(courtService.getCourtsByTournament(tournamentId));
    }

    @PostMapping("/allocate")
    public ResponseEntity<CourtDto.AllocationResponse> allocate(@Valid @RequestBody CourtDto.AllocationRequest request) {
        return ResponseEntity.ok(courtService.allocate(request));
    }
}
