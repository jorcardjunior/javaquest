package br.com.academiadosdevs.javaquest.web;

/**
 * Desafio do dia (doc 05, seção 4.3 — EVOLUCAO-3 E3-7): o problema de síntese
 * de hoje, o status de hoje e a sequência de desafios. A resposta nunca vem
 * aqui (R9): só sai pelo {@code POST .../respostas} depois de responder.
 */
public record DesafioDoDiaDto(ExercicioDto exercicio,
                              String moduloCodigo,
                              boolean respondidoHoje,
                              boolean acertouHoje,
                              int sequenciaDesafios) {
}