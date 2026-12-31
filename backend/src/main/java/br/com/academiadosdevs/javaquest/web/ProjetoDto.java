package br.com.academiadosdevs.javaquest.web;

import br.com.academiadosdevs.javaquest.dominio.StatusProjeto;

import java.util.List;

/**
 * Mini-projetos guiados (doc 05 §4.5): lista chapa, detalhe e progresso
 * depois das mutações (marcar passo / responder o checklist).
 */
public record ProjetoDto(List<Item> projetos) {

    /** Projeto na lista (o frontend agrupa por mundo). */
    public record Item(String codigo,
                       String nivelCodigo,
                       String nivelTitulo,
                       String titulo,
                       String resumo,
                       StatusProjeto status,
                       int totalPassos,
                       int passosConcluidos,
                       boolean prontoParaPortfolio) {
    }

    /** Detalhe do projeto, com passos e checklist. */
    public record Detalhe(String codigo,
                          String nivelCodigo,
                          String nivelTitulo,
                          String titulo,
                          String resumo,
                          StatusProjeto status,
                          List<Passo> passos,
                          Checklist checklist,
                          boolean prontoParaPortfolio) {
    }

    /** Um passo do projeto (orientação pura — não há gabarito). */
    public record Passo(int ordem,
                        String titulo,
                        String instrucao,
                        String criterio,
                        boolean concluido) {
    }

    /** Checklist do recrutador (doc 03, seção 11). */
    public record Checklist(boolean roda, boolean temTestes, boolean readmeExplica) {
    }

    /** Progresso depois de marcar um passo ou responder o checklist. */
    public record Progresso(String codigo,
                            StatusProjeto status,
                            int totalPassos,
                            int passosConcluidos,
                            boolean concluido,
                            Checklist checklist,
                            boolean prontoParaPortfolio) {
    }
}
