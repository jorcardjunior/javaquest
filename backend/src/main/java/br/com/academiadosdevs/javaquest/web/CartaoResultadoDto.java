package br.com.academiadosdevs.javaquest.web;

import java.time.LocalDate;

/**
 * Resultado da autoavaliação de um cartão (doc 05, seção 4). {@code resposta}
 * só aparece aqui — depois de o usuário responder (R9). {@code dominado} é
 * true quando o cartão saiu da revisão (caixa 5 acertada); nesse caso
 * {@code proximaRevisao} é nulo. Responder cartão não dá XP (doc 03 9.4).
 */
public record CartaoResultadoDto(String codigo, boolean correto, String resposta,
                                 int caixa, boolean dominado,
                                 LocalDate proximaRevisao, int streakAtual) {
}
