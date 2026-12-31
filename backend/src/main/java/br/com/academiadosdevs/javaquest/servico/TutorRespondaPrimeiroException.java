package br.com.academiadosdevs.javaquest.servico;

/**
 * "Explique este erro" pedido antes de o usuário responder o exercício
 * (doc 05, seção 4.4 — R9: {@code erroComum}/{@code explicacao} são gabarito
 * e só saem depois de responder). Vira 409 com {@code codigoErro:
 * tutor_responda_primeiro}.
 */
public class TutorRespondaPrimeiroException extends RuntimeException {

    public TutorRespondaPrimeiroException(String mensagem) {
        super(mensagem);
    }
}
