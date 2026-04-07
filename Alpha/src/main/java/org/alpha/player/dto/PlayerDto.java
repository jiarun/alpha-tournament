package org.alpha.player.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.alpha.player.entity.Player;

import java.time.LocalDate;

public class PlayerDto {

    @Data
    public static class CreateRequest {
        @NotBlank private String fullName;
        @NotNull  private LocalDate dateOfBirth;
        @NotNull  private Player.Gender gender;
        @NotBlank @Email private String email;
        @NotBlank private String contactNumber;
        private String clubName;
    }

    @Data
    public static class PlayerResponse {
        private Long id;
        private String fullName;
        private LocalDate dateOfBirth;
        private String gender;
        private String email;
        private String contactNumber;
        private String clubName;
    }
}
