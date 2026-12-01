package br.edu.reston.cardapio;

import java.math.BigDecimal;
import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

// Representa os produtos que são cadastrados e exibidos no cardápio.
@Entity
@Table(name = "produto")
public class Produto {

    // ID gerado automaticamente pelo banco.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Todo produto precisa estar vinculado a uma categoria.
    @ManyToOne(optional = false)
    private Categoria categoria;

    @Column(nullable = false, length = 100)
    private String nome;

    // Descrição do produto, utilizada para apresentar mais detalhes ao cliente.
    @Column(length = 160)
    private String descricao;

    // Preço de venda do produto.
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal preco;

    /* Guarda o nome do arquivo da imagem que foi salva na pasta de uploads.
     Se estiver null, significa que o produto não possui foto. */
    @Column(length = 60)
    private String imagem;

    // Tempo estimado para preparar o produto, em minutos.
    @Column(name = "tempo_preparo_min", nullable = false)
    private int tempoPreparoMin;

    // Define para onde o pedido deve ser enviado, como cozinha ou bar.
    @Enumerated(EnumType.STRING)
    @Column(name = "destino_preparo", nullable = false, length = 15)
    private DestinoPreparo destinoPreparo;

    // Indica se o produto pode ser vendido no momento.
    @Column(nullable = false)
    private boolean disponivel = true;

    // Controla se o produto ainda faz parte do cardápio.
    @Column(nullable = false)
    private boolean ativo = true;

    // Define se o sistema deve acompanhar a quantidade desse produto em estoque.
    @Column(name = "controla_estoque", nullable = false)
    private boolean controlaEstoque = false;

    /*/ Quantidade que existe atualmente no estoque.
     Começa em zero caso não seja informado outro valor.*/
    @Column(name = "estoque_atual", nullable = false)
    private int estoqueAtual = 0;

    // Quantidade mínima que deve existir em estoque.
    @Column(name = "estoque_minimo", nullable = false)
    private int estoqueMinimo = 0;

    // Datas de criação e da última alteração do produto.
    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    @Column(name = "atualizado_em", nullable = false)
    private Instant atualizadoEm;

    // Ajuda a evitar conflitos caso duas operações alterem o mesmo produto ao mesmo tempo.
    @Version
    private Long version;

    // Construtor utilizado pelo JPA.
    protected Produto() {
    }

    // Recebe os principais dados necessários para cadastrar um produto.
    public Produto(Categoria categoria, String nome, String descricao, BigDecimal preco, int tempoPreparoMin,
                   DestinoPreparo destinoPreparo) {
        this.categoria = categoria;
        this.nome = nome;
        this.descricao = descricao;
        this.preco = preco;
        this.tempoPreparoMin = tempoPreparoMin;
        this.destinoPreparo = destinoPreparo;
    }

    // Executado automaticamente antes de salvar um produto novo.
    @PrePersist
    void antesDeInserir() {
        criadoEm = Instant.now();
        atualizadoEm = criadoEm;
    }

    // Sempre que o produto sofrer alguma atualização, registra a nova data.
    @PreUpdate
    void antesDeAtualizar() {
        atualizadoEm = Instant.now();
    }

    // Getters e setters para consultar e modificar os dados do produto.
    public Long getId() { return id; }
    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public BigDecimal getPreco() { return preco; }
    public void setPreco(BigDecimal preco) { this.preco = preco; }
    public String getImagem() { return imagem; }
    public void setImagem(String imagem) { this.imagem = imagem; }
    public int getTempoPreparoMin() { return tempoPreparoMin; }
    public void setTempoPreparoMin(int tempoPreparoMin) { this.tempoPreparoMin = tempoPreparoMin; }
    public DestinoPreparo getDestinoPreparo() { return destinoPreparo; }
    public void setDestinoPreparo(DestinoPreparo destinoPreparo) { this.destinoPreparo = destinoPreparo; }
    public boolean isDisponivel() { return disponivel; }
    public void setDisponivel(boolean disponivel) { this.disponivel = disponivel; }
    public boolean isControlaEstoque() { return controlaEstoque; }
    public void setControlaEstoque(boolean controlaEstoque) { this.controlaEstoque = controlaEstoque; }
    public int getEstoqueAtual() { return estoqueAtual; }
    public void setEstoqueAtual(int estoqueAtual) { this.estoqueAtual = estoqueAtual; }
    public int getEstoqueMinimo() { return estoqueMinimo; }
    public void setEstoqueMinimo(int estoqueMinimo) { this.estoqueMinimo = estoqueMinimo; }
    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }
}