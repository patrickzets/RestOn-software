package br.edu.reston.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Dados enviados pelo próprio usuário logado para trocar sua senha;
// o limite de 200 caracteres evita payloads abusivos (regras de complexidade ficam no service)
public record AlterarSenhaRequest(
        @NotBlank(message = "Informe a senha atual.")
        @Size(max = 200, message = "Senha muito longa.")
        String senhaAtual,

        @NotBlank(message = "Informe a nova senha.")
        @Size(max = 200, message = "Senha muito longa.")
        String novaSenha) {
}
