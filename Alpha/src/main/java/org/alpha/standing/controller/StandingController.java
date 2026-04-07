package org.alpha.standing.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.alpha.standing.dto.StandingDto;
import org.alpha.standing.service.StandingService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/standings")
@RequiredArgsConstructor
public class StandingController {

    private final StandingService standingService;

    @GetMapping("/group/{groupId}")
    public ResponseEntity<StandingDto.GroupStandingResponse> getByGroup(@PathVariable Long groupId) {
        return ResponseEntity.ok(standingService.getByGroup(groupId));
    }

    @GetMapping("/category/{tournamentCategoryId}")
    public ResponseEntity<List<StandingDto.GroupStandingResponse>> getByCategory(
            @PathVariable Long tournamentCategoryId) {
        return ResponseEntity.ok(standingService.getByCategory(tournamentCategoryId));
    }

    @PostMapping("/advance")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<StandingDto.GroupStandingResponse>> markAdvancement(
            @Valid @RequestBody StandingDto.AdvancementRequest request) {
        return ResponseEntity.ok(standingService.markAdvancement(request));
    }
}
