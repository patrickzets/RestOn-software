package br.edu.reston.auth.dto;

import br.edu.reston.auth.FuncionarioDetalhes;
import br.edu.reston.funcionario.Perfil;

// Dados da sessão atual enviados ao front-end (senhaProvisoria indica se deve forçar a troca de senha)
public record UsuarioLogado(Long id, String nome, String login, Perfil perfil, boolean senhaProvisoria) {

    // Converte o principal autenticado do Spring Security para o formato público da API
    public static UsuarioLogado de(FuncionarioDetalhes u) {
        return new UsuarioLogado(u.getId(), u.getNome(), u.getUsername(), u.getPerfil(), u.isSenhaProvisoria());
    }
}
