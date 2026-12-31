package br.com.academiadosdevs.javaquest.servico;

/**
 * O passo do projeto foi marcado fora de ordem — o passo anterior ainda
 * não está concluído (doc 05, seção 4.5, EVOLUCAO-3 E3-9). Vira 409 com
 * {@code codigoErro: projeto_passo_fora_de_ordem}.
 */
public class ProjetoPassoForaDeOrdemException extends RuntimeException {

    public ProjetoPassoForaDeOrdemException(String mensagem) {
        super(mensagem);
    }
}
