package org.alpha.registration.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

public class RegistrationDto {

    @Data
    public static class SinglesRequest {
        @NotNull private Long playerId;
        @NotNull private Long tournamentCategoryId;
    }

    @Data
    public static class DoublesRequest {
        @NotNull private Long playerOneId;
        @NotNull private Long playerTwoId;
        @NotNull private Long tournamentCategoryId;
        private String teamName;
    }

    @Data
    public static class RegistrationResponse {
        private Long id;
        private String type; // SINGLES or DOUBLES
        private String status;
        private String category;
        private Long tournamentId;
        private String tournamentName;
        // singles
        private PlayerInfo player;
        // doubles
        private PlayerInfo playerOne;
        private PlayerInfo playerTwo;
        private String teamName;
    }

    @Data
    public static class PlayerInfo {
        private Long id;
        private String fullName;
        private String email;
        private LocalDate dateOfBirth;
        private String gender;
        private String clubName;
    }
}
