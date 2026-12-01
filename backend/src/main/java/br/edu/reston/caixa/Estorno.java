package br.edu.reston.caixa;

import java.math.BigDecimal;
import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/* Classe responsável por guardar os registros de estorno dos pagamentos.*/
@Entity
@Table(name = "estorno")
public class Estorno {

    // Identificador do estorno
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ID do pagamento que está sendo estornado
    @Column(name = "pagamento_id", nullable = false, updatable = false)
    private Long pagamentoId;

    /* Valor que está sendo devolvido ao cliente
     Utiliza BigDecimal para evitar problemas de precisão com dinheiro*/
    @Column(nullable = false, precision = 12, scale = 2, updatable = false)
    private BigDecimal valor;

    // Motivo informado para realizar o estorno
    @Column(nullable = false, length = 120, updatable = false)
    private String motivo;

    // ID do funcionário que autorizou o estorno
    @Column(name = "autorizado_por", nullable = false, updatable = false)
    private Long autorizadoPor;

    // Data e horário em que o estorno foi registrado
    @Column(nullable = false, updatable = false)
    private Instant em = Instant.now(); // momento atual

    // Construtor para trabalhar com a classe
    protected Estorno() {
    }

    // Construtor para registrar um estorno com os dados necessários
    public Estorno(Long pagamentoId, BigDecimal valor, String motivo, Long autorizadoPor) {
        this.pagamentoId = pagamentoId;
        this.valor = valor;
        this.motivo = motivo;
        this.autorizadoPor = autorizadoPor;
    }

    // Retorna o ID do estorno
    public Long getId() { return id; }

    // Retorna o ID do pagamento relacionado ao estorno.
    public Long getPagamentoId() { return pagamentoId; }

    // Retorna o valor que foi estornado
    public BigDecimal getValor() { return valor; }

    // Retorna o motivo informado para o estorno
    public String getMotivo() { return motivo; }

    // Retorna a data e o horário em que o estorno foi realizad
    public Instant getEm() { return em; }
}