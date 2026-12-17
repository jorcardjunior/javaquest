package br.com.academiadosdevs.javaquest.servico;

/**
 * Usuário da requisição atual. Nenhum endpoint aceita {@code usuarioId} do
 * cliente (doc 05, seção 4): todos os services perguntam quem é o usuário por
 * aqui, nunca por número solto no código.
 */
public interface UsuarioAtual {

    /** Identificador do usuário autenticado (hoje: sempre 1). */
    Long id();
}
