package br.edu.reston.erro;

// Lançada quando a operação viola uma regra de negócio do sistema
public class RegraDeNegocioException extends RuntimeException {

    public RegraDeNegocioException(String mensagem) {
        super(mensagem);
    }
}
