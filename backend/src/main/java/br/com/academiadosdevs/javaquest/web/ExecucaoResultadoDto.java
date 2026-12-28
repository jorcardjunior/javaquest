package br.com.academiadosdevs.javaquest.web;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/**
 * Resultado do {@code POST /api/exercicios/{codigo}/execucoes} (doc 05, seção 4).
 *
 * <p>Com {@code compilou=false}, todos os casos ficam {@code passou=false} e
 * {@code erroCompilacao} é preenchido (a stdout do javac).</p>
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ExecucaoResultadoDto(boolean compilou,
                                   String erroCompilacao,
                                   List<ResultadoCasoDto> resultados) {
}
