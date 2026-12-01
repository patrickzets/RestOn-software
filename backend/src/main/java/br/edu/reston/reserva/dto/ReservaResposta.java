package br.edu.reston.reserva.dto;

import java.math.BigDecimal;
import java.time.Instant;

import br.edu.reston.reserva.Reserva;
import br.edu.reston.reserva.StatusReserva;

// Dados de retorno da reserva com ocultação condicional do telefone, sinalização de atraso e valor antecipado
public record ReservaResposta(
        Long id,
        Long mesaId,
        int mesaNumero,
        String nomeCliente,
        String telefone,
        int qtdPessoas,
        Instant inicio,
        Instant fim,
        StatusReserva status,
        boolean atrasada,
        BigDecimal valorAntecipado,
        Instant criadoEm) {

    // O telefone só sai para perfis autorizados em conformidade com a LGPD; para os demais vai nulo
    public static ReservaResposta de(Reserva r, boolean mostrarTelefone, boolean atrasada, BigDecimal valorAntecipado) {
        return new ReservaResposta(r.getId(), r.getMesa().getId(), r.getMesa().getNumero(), r.getNomeCliente(),
                mostrarTelefone ? r.getTelefone() : null, r.getQtdPessoas(), r.getInicio(), r.getFim(),
                r.getStatus(), atrasada, valorAntecipado, r.getCriadoEm());
    }
}
