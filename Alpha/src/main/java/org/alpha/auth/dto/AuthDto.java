package org.alpha.auth.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

public class AuthDto {

    @Data
    public static class LoginRequest {
        @NotBlank private String username;
        @NotBlank private String password;
    }

    @Data
    public static class RegisterRequest {
        @NotBlank private String username;
        @NotBlank private String password;
        private String role; // ADMIN or SCORER
    }

    @Data
    public static class AuthResponse {
        private final String token;
        private final String username;
        private final String role;
    }
}
