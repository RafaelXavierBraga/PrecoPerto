package com.precoperto.dto;

import jakarta.validation.constraints.*;
import lombok.*;


// ─── Auth ────────────────────────────────────────────────
public class AuthDTOs {

    @Getter @Setter
    public static class RegisterRequest {
        @NotBlank(message = "Nome obrigatorio")
        @Size(min = 2, max = 100)
        private String nome;

        @NotBlank @Email(message = "Email invalido")
        private String email;

        @NotBlank @Size(min = 6, message = "Senha deve ter no minimo 6 caracteres")
        private String senha;
    }

    @Getter @Setter
    public static class LoginRequest {
        @NotBlank @Email
        private String email;

        @NotBlank
        private String senha;
    }

    @Getter @AllArgsConstructor
    public static class AuthResponse {
        private String token;
        private String nome;
        private String email;
    }
}

