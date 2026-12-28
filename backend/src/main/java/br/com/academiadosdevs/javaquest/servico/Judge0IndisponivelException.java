package br.com.academiadosdevs.javaquest.servico;

/**
 * Lançada quando o Judge0 está indisponível, lento ou respondeu com erro
 * (doc 05, seção 4.1: vira 503 com {@code codigoErro: "judge0_indisponivel"},
 * nunca 500 com stack trace).
 */
public class Judge0IndisponivelException extends RuntimeException {

    public Judge0IndisponivelException(String mensagem) {
        super(mensagem);
    }

    public Judge0IndisponivelException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
