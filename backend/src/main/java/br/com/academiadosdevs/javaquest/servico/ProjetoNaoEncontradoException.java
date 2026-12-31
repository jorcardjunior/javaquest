package br.com.academiadosdevs.javaquest.servico;

/**
 * O projeto (ou o passo dele) não existe (doc 05, seção 4.5, EVOLUCAO-3
 * E3-9). Vira 404 com {@code codigoErro: projeto_nao_encontrado}.
 */
public class ProjetoNaoEncontradoException extends RuntimeException {

    public ProjetoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
