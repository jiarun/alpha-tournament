package org.alpha.registration.service;

import lombok.RequiredArgsConstructor;
import org.alpha.player.entity.Player;
import org.alpha.player.service.PlayerService;
import org.alpha.registration.dto.RegistrationDto;
import org.alpha.registration.entity.Registration;
import org.alpha.registration.entity.Team;
import org.alpha.registration.repository.RegistrationRepository;
import org.alpha.registration.repository.TeamRepository;
import org.alpha.tournament.entity.TournamentCategory;
import org.alpha.tournament.repository.TournamentCategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RegistrationService {

    private final RegistrationRepository registrationRepository;
    private final TeamRepository teamRepository;
    private final PlayerService playerService;
    private final TournamentCategoryRepository tournamentCategoryRepository;

    private static final List<TournamentCategory.Category> DOUBLES_CATEGORIES = List.of(
            TournamentCategory.Category.MENS_DOUBLES,
            TournamentCategory.Category.WOMENS_DOUBLES,
            TournamentCategory.Category.MIXED_DOUBLES
    );

    @Transactional
    public RegistrationDto.RegistrationResponse registerSingles(RegistrationDto.SinglesRequest request) {
        TournamentCategory category = findCategoryOrThrow(request.getTournamentCategoryId());

        if (DOUBLES_CATEGORIES.contains(category.getCategory())) {
            throw new IllegalArgumentException("Use doubles registration for this category");
        }
        if (registrationRepository.existsByPlayer_IdAndTournamentCategory_Id(request.getPlayerId(), category.getId())) {
            throw new IllegalArgumentException("Player already registered in this category");
        }

        Player player = playerService.findOrThrow(request.getPlayerId());
        Registration registration = new Registration();
        registration.setPlayer(player);
        registration.setTournamentCategory(category);
        registration.setStatus(resolveStatus(registrationRepository.countByTournamentCategoryAndStatus(category, Registration.Status.CONFIRMED), category.getMaxPlayers()));

        return toSinglesResponse(registrationRepository.save(registration));
    }

    @Transactional
    public RegistrationDto.RegistrationResponse registerDoubles(RegistrationDto.DoublesRequest request) {
        TournamentCategory category = findCategoryOrThrow(request.getTournamentCategoryId());

        if (!DOUBLES_CATEGORIES.contains(category.getCategory())) {
            throw new IllegalArgumentException("Use singles registration for this category");
        }
        if (request.getPlayerOneId().equals(request.getPlayerTwoId())) {
            throw new IllegalArgumentException("A player cannot be paired with themselves");
        }
        if (teamRepository.existsByPlayerOne_IdAndTournamentCategory_Id(request.getPlayerOneId(), category.getId())
                || teamRepository.existsByPlayerTwo_IdAndTournamentCategory_Id(request.getPlayerOneId(), category.getId())
                || teamRepository.existsByPlayerOne_IdAndTournamentCategory_Id(request.getPlayerTwoId(), category.getId())
                || teamRepository.existsByPlayerTwo_IdAndTournamentCategory_Id(request.getPlayerTwoId(), category.getId())) {
            throw new IllegalArgumentException("One or both players are already registered in this category");
        }

        Team team = new Team();
        team.setPlayerOne(playerService.findOrThrow(request.getPlayerOneId()));
        team.setPlayerTwo(playerService.findOrThrow(request.getPlayerTwoId()));
        team.setTournamentCategory(category);
        team.setTeamName(request.getTeamName());
        team.setStatus(resolveStatus(teamRepository.countByTournamentCategoryAndStatus(category, Registration.Status.CONFIRMED), category.getMaxPlayers()));

        return toDoublesResponse(teamRepository.save(team));
    }

    public List<RegistrationDto.RegistrationResponse> getByTournament(Long tournamentId) {
        List<RegistrationDto.RegistrationResponse> results = new ArrayList<>();
        registrationRepository.findByTournamentCategory_Tournament_Id(tournamentId).stream()
                .map(this::toSinglesResponse).forEach(results::add);
        teamRepository.findByTournamentCategory_Tournament_Id(tournamentId).stream()
                .map(this::toDoublesResponse).forEach(results::add);
        return results;
    }

    @Transactional
    public void cancelSingles(Long registrationId) {
        Registration registration = registrationRepository.findById(registrationId)
                .orElseThrow(() -> new IllegalArgumentException("Registration not found: " + registrationId));
        registrationRepository.delete(registration);
        promoteWaitlistedSingles(registration.getTournamentCategory());
    }

    @Transactional
    public void cancelDoubles(Long teamId) {
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new IllegalArgumentException("Team not found: " + teamId));
        teamRepository.delete(team);
        promoteWaitlistedDoubles(team.getTournamentCategory());
    }

    private void promoteWaitlistedSingles(TournamentCategory category) {
        long confirmed = registrationRepository.countByTournamentCategoryAndStatus(category, Registration.Status.CONFIRMED);
        if (confirmed < category.getMaxPlayers()) {
            registrationRepository.findByTournamentCategoryAndStatus(category, Registration.Status.WAITLISTED)
                    .stream().findFirst().ifPresent(r -> {
                        r.setStatus(Registration.Status.CONFIRMED);
                        registrationRepository.save(r);
                    });
        }
    }

    private void promoteWaitlistedDoubles(TournamentCategory category) {
        long confirmed = teamRepository.countByTournamentCategoryAndStatus(category, Registration.Status.CONFIRMED);
        if (confirmed < category.getMaxPlayers()) {
            teamRepository.findByTournamentCategory_Tournament_Id(category.getTournament().getId())
                    .stream()
                    .filter(t -> t.getStatus() == Registration.Status.WAITLISTED && t.getTournamentCategory().getId().equals(category.getId()))
                    .findFirst().ifPresent(t -> {
                        t.setStatus(Registration.Status.CONFIRMED);
                        teamRepository.save(t);
                    });
        }
    }

    private Registration.Status resolveStatus(long confirmedCount, int maxPlayers) {
        return confirmedCount < maxPlayers ? Registration.Status.CONFIRMED : Registration.Status.WAITLISTED;
    }

    private TournamentCategory findCategoryOrThrow(Long id) {
        return tournamentCategoryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tournament category not found: " + id));
    }

    private RegistrationDto.RegistrationResponse toSinglesResponse(Registration r) {
        RegistrationDto.RegistrationResponse res = new RegistrationDto.RegistrationResponse();
        res.setId(r.getId());
        res.setType("SINGLES");
        res.setStatus(r.getStatus().name());
        res.setCategory(r.getTournamentCategory().getCategory().name());
        res.setTournamentId(r.getTournamentCategory().getTournament().getId());
        res.setTournamentName(r.getTournamentCategory().getTournament().getName());
        res.setPlayer(toPlayerInfo(r.getPlayer()));
        return res;
    }

    private RegistrationDto.RegistrationResponse toDoublesResponse(Team t) {
        RegistrationDto.RegistrationResponse res = new RegistrationDto.RegistrationResponse();
        res.setId(t.getId());
        res.setType("DOUBLES");
        res.setStatus(t.getStatus().name());
        res.setCategory(t.getTournamentCategory().getCategory().name());
        res.setTournamentId(t.getTournamentCategory().getTournament().getId());
        res.setTournamentName(t.getTournamentCategory().getTournament().getName());
        res.setTeamName(t.getTeamName());
        res.setPlayerOne(toPlayerInfo(t.getPlayerOne()));
        res.setPlayerTwo(toPlayerInfo(t.getPlayerTwo()));
        return res;
    }

    private RegistrationDto.PlayerInfo toPlayerInfo(Player p) {
        RegistrationDto.PlayerInfo info = new RegistrationDto.PlayerInfo();
        info.setId(p.getId());
        info.setFullName(p.getFullName());
        info.setEmail(p.getEmail());
        info.setDateOfBirth(p.getDateOfBirth());
        info.setGender(p.getGender().name());
        info.setClubName(p.getClubName());
        return info;
    }
}
