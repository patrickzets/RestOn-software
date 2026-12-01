package br.edu.reston.cardapio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

// Representa as categorias utilizadas para organizar os produtos do cardápio.
@Entity
@Table(name = "categoria")
public class Categoria {

    // ID gerado automaticamente pelo banco.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Nome da categoria, como bebidas, lanches e sobremesas
    @Column(nullable = false, length = 60)
    private String nome;

    // Define a posição em que a categoria aparece no cardápio.
    @Column(nullable = false)
    private int ordem;

    // Controle de versão para evitar conflitos
    @Version
    private Long version;

    // Construtor utilizado pelo JPA.
    protected Categoria() {
    }

    // Recebe o nome e a posição da categoria na hora de criar.
    public Categoria(String nome, int ordem) {
        this.nome = nome;
        this.ordem = ordem;
    }

    // Métodos para acessar e atualizar os dados da categoria.
    public Long getId() { return id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public int getOrdem() { return ordem; }
    public void setOrdem(int ordem) { this.ordem = ordem; }
}