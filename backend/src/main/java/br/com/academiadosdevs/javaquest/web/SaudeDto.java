package br.com.academiadosdevs.javaquest.web;

/**
 * Resposta do endpoint de saúde da API.
 */
public record SaudeDto(String status, String banco) {
}
