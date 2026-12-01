package br.edu.reston.pedido.dto;

import jakarta.validation.constraints.NotNull;

// Identificador obrigatório da comanda de destino para transferência de um item do pedido
public record TransferirItemRequest(
        @NotNull(message = "Escolha a comanda de destino.")
        Long comandaDestinoId) {
}
