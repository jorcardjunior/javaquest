package br.com.academiadosdevs.javaquest.servico;

/**
 * A IA do tutor falhou (endpoint inacessível, timeout, HTTP de erro, JSON
 * inválido ou resposta vazia — doc 05, seção 4.4, EVOLUCAO-3 E3-8). O
 * {@code TutorService} captura e cai no fallback offline — o site funciona
 * sempre. A mensagem só diz o motivo; nunca o teor da conversa (R11).
 */
public class TutorIaFalhouException extends RuntimeException {

    public TutorIaFalhouException(String mensagem) {
        super(mensagem);
    }

    public TutorIaFalhouException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
