package br.edu.reston.pedido;

import org.springframework.data.jpa.repository.JpaRepository;

// Persistência dos registros imutáveis de auditoria das transições de status do pedido
public interface PedidoHistoricoRepository extends JpaRepository<PedidoHistorico, Long> {
}
