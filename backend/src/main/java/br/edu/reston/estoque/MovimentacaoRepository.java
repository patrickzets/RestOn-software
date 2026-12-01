package br.edu.reston.estoque;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

// Consulta o histórico de movimentações de estoque por produto
public interface MovimentacaoRepository extends JpaRepository<MovimentacaoEstoque, Long> {

    // Limita às 50 mais recentes; usa o id como desempate caso duas ocorram no mesmo instante
    List<MovimentacaoEstoque> findTop50ByProdutoIdOrderByCriadoEmDescIdDesc(Long produtoId);
}
