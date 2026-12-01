package br.edu.reston.pedido.dto;

import br.edu.reston.pedido.StatusPedido;
import jakarta.validation.constraints.NotNull;

// Novo estado informado na atualização do fluxo de preparo ou entrega do pedido
public record StatusPedidoRequest(
        @NotNull(message = "Informe o novo status.")
        StatusPedido status) {
}
