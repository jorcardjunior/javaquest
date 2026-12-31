package br.com.academiadosdevs.javaquest.web;

/**
 * Autoexplicação após erro (EVOLUCAO-3 E3-3, doc 05, seção 4.2): pelo menos
 * um entre {@code opcao} (código curto da opção, até 64 caracteres) e
 * {@code texto} (livre, até 2000 caracteres) precisa estar presente.
 */
public record AutoexplicacaoRequest(String opcao, String texto) {
}