package br.com.academiadosdevs.javaquest.web;

import java.util.List;

/**
 * "Jorcard-AI" — chat livre do tutor (pedido do Jorge, 2027-01-01):
 * {@code mensagem} obrigatoria (maximo 500), {@code codigoExercicio}
 * opcional (com ele o prompt leva o exercicio + a licao do modulo; sem ele
 * a pergunta e geral), {@code historico} opcional (ultimos pares da
 * conversa, para continuidade — maximo 4, cada campo maximo 500), {@code
 * tela} opcional (rotulo da tela em que o aluno esta — consciencia de
 * tela, maximo 50) e {@code codigoModulo} opcional (modulo em tela — a
 * licao entra no prompt mesmo sem exercicio; maximo 16, 404 se nao
 * existir). Validacao e guardas vivem em {@code TutorService.perguntar}.
 */
public record PerguntarTutorRequest(String mensagem,
                                    String codigoExercicio,
                                    List<ParHistorico> historico,
                                    String tela,
                                    String codigoModulo) {

    /** Um par do historico da conversa (pergunta do aluno e resposta do tutor). */
    public record ParHistorico(String pergunta, String resposta) {
    }

    /** Conveniencia para quem ainda chama sem tela/módulo (contrato antigo). */
    public PerguntarTutorRequest(String mensagem, String codigoExercicio,
                                 List<ParHistorico> historico) {
        this(mensagem, codigoExercicio, historico, null, null);
    }
}