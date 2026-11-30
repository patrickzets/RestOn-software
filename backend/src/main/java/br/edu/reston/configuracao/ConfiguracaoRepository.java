package br.edu.reston.configuracao;

import org.springframework.data.jpa.repository.JpaRepository;

// Busca parâmetros de configuração do sistema pela chave textual (ex.: findById)
public interface ConfiguracaoRepository extends JpaRepository<Configuracao, String> {
}
