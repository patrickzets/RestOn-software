package br.edu.reston.erro;

// Lançada quando o recurso solicitado não existe no banco (mapeada para HTTP 404)
public class NaoEncontradoException extends RuntimeException {

    public NaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
