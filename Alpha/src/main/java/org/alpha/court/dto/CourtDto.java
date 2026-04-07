package org.alpha.court.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

public class CourtDto {

    @Data
    public static class CreateRequest {
        @NotBlank private String name;
        @NotNull  private Long tournamentId;
    }

    @Data
    public static class AllocationRequest {
        @NotNull private Long tournamentCategoryId;
        @Min(1)  private int courtsAllocated;
        @Min(1)  private int hoursPerDay;
        @Min(10) private int matchDurationMins;
    }

    @Data
    public static class CourtResponse {
        private Long id;
        private String name;
        private Long tournamentId;
    }

    @Data
    public static class AllocationResponse {
        private Long id;
        private Long tournamentCategoryId;
        private String categoryName;
        private int courtsAllocated;
        private int hoursPerDay;
        private int matchDurationMins;
    }
}
