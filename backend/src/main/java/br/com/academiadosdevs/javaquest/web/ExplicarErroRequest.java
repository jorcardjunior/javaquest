package br.com.academiadosdevs.javaquest.web;

/**
 * Corpo do {@code POST /api/tutor/explicar-erro} (doc 05, seção 4.4 —
 * EVOLUCAO-3 E3-8): {@code respostaEnviada} é opcional (≤ 2000 caracteres) —
 * a resposta errada dada pelo aluno, para ancorar a explicação do engano.
 * Exige tentativa prévia no exercício (R9 — sem resposta, 409).
 */
public record ExplicarErroRequest(String codigoExercicio, String respostaEnviada) {
}
