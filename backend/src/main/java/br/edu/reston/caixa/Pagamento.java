package br.edu.reston.caixa;

import java.math.BigDecimal;
import java.time.Instant;

import br.edu.reston.comanda.Comanda;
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

@Entity
@Table(name = "pagamento")
public class Pagamento {

    // ID do pagamento, gerado automaticamente pelo banco.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /* Comanda relacionada ao pagamento. Pode ficar vazia quando
     o cliente realiza um pagamento antecipado de uma reserva.*/
    @ManyToOne
    private Comanda comanda;

    // Guarda o ID da reserva quando o pagamento for feito antecipadamente.
    @Column(name = "reserva_id")
    private Long reservaId;

    // Turno de caixa em que o pagamento foi realizado.
    // No caso de pagamento antecipado de reserva, não é necessário informar.
    @ManyToOne
    private CaixaTurno turno;

    // Forma utilizada pelo cliente para pagar, como dinheiro, PIX ou cartão.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private MetodoPagamento metodo;

    // Indica de onde veio o pagamento, conforme os valores definidos no enum.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private OrigemPagamento origem;

    // Valor que será considerado como pagamento da conta.
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valor;

    /* Valor que o cliente entregou. Em pagamentos em dinheiro,
     pode ser maior que o valor da conta para calcular o troco.*/
    @Column(name = "valor_recebido", nullable = false, precision = 12, scale = 2)
    private BigDecimal valorRecebido;

    /* Guarda o troco que será devolvido ao cliente.
     Começa com zero caso não exista troco.*/
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal troco = BigDecimal.ZERO;

    // Situação atual do pagamento. Por padrão, começa como confirmado.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    private StatusPagamento status = StatusPagamento.CONFIRMADO;

    /* ID do usuário que registrou o pagamento.
     Esse valor não deve ser alterado depois que o registro for criado.*/
    @Column(name = "criado_por", nullable = false, updatable = false)
    private Long criadoPor;

    /* Data e horário em que o pagamento foi registrado.
     O Instant.now() pega o momento atual.*/
    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm = Instant.now();

    /* Utilizado para controlar alterações simultâneas no mesmo pagamento,
     evitando que uma atualização sobrescreva outra.*/
    @Version
    private Long version;

    // Construtor utilizado pelo JPA.
    protected Pagamento() {
    }

    // Construtor para criar um pagamento já informando seus dados principais.
    public Pagamento(Comanda comanda, Long reservaId, CaixaTurno turno, MetodoPagamento metodo, OrigemPagamento origem,
                     BigDecimal valor, BigDecimal valorRecebido, BigDecimal troco, Long criadoPor) {
        this.comanda = comanda;
        this.reservaId = reservaId;
        this.turno = turno;
        this.metodo = metodo;
        this.origem = origem;
        this.valor = valor;
        this.valorRecebido = valorRecebido;
        this.troco = troco;
        this.criadoPor = criadoPor;
    }

    // Métodos para consultar os dados do pagamento.
    public Long getId() { return id; }
    public Comanda getComanda() { return comanda; }

    /* Permite vincular uma comanda ao pagamento, por exemplo,
     quando uma reserva que já foi paga recebe sua comanda. */
    public void setComanda(Comanda comanda) { this.comanda = comanda; }

    public Long getReservaId() { return reservaId; }
    public CaixaTurno getTurno() { return turno; }
    public MetodoPagamento getMetodo() { return metodo; }
    public OrigemPagamento getOrigem() { return origem; }
    public BigDecimal getValor() { return valor; }
    public BigDecimal getValorRecebido() { return valorRecebido; }
    public BigDecimal getTroco() { return troco; }
    public StatusPagamento getStatus() { return status; }

    /* Atualiza a situação do pagamento, podendo ser utilizado
     quando for necessário cancelar um pagamento. */
    public void setStatus(StatusPagamento status) { this.status = status; }

    public Long getCriadoPor() { return criadoPor; }
    public Instant getCriadoEm() { return criadoEm; }
}