package org.alpha.scoring.service;

import lombok.RequiredArgsConstructor;
import org.alpha.match.entity.Match;
import org.alpha.match.repository.MatchRepository;
import org.alpha.scoring.dto.ScoringDto;
import org.alpha.scoring.entity.GameScore;
import org.alpha.scoring.entity.ScoringConfig;
import org.alpha.scoring.repository.GameScoreRepository;
import org.alpha.scoring.repository.ScoringConfigRepository;
import org.alpha.standing.service.StandingService;
import org.alpha.tournament.entity.TournamentCategory;
import org.alpha.tournament.repository.TournamentCategoryRepository;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ScoringService {

    private final ScoringConfigRepository scoringConfigRepository;
    private final GameScoreRepository gameScoreRepository;
    private final MatchRepository matchRepository;
    private final TournamentCategoryRepository tournamentCategoryRepository;
    @Lazy private final StandingService standingService;

    @Transactional
    public ScoringDto.ConfigResponse saveConfig(Long tournamentCategoryId, ScoringDto.ConfigRequest request) {
        TournamentCategory category = tournamentCategoryRepository.findById(tournamentCategoryId)
                .orElseThrow(() -> new IllegalArgumentException("Category not found: " + tournamentCategoryId));

        ScoringConfig config = scoringConfigRepository
                .findByTournamentCategory_Id(tournamentCategoryId)
                .orElse(new ScoringConfig());

        config.setTournamentCategory(category);
        config.setBestOf(request.getBestOf());
        config.setPointsToWin(request.getPointsToWin());
        config.setWinByPoints(request.getWinByPoints());
        config.setMaxPoints(request.getMaxPoints());

        return toConfigResponse(scoringConfigRepository.save(config));
    }

    public ScoringDto.ConfigResponse getConfig(Long tournamentCategoryId) {
        return toConfigResponse(findConfigOrDefault(tournamentCategoryId));
    }

    @Transactional
    public ScoringDto.MatchScoreResponse submitScores(Long matchId, ScoringDto.SubmitScoresRequest request) {
        Match match = matchRepository.findById(matchId)
                .orElseThrow(() -> new IllegalArgumentException("Match not found: " + matchId));

        if (match.getStatus() == Match.Status.COMPLETED) {
            throw new IllegalArgumentException("Match is already completed");
        }

        ScoringConfig config = findConfigOrDefault(match.getGroup().getTournamentCategory().getId());
        validateScores(request.getGames(), config);

        // replace existing scores
        gameScoreRepository.deleteByMatch_Id(matchId);
        List<GameScore> saved = request.getGames().stream().map(g -> {
            GameScore gs = new GameScore();
            gs.setMatch(match);
            gs.setGameNumber(g.getGameNumber());
            gs.setScoreParticipantOne(g.getScoreParticipantOne());
            gs.setScoreParticipantTwo(g.getScoreParticipantTwo());
            return gs;
        }).toList();
        gameScoreRepository.saveAll(saved);

        // determine winner and complete match if enough games won
        int winsNeeded = (config.getBestOf() / 2) + 1;
        int winsOne = 0, winsTwo = 0;
        for (GameScore gs : saved) {
            if (gs.getScoreParticipantOne() > gs.getScoreParticipantTwo()) winsOne++;
            else winsTwo++;
        }

        if (winsOne >= winsNeeded || winsTwo >= winsNeeded) {
            match.setStatus(Match.Status.COMPLETED);
            matchRepository.save(match);
            standingService.updateStandings(match, saved, winsOne, winsTwo);
        } else {
            match.setStatus(Match.Status.IN_PROGRESS);
            matchRepository.save(match);
        }

        return toMatchScoreResponse(match, saved, winsOne, winsTwo);
    }

    public ScoringDto.MatchScoreResponse getMatchScores(Long matchId) {
        Match match = matchRepository.findById(matchId)
                .orElseThrow(() -> new IllegalArgumentException("Match not found: " + matchId));
        List<GameScore> games = gameScoreRepository.findByMatch_IdOrderByGameNumber(matchId);
        int winsOne = 0, winsTwo = 0;
        for (GameScore gs : games) {
            if (gs.getScoreParticipantOne() > gs.getScoreParticipantTwo()) winsOne++;
            else winsTwo++;
        }
        return toMatchScoreResponse(match, games, winsOne, winsTwo);
    }

    // --- private helpers ---

    private void validateScores(List<ScoringDto.GameScoreRequest> games, ScoringConfig config) {
        if (games.size() > config.getBestOf()) {
            throw new IllegalArgumentException("Cannot submit more than " + config.getBestOf() + " games");
        }
        for (ScoringDto.GameScoreRequest g : games) {
            int s1 = g.getScoreParticipantOne(), s2 = g.getScoreParticipantTwo();
            if (s1 == s2) throw new IllegalArgumentException("Game " + g.getGameNumber() + " cannot end in a draw");
            int max = Math.max(s1, s2), min = Math.min(s1, s2);
            boolean validWin = (max == config.getPointsToWin() && (max - min) >= config.getWinByPoints())
                    || (max == config.getMaxPoints() && (max - min) >= 1);
            if (!validWin) throw new IllegalArgumentException(
                    "Invalid score for game " + g.getGameNumber() + ": " + s1 + "-" + s2);
        }
    }

    private ScoringConfig findConfigOrDefault(Long tournamentCategoryId) {
        return scoringConfigRepository.findByTournamentCategory_Id(tournamentCategoryId)
                .orElseGet(() -> {
                    ScoringConfig def = new ScoringConfig();
                    tournamentCategoryRepository.findById(tournamentCategoryId)
                            .ifPresent(def::setTournamentCategory);
                    return def;
                });
    }

    private ScoringDto.MatchScoreResponse toMatchScoreResponse(Match match, List<GameScore> games,
                                                                 int winsOne, int winsTwo) {
        ScoringDto.MatchScoreResponse res = new ScoringDto.MatchScoreResponse();
        res.setMatchId(match.getId());
        res.setMatchStatus(match.getStatus().name());
        res.setGamesWonByOne(winsOne);
        res.setGamesWonByTwo(winsTwo);
        if (match.getStatus() == Match.Status.COMPLETED) {
            res.setWinner(winsOne > winsTwo ? "PARTICIPANT_ONE" : "PARTICIPANT_TWO");
        }
        res.setGames(games.stream().map(g -> {
            ScoringDto.GameScoreResponse gr = new ScoringDto.GameScoreResponse();
            gr.setId(g.getId());
            gr.setGameNumber(g.getGameNumber());
            gr.setScoreParticipantOne(g.getScoreParticipantOne());
            gr.setScoreParticipantTwo(g.getScoreParticipantTwo());
            gr.setGameWinner(g.getScoreParticipantOne() > g.getScoreParticipantTwo()
                    ? "PARTICIPANT_ONE" : "PARTICIPANT_TWO");
            return gr;
        }).toList());
        return res;
    }

    private ScoringDto.ConfigResponse toConfigResponse(ScoringConfig c) {
        ScoringDto.ConfigResponse res = new ScoringDto.ConfigResponse();
        res.setId(c.getId());
        if (c.getTournamentCategory() != null) {
            res.setTournamentCategoryId(c.getTournamentCategory().getId());
            res.setCategoryName(c.getTournamentCategory().getCategory().name());
        }
        res.setBestOf(c.getBestOf());
        res.setPointsToWin(c.getPointsToWin());
        res.setWinByPoints(c.getWinByPoints());
        res.setMaxPoints(c.getMaxPoints());
        return res;
    }
}
