package br.com.academiadosdevs.javaquest.servico;

/**
 * O usuário estourou o rate limit do tutor (10 requisições/minuto — doc 05,
 * seção 4.4, EVOLUCAO-3 E3-8). Vira 429 com {@code codigoErro:
 * tutor_rate_limit}.
 */
public class TutorRateLimitException extends RuntimeException {

    public TutorRateLimitException(String mensagem) {
        super(mensagem);
    }
}
