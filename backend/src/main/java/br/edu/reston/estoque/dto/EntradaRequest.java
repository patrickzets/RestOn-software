package br.edu.reston.estoque.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// Dados para entrada de estoque, somando a quantidade informada ao saldo atual
public record EntradaRequest(
        @NotNull(message = "Informe a quantidade.")
        @Min(value = 1, message = "A quantidade mínima é 1.")
        @Max(value = 100000, message = "A quantidade deve ser de no máximo 100.000.")
        Integer quantidade,

        // Nota opcional da reposição; se omitida, o serviço grava uma descrição padrão
        @Size(max = 120, message = "A observação pode ter no máximo 120 caracteres.")
        String observacao) {
}
