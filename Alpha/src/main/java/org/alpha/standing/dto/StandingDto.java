package org.alpha.standing.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

public class StandingDto {

    @Data
    public static class StandingResponse {
        private Long id;
        private int rank;
        private String type; // SINGLES or DOUBLES
        // singles
        private Long playerId;
        private String playerName;
        private String clubName;
        // doubles
        private Long teamId;
        private String teamName;
        private String playerOneName;
        private String playerTwoName;
        // stats
        private int matchesPlayed;
        private int wins;
        private int losses;
        private int gamesWon;
        private int gamesLost;
        private int pointsScored;
        private int pointsConceded;
        private double gameRatio;
        private double pointRatio;
        private boolean advanced;
    }

    @Data
    public static class GroupStandingResponse {
        private Long groupId;
        private String groupName;
        private List<StandingResponse> standings;
    }

    @Data
    public static class AdvancementRequest {
        @NotNull private Long tournamentCategoryId;
        @Min(1)  private int advancePerGroup;
    }
}
