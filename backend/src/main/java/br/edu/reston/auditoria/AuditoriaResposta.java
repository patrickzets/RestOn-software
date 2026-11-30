package br.edu.reston.auditoria;

import java.time.Instant;

// Dados públicos de um registro de auditoria expostos pela API (omite o ID interno do funcionário)
public record AuditoriaResposta(
        Long id,
        Instant em,
        String login,
        String acao,
        String entidade,
        String entidadeId,
        String detalhes,
        String ip) {

    // Converte a entidade AuditLog para o formato de resposta
    public static AuditoriaResposta de(AuditLog log) {
        return new AuditoriaResposta(log.getId(), log.getEm(), log.getLogin(), log.getAcao(), log.getEntidade(),
                log.getEntidadeId(), log.getDetalhes(), log.getIp());
    }
}
