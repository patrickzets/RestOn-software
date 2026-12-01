package br.edu.reston.erro;

// Lançada em caso de duplicidade, choque de estado ou conflito de concorrência 
public class ConflitoException extends RuntimeException {

    public ConflitoException(String mensagem) {
        super(mensagem);
    }
}
