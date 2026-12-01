package br.edu.reston.comanda;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.edu.reston.auth.FuncionarioDetalhes;
import br.edu.reston.comanda.dto.ComandaResposta;
import br.edu.reston.comanda.dto.NovaComandaRequest;
import br.edu.reston.pedido.PedidoService;
import br.edu.reston.pedido.dto.NovoPedidoRequest;
import br.edu.reston.pedido.dto.PedidoResposta;
import jakarta.validation.Valid;

// Controller responsavel pelas operações de comandas e lançamento de pedidos.
@RestController
@RequestMapping("/api/v1")
@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE', 'GARCOM')")
public class ComandaController {

    private final ComandaService servico;
    private final PedidoService pedidos;

    // Recebe os serviços que cuidam das comandas e dos pedidos.
    public ComandaController(ComandaService servico, PedidoService pedidos) {
        this.servico = servico;
        this.pedidos = pedidos;
    }

    // Abre uma nova comanda dentro de um atendimento.
    // O nome do cliente é opcional, então a comanda também pode ser aberta sem essa informação.
    @PostMapping("/atendimentos/{atendimentoId}/comandas")
    @ResponseStatus(HttpStatus.CREATED)
    public ComandaResposta abrir(@PathVariable Long atendimentoId, @Valid @RequestBody(required = false) NovaComandaRequest dados,
                                 @AuthenticationPrincipal FuncionarioDetalhes autor) {
        return servico.abrir(atendimentoId, dados == null ? null : dados.nomeCliente(), autor);
    }

    /* Lista as comandas cadastradas. Os parametros permitem filtrar a buscapor atendimento, mesa, código ou situação da comanda. */
    @GetMapping("/comandas")
    @PreAuthorize("hasAnyRole('ADMIN', 'GERENTE', 'GARCOM', 'CAIXA')")
    public List<ComandaResposta> listar(@RequestParam(required = false) Long atendimentoId,
                                        @RequestParam(required = false) Integer mesa, @RequestParam(required = false) String codigo,
                                        @RequestParam(required = false) StatusComanda status) {
        return servico.listar(atendimentoId, mesa, codigo, status);
    }

    // Retorna os dados completos de uma comanda específica.
    @GetMapping("/comandas/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'GERENTE', 'GARCOM', 'CAIXA')")
    public ComandaResposta detalhe(@PathVariable Long id) {
        return servico.detalhe(id);
    }

    // Cancela uma comanda e identifica qual funcionário realizou a operação.
    @PostMapping("/comandas/{id}/cancelar")
    public ComandaResposta cancelar(@PathVariable Long id, @AuthenticationPrincipal FuncionarioDetalhes autor) {
        return servico.cancelar(id, autor);
    }

    // Lança novos pedidos em uma comanda que já foi aberta.
    // Os itens informados são enviados para o serviço de pedidos realizar o cadastro.
    @PostMapping("/comandas/{id}/pedidos")
    @ResponseStatus(HttpStatus.CREATED)
    public List<PedidoResposta> lancarPedido(@PathVariable Long id, @Valid @RequestBody NovoPedidoRequest dados,
                                             @AuthenticationPrincipal FuncionarioDetalhes autor) {
        return pedidos.criar(id, dados.itens(), autor);
    }
}