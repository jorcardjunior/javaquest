package br.com.academiadosdevs.javaquest.servico;

/**
 * Recurso inexistente (HTTP 404). Mensagem segura: não revela o que existe.
 */
public class NaoEncontradoException extends RuntimeException {

    public NaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
