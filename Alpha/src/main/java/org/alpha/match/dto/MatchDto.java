package org.alpha.match.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.alpha.match.entity.Match;

import java.time.LocalDateTime;

public class MatchDto {

    @Data
    public static class MatchResponse {
        private Long id;
        private int matchNumber;
        private String groupName;
        private Long groupId;
        private String categoryName;
        private Long tournamentId;
        private String status;
        private LocalDateTime scheduledTime;
        private String courtName;
        private Long courtId;
        // singles
        private ParticipantInfo playerOne;
        private ParticipantInfo playerTwo;
        // doubles
        private ParticipantInfo teamOne;
        private ParticipantInfo teamTwo;
        private String type; // SINGLES or DOUBLES
    }

    @Data
    public static class ParticipantInfo {
        private Long id;
        private String name;       // player full name or team name
        private String clubName;   // for singles
        private String partnerName; // for doubles
    }

    @Data
    public static class OverrideCourtRequest {
        @NotNull private Long courtId;
        private LocalDateTime scheduledTime;
    }

    @Data
    public static class UpdateStatusRequest {
        @NotNull private Match.Status status;
    }
}
