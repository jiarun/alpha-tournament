package org.alpha.group.service;

import lombok.RequiredArgsConstructor;
import org.alpha.group.dto.GroupDto;
import org.alpha.group.entity.Group;
import org.alpha.group.entity.GroupEntry;
import org.alpha.group.repository.GroupEntryRepository;
import org.alpha.group.repository.GroupRepository;
import org.alpha.registration.entity.Registration;
import org.alpha.registration.entity.Team;
import org.alpha.registration.repository.RegistrationRepository;
import org.alpha.registration.repository.TeamRepository;
import org.alpha.tournament.entity.TournamentCategory;
import org.alpha.tournament.repository.TournamentCategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@Service
@RequiredArgsConstructor
public class GroupService {

    private final GroupRepository groupRepository;
    private final GroupEntryRepository groupEntryRepository;
    private final RegistrationRepository registrationRepository;
    private final TeamRepository teamRepository;
    private final TournamentCategoryRepository tournamentCategoryRepository;

    private static final List<TournamentCategory.Category> DOUBLES_CATEGORIES = List.of(
            TournamentCategory.Category.MENS_DOUBLES,
            TournamentCategory.Category.WOMENS_DOUBLES,
            TournamentCategory.Category.MIXED_DOUBLES
    );

    @Transactional
    public List<GroupDto.GroupResponse> generate(Long tournamentCategoryId, GroupDto.GenerateRequest request) {
        TournamentCategory category = findCategoryOrThrow(tournamentCategoryId);

        // clear existing groups for this category
        groupRepository.deleteByTournamentCategory_Id(tournamentCategoryId);

        boolean isDoubles = DOUBLES_CATEGORIES.contains(category.getCategory());
        List<Group> groups = isDoubles
                ? generateDoublesGroups(category, request)
                : generateSinglesGroups(category, request);

        return groupRepository.saveAll(groups).stream().map(this::toResponse).toList();
    }

    public List<GroupDto.GroupResponse> getByCategory(Long tournamentCategoryId) {
        return groupRepository.findByTournamentCategory_Id(tournamentCategoryId)
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public GroupDto.GroupResponse moveEntry(Long entryId, GroupDto.MoveEntryRequest request) {
        GroupEntry entry = groupEntryRepository.findById(entryId)
                .orElseThrow(() -> new IllegalArgumentException("Group entry not found: " + entryId));
        Group targetGroup = groupRepository.findById(request.getTargetGroupId())
                .orElseThrow(() -> new IllegalArgumentException("Target group not found: " + request.getTargetGroupId()));

        if (!entry.getGroup().getTournamentCategory().getId().equals(targetGroup.getTournamentCategory().getId())) {
            throw new IllegalArgumentException("Cannot move entry to a group in a different category");
        }

        entry.setGroup(targetGroup);
        groupEntryRepository.save(entry);
        return toResponse(targetGroup);
    }

    @Transactional
    public void clearGroups(Long tournamentCategoryId) {
        groupRepository.deleteByTournamentCategory_Id(tournamentCategoryId);
    }

    // --- private helpers ---

    private List<Group> generateSinglesGroups(TournamentCategory category, GroupDto.GenerateRequest request) {
        List<Registration> confirmed = registrationRepository
                .findByTournamentCategoryAndStatus(category, Registration.Status.CONFIRMED);

        if (confirmed.isEmpty()) {
            throw new IllegalArgumentException("No confirmed registrations found for this category");
        }

        Collections.shuffle(confirmed);
        return buildGroups(category, request, confirmed.size(), (group, index, seed) -> {
            GroupEntry entry = new GroupEntry();
            entry.setGroup(group);
            entry.setPlayer(confirmed.get(index).getPlayer());
            entry.setSeedNumber(seed);
            group.getEntries().add(entry);
        });
    }

    private List<Group> generateDoublesGroups(TournamentCategory category, GroupDto.GenerateRequest request) {
        List<Team> confirmed = teamRepository.findByTournamentCategory_Tournament_Id(
                        category.getTournament().getId()).stream()
                .filter(t -> t.getStatus() == Registration.Status.CONFIRMED
                        && t.getTournamentCategory().getId().equals(category.getId()))
                .collect(java.util.stream.Collectors.toList());

        if (confirmed.isEmpty()) {
            throw new IllegalArgumentException("No confirmed teams found for this category");
        }

        Collections.shuffle(confirmed);
        return buildGroups(category, request, confirmed.size(), (group, index, seed) -> {
            GroupEntry entry = new GroupEntry();
            entry.setGroup(group);
            entry.setTeam(confirmed.get(index));
            entry.setSeedNumber(seed);
            group.getEntries().add(entry);
        });
    }

    private List<Group> buildGroups(TournamentCategory category, GroupDto.GenerateRequest request,
                                     int totalEntries, GroupEntryPopulator populator) {
        int groupSize = request.getGroupSize();
        int groupCount = (int) Math.ceil((double) totalEntries / groupSize);
        List<Group> groups = new ArrayList<>();
        AtomicInteger seedCounter = new AtomicInteger(1);

        for (int i = 0; i < groupCount; i++) {
            Group group = new Group();
            group.setName("Group " + (char) ('A' + i));
            group.setFormat(request.getFormat());
            group.setTournamentCategory(category);

            int start = i * groupSize;
            int end = Math.min(start + groupSize, totalEntries);
            for (int j = start; j < end; j++) {
                populator.populate(group, j, seedCounter.getAndIncrement());
            }
            groups.add(group);
        }
        return groups;
    }

    private TournamentCategory findCategoryOrThrow(Long id) {
        return tournamentCategoryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tournament category not found: " + id));
    }

    private GroupDto.GroupResponse toResponse(Group g) {
        GroupDto.GroupResponse res = new GroupDto.GroupResponse();
        res.setId(g.getId());
        res.setName(g.getName());
        res.setFormat(g.getFormat().name());
        res.setTournamentCategoryId(g.getTournamentCategory().getId());
        res.setCategoryName(g.getTournamentCategory().getCategory().name());
        res.setEntries(g.getEntries().stream().map(this::toEntryResponse).toList());
        return res;
    }

    private GroupDto.EntryResponse toEntryResponse(GroupEntry e) {
        GroupDto.EntryResponse res = new GroupDto.EntryResponse();
        res.setId(e.getId());
        res.setSeedNumber(e.getSeedNumber());
        if (e.getPlayer() != null) {
            res.setType("SINGLES");
            res.setPlayerId(e.getPlayer().getId());
            res.setPlayerName(e.getPlayer().getFullName());
            res.setClubName(e.getPlayer().getClubName());
        } else {
            res.setType("DOUBLES");
            res.setTeamId(e.getTeam().getId());
            res.setTeamName(e.getTeam().getTeamName());
            res.setPlayerOneName(e.getTeam().getPlayerOne().getFullName());
            res.setPlayerTwoName(e.getTeam().getPlayerTwo().getFullName());
        }
        return res;
    }

    @FunctionalInterface
    private interface GroupEntryPopulator {
        void populate(Group group, int index, int seed);
    }
}
