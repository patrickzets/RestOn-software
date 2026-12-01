package br.edu.reston.erro;

// Lançada quando o recurso solicitado não existe no banco 
public class NaoEncontradoException extends RuntimeException {

    public NaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
