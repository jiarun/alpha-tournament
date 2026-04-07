package org.alpha.player.service;

import lombok.RequiredArgsConstructor;
import org.alpha.player.dto.PlayerDto;
import org.alpha.player.entity.Player;
import org.alpha.player.repository.PlayerRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PlayerService {

    private final PlayerRepository playerRepository;

    public PlayerDto.PlayerResponse create(PlayerDto.CreateRequest request) {
        if (playerRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Player with email already exists: " + request.getEmail());
        }
        Player player = new Player();
        player.setFullName(request.getFullName());
        player.setDateOfBirth(request.getDateOfBirth());
        player.setGender(request.getGender());
        player.setEmail(request.getEmail());
        player.setContactNumber(request.getContactNumber());
        player.setClubName(request.getClubName());
        return toResponse(playerRepository.save(player));
    }

    public List<PlayerDto.PlayerResponse> getAll() {
        return playerRepository.findAll().stream().map(this::toResponse).toList();
    }

    public PlayerDto.PlayerResponse getById(Long id) {
        return toResponse(findOrThrow(id));
    }

    public Player findOrThrow(Long id) {
        return playerRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Player not found: " + id));
    }

    private PlayerDto.PlayerResponse toResponse(Player p) {
        PlayerDto.PlayerResponse res = new PlayerDto.PlayerResponse();
        res.setId(p.getId());
        res.setFullName(p.getFullName());
        res.setDateOfBirth(p.getDateOfBirth());
        res.setGender(p.getGender().name());
        res.setEmail(p.getEmail());
        res.setContactNumber(p.getContactNumber());
        res.setClubName(p.getClubName());
        return res;
    }
}
