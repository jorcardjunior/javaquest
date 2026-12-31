package br.com.academiadosdevs.javaquest.web;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/**
 * Resultado de uma resposta enviada (doc 05, seção 4).
 *
 * <p>Os campos de resposta ({@code respostaCorreta}, {@code explicacao},
 * {@code saidaEsperada}, {@code codigoCorrigido}, {@code linhaDoBug}) só vêm
 * aqui, depois que o usuário enviou a resposta.</p>
 *
 * <p>Para CODIGO e CORRIJA (EVOLUCAO-3 E3-5): {@code resultadosPorCaso} (casos
 * visíveis com entrada/saída esperada; ocultos só com numero, passou e
 * mensagem quando falham) e {@code codigoReferencia} — a solução de
 * referência, revelada só aqui (R9).</p>
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ResultadoDto(boolean correto,
                           RespostaCorretaDto respostaCorreta,
                           String explicacao,
                           String saidaEsperada,
                           String codigoCorrigido,
                           String linhaDoBug,
                           int xpGanho,
                           int xpTotal,
                           int nivelJogador,
                           boolean subiuDeNivel,
                           int streakAtual,
                           List<ConquistaDto> conquistasNovas,
                           boolean moduloConcluido,
                           boolean bossLiberado,
                           boolean entrouNaRevisao,
                           List<ResultadoCasoDto> resultadosPorCaso,
                           String codigoReferencia) {

    /** A resposta certa, no formato do tipo: {@code id} ou {@code ordem}. */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record RespostaCorretaDto(String id, List<Integer> ordem) {
    }
}
