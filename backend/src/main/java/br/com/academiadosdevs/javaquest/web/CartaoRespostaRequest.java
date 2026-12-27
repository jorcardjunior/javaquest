package br.com.academiadosdevs.javaquest.web;

/**
 * Corpo do {@code POST /api/cartoes/{codigo}/resposta} (doc 05, seção 4):
 * a autoavaliação do usuário (doc 03, seção 9.4). {@code Boolean} (embrulhado)
 * para distinguir "não informou" (422) de "errei" ({@code false}).
 */
public record CartaoRespostaRequest(Boolean acertou) {
}
