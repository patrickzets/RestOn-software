package br.edu.reston.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Credenciais enviadas para iniciar a sessão HTTP (limites acompanham o schema do banco e protegem contra payloads abusivos)
public record LoginRequest(
        @NotBlank(message = "Informe o login.")
        @Size(max = 60, message = "Login muito longo.")
        String login,

        @NotBlank(message = "Informe a senha.")
        @Size(max = 200, message = "Senha muito longa.")
        String senha) {
}
