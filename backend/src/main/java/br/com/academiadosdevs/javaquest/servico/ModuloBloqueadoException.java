package br.com.academiadosdevs.javaquest.servico;

/**
 * O estado atual não permite a operação (HTTP 409), por exemplo pedir um
 * exercício de um módulo ainda bloqueado.
 */
public class ModuloBloqueadoException extends RuntimeException {

    public ModuloBloqueadoException(String mensagem) {
        super(mensagem);
    }
}
