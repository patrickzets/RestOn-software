package br.edu.reston.comanda;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Locale;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.reston.atendimento.Atendimento;
import br.edu.reston.atendimento.AtendimentoRepository;
import br.edu.reston.auditoria.AuditoriaService;
import br.edu.reston.auth.FuncionarioDetalhes;
import br.edu.reston.caixa.PagamentoRepository;
import br.edu.reston.caixa.StatusPagamento;
import br.edu.reston.caixa.dto.PagamentoResposta;
import br.edu.reston.comanda.dto.ComandaResposta;
import br.edu.reston.configuracao.ConfiguracaoService;
import br.edu.reston.erro.NaoEncontradoException;
import br.edu.reston.erro.RegraDeNegocioException;
import br.edu.reston.pedido.ItemPedido;
import br.edu.reston.pedido.ItemPedidoRepository;
import br.edu.reston.pedido.PedidoRepository;
import br.edu.reston.pedido.dto.PedidoResposta;
import br.edu.reston.tempo.MesasAlteradas;

@Service
public class ComandaService {

    // Limite de resultados quando a consulta não possui um atendimento específico.
    private static final int LIMITE_DA_LISTA = 200;

    // Guarda os três valores utilizados para calcular a conta.
    public record Totais(BigDecimal subtotal, BigDecimal taxa, BigDecimal total) {
    }

    // Repositorios e serviços utilizados nas operações das comandas.
    private final ComandaRepository repositorio;
    private final AtendimentoRepository atendimentos;
    private final PedidoRepository pedidos;
    private final ItemPedidoRepository itens;
    private final PagamentoRepository pagamentos;
    private final ConfiguracaoService configuracao;
    private final AuditoriaService auditoria;
    private final ApplicationEventPublisher eventos;

    // Recebe as dependencias necessárias para trabalhar com comandas,
    // pedidos, pagamentos e demais operações do sistema.
    public ComandaService(ComandaRepository repositorio, AtendimentoRepository atendimentos, PedidoRepository pedidos,
                          ItemPedidoRepository itens, PagamentoRepository pagamentos, ConfiguracaoService configuracao,
                          AuditoriaService auditoria, ApplicationEventPublisher eventos) {
        this.repositorio = repositorio;
        this.atendimentos = atendimentos;
        this.pedidos = pedidos;
        this.itens = itens;
        this.pagamentos = pagamentos;
        this.configuracao = configuracao;
        this.auditoria = auditoria;
        this.eventos = eventos;
    }

    // Abre uma nova comanda dentro de um atendimento que já existe.
    @Transactional
    public ComandaResposta abrir(Long atendimentoId, String nomeCliente, FuncionarioDetalhes autor) {
        Atendimento atendimento = atendimentos.findById(atendimentoId)
                .orElseThrow(() -> new NaoEncontradoException("Atendimento não encontrado."));

        // Não permite abrir novas comandas em um atendimento que já foi encerrado.
        if (atendimento.getEncerradoEm() != null) {
            throw new RegraDeNegocioException("Este atendimento já foi encerrado.");
        }

        // Define o número do cliente e gera um código único para a comanda.
        int numero = repositorio.maiorNumeroDeCliente(atendimentoId) + 1;
        String codigo = String.format("C-%05d", repositorio.proximoNumeroDeCodigo());

        // Caso o nome não seja informado, ele fica como null.
        String nome = nomeCliente == null || nomeCliente.isBlank() ? null : nomeCliente.trim();

        Comanda comanda = repositorio.save(new Comanda(codigo, atendimento, numero, nome, autor.getId(), configuracao.taxaDeServico()));

        // Se for a primeira comanda do atendimento, verifica se existe algum pagamento
        // antecipado da reserva para vincular esse valor a ela.
        if (numero == 1 && atendimento.getReserva() != null) {
            pagamentos.findByReservaIdAndComandaIsNullAndStatus(atendimento.getReserva().getId(), StatusPagamento.CONFIRMADO)
                    .forEach(pagamento -> pagamento.setComanda(comanda));
        }

        // Registra a abertura na auditoria e avisa o restante do sistema
        // que houve uma alteração nas mesas.
        auditoria.registrar(autor.getId(), autor.getUsername(), "COMANDA_ABERTA", "comanda", String.valueOf(comanda.getId()),
                codigo + ", mesa=" + atendimento.getMesa().getNumero() + ", cliente=" + numero);
        eventos.publishEvent(new MesasAlteradas());
        return resposta(comanda, false);
    }

    // Permite consultar as comandas usando alguns filtros.
    // Quando não é informado um atendimento, traz somente as mais recentes.
    @Transactional(readOnly = true)
    public List<ComandaResposta> listar(Long atendimentoId, Integer mesaNumero, String codigo, StatusComanda status) {
        List<Comanda> lista = atendimentoId != null
                ? repositorio.findByAtendimentoIdOrderByNumeroClienteAsc(atendimentoId)
                : repositorio.findAllByOrderByAbertaEmDesc(PageRequest.of(0, LIMITE_DA_LISTA));

        // Deixa o código em minúsculo para facilitar a busca, sem depender
        // de como o usuário digitou as letras.
        String busca = codigo == null ? "" : codigo.trim().toLowerCase(Locale.ROOT);

        return lista.stream()
                .filter(c -> status == null || c.getStatus() == status)
                .filter(c -> mesaNumero == null || c.getAtendimento().getMesa().getNumero() == mesaNumero)
                .filter(c -> busca.isEmpty() || c.getCodigo().toLowerCase(Locale.ROOT).contains(busca))
                .map(c -> resposta(c, false))
                .toList();
    }

    // Retorna os dados de uma comanda específica, incluindo seus detalhes.
    @Transactional(readOnly = true)
    public ComandaResposta detalhe(Long id) {
        return resposta(buscar(id), true);
    }

    // O cancelamento só é permitido quando a comanda ainda não possui itens
    // nem pagamentos registrados.
    @Transactional
    public ComandaResposta cancelar(Long id, FuncionarioDetalhes autor) {
        Comanda comanda = buscar(id);

        if (comanda.getStatus() != StatusComanda.ABERTA) {
            throw new RegraDeNegocioException("Só dá para cancelar uma comanda que está aberta.");
        }

        // Se já existem itens lançados, eles precisam ser cancelados primeiro.
        if (itens.existsByComandaIdAndCanceladoFalse(id)) {
            throw new RegraDeNegocioException("Esta comanda tem itens. Cancele os itens antes de cancelar a comanda.");
        }

        // Também não permite cancelar enquanto existir algum pagamento confirmado.
        // Nesse caso, primeiro é necessário realizar o estorno.
        if (pagamentos.somaConfirmadaDaComanda(id).signum() > 0) {
            throw new RegraDeNegocioException("Esta comanda tem pagamento registrado. Estorne o pagamento antes de cancelar.");
        }

        comanda.setStatus(StatusComanda.CANCELADA);

        auditoria.registrar(autor.getId(), autor.getUsername(), "COMANDA_CANCELADA", "comanda", String.valueOf(id), comanda.getCodigo());
        eventos.publishEvent(new MesasAlteradas());
        return resposta(comanda, false);
    }

    // Permite retirar ou restaurar a taxa de serviço de uma comanda.
    // O motivo precisa ser informado quando a taxa for removida.
    @Transactional
    public ComandaResposta alterarTaxa(Long id, boolean removida, String motivo, FuncionarioDetalhes autor) {
        Comanda comanda = buscar(id);

        if (comanda.getStatus() != StatusComanda.ABERTA) {
            throw new RegraDeNegocioException("Só dá para mudar a taxa de uma comanda aberta.");
        }

        // Exige uma justificativa para que a remoção da taxa fique registrada.
        if (removida && (motivo == null || motivo.trim().length() < 3)) {
            throw new RegraDeNegocioException("Informe o motivo para remover a taxa de serviço.");
        }

        comanda.setTaxaRemovida(removida);

        // Depois de alterar a taxa, recalcula o total para conferir se os pagamentos
        // já recebidos não ultrapassam o novo valor da comanda.
        Totais novos = totais(comanda);
        if (pagamentos.somaConfirmadaDaComanda(id).compareTo(novos.total()) > 0) {
            // Volta a taxa para o estado anterior caso a alteração não possa ser feita.
            comanda.setTaxaRemovida(!removida);
            throw new RegraDeNegocioException("Já foi pago mais do que o novo total. Estorne um pagamento antes de mudar a taxa.");
        }

        auditoria.registrar(autor.getId(), autor.getUsername(), removida ? "TAXA_REMOVIDA" : "TAXA_RESTAURADA", "comanda",
                String.valueOf(id), comanda.getCodigo() + (removida ? ", motivo=" + motivo.trim() : ""));
        eventos.publishEvent(new MesasAlteradas());
        return resposta(comanda, false);
    }

    // Calcula o subtotal, a taxa de serviço e o valor total da comanda.
    public Totais totais(Comanda comanda) {

        // Se a comanda já foi fechada, utiliza os valores que foram salvos
        // naquele momento, sem fazer os cálculos novamente.
        if (comanda.getStatus() == StatusComanda.FECHADA && comanda.getTotalFinal() != null) {
            return new Totais(comanda.getSubtotalFinal(), comanda.getTaxaValorFinal(), comanda.getTotalFinal());
        }

        // Soma os valores dos itens que ainda não foram cancelados.
        BigDecimal subtotal = itens.findByComandaIdAndCanceladoFalse(comanda.getId()).stream()
                .map(ItemPedido::subtotal).reduce(BigDecimal.ZERO, BigDecimal::add);

        // Se a taxa foi removida, seu valor fica zerado.
        // Caso contrário, calcula o percentual sobre o subtotal.
        BigDecimal taxa = comanda.isTaxaRemovida()
                ? BigDecimal.ZERO
                : subtotal.multiply(comanda.getTaxaPercentual()).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

        return new Totais(subtotal, taxa, subtotal.add(taxa));
    }

    // Monta o objeto de resposta que será enviado para o frontend.
    public ComandaResposta resposta(Comanda comanda, boolean comDetalhes) {
        Totais totais = totais(comanda);
        BigDecimal pago = pagamentos.somaConfirmadaDaComanda(comanda.getId());

        // Os pedidos e pagamentos só são carregados quando a consulta solicita os detalhes.
        // Nas listagens, essas informações não precisam ser retornadas.
        List<PedidoResposta> pedidosDaComanda = comDetalhes ? pedidos.daComanda(comanda.getId()).stream().map(PedidoResposta::de).toList() : null;
        List<PagamentoResposta> pagamentosDaComanda = comDetalhes
                ? pagamentos.findByComandaIdOrderByCriadoEmAsc(comanda.getId()).stream().map(PagamentoResposta::de).toList()
                : null;

        return ComandaResposta.de(comanda, totais.subtotal(), totais.taxa(), pago, pedidosDaComanda, pagamentosDaComanda);
    }

    // Busca uma comanda pelo ID informado.
    private Comanda buscar(Long id) {
        return repositorio.findById(id).orElseThrow(() -> new NaoEncontradoException("Comanda não encontrada."));
    }
}