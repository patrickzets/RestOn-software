package br.edu.reston.comanda;

import java.math.BigDecimal;
import java.time.Instant;

import br.edu.reston.atendimento.Atendimento;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

// Representa a comanda de um cliente durante um atendimento
@Entity
@Table(name = "comanda")
public class Comanda {

    // ID gerado automaticamente pelo banco.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Código utilizado para identificar a comanda no sistema e não pode existir outro cadastro com o mesmo código
    @Column(nullable = false, unique = true, length = 12)
    private String codigo;

    // Atendimento ao qual essa comanda pertence.
    @ManyToOne(optional = false)
    private Atendimento atendimento;

    // Número que identifica o cliente dentro do atendimento.
    @Column(name = "numero_cliente", nullable = false)
    private int numeroCliente;

    // Nome do cliente, caso seja informado na abertura da comanda
    @Column(name = "nome_cliente", length = 60)
    private String nomeCliente;

    // Controla a situação da comanda, começando sempre como ABERTA.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private StatusComanda status = StatusComanda.ABERTA;

    // Guarda o ID do garçom que abriu a comanda.
    @Column(name = "garcom_id", nullable = false, updatable = false)
    private Long garcomId;

    // Percentual da taxa de serviço que será aplicado sobre a conta.
    @Column(name = "taxa_percentual", nullable = false, precision = 5, scale = 2)
    private BigDecimal taxaPercentual;

    // Permite retirar a taxa de serviço da comanda quando necessário.
    @Column(name = "taxa_removida", nullable = false)
    private boolean taxaRemovida = false;

    // Registra quando a comanda foi aberta.
    @Column(name = "aberta_em", nullable = false, updatable = false)
    private Instant abertaEm = Instant.now();

    // Só recebe um valor quando a comanda é fechada.
    @Column(name = "fechada_em")
    private Instant fechadaEm;

    // Esses valores são preenchidos no fechamento da comanda.
    // A ideia é manter um registro dos valores finais cobrados,
    // sem depender de novos cálculos depois que ela for encerrada.
    @Column(name = "subtotal_final", precision = 12, scale = 2)
    private BigDecimal subtotalFinal;

    @Column(name = "taxa_valor_final", precision = 12, scale = 2)
    private BigDecimal taxaValorFinal;

    @Column(name = "total_final", precision = 12, scale = 2)
    private BigDecimal totalFinal;

    // Controle de versão para evitar conflitos em alterações simultâneas.
    @Version
    private Long version;

    // Construtor utilizado pelo JPA.
    protected Comanda() {
    }

    // Cria uma nova comanda com os dados do atendimento e do cliente.
    public Comanda(String codigo, Atendimento atendimento, int numeroCliente, String nomeCliente, Long garcomId,
                   BigDecimal taxaPercentual) {
        this.codigo = codigo;
        this.atendimento = atendimento;
        this.numeroCliente = numeroCliente;
        this.nomeCliente = nomeCliente;
        this.garcomId = garcomId;
        this.taxaPercentual = taxaPercentual;
    }

    // Getters para consultar os dados da comanda.
    public Long getId() { return id; }
    public String getCodigo() { return codigo; }
    public Atendimento getAtendimento() { return atendimento; }
    public int getNumeroCliente() { return numeroCliente; }
    public String getNomeCliente() { return nomeCliente; }
    public StatusComanda getStatus() { return status; }

    // Atualiza a situação da comanda.
    public void setStatus(StatusComanda status) { this.status = status; }

    public Long getGarcomId() { return garcomId; }
    public BigDecimal getTaxaPercentual() { return taxaPercentual; }
    public boolean isTaxaRemovida() { return taxaRemovida; }
    public void setTaxaRemovida(boolean taxaRemovida) { this.taxaRemovida = taxaRemovida; }

    // Retornam os valores que ficaram registrados no fechamento.
    public BigDecimal getSubtotalFinal() { return subtotalFinal; }
    public BigDecimal getTaxaValorFinal() { return taxaValorFinal; }
    public BigDecimal getTotalFinal() { return totalFinal; }

    // Finaliza a comanda e guarda os valores calculados naquele momento.
    public void fechar(BigDecimal subtotal, BigDecimal taxaValor, BigDecimal total) {
        this.status = StatusComanda.FECHADA;
        this.fechadaEm = Instant.now();
        this.subtotalFinal = subtotal;
        this.taxaValorFinal = taxaValor;
        this.totalFinal = total;
    }

    public Instant getAbertaEm() { return abertaEm; }
    public Instant getFechadaEm() { return fechadaEm; }
    public void setFechadaEm(Instant fechadaEm) { this.fechadaEm = fechadaEm; }
}