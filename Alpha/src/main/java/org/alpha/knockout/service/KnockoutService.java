package org.alpha.knockout.service;

import lombok.RequiredArgsConstructor;
import org.alpha.court.entity.Court;
import org.alpha.court.service.CourtService;
import org.alpha.knockout.dto.KnockoutDto;
import org.alpha.knockout.entity.KnockoutBracket;
import org.alpha.knockout.entity.KnockoutMatch;
import org.alpha.knockout.repository.KnockoutBracketRepository;
import org.alpha.knockout.repository.KnockoutMatchRepository;
import org.alpha.player.entity.Player;
import org.alpha.registration.entity.Registration;
import org.alpha.registration.entity.Team;
import org.alpha.registration.repository.RegistrationRepository;
import org.alpha.registration.repository.TeamRepository;
import org.alpha.scoring.entity.ScoringConfig;
import org.alpha.scoring.repository.ScoringConfigRepository;
import org.alpha.tournament.entity.Tournament;
import org.alpha.tournament.entity.TournamentCategory;
import org.alpha.tournament.repository.TournamentCategoryRepository;
import org.alpha.tournament.repository.TournamentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class KnockoutService {

    private final KnockoutBracketRepository bracketRepository;
    private final KnockoutMatchRepository matchRepository;
    private final RegistrationRepository registrationRepository;
    private final TeamRepository teamRepository;
    private final TournamentCategoryRepository tournamentCategoryRepository;
    private final TournamentRepository tournamentRepository;
    private final ScoringConfigRepository scoringConfigRepository;
    private final CourtService courtService;

    private static final List<TournamentCategory.Category> DOUBLES_CATEGORIES = List.of(
            TournamentCategory.Category.MENS_DOUBLES,
            TournamentCategory.Category.WOMENS_DOUBLES,
            TournamentCategory.Category.MIXED_DOUBLES
    );

    @Transactional
    public KnockoutDto.BracketResponse generate(Long tournamentCategoryId, KnockoutDto.GenerateRequest request) {
        TournamentCategory category = tournamentCategoryRepository.findById(tournamentCategoryId)
                .orElseThrow(() -> new IllegalArgumentException("Category not found: " + tournamentCategoryId));

        // clear existing bracket
        bracketRepository.deleteByTournamentCategory_Id(tournamentCategoryId);

        boolean isDoubles = DOUBLES_CATEGORIES.contains(category.getCategory());
        List<KnockoutMatch> firstRoundMatches;
        int participantCount;

        KnockoutBracket bracket = new KnockoutBracket();
        bracket.setTournamentCategory(category);
        bracket.setThirdPlaceMatch(request.isThirdPlaceMatch());

        if (isDoubles) {
            List<Team> teams = teamRepository
                    .findByTournamentCategory_Tournament_Id(category.getTournament().getId())
                    .stream()
                    .filter(t -> t.getStatus() == Registration.Status.CONFIRMED
                            && t.getTournamentCategory().getId().equals(tournamentCategoryId))
                    .collect(Collectors.toList());
            if (teams.size() < 2) throw new IllegalArgumentException("Need at least 2 confirmed teams");
            Collections.shuffle(teams);
            participantCount = teams.size();
            int bracketSize = nextPowerOfTwo(participantCount);
            bracket.setTotalRounds(log2(bracketSize));
            bracketRepository.save(bracket);
            firstRoundMatches = buildDoublesFirstRound(bracket, teams, bracketSize);
        } else {
            List<Player> players = registrationRepository
                    .findByTournamentCategoryAndStatus(category, Registration.Status.CONFIRMED)
                    .stream().map(Registration::getPlayer).collect(Collectors.toList());
            if (players.size() < 2) throw new IllegalArgumentException("Need at least 2 confirmed players");
            Collections.shuffle(players);
            participantCount = players.size();
            int bracketSize = nextPowerOfTwo(participantCount);
            bracket.setTotalRounds(log2(bracketSize));
            bracketRepository.save(bracket);
            firstRoundMatches = buildSinglesFirstRound(bracket, players, bracketSize);
        }

        matchRepository.saveAll(firstRoundMatches);

        // auto-advance BYE matches
        firstRoundMatches.stream()
                .filter(m -> m.getStatus() == KnockoutMatch.Status.BYE)
                .forEach(m -> advanceWinner(bracket, m, isDoubles));

        return toBracketResponse(bracket);
    }

    public KnockoutDto.BracketResponse getBracket(Long tournamentCategoryId) {
        KnockoutBracket bracket = findBracketOrThrow(tournamentCategoryId);
        return toBracketResponse(bracket);
    }

    @Transactional
    public KnockoutDto.KnockoutMatchResponse submitScores(Long matchId, KnockoutDto.SubmitScoresRequest request) {
        KnockoutMatch match = matchRepository.findById(matchId)
                .orElseThrow(() -> new IllegalArgumentException("Match not found: " + matchId));

        if (match.getStatus() == KnockoutMatch.Status.COMPLETED) {
            throw new IllegalArgumentException("Match is already completed");
        }

        ScoringConfig config = scoringConfigRepository
                .findByTournamentCategory_Id(match.getBracket().getTournamentCategory().getId())
                .orElseGet(ScoringConfig::new);

        validateScores(request.getGames(), config);

        int winsOne = 0, winsTwo = 0;
        for (KnockoutDto.GameScoreRequest g : request.getGames()) {
            if (g.getScoreParticipantOne() > g.getScoreParticipantTwo()) winsOne++;
            else winsTwo++;
        }

        int winsNeeded = (config.getBestOf() / 2) + 1;
        boolean matchDone = winsOne >= winsNeeded || winsTwo >= winsNeeded;

        boolean isDoubles = match.getPlayerOne() == null && !match.isPlayerOneBye();
        if (matchDone) {
            match.setStatus(KnockoutMatch.Status.COMPLETED);
            boolean oneWon = winsOne > winsTwo;
            if (isDoubles) match.setWinnerTeam(oneWon ? match.getTeamOne() : match.getTeamTwo());
            else match.setWinnerPlayer(oneWon ? match.getPlayerOne() : match.getPlayerTwo());
            matchRepository.save(match);

            if (!match.isThirdPlace()) {
                advanceWinner(match.getBracket(), match, isDoubles);
            }
            checkAndCompleteTournament(match.getBracket());
        } else {
            match.setStatus(KnockoutMatch.Status.IN_PROGRESS);
            matchRepository.save(match);
        }

        return toMatchResponse(match);
    }

    @Transactional
    public KnockoutDto.KnockoutMatchResponse overrideCourt(Long matchId, KnockoutDto.OverrideCourtRequest request) {
        KnockoutMatch match = matchRepository.findById(matchId)
                .orElseThrow(() -> new IllegalArgumentException("Match not found: " + matchId));
        Long tournamentId = match.getBracket().getTournamentCategory().getTournament().getId();
        Court court = courtService.findCourtsByTournament(tournamentId).stream()
                .filter(c -> c.getId().equals(request.getCourtId())).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Court not found: " + request.getCourtId()));
        match.setCourt(court);
        if (request.getScheduledTime() != null) match.setScheduledTime(request.getScheduledTime());
        return toMatchResponse(matchRepository.save(match));
    }

    public KnockoutDto.PodiumResponse getPodium(Long tournamentCategoryId) {
        KnockoutBracket bracket = findBracketOrThrow(tournamentCategoryId);

        KnockoutMatch finalMatch = matchRepository
                .findByBracket_IdAndRoundAndPosition(bracket.getId(), 1, 1)
                .orElseThrow(() -> new IllegalArgumentException("Final match not found"));

        if (finalMatch.getStatus() != KnockoutMatch.Status.COMPLETED) {
            throw new IllegalArgumentException("Tournament is not completed yet");
        }

        boolean isDoubles = finalMatch.getTeamOne() != null;
        KnockoutDto.PodiumResponse podium = new KnockoutDto.PodiumResponse();
        podium.setTournamentCategoryId(tournamentCategoryId);
        podium.setCategoryName(bracket.getTournamentCategory().getCategory().name());

        if (isDoubles) {
            podium.setFirst(toParticipant(finalMatch.getWinnerTeam()));
            podium.setSecond(toParticipant(
                    finalMatch.getWinnerTeam().equals(finalMatch.getTeamOne())
                            ? finalMatch.getTeamTwo() : finalMatch.getTeamOne()));
        } else {
            podium.setFirst(toParticipant(finalMatch.getWinnerPlayer()));
            podium.setSecond(toParticipant(
                    finalMatch.getWinnerPlayer().equals(finalMatch.getPlayerOne())
                            ? finalMatch.getPlayerTwo() : finalMatch.getPlayerOne()));
        }

        if (bracket.isThirdPlaceMatch()) {
            matchRepository.findByBracket_IdAndThirdPlace(bracket.getId(), true)
                    .stream().findFirst().ifPresent(m -> {
                        if (m.getStatus() == KnockoutMatch.Status.COMPLETED) {
                            if (isDoubles) podium.setThird(toParticipant(m.getWinnerTeam()));
                            else podium.setThird(toParticipant(m.getWinnerPlayer()));
                        }
                    });
        }
        return podium;
    }

    // --- private helpers ---

    private List<KnockoutMatch> buildSinglesFirstRound(KnockoutBracket bracket,
                                                        List<Player> players, int bracketSize) {
        int totalRounds = bracket.getTotalRounds();
        List<KnockoutMatch> matches = new ArrayList<>();
        int matchCount = bracketSize / 2;

        for (int i = 0; i < matchCount; i++) {
            KnockoutMatch match = new KnockoutMatch();
            match.setBracket(bracket);
            match.setRound(totalRounds);
            match.setPosition(i + 1);

            int p1Index = i * 2;
            int p2Index = i * 2 + 1;

            if (p1Index < players.size()) match.setPlayerOne(players.get(p1Index));
            else match.setPlayerOneBye(true);

            if (p2Index < players.size()) match.setPlayerTwo(players.get(p2Index));
            else match.setPlayerTwoBye(true);

            match.setStatus(match.isPlayerOneBye() || match.isPlayerTwoBye()
                    ? KnockoutMatch.Status.BYE : KnockoutMatch.Status.SCHEDULED);
            matches.add(match);
        }
        return matches;
    }

    private List<KnockoutMatch> buildDoublesFirstRound(KnockoutBracket bracket,
                                                        List<Team> teams, int bracketSize) {
        int totalRounds = bracket.getTotalRounds();
        List<KnockoutMatch> matches = new ArrayList<>();
        int matchCount = bracketSize / 2;

        for (int i = 0; i < matchCount; i++) {
            KnockoutMatch match = new KnockoutMatch();
            match.setBracket(bracket);
            match.setRound(totalRounds);
            match.setPosition(i + 1);

            int t1Index = i * 2;
            int t2Index = i * 2 + 1;

            if (t1Index < teams.size()) match.setTeamOne(teams.get(t1Index));
            else match.setPlayerOneBye(true);

            if (t2Index < teams.size()) match.setTeamTwo(teams.get(t2Index));
            else match.setPlayerTwoBye(true);

            match.setStatus(match.isPlayerOneBye() || match.isPlayerTwoBye()
                    ? KnockoutMatch.Status.BYE : KnockoutMatch.Status.SCHEDULED);
            matches.add(match);
        }
        return matches;
    }

    private void advanceWinner(KnockoutBracket bracket, KnockoutMatch completedMatch, boolean isDoubles) {
        int nextRound = completedMatch.getRound() - 1;
        if (nextRound < 1) return;

        int nextPosition = (int) Math.ceil((double) completedMatch.getPosition() / 2);

        // handle third place match creation when SF completes
        if (nextRound == 1 && bracket.isThirdPlaceMatch()) {
            createOrUpdateThirdPlaceMatch(bracket, completedMatch, isDoubles);
        }

        KnockoutMatch nextMatch = matchRepository
                .findByBracket_IdAndRoundAndPosition(bracket.getId(), nextRound, nextPosition)
                .orElseGet(() -> {
                    KnockoutMatch m = new KnockoutMatch();
                    m.setBracket(bracket);
                    m.setRound(nextRound);
                    m.setPosition(nextPosition);
                    m.setStatus(KnockoutMatch.Status.SCHEDULED);
                    return m;
                });

        boolean isFirstSlot = completedMatch.getPosition() % 2 != 0;
        if (isDoubles) {
            Team winner = completedMatch.getWinnerTeam() != null ? completedMatch.getWinnerTeam()
                    : (completedMatch.isPlayerTwoBye() ? completedMatch.getTeamOne() : completedMatch.getTeamTwo());
            if (isFirstSlot) nextMatch.setTeamOne(winner);
            else nextMatch.setTeamTwo(winner);
        } else {
            Player winner = completedMatch.getWinnerPlayer() != null ? completedMatch.getWinnerPlayer()
                    : (completedMatch.isPlayerTwoBye() ? completedMatch.getPlayerOne() : completedMatch.getPlayerTwo());
            if (isFirstSlot) nextMatch.setPlayerOne(winner);
            else nextMatch.setPlayerTwo(winner);
        }

        matchRepository.save(nextMatch);
    }

    private void createOrUpdateThirdPlaceMatch(KnockoutBracket bracket,
                                                KnockoutMatch sfMatch, boolean isDoubles) {
        List<KnockoutMatch> sfMatches = matchRepository.findByBracket_IdAndRound(bracket.getId(), 2);
        List<KnockoutMatch> completedSFs = sfMatches.stream()
                .filter(m -> m.getStatus() == KnockoutMatch.Status.COMPLETED).toList();

        if (completedSFs.isEmpty()) return;

        KnockoutMatch thirdPlace = matchRepository
                .findByBracket_IdAndThirdPlace(bracket.getId(), true)
                .stream().findFirst()
                .orElseGet(() -> {
                    KnockoutMatch m = new KnockoutMatch();
                    m.setBracket(bracket);
                    m.setRound(1);
                    m.setPosition(2);
                    m.setThirdPlace(true);
                    m.setStatus(KnockoutMatch.Status.SCHEDULED);
                    return m;
                });

        // assign loser of current SF
        if (isDoubles) {
            Team loser = sfMatch.getWinnerTeam().equals(sfMatch.getTeamOne())
                    ? sfMatch.getTeamTwo() : sfMatch.getTeamOne();
            if (thirdPlace.getTeamOne() == null) thirdPlace.setTeamOne(loser);
            else thirdPlace.setTeamTwo(loser);
        } else {
            Player loser = sfMatch.getWinnerPlayer().equals(sfMatch.getPlayerOne())
                    ? sfMatch.getPlayerTwo() : sfMatch.getPlayerOne();
            if (thirdPlace.getPlayerOne() == null) thirdPlace.setPlayerOne(loser);
            else thirdPlace.setPlayerTwo(loser);
        }
        matchRepository.save(thirdPlace);
    }

    private void checkAndCompleteTournament(KnockoutBracket bracket) {
        KnockoutMatch finalMatch = matchRepository
                .findByBracket_IdAndRoundAndPosition(bracket.getId(), 1, 1)
                .orElse(null);
        if (finalMatch != null && finalMatch.getStatus() == KnockoutMatch.Status.COMPLETED) {
            TournamentCategory category = bracket.getTournamentCategory();
            category.getTournament().setStatus(Tournament.Status.COMPLETED);
            tournamentRepository.save(category.getTournament());
        }
    }

    private void validateScores(List<KnockoutDto.GameScoreRequest> games, ScoringConfig config) {
        if (games.size() > config.getBestOf()) {
            throw new IllegalArgumentException("Cannot submit more than " + config.getBestOf() + " games");
        }
        for (KnockoutDto.GameScoreRequest g : games) {
            int s1 = g.getScoreParticipantOne(), s2 = g.getScoreParticipantTwo();
            if (s1 == s2) throw new IllegalArgumentException("Game " + g.getGameNumber() + " cannot end in a draw");
            int max = Math.max(s1, s2), min = Math.min(s1, s2);
            boolean validWin = (max == config.getPointsToWin() && (max - min) >= config.getWinByPoints())
                    || (max == config.getMaxPoints() && (max - min) >= 1);
            if (!validWin) throw new IllegalArgumentException(
                    "Invalid score for game " + g.getGameNumber() + ": " + s1 + "-" + s2);
        }
    }

    private KnockoutBracket findBracketOrThrow(Long tournamentCategoryId) {
        return bracketRepository.findByTournamentCategory_Id(tournamentCategoryId)
                .orElseThrow(() -> new IllegalArgumentException("Bracket not found for category: " + tournamentCategoryId));
    }

    private int nextPowerOfTwo(int n) {
        int power = 1;
        while (power < n) power *= 2;
        return power;
    }

    private int log2(int n) {
        return (int) (Math.log(n) / Math.log(2));
    }

    private String roundName(int round, int totalRounds) {
        return switch (round) {
            case 1 -> "Final";
            case 2 -> "Semi Final";
            case 3 -> "Quarter Final";
            default -> "Round of " + (int) Math.pow(2, round);
        };
    }

    private KnockoutDto.BracketResponse toBracketResponse(KnockoutBracket bracket) {
        List<KnockoutMatch> allMatches = matchRepository
                .findByBracket_IdOrderByRoundDescPositionAsc(bracket.getId());

        Map<Integer, List<KnockoutMatch>> byRound = new LinkedHashMap<>();
        allMatches.stream()
                .filter(m -> !m.isThirdPlace())
                .forEach(m -> byRound.computeIfAbsent(m.getRound(), k -> new ArrayList<>()).add(m));

        List<KnockoutDto.RoundResponse> rounds = byRound.entrySet().stream()
                .sorted(Map.Entry.<Integer, List<KnockoutMatch>>comparingByKey().reversed())
                .map(e -> {
                    KnockoutDto.RoundResponse r = new KnockoutDto.RoundResponse();
                    r.setRound(e.getKey());
                    r.setRoundName(roundName(e.getKey(), bracket.getTotalRounds()));
                    r.setMatches(e.getValue().stream().map(this::toMatchResponse).toList());
                    return r;
                }).collect(Collectors.toList());

        // add third place round if applicable
        if (bracket.isThirdPlaceMatch()) {
            matchRepository.findByBracket_IdAndThirdPlace(bracket.getId(), true)
                    .stream().findFirst().ifPresent(m -> {
                        KnockoutDto.RoundResponse r = new KnockoutDto.RoundResponse();
                        r.setRound(1);
                        r.setRoundName("Third Place");
                        r.setMatches(List.of(toMatchResponse(m)));
                        rounds.add(r);
                    });
        }

        KnockoutDto.BracketResponse res = new KnockoutDto.BracketResponse();
        res.setBracketId(bracket.getId());
        res.setTournamentCategoryId(bracket.getTournamentCategory().getId());
        res.setCategoryName(bracket.getTournamentCategory().getCategory().name());
        res.setTotalRounds(bracket.getTotalRounds());
        res.setThirdPlaceMatch(bracket.isThirdPlaceMatch());
        res.setRounds(rounds);
        return res;
    }

    private KnockoutDto.KnockoutMatchResponse toMatchResponse(KnockoutMatch m) {
        KnockoutDto.KnockoutMatchResponse res = new KnockoutDto.KnockoutMatchResponse();
        res.setId(m.getId());
        res.setRound(m.getRound());
        res.setPosition(m.getPosition());
        res.setThirdPlace(m.isThirdPlace());
        res.setStatus(m.getStatus().name());
        res.setScheduledTime(m.getScheduledTime());
        res.setParticipantOneBye(m.isPlayerOneBye());
        res.setParticipantTwoBye(m.isPlayerTwoBye());
        if (m.getCourt() != null) res.setCourtName(m.getCourt().getName());

        if (m.getTeamOne() != null || m.getTeamTwo() != null) {
            res.setType("DOUBLES");
            if (m.getTeamOne() != null) res.setParticipantOne(toParticipant(m.getTeamOne()));
            if (m.getTeamTwo() != null) res.setParticipantTwo(toParticipant(m.getTeamTwo()));
            if (m.getWinnerTeam() != null) res.setWinner(toParticipant(m.getWinnerTeam()));
        } else {
            res.setType("SINGLES");
            if (m.getPlayerOne() != null) res.setParticipantOne(toParticipant(m.getPlayerOne()));
            if (m.getPlayerTwo() != null) res.setParticipantTwo(toParticipant(m.getPlayerTwo()));
            if (m.getWinnerPlayer() != null) res.setWinner(toParticipant(m.getWinnerPlayer()));
        }
        return res;
    }

    private KnockoutDto.ParticipantInfo toParticipant(Player p) {
        KnockoutDto.ParticipantInfo info = new KnockoutDto.ParticipantInfo();
        info.setId(p.getId());
        info.setName(p.getFullName());
        info.setClubName(p.getClubName());
        return info;
    }

    private KnockoutDto.ParticipantInfo toParticipant(Team t) {
        KnockoutDto.ParticipantInfo info = new KnockoutDto.ParticipantInfo();
        info.setId(t.getId());
        info.setName(t.getTeamName());
        info.setPartnerName(t.getPlayerOne().getFullName() + " / " + t.getPlayerTwo().getFullName());
        return info;
    }
}
