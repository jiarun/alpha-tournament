package org.alpha.player.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.alpha.player.dto.PlayerDto;
import org.alpha.player.service.PlayerService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/players")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class PlayerController {

    private final PlayerService playerService;

    @PostMapping
    public ResponseEntity<PlayerDto.PlayerResponse> create(@Valid @RequestBody PlayerDto.CreateRequest request) {
        return ResponseEntity.ok(playerService.create(request));
    }

    @GetMapping
    public ResponseEntity<List<PlayerDto.PlayerResponse>> getAll() {
        return ResponseEntity.ok(playerService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PlayerDto.PlayerResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(playerService.getById(id));
    }
}
