package org.alpha.group.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.alpha.group.dto.GroupDto;
import org.alpha.group.service.GroupService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/groups")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class GroupController {

    private final GroupService groupService;

    @PostMapping("/generate/{tournamentCategoryId}")
    public ResponseEntity<List<GroupDto.GroupResponse>> generate(
            @PathVariable Long tournamentCategoryId,
            @Valid @RequestBody GroupDto.GenerateRequest request) {
        return ResponseEntity.ok(groupService.generate(tournamentCategoryId, request));
    }

    @GetMapping("/category/{tournamentCategoryId}")
    public ResponseEntity<List<GroupDto.GroupResponse>> getByCategory(
            @PathVariable Long tournamentCategoryId) {
        return ResponseEntity.ok(groupService.getByCategory(tournamentCategoryId));
    }

    @PatchMapping("/entry/{entryId}/move")
    public ResponseEntity<GroupDto.GroupResponse> moveEntry(
            @PathVariable Long entryId,
            @Valid @RequestBody GroupDto.MoveEntryRequest request) {
        return ResponseEntity.ok(groupService.moveEntry(entryId, request));
    }

    @DeleteMapping("/category/{tournamentCategoryId}")
    public ResponseEntity<Void> clearGroups(@PathVariable Long tournamentCategoryId) {
        groupService.clearGroups(tournamentCategoryId);
        return ResponseEntity.noContent().build();
    }
}
