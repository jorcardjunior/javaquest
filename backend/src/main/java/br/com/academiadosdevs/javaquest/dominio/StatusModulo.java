package br.com.academiadosdevs.javaquest.dominio;

/**
 * Estado de um módulo na trilha (doc 03, seção 6.1). Não é coluna: o status é
 * calculado a cada consulta.
 */
public enum StatusModulo {
    BLOQUEADO,
    DISPONIVEL,
    EM_ANDAMENTO,
    CONCLUIDO
}
