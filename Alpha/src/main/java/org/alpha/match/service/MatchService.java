package org.alpha.match.service;

import lombok.RequiredArgsConstructor;
import org.alpha.court.entity.CategoryCourtAllocation;
import org.alpha.court.entity.Court;
import org.alpha.court.service.CourtService;
import org.alpha.group.entity.Group;
import org.alpha.group.entity.GroupEntry;
import org.alpha.group.repository.GroupRepository;
import org.alpha.match.dto.MatchDto;
import org.alpha.match.entity.Match;
import org.alpha.match.repository.MatchRepository;
import org.alpha.tournament.entity.TournamentCategory;
import org.alpha.tournament.repository.TournamentCategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class MatchService {

    private final MatchRepository matchRepository;
    private final GroupRepository groupRepository;
    private final TournamentCategoryRepository tournamentCategoryRepository;
    private final CourtService courtService;

    private static final LocalTime DAY_START = LocalTime.of(8, 0);

    @Transactional
    public List<MatchDto.MatchResponse> generateMatches(Long tournamentCategoryId) {
        TournamentCategory category = tournamentCategoryRepository.findById(tournamentCategoryId)
                .orElseThrow(() -> new IllegalArgumentException("Category not found: " + tournamentCategoryId));

        CategoryCourtAllocation allocation = courtService.findAllocationOrThrow(tournamentCategoryId);
        List<Court> allCourts = courtService.findCourtsByTournament(category.getTournament().getId());

        if (allCourts.isEmpty()) {
            throw new IllegalArgumentException("No courts found for this tournament. Please add courts first.");
        }

        // use only the allocated number of courts for this category
        List<Court> courts = allCourts.stream().limit(allocation.getCourtsAllocated()).toList();
        List<Group> groups = groupRepository.findByTournamentCategory_Id(tournamentCategoryId);

        if (groups.isEmpty()) {
            throw new IllegalArgumentException("No groups found. Please generate groups first.");
        }

        // clear existing matches for this category
        matchRepository.deleteByGroup_TournamentCategory_Id(tournamentCategoryId);

        List<Match> allMatches = new ArrayList<>();
        for (Group group : groups) {
            allMatches.addAll(generateRoundRobinMatches(group));
        }

        scheduleMatches(allMatches, courts, allocation, category.getTournament().getStartDate());

        return matchRepository.saveAll(allMatches).stream().map(this::toResponse).toList();
    }

    public List<MatchDto.MatchResponse> getByCategory(Long tournamentCategoryId) {
        return matchRepository.findByGroup_TournamentCategory_Id(tournamentCategoryId)
                .stream().map(this::toResponse).toList();
    }

    public List<MatchDto.MatchResponse> getByTournament(Long tournamentId) {
        return matchRepository.findByGroup_TournamentCategory_Tournament_Id(tournamentId)
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public MatchDto.MatchResponse overrideCourt(Long matchId, MatchDto.OverrideCourtRequest request) {
        Match match = findOrThrow(matchId);
        Court court = courtService.findCourtsByTournament(
                match.getGroup().getTournamentCategory().getTournament().getId())
                .stream().filter(c -> c.getId().equals(request.getCourtId()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Court not found: " + request.getCourtId()));
        match.setCourt(court);
        if (request.getScheduledTime() != null) {
            match.setScheduledTime(request.getScheduledTime());
        }
        return toResponse(matchRepository.save(match));
    }

    @Transactional
    public MatchDto.MatchResponse updateStatus(Long matchId, MatchDto.UpdateStatusRequest request) {
        Match match = findOrThrow(matchId);
        match.setStatus(request.getStatus());
        return toResponse(matchRepository.save(match));
    }

    // --- private helpers ---

    private List<Match> generateRoundRobinMatches(Group group) {
        List<GroupEntry> entries = group.getEntries();
        List<Match> matches = new ArrayList<>();
        int matchNumber = 1;

        for (int i = 0; i < entries.size(); i++) {
            for (int j = i + 1; j < entries.size(); j++) {
                Match match = new Match();
                match.setGroup(group);
                match.setMatchNumber(matchNumber++);
                match.setStatus(Match.Status.SCHEDULED);

                GroupEntry entryA = entries.get(i);
                GroupEntry entryB = entries.get(j);

                if (entryA.getPlayer() != null) {
                    match.setPlayerOne(entryA.getPlayer());
                    match.setPlayerTwo(entryB.getPlayer());
                } else {
                    match.setTeamOne(entryA.getTeam());
                    match.setTeamTwo(entryB.getTeam());
                }
                matches.add(match);
            }
        }
        return matches;
    }

    private void scheduleMatches(List<Match> matches, List<Court> courts,
                                  CategoryCourtAllocation allocation, LocalDate startDate) {
        int matchDuration = allocation.getMatchDurationMins();
        int slotsPerDay = (allocation.getHoursPerDay() * 60) / matchDuration;

        // track next available slot per court: courtId -> next available time
        Map<Long, LocalDateTime> courtNextSlot = new HashMap<>();
        courts.forEach(c -> courtNextSlot.put(c.getId(), LocalDateTime.of(startDate, DAY_START)));

        int courtIndex = 0;
        for (Match match : matches) {
            Court court = courts.get(courtIndex % courts.size());
            LocalDateTime slot = courtNextSlot.get(court.getId());

            // if slot exceeds daily hours, move to next day
            LocalDateTime dayLimit = LocalDateTime.of(slot.toLocalDate(), DAY_START.plusHours(allocation.getHoursPerDay()));
            if (!slot.isBefore(dayLimit)) {
                slot = LocalDateTime.of(slot.toLocalDate().plusDays(1), DAY_START);
            }

            match.setCourt(court);
            match.setScheduledTime(slot);
            courtNextSlot.put(court.getId(), slot.plusMinutes(matchDuration));
            courtIndex++;
        }
    }

    private Match findOrThrow(Long id) {
        return matchRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Match not found: " + id));
    }

    private MatchDto.MatchResponse toResponse(Match m) {
        MatchDto.MatchResponse res = new MatchDto.MatchResponse();
        res.setId(m.getId());
        res.setMatchNumber(m.getMatchNumber());
        res.setGroupName(m.getGroup().getName());
        res.setGroupId(m.getGroup().getId());
        res.setCategoryName(m.getGroup().getTournamentCategory().getCategory().name());
        res.setTournamentId(m.getGroup().getTournamentCategory().getTournament().getId());
        res.setStatus(m.getStatus().name());
        res.setScheduledTime(m.getScheduledTime());
        if (m.getCourt() != null) {
            res.setCourtName(m.getCourt().getName());
            res.setCourtId(m.getCourt().getId());
        }
        if (m.getPlayerOne() != null) {
            res.setType("SINGLES");
            res.setPlayerOne(toParticipant(m.getPlayerOne().getId(), m.getPlayerOne().getFullName(), m.getPlayerOne().getClubName(), null));
            res.setPlayerTwo(toParticipant(m.getPlayerTwo().getId(), m.getPlayerTwo().getFullName(), m.getPlayerTwo().getClubName(), null));
        } else {
            res.setType("DOUBLES");
            res.setTeamOne(toParticipant(m.getTeamOne().getId(), m.getTeamOne().getTeamName(), null, m.getTeamOne().getPlayerTwo().getFullName()));
            res.setTeamTwo(toParticipant(m.getTeamTwo().getId(), m.getTeamTwo().getTeamName(), null, m.getTeamTwo().getPlayerTwo().getFullName()));
        }
        return res;
    }

    private MatchDto.ParticipantInfo toParticipant(Long id, String name, String clubName, String partnerName) {
        MatchDto.ParticipantInfo info = new MatchDto.ParticipantInfo();
        info.setId(id);
        info.setName(name);
        info.setClubName(clubName);
        info.setPartnerName(partnerName);
        return info;
    }
}
