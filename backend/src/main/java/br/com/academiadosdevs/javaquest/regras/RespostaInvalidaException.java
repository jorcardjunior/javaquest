package br.com.academiadosdevs.javaquest.regras;

/**
 * Resposta enviada pelo cliente em formato inválido (doc 05, seção 4).
 * Vira HTTP 422 no {@code TratadorDeProblemas}. Mensagem segura: nunca cita o gabarito.
 */
public class RespostaInvalidaException extends RuntimeException {

    public RespostaInvalidaException(String mensagem) {
        super(mensagem);
    }
}
