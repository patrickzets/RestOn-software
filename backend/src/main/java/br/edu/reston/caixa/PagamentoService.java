package br.edu.reston.caixa;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.reston.atendimento.AtendimentoService;
import br.edu.reston.auditoria.AuditoriaService;
import br.edu.reston.auth.FuncionarioDetalhes;
import br.edu.reston.caixa.dto.ComprovanteResposta;
import br.edu.reston.caixa.dto.PagamentoRequest;
import br.edu.reston.caixa.dto.PagamentoResposta;
import br.edu.reston.comanda.Comanda;
import br.edu.reston.comanda.ComandaRepository;
import br.edu.reston.comanda.ComandaService;
import br.edu.reston.comanda.StatusComanda;
import br.edu.reston.comanda.dto.ComandaResposta;
import br.edu.reston.erro.NaoEncontradoException;
import br.edu.reston.erro.RegraDeNegocioException;
import br.edu.reston.pedido.ItemPedidoRepository;
import br.edu.reston.pedido.StatusPedido;
import br.edu.reston.reserva.Reserva;
import br.edu.reston.reserva.ReservaRepository;
import br.edu.reston.reserva.StatusReserva;
import br.edu.reston.tempo.MesasAlteradas;

// Os pagamentos são simulados, o sistema só registra os valores informados pelo caixa
@Service
public class PagamentoService {

    // formata os valores para o padrão de moeda brasileiro
    private static final NumberFormat REAIS = NumberFormat.getCurrencyInstance(Locale.of("pt", "BR"));

    //Repositorios usados para acessar os dados envolvidos nas operações de pagamento
    private final PagamentoRepository repositorio;
    private final EstornoRepository estornos;
    private final TurnoRepository turnos;
    private final ComandaRepository comandas;
    private final ComandaService comandaService;
    private final ItemPedidoRepository itens;
    private final ReservaRepository reservas;
    private final AtendimentoService atendimentos;
    private final AuditoriaService auditoria;
    private final ApplicationEventPublisher eventos;

    // Recebe tudo que será utilizadas nos métodos da classe
    public PagamentoService(PagamentoRepository repositorio, EstornoRepository estornos, TurnoRepository turnos,
                            ComandaRepository comandas, ComandaService comandaService, ItemPedidoRepository itens, ReservaRepository reservas,
                            AtendimentoService atendimentos, AuditoriaService auditoria, ApplicationEventPublisher eventos) {
        this.repositorio = repositorio;
        this.estornos = estornos;
        this.turnos = turnos;
        this.comandas = comandas;
        this.comandaService = comandaService;
        this.itens = itens;
        this.reservas = reservas;
        this.atendimentos = atendimentos;
        this.auditoria = auditoria;
        this.eventos = eventos;
    }

    // Registra um pagamento na comanda. É possivel dividir a conta em vários pagamentos
    @Transactional
    public PagamentoResposta pagar(Long comandaId, PagamentoRequest dados, FuncionarioDetalhes autor) {
        Comanda comanda = buscarComanda(comandaId);

        // Não permite receber pagamentos de comandas que já foram fechadas ou canceladas.
        if (comanda.getStatus() != StatusComanda.ABERTA) {
            throw new RegraDeNegocioException("A comanda " + comanda.getCodigo() + " não está aberta.");
        }

        CaixaTurno turno = turnos.findByStatus(StatusTurno.ABERTO)
                .orElseThrow(() -> new RegraDeNegocioException("Abra o caixa antes de receber pagamentos."));

        // Calcula quanto ainda falta pagar
        BigDecimal total = comandaService.totais(comanda).total();
        BigDecimal restante = total.subtract(repositorio.somaConfirmadaDaComanda(comandaId));

        if (restante.signum() <= 0) {
            throw new RegraDeNegocioException("Esta comanda já está totalmente paga.");
        }

        // Impede que seja registrado um valor maior do que o restante da conta.
        if (dados.valor().compareTo(restante) > 0) {
            throw new RegraDeNegocioException("O valor é maior do que falta pagar (" + reais(restante) + ").");
        }

        // No dinheiro pode ter troco, já no PIX e cartão o cliente paga o valor exato
        BigDecimal recebido = dados.valor();
        BigDecimal troco = BigDecimal.ZERO;
        if (dados.metodo() == MetodoPagamento.DINHEIRO) {
            recebido = dados.valorRecebido() == null ? dados.valor() : dados.valorRecebido();

            // O valor entregue não pode ser menor do que o valor que será pago pelo cliente
            if (recebido.compareTo(dados.valor()) < 0) {
                throw new RegraDeNegocioException("O valor recebido é menor que o valor a pagar.");
            }

            //a diferença entre o valor entregue e a conta será devolvida como troco
            troco = recebido.subtract(dados.valor());
        } else if (dados.valorRecebido() != null && dados.valorRecebido().compareTo(dados.valor()) != 0) {
            throw new RegraDeNegocioException("Troco só existe em dinheiro.");
        }

        // salva o pagamento vinculado a comanda e ao turno de caixa atual.
        Pagamento pagamento = repositorio.save(new Pagamento(comanda, null, turno, dados.metodo(), OrigemPagamento.CAIXA,
                dados.valor(), recebido, troco, autor.getId()));

        // Guarda os dados da operação na auditoria, incluindo o troco quando houver.
        auditoria.registrar(autor.getId(), autor.getUsername(), "PAGAMENTO_RECEBIDO", "pagamento", String.valueOf(pagamento.getId()),
                comanda.getCodigo() + ", " + dados.metodo() + ", valor=" + dados.valor() + (troco.signum() > 0 ? ", troco=" + troco : ""));
        return PagamentoResposta.de(pagamento);
    }

    // Para fechar uma comanda, não basta estar tudo pago. Os pedidos também precisam estar prontos e entregues
    @Transactional
    public ComandaResposta fechar(Long comandaId, FuncionarioDetalhes autor) {
        Comanda comanda = buscarComanda(comandaId);

        if (comanda.getStatus() != StatusComanda.ABERTA) {
            throw new RegraDeNegocioException("A comanda " + comanda.getCodigo() + " não está aberta.");
        }

        ComandaService.Totais totais = comandaService.totais(comanda);

        // Evita fechar uma comanda que não possui nenhum valor para cobrar.
        if (totais.total().signum() == 0) {
            throw new RegraDeNegocioException("Esta comanda não tem nada a cobrar. Se foi aberta por engano, cancele-a.");
        }

        // Confere se todos os valores já foram pagos
        BigDecimal falta = totais.total().subtract(repositorio.somaConfirmadaDaComanda(comandaId));
        if (falta.signum() > 0) {
            throw new RegraDeNegocioException("Ainda faltam " + reais(falta) + " para fechar a comanda.");
        }

        /* Pedido pronto já é considerado entregue. Só os que ainda estão sendo preparados
         na cozinha ou no bar impedem o fechamento da comanda.*/
        List<StatusPedido> naoEntregues = List.of(StatusPedido.RECEBIDO, StatusPedido.EM_PREPARO);
        if (itens.existsByComandaIdAndCanceladoFalseAndPedidoStatusIn(comandaId, naoEntregues)) {
            throw new RegraDeNegocioException("Ainda há pedidos desta comanda que não ficaram prontos.");
        }

        // Atualiza os dados da comanda e salva os valores finais
        comanda.fechar(totais.subtotal(), totais.taxa(), totais.total());
        auditoria.registrar(autor.getId(), autor.getUsername(), "COMANDA_FECHADA", "comanda", String.valueOf(comandaId),
                comanda.getCodigo() + ", total=" + totais.total());

        // Verifica se ainda existe alguma comanda aberta nesse atendimento
        Long atendimentoId = comanda.getAtendimento().getId();
        if (!comandas.existsByAtendimentoIdAndStatus(atendimentoId, StatusComanda.ABERTA)) {
            atendimentos.encerrar(atendimentoId, autor);
        }

        // Avisa as outras partes do sistema que houve alteração nas mesas
        eventos.publishEvent(new MesasAlteradas());
        return comandaService.resposta(comanda, true);
    }

    // Faz o estorno sem excluir o pagamento original
    @Transactional
    public PagamentoResposta estornar(Long pagamentoId, String motivo, FuncionarioDetalhes autor) {
        Pagamento pagamento = repositorio.findById(pagamentoId)
                .orElseThrow(() -> new NaoEncontradoException("Pagamento não encontrado."));

        // um pagamento que já foi estornado não pode passar pelo processo novamente.
        if (pagamento.getStatus() != StatusPagamento.CONFIRMADO) {
            throw new RegraDeNegocioException("Este pagamento já foi estornado.");
        }

        // ria o registro do estorno e muda o status do pagamento original
        registrarEstorno(pagamento, motivo.trim(), autor);
        auditoria.registrar(autor.getId(), autor.getUsername(), "PAGAMENTO_ESTORNADO", "pagamento", String.valueOf(pagamentoId),
                pagamento.getMetodo() + ", valor=" + pagamento.getValor() + ", motivo=" + motivo.trim());

        eventos.publishEvent(new MesasAlteradas());
        return PagamentoResposta.de(pagamento);
    }

    //Permite receber uma parte do valor da reserva antes da chegada do cliente.
    @Transactional
    public PagamentoResposta antecipar(Long reservaId, MetodoPagamento metodo, BigDecimal valor, FuncionarioDetalhes autor) {
        Reserva reserva = reservas.findById(reservaId).orElseThrow(() -> new NaoEncontradoException("Reserva não encontrada."));

        // Só aceita pagamento antecipado quando a reserva ainda está ativa.
        if (reserva.getStatus() != StatusReserva.ATIVA) {
            throw new RegraDeNegocioException("Só dá para receber antecipado de uma reserva que ainda está ativa.");
        }

        // apenas PIX ou cartão.
        if (metodo == MetodoPagamento.DINHEIRO) {
            throw new RegraDeNegocioException("O pagamento antecipado só pode ser por PIX ou cartão.");
        }

        // cada reserva pode ter apenas um pagamento antecipado
        if (repositorio.somaAntecipadaDaReserva(reservaId).signum() > 0) {
            throw new RegraDeNegocioException("Esta reserva já tem um pagamento antecipado.");
        }

        // Como ainda não existe comanda, o pagamento fica vinculado diretamente a reserva
        Pagamento pagamento = repositorio.save(new Pagamento(null, reservaId, null, metodo, OrigemPagamento.RESERVA, valor, valor,
                BigDecimal.ZERO, autor.getId()));

        auditoria.registrar(autor.getId(), autor.getUsername(), "PAGAMENTO_ANTECIPADO", "reserva", String.valueOf(reservaId),
                metodo + ", valor=" + valor);
        eventos.publishEvent(new MesasAlteradas());
        return PagamentoResposta.de(pagamento);
    }

    @Transactional
    public void estornarAntecipadosDaReserva(Reserva reserva, FuncionarioDetalhes autor) {

        for (Pagamento pagamento : repositorio.findByReservaIdAndOrigemAndStatus(reserva.getId(), OrigemPagamento.RESERVA, StatusPagamento.CONFIRMADO)) {
            registrarEstorno(pagamento, "Reserva cancelada", autor);
            auditoria.registrar(autor.getId(), autor.getUsername(), "PAGAMENTO_ESTORNADO", "pagamento", String.valueOf(pagamento.getId()),
                    "reserva cancelada, valor=" + pagamento.getValor());
        }
    }

    // Monta o comprovante com os itens da comanda e os pagamentos realizados.
    @Transactional(readOnly = true)
    public ComprovanteResposta comprovante(Long comandaId) {
        Comanda comanda = buscarComanda(comandaId);

        // Não faz sentido gerar comprovante de uma comanda cancelada.
        if (comanda.getStatus() == StatusComanda.CANCELADA) {
            throw new RegraDeNegocioException("Uma comanda cancelada não tem comprovante.");
        }

        ComandaService.Totais totais = comandaService.totais(comanda);

        // Busca os itens que não foram cancelados e monta as linhas do comprovante.
        List<ComprovanteResposta.Linha> linhas = itens.findByComandaIdAndCanceladoFalse(comandaId).stream()
                .map(i -> new ComprovanteResposta.Linha(i.getProduto().getNome(), i.getQuantidade(), i.getPrecoUnitario(),
                        i.subtotal(), i.getObservacao()))
                .toList();

        // é coonsidera apenas pagamentos confirmados para montar os valores do comprovante.
        List<Pagamento> confirmados = repositorio.findByComandaIdOrderByCriadoEmAsc(comandaId).stream()
                .filter(p -> p.getStatus() == StatusPagamento.CONFIRMADO)
                .toList();

        // Soma o que já foi pago e também os trocos registrados.
        BigDecimal pago = confirmados.stream().map(Pagamento::getValor).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal troco = confirmados.stream().map(Pagamento::getTroco).reduce(BigDecimal.ZERO, BigDecimal::add);

        // Junta todas as informações necessárias para apresentar a conta ao cliente
        return new ComprovanteResposta(comanda.getCodigo(), comanda.getStatus(), comanda.getAtendimento().getMesa().getNumero(),
                comanda.getNumeroCliente(), comanda.getNomeCliente(), comanda.getAbertaEm(), comanda.getFechadaEm(), linhas,
                totais.subtotal(), comanda.getTaxaPercentual(), comanda.isTaxaRemovida(), totais.taxa(), totais.total(),
                confirmados.stream().map(PagamentoResposta::de).toList(), pago, troco);
    }

    // Registra o estorno e altera a situação do pagamento original.
    private void registrarEstorno(Pagamento pagamento, String motivo, FuncionarioDetalhes autor) {
        estornos.save(new Estorno(pagamento.getId(), pagamento.getValor(), motivo, autor.getId()));
        pagamento.setStatus(StatusPagamento.ESTORNADO);
    }

    // Procura uma comanda pelo ID. Se não encontrar, gera o erro correspondente.
    private Comanda buscarComanda(Long id) {
        return comandas.findById(id).orElseThrow(() -> new NaoEncontradoException("Comanda não encontrada."));
    }

    // Deixa os valores no formato de reais para exibir nas mensagens.
    private String reais(BigDecimal valor) {
        return REAIS.format(valor);
    }
}