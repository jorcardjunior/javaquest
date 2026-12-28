package br.com.academiadosdevs.javaquest.web;

/**
 * Corpo do {@code POST /api/exercicios/{codigo}/execucoes} (doc 05, seção 4):
 * roda o código do usuário nos casos visíveis (botão Executar). Não é resposta:
 * sem XP, sem revisão, sem desbloqueio.
 */
public record ExecucaoRequest(String codigoFonte) {
}
