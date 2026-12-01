package br.edu.reston.caixa;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.edu.reston.auth.FuncionarioDetalhes;
import br.edu.reston.caixa.dto.AbrirTurnoRequest;
import br.edu.reston.caixa.dto.AnteciparRequest;
import br.edu.reston.caixa.dto.ComprovanteResposta;
import br.edu.reston.caixa.dto.FecharTurnoRequest;
import br.edu.reston.caixa.dto.MotivoRequest;
import br.edu.reston.caixa.dto.PagamentoRequest;
import br.edu.reston.caixa.dto.PagamentoResposta;
import br.edu.reston.caixa.dto.TaxaRequest;
import br.edu.reston.caixa.dto.TurnoResposta;
import br.edu.reston.comanda.ComandaService;
import br.edu.reston.comanda.dto.ComandaResposta;
import jakarta.validation.Valid;

// Controlador responsável pelas operações relacionadas ao caixa e aos pagamentos.
@RestController
@RequestMapping("/api/v1")
public class CaixaController {

    /* Serviços utilizaados para executar as operações de caixa,
     pagamentos e gerenciament das comandas. */
    private final CaixaService turnos;
    private final PagamentoService pagamentos;
    private final ComandaService comandas;

    /* Recebe os serviços necessários para o funcionamento do controller.
     A injeção é feita pelo próprio Spring através do construtor. */
    public CaixaController(CaixaService turnos, PagamentoService pagamentos, ComandaService comandas) {
        this.turnos = turnos;
        this.pagamentos = pagamentos;
        this.comandas = comandas;
    }

    // Abre um novo turno de caixa utilizando o valor inicial informado.
    // O funcionário autenticado fica registrado como responsável pela abertura.
    @PostMapping("/caixa/turnos")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'GERENTE', 'CAIXA')")
    public TurnoResposta abrirTurno(@Valid @RequestBody AbrirTurnoRequest dados, @AuthenticationPrincipal FuncionarioDetalhes autor) {
        return turnos.abrir(dados.valorInicial(), autor);
    }

    /* Busca o turno de caixa que está aberto no momento,
     caso não exista nenhum turno aberto, retorna 204.*/
    @GetMapping("/caixa/turno-atual")
    @PreAuthorize("hasAnyRole('ADMIN', 'GERENTE', 'CAIXA')")
    public ResponseEntity<TurnoResposta> turnoAtual() {
        return turnos.turnoAtual().map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.noContent().build());
    }

     /*Essa consulta fica disponível apenas para administradores e gerentes.*/
    @GetMapping("/caixa/turnos")
    @PreAuthorize("hasAnyRole('ADMIN', 'GERENTE')")
    public List<TurnoResposta> historico() {
        return turnos.historico();
    }

    // Realiza o fechamento de um turno de caixa.
    @PostMapping("/caixa/turnos/{id}/fechar")
    @PreAuthorize("hasAnyRole('ADMIN', 'GERENTE', 'CAIXA')")
    public TurnoResposta fecharTurno(@PathVariable Long id, @Valid @RequestBody FecharTurnoRequest dados,
                                     @AuthenticationPrincipal FuncionarioDetalhes autor) {
        return turnos.fechar(id, dados.valorContado(), autor);
    }

    // Registra um pagamento para uma comanda específica.
    @PostMapping("/comandas/{id}/pagamentos")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'GERENTE', 'CAIXA')")
    public PagamentoResposta pagar(@PathVariable Long id, @Valid @RequestBody PagamentoRequest dados,
                                   @AuthenticationPrincipal FuncionarioDetalhes autor) {
        return pagamentos.pagar(id, dados, autor);
    }

    // Finaliza uma comanda depois que o pagamento é realizado.
    @PostMapping("/comandas/{id}/fechar")
    @PreAuthorize("hasAnyRole('ADMIN', 'GERENTE', 'CAIXA')")
    public ComandaResposta fecharComanda(@PathVariable Long id, @AuthenticationPrincipal FuncionarioDetalhes autor) {
        return pagamentos.fechar(id, autor);
    }

    /* Gera o comprovante da comanda, permitindo que o cliente confira os valores.
     O garçom também pode acessar essa funcionalidade para apresentar a conta.*/
    @GetMapping("/comandas/{id}/comprovante")
    @PreAuthorize("hasAnyRole('ADMIN', 'GERENTE', 'CAIXA', 'GARCOM')")
    public ComprovanteResposta comprovante(@PathVariable Long id) {
        return pagamentos.comprovante(id);
    }

    // Permite alterar a taxa de serviço de uma comanda.
    @PatchMapping("/comandas/{id}/taxa")
    @PreAuthorize("hasAnyRole('ADMIN', 'GERENTE')")
    public ComandaResposta alterarTaxa(@PathVariable Long id, @Valid @RequestBody TaxaRequest dados,
                                       @AuthenticationPrincipal FuncionarioDetalhes autor) {
        return comandas.alterarTaxa(id, dados.removida(), dados.motivo(), autor);
    }

    // Realiza o estorno de um pagamento já registrado.
    @PostMapping("/pagamentos/{id}/estornar")
    @PreAuthorize("hasAnyRole('ADMIN', 'GERENTE')")
    public PagamentoResposta estornar(@PathVariable Long id, @Valid @RequestBody MotivoRequest dados,
                                      @AuthenticationPrincipal FuncionarioDetalhes autor) {
        return pagamentos.estornar(id, dados.motivo(), autor);
    }

    // Registra um pagamento antecipado de uma reserva.
    @PostMapping("/reservas/{id}/pagamento-antecipado")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'GERENTE')")
    public PagamentoResposta anteciparPagamento(@PathVariable Long id, @Valid @RequestBody AnteciparRequest dados,
                                                @AuthenticationPrincipal FuncionarioDetalhes autor) {
        return pagamentos.antecipar(id, dados.metodo(), dados.valor(), autor);
    }
}