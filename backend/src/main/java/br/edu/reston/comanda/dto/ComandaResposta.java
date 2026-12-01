package br.edu.reston.comanda.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import br.edu.reston.caixa.dto.PagamentoResposta;
import br.edu.reston.comanda.Comanda;
import br.edu.reston.comanda.StatusComanda;
import br.edu.reston.pedido.dto.PedidoResposta;

// Informações da comanda que serão retornadas nas consultas da API.
public record ComandaResposta(
        Long id,
        String codigo,
        Long atendimentoId,
        Long mesaId,
        int mesaNumero,
        int numeroCliente,
        String nomeCliente,
        StatusComanda status,
        BigDecimal taxaPercentual,
        boolean taxaRemovida,
        BigDecimal subtotal,
        BigDecimal taxaValor,
        BigDecimal total,
        BigDecimal pago,
        BigDecimal restante,
        Instant abertaEm,
        Instant fechadaEm,

        // Essas listas só são preenchidas quando é solicitada uma comanda com detalhes.
        List<PedidoResposta> pedidos,
        List<PagamentoResposta> pagamentos) {

    // Converte os dados da entidade Comanda para o formato utilizado na resposta da API.
    public static ComandaResposta de(Comanda c, BigDecimal subtotal, BigDecimal taxaValor, BigDecimal pago,
                                     List<PedidoResposta> pedidos, List<PagamentoResposta> pagamentos) {

        // Soma o subtotal com a taxa de serviço para chegar ao valor final da conta.
        BigDecimal total = subtotal.add(taxaValor);

        // Calcula quanto ainda falta pagar. O max evita que o restante fique negativo
        BigDecimal restante = total.subtract(pago).max(BigDecimal.ZERO);

        // Reúne os dados da comanda, da mesa, os valores calculados
        // e as listas de pedidos e pagamentos.
        return new ComandaResposta(c.getId(), c.getCodigo(), c.getAtendimento().getId(), c.getAtendimento().getMesa().getId(),
                c.getAtendimento().getMesa().getNumero(), c.getNumeroCliente(), c.getNomeCliente(), c.getStatus(),
                c.getTaxaPercentual(), c.isTaxaRemovida(), subtotal, taxaValor, total, pago, restante,
                c.getAbertaEm(), c.getFechadaEm(), pedidos, pagamentos);
    }
}