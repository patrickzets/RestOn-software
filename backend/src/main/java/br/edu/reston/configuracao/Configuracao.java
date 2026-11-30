package br.edu.reston.configuracao;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// Parâmetros gerais do sistema armazenados no formato chave-valor
@Entity
@Table(name = "configuracao")
public class Configuracao {

    // Identificador único do parâmetro (ex.: taxa de serviço, tempo de tolerância)
    @Id
    private String chave;

    // Armazenado como texto e convertido conforme o tipo esperado na camada de serviço
    @Column(nullable = false)
    private String valor;

    protected Configuracao() {
    }

    public String getChave() { return chave; }
    public String getValor() { return valor; }
}
