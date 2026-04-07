package org.alpha.registration.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.alpha.registration.dto.RegistrationDto;
import org.alpha.registration.service.RegistrationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/registrations")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class RegistrationController {

    private final RegistrationService registrationService;

    @PostMapping("/singles")
    public ResponseEntity<RegistrationDto.RegistrationResponse> registerSingles(
            @Valid @RequestBody RegistrationDto.SinglesRequest request) {
        return ResponseEntity.ok(registrationService.registerSingles(request));
    }

    @PostMapping("/doubles")
    public ResponseEntity<RegistrationDto.RegistrationResponse> registerDoubles(
            @Valid @RequestBody RegistrationDto.DoublesRequest request) {
        return ResponseEntity.ok(registrationService.registerDoubles(request));
    }

    @GetMapping("/tournament/{tournamentId}")
    public ResponseEntity<List<RegistrationDto.RegistrationResponse>> getByTournament(
            @PathVariable Long tournamentId) {
        return ResponseEntity.ok(registrationService.getByTournament(tournamentId));
    }

    @DeleteMapping("/singles/{id}")
    public ResponseEntity<Void> cancelSingles(@PathVariable Long id) {
        registrationService.cancelSingles(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/doubles/{id}")
    public ResponseEntity<Void> cancelDoubles(@PathVariable Long id) {
        registrationService.cancelDoubles(id);
        return ResponseEntity.noContent().build();
    }
}
