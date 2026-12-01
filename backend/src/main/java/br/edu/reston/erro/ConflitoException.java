package br.edu.reston.erro;

// Lançada em caso de duplicidade, choque de estado ou conflito de concorrência (mapeada para HTTP 409)
public class ConflitoException extends RuntimeException {

    public ConflitoException(String mensagem) {
        super(mensagem);
    }
}
