package br.com.academiadosdevs.javaquest.web;

/**
 * Corpo do {@code POST /api/tutor/travei} (doc 05, seção 4.4 — EVOLUCAO-3
 * E3-8): {@code mensagem} é opcional (≤ 500 caracteres) — onde o aluno
 * travou. O tutor responde com perguntas socráticas — nunca a resposta.
 */
public record TraveiRequest(String codigoExercicio, String mensagem) {
}
