package org.alpha.group.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.alpha.group.entity.Group;

import java.util.List;

public class GroupDto {

    @Data
    public static class GenerateRequest {
        @NotNull private Group.Format format;
        @Min(2)  private int groupSize;
    }

    @Data
    public static class MoveEntryRequest {
        @NotNull private Long targetGroupId;
    }

    @Data
    public static class GroupResponse {
        private Long id;
        private String name;
        private String format;
        private Long tournamentCategoryId;
        private String categoryName;
        private List<EntryResponse> entries;
    }

    @Data
    public static class EntryResponse {
        private Long id;
        private int seedNumber;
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
    }
}
