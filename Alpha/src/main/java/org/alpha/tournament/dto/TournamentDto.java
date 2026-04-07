package org.alpha.tournament.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.alpha.tournament.entity.TournamentCategory;

import java.time.LocalDate;
import java.util.List;

public class TournamentDto {

    @Data
    public static class CreateRequest {
        @NotBlank private String name;
        @NotBlank private String venue;
        @NotNull  private LocalDate startDate;
        @NotNull  private LocalDate endDate;
        @NotEmpty private List<CategoryRequest> categories;
    }

    @Data
    public static class CategoryRequest {
        @NotNull private TournamentCategory.Category category;
        private int maxPlayers = 32;
    }

    @Data
    public static class TournamentResponse {
        private Long id;
        private String name;
        private String venue;
        private LocalDate startDate;
        private LocalDate endDate;
        private String status;
        private List<CategoryResponse> categories;
    }

    @Data
    public static class CategoryResponse {
        private Long id;
        private String category;
        private int maxPlayers;
    }
}
