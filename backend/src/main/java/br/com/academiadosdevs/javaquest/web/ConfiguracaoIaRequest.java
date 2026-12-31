package br.com.academiadosdevs.javaquest.web;

/**
 * Corpo do {@code PUT /api/tutor/configuracao} (doc 05, secao 4.4 — aba
 * Tutor). {@code apiKey} e opcional: vazia/nula <b>mantem a chave atual</b> —
 * a chave nunca volta para o frontend (write-only), entao o formulario manda
 * vazia quando nao esta trocando.
 */
public record ConfiguracaoIaRequest(String apiUrl, String apiKey, String modelo) {
}
