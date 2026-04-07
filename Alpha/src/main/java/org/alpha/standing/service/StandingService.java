package org.alpha.standing.service;

import lombok.RequiredArgsConstructor;
import org.alpha.group.entity.Group;
import org.alpha.group.entity.GroupEntry;
import org.alpha.group.repository.GroupRepository;
import org.alpha.match.entity.Match;
import org.alpha.player.entity.Player;
import org.alpha.registration.entity.Team;
import org.alpha.scoring.entity.GameScore;
import org.alpha.standing.dto.StandingDto;
import org.alpha.standing.entity.GroupStanding;
import org.alpha.standing.repository.GroupStandingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

@Service
@RequiredArgsConstructor
public class StandingService {

    private final GroupStandingRepository standingRepository;
    private final GroupRepository groupRepository;

    @Transactional
    public void updateStandings(Match match, List<GameScore> games, int winsOne, int winsTwo) {
        Group group = match.getGroup();
        boolean isDoubles = match.getPlayerOne() == null;

        GroupStanding standingOne = isDoubles
                ? getOrCreateTeamStanding(group, match.getTeamOne())
                : getOrCreatePlayerStanding(group, match.getPlayerOne());

        GroupStanding standingTwo = isDoubles
                ? getOrCreateTeamStanding(group, match.getTeamTwo())
                : getOrCreatePlayerStanding(group, match.getPlayerTwo());

        int pointsOne = games.stream().mapToInt(GameScore::getScoreParticipantOne).sum();
        int pointsTwo = games.stream().mapToInt(GameScore::getScoreParticipantTwo).sum();
        int gamesLostOne = (int) games.stream().filter(g -> g.getScoreParticipantOne() < g.getScoreParticipantTwo()).count();
        int gamesLostTwo = (int) games.stream().filter(g -> g.getScoreParticipantTwo() < g.getScoreParticipantOne()).count();

        applyResult(standingOne, winsOne > winsTwo, winsOne, gamesLostOne, pointsOne, pointsTwo);
        applyResult(standingTwo, winsTwo > winsOne, winsTwo, gamesLostTwo, pointsTwo, pointsOne);

        standingRepository.saveAll(List.of(standingOne, standingTwo));
    }

    public StandingDto.GroupStandingResponse getByGroup(Long groupId) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new IllegalArgumentException("Group not found: " + groupId));
        List<GroupStanding> standings = standingRepository.findByGroup_IdOrderByWinsDescGamesWonDesc(groupId);
        return toGroupStandingResponse(group, standings);
    }

    public List<StandingDto.GroupStandingResponse> getByCategory(Long tournamentCategoryId) {
        List<Group> groups = groupRepository.findByTournamentCategory_Id(tournamentCategoryId);
        return groups.stream().map(g -> {
            List<GroupStanding> standings = standingRepository.findByGroup_IdOrderByWinsDescGamesWonDesc(g.getId());
            return toGroupStandingResponse(g, standings);
        }).toList();
    }

    @Transactional
    public List<StandingDto.GroupStandingResponse> markAdvancement(StandingDto.AdvancementRequest request) {
        List<Group> groups = groupRepository.findByTournamentCategory_Id(request.getTournamentCategoryId());
        for (Group group : groups) {
            List<GroupStanding> standings = standingRepository
                    .findByGroup_IdOrderByWinsDescGamesWonDesc(group.getId());
            // reset all first
            standings.forEach(s -> s.setAdvanced(false));
            // mark top N as advanced
            standings.stream().limit(request.getAdvancePerGroup()).forEach(s -> s.setAdvanced(true));
            standingRepository.saveAll(standings);
        }
        return getByCategory(request.getTournamentCategoryId());
    }

    // --- private helpers ---

    private void applyResult(GroupStanding standing, boolean won, int gamesWon,
                              int gamesLost, int pointsScored, int pointsConceded) {
        standing.setMatchesPlayed(standing.getMatchesPlayed() + 1);
        standing.setGamesWon(standing.getGamesWon() + gamesWon);
        standing.setGamesLost(standing.getGamesLost() + gamesLost);
        standing.setPointsScored(standing.getPointsScored() + pointsScored);
        standing.setPointsConceded(standing.getPointsConceded() + pointsConceded);
        if (won) standing.setWins(standing.getWins() + 1);
        else standing.setLosses(standing.getLosses() + 1);
    }

    private GroupStanding getOrCreatePlayerStanding(Group group, Player player) {
        return standingRepository.findByGroup_IdAndPlayer_Id(group.getId(), player.getId())
                .orElseGet(() -> {
                    GroupStanding s = new GroupStanding();
                    s.setGroup(group);
                    s.setPlayer(player);
                    return s;
                });
    }

    private GroupStanding getOrCreateTeamStanding(Group group, Team team) {
        return standingRepository.findByGroup_IdAndTeam_Id(group.getId(), team.getId())
                .orElseGet(() -> {
                    GroupStanding s = new GroupStanding();
                    s.setGroup(group);
                    s.setTeam(team);
                    return s;
                });
    }

    private StandingDto.GroupStandingResponse toGroupStandingResponse(Group group, List<GroupStanding> standings) {
        AtomicInteger rank = new AtomicInteger(1);
        StandingDto.GroupStandingResponse res = new StandingDto.GroupStandingResponse();
        res.setGroupId(group.getId());
        res.setGroupName(group.getName());
        res.setStandings(standings.stream()
                .sorted(Comparator.comparingInt(GroupStanding::getWins).reversed()
                        .thenComparingInt(GroupStanding::getGamesWon).reversed())
                .map(s -> toStandingResponse(s, rank.getAndIncrement()))
                .toList());
        return res;
    }

    private StandingDto.StandingResponse toStandingResponse(GroupStanding s, int rank) {
        StandingDto.StandingResponse res = new StandingDto.StandingResponse();
        res.setId(s.getId());
        res.setRank(rank);
        res.setMatchesPlayed(s.getMatchesPlayed());
        res.setWins(s.getWins());
        res.setLosses(s.getLosses());
        res.setGamesWon(s.getGamesWon());
        res.setGamesLost(s.getGamesLost());
        res.setPointsScored(s.getPointsScored());
        res.setPointsConceded(s.getPointsConceded());
        res.setAdvanced(s.isAdvanced());
        res.setGameRatio(s.getGamesLost() == 0 ? s.getGamesWon()
                : (double) s.getGamesWon() / s.getGamesLost());
        res.setPointRatio(s.getPointsConceded() == 0 ? s.getPointsScored()
                : (double) s.getPointsScored() / s.getPointsConceded());
        if (s.getPlayer() != null) {
            res.setType("SINGLES");
            res.setPlayerId(s.getPlayer().getId());
            res.setPlayerName(s.getPlayer().getFullName());
            res.setClubName(s.getPlayer().getClubName());
        } else {
            res.setType("DOUBLES");
            res.setTeamId(s.getTeam().getId());
            res.setTeamName(s.getTeam().getTeamName());
            res.setPlayerOneName(s.getTeam().getPlayerOne().getFullName());
            res.setPlayerTwoName(s.getTeam().getPlayerTwo().getFullName());
        }
        return res;
    }
}
