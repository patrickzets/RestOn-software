package br.edu.reston.atendimento.dto;

import java.time.Instant;

import br.edu.reston.atendimento.Atendimento;

// Dados públicos de um atendimento retornados pela API (reservaId e encerradoEm podem ser nulos)
public record AtendimentoResposta(
        Long id,
        Long mesaId,
        int mesaNumero,
        Long reservaId,
        Instant abertoEm,
        Instant encerradoEm) {

    // Converte a entidade de domínio para o DTO achatando os dados da mesa e da reserva
    public static AtendimentoResposta de(Atendimento a) {
        return new AtendimentoResposta(a.getId(), a.getMesa().getId(), a.getMesa().getNumero(),
                a.getReserva() == null ? null : a.getReserva().getId(), a.getAbertoEm(), a.getEncerradoEm());
    }
}
