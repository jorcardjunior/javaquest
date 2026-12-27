package br.com.academiadosdevs.javaquest.web;

import java.time.LocalDate;
import java.util.List;

/**
 * Cartão na dose de hoje (doc 05, seção 4). {@code novo} é true quando o cartão
 * ainda não tem revisão — nesse caso {@code caixa} e {@code proximaRevisao} são
 * nulos. A resposta nunca aparece aqui (R9): só é revelada no resultado do
 * {@code POST /api/cartoes/{codigo}/resposta}, depois de o usuário responder.
 */
public record CartaoHojeDto(String codigo, String moduloCodigo, String pergunta,
                            List<String> conceitos, boolean novo,
                            Integer caixa, LocalDate proximaRevisao) {
}
