package br.com.academiadosdevs.javaquest.servico;

/**
 * O mundo do projeto ainda não está liberado na trilha (doc 03, seção
 * 11.3, EVOLUCAO-3 E3-9). Vira 409 com {@code codigoErro:
 * projeto_mundo_bloqueado}.
 */
public class ProjetoMundoBloqueadoException extends RuntimeException {

    public ProjetoMundoBloqueadoException(String mensagem) {
        super(mensagem);
    }
}
