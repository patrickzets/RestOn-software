package br.edu.reston.atendimento.dto;

import jakarta.validation.constraints.NotNull;

// Dados recebidos na requisição para transferir um atendimento em andamento para outra mesa
public record TrocarMesaRequest(
        @NotNull(message = "Escolha a mesa de destino.")
        Long novaMesaId) {
}
