package br.edu.reston.pedido.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

// Lista validada de itens enviados em um novo pedido, limitada a 60 registros por envio
public record NovoPedidoRequest(
        @NotEmpty(message = "Escolha pelo menos um item.")
        @Size(max = 60, message = "Um envio pode ter no máximo 60 itens.")
        List<@Valid ItemRequest> itens) {
}
