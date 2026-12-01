package br.edu.reston.caixa;

import java.math.BigDecimal;
import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

// representa um turno de caixa, desde a abertura até o momento em que ele é fechado
@Entity
@Table(name = "caixa_turno")
public class CaixaTurno {

    // Identificador do turno no banco de dados
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Guarda qual funcionario ficou responsavel pela abertura do caixa e não pode ser alterado depois
    @Column(name = "operador_id", nullable = false, updatable = false)
    private Long operadorId;

    // Registra automaticamente quando o caixa foi aberto
    @Column(name = "aberto_em", nullable = false, updatable = false)
    private Instant abertoEm = Instant.now(); // o momento do resgistro

    // Será preenchido somente quando o turno for encerrado
    private Instant fechadoEm;

    // é usado depois para calcular o dinheiro esperado no fechamento
    @Column(name = "valor_inicial", nullable = false, precision = 12, scale = 2)
    private BigDecimal valorInicial;

    // Valor que foi encontrado fisicamente no caixa durante o fechamento.
    // Pode ser diferente do valor que o sistema espera.
    @Column(name = "valor_contado", precision = 12, scale = 2)
    private BigDecimal valorContado;

    // Controla se o turno ainda está aberto ou se já foi encerrado.
    // Todo novo turno começa com o status ABERTO.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private StatusTurno status = StatusTurno.ABERTO;

    // Controle de versão do registro. Ajuda a evitar conflitos
    // caso duas operações tentem modificar o mesmo turno ao mesmo tempo.
    @Version
    private Long version;

    // Construtor necessário para o JPA.
    protected CaixaTurno() {
    }

    // Ao abrir um caixa, recebemos o funcionário e o valor inicial.
    public CaixaTurno(Long operadorId, BigDecimal valorInicial) {
        this.operadorId = operadorId;
        this.valorInicial = valorInicial;
    }

    // Finaliza o turno e salva o valor que foi contado no caixa.
    public void fechar(BigDecimal contado) {
        this.valorContado = contado;
        this.fechadoEm = Instant.now();
        this.status = StatusTurno.FECHADO;
    }

    // Getters para consultar as informações do turno
    public Long getId() { return id; }
    public Long getOperadorId() { return operadorId; }
    public Instant getAbertoEm() { return abertoEm; }
    public Instant getFechadoEm() { return fechadoEm; }
    public BigDecimal getValorInicial() { return valorInicial; }
    public BigDecimal getValorContado() { return valorContado; }
    public StatusTurno getStatus() { return status; }
}