package br.com.academiadosdevs.javaquest.web;

/**
 * Configuracao de IA do usuario para o tutor (aba Tutor — doc 05, secao 4.4 —
 * pedido do Jorge, 2026-12-31). A chave <b>nunca</b> aparece aqui
 * (write-only): sai apenas se existe ({@code chaveConfigurada}).
 * {@code globalConfigurada} diz se o {@code .env} do site tem IA (URL +
 * modelo) — para a pagina mostrar quem responde quando a pessoa nao
 * configurou a propria.
 */
public record ConfiguracaoIaDto(String apiUrl, String modelo, boolean chaveConfigurada,
                                boolean globalConfigurada) {
}
