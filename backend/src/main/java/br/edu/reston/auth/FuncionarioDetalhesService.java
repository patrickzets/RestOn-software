package br.edu.reston.auth;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import br.edu.reston.funcionario.FuncionarioRepository;

// Ponte entre o repositório de funcionários e o provedor de autenticação do Spring Security
@Service
public class FuncionarioDetalhesService implements UserDetailsService {

    private final FuncionarioRepository repositorio;

    public FuncionarioDetalhesService(FuncionarioRepository repositorio) {
        this.repositorio = repositorio;
    }

    // Busca o funcionário ignorando maiúsculas/minúsculas e encapsula seus dados para a sessão
    @Override
    public UserDetails loadUserByUsername(String login) throws UsernameNotFoundException {
        return repositorio.findByLoginIgnoreCase(login)
                .map(FuncionarioDetalhes::new)
                .orElseThrow(() -> new UsernameNotFoundException("Login não encontrado"));
    }
}
