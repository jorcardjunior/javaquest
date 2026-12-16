package br.com.academiadosdevs.javaquest.servico;

/**
 * Lançada quando o banco de dados não responde à consulta de saúde.
 */
public class BancoIndisponivelException extends RuntimeException {

    public BancoIndisponivelException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
