package br.edu.reston.pedido;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

// Acesso aos itens lançados para cálculo de consumo e verificação de pendências por comanda
public interface ItemPedidoRepository extends JpaRepository<ItemPedido, Long> {

    // Itens cobrados nesta comanda; cancelados ficam de fora do total
    List<ItemPedido> findByComandaIdAndCanceladoFalse(Long comandaId);

    boolean existsByComandaIdAndCanceladoFalse(Long comandaId);

    // Verifica se há item ativo da comanda cujo pedido ainda está em algum dos status informados
    boolean existsByComandaIdAndCanceladoFalseAndPedidoStatusIn(Long comandaId, Collection<StatusPedido> status);
}
