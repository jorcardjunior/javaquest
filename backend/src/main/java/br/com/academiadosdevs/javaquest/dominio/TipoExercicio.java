package br.com.academiadosdevs.javaquest.dominio;

/**
 * Tipo do exercício (coluna exercicio.tipo).
 */
public enum TipoExercicio {
    MULTIPLA_ESCOLHA,
    VERDADEIRO_FALSO,
    SAIDA_DO_CODIGO,
    LACUNA,
    ACHE_O_BUG,
    ORDENAR_LINHAS,
    CODIGO,
    /** Pilha de execução real → causa do erro (EVOLUCAO-3 E3-5). */
    DIAGNOSTICO,
    /** Consertar código com defeito cujos testes falham (EVOLUCAO-3 E3-5). */
    CORRIJA
}
