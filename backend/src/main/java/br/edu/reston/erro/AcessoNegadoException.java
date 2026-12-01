package br.edu.reston.erro;

// Lançada quando o usuário autenticado não tem permissão de negócio para a operação (mapeada para HTTP 403)
public class AcessoNegadoException extends RuntimeException {

    public AcessoNegadoException(String mensagem) {
        super(mensagem);
    }
}
