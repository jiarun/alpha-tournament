package org.alpha.knockout.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.alpha.knockout.entity.KnockoutMatch;

import java.time.LocalDateTime;
import java.util.List;

public class KnockoutDto {

    @Data
    public static class GenerateRequest {
        private boolean thirdPlaceMatch = false;
    }

    @Data
    public static class BracketResponse {
        private Long bracketId;
        private Long tournamentCategoryId;
        private String categoryName;
        private int totalRounds;
        private boolean thirdPlaceMatch;
        private List<RoundResponse> rounds;
    }

    @Data
    public static class RoundResponse {
        private int round;
        private String roundName; // Final, Semi Final, Quarter Final, Round of 16
        private List<KnockoutMatchResponse> matches;
    }

    @Data
    public static class KnockoutMatchResponse {
        private Long id;
        private int round;
        private int position;
        private boolean thirdPlace;
        private String status;
        private String type; // SINGLES or DOUBLES
        private LocalDateTime scheduledTime;
        private String courtName;
        // participant one
        private ParticipantInfo participantOne;
        private boolean participantOneBye;
        // participant two
        private ParticipantInfo participantTwo;
        private boolean participantTwoBye;
        // winner
        private ParticipantInfo winner;
    }

    @Data
    public static class ParticipantInfo {
        private Long id;
        private String name;
        private String partnerName; // doubles only
        private String clubName;    // singles only
    }

    @Data
    public static class SubmitScoresRequest {
        @NotNull private List<GameScoreRequest> games;
    }

    @Data
    public static class GameScoreRequest {
        @NotNull private Integer gameNumber;
        private int scoreParticipantOne;
        private int scoreParticipantTwo;
    }

    @Data
    public static class PodiumResponse {
        private Long tournamentCategoryId;
        private String categoryName;
        private ParticipantInfo first;
        private ParticipantInfo second;
        private ParticipantInfo third; // null if no third place match
    }

    @Data
    public static class OverrideCourtRequest {
        @NotNull private Long courtId;
        private LocalDateTime scheduledTime;
    }
}
