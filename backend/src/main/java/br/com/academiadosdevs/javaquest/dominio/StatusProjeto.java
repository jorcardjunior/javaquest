package br.com.academiadosdevs.javaquest.dominio;

/**
 * Status de um mini-projeto para o usuário (doc 03, seção 11.3). Mesmo
 * espírito do {@link StatusModulo}, para os projetos guiados.
 */
public enum StatusProjeto {

    /** O mundo ainda não está liberado na trilha. */
    BLOQUEADO,

    /** Mundo liberado; nenhum passo concluído. */
    DISPONIVEL,

    /** Alguns passos concluídos. */
    EM_ANDAMENTO,

    /** Todos os passos concluídos. */
    CONCLUIDO
}
