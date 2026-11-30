package br.edu.reston.atendimento;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.edu.reston.atendimento.dto.AtendimentoResposta;
import br.edu.reston.atendimento.dto.TrocarMesaRequest;
import br.edu.reston.auth.FuncionarioDetalhes;
import jakarta.validation.Valid;

// Toda a gestão de atendimento de salão é restrita à equipe operacional e gerência
@RestController
@RequestMapping("/api/v1")
@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE', 'GARCOM')")
public class AtendimentoController {

    private final AtendimentoService servico;

    public AtendimentoController(AtendimentoService servico) {
        this.servico = servico;
    }

    // Inicia um novo atendimento na mesa (avulso ou vinculado a uma reserva ativa)
    @PostMapping("/mesas/{mesaId}/atendimentos")
    @ResponseStatus(HttpStatus.CREATED)
    public AtendimentoResposta abrir(@PathVariable Long mesaId, @AuthenticationPrincipal FuncionarioDetalhes autor) {
        return servico.abrir(mesaId, autor);
    }

    // Transfere o atendimento em andamento e suas comandas para outra mesa livre
    @PostMapping("/atendimentos/{id}/trocar-mesa")
    public AtendimentoResposta trocarMesa(@PathVariable Long id, @Valid @RequestBody TrocarMesaRequest dados,
            @AuthenticationPrincipal FuncionarioDetalhes autor) {
        return servico.trocarMesa(id, dados.novaMesaId(), autor);
    }

    // Finaliza o atendimento e libera a mesa (exige comandas já fechadas/pagas)
    @PostMapping("/atendimentos/{id}/encerrar")
    public AtendimentoResposta encerrar(@PathVariable Long id, @AuthenticationPrincipal FuncionarioDetalhes autor) {
        return servico.encerrar(id, autor);
    }
}
