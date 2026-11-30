package br.edu.reston.auditoria;

import java.util.List;

// Envelope genérico para respostas paginadas da API (índice da página começa em 0)
public record PaginaResposta<T>(List<T> itens, long total, int pagina, int tamanho) {
}
