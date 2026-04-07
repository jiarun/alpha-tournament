package org.alpha.scoring.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

public class ScoringDto {

    @Data
    public static class ConfigRequest {
        @Min(1) private int bestOf = 3;
        @Min(1) private int pointsToWin = 21;
        @Min(1) private int winByPoints = 2;
        @Min(1) private int maxPoints = 30;
    }

    @Data
    public static class ConfigResponse {
        private Long id;
        private Long tournamentCategoryId;
        private String categoryName;
        private int bestOf;
        private int pointsToWin;
        private int winByPoints;
        private int maxPoints;
    }

    @Data
    public static class GameScoreRequest {
        @NotNull private Integer gameNumber;
        @Min(0)  private int scoreParticipantOne;
        @Min(0)  private int scoreParticipantTwo;
    }

    @Data
    public static class SubmitScoresRequest {
        @NotNull private List<GameScoreRequest> games;
    }

    @Data
    public static class GameScoreResponse {
        private Long id;
        private int gameNumber;
        private int scoreParticipantOne;
        private int scoreParticipantTwo;
        private String gameWinner; // PARTICIPANT_ONE, PARTICIPANT_TWO
    }

    @Data
    public static class MatchScoreResponse {
        private Long matchId;
        private String matchStatus;
        private String winner; // PARTICIPANT_ONE, PARTICIPANT_TWO, or null if not completed
        private List<GameScoreResponse> games;
        private int gamesWonByOne;
        private int gamesWonByTwo;
    }
}
