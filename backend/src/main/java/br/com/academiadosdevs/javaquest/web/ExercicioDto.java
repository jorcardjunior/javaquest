package br.com.academiadosdevs.javaquest.web;

import br.com.academiadosdevs.javaquest.dominio.TipoExercicio;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/**
 * Exercício servido ao frontend (doc 05, seção 4). Só o conteúdo público:
 * a resposta fica no banco, em {@code gabarito}, e só sai depois de responder.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ExercicioDto(String codigo,
                           TipoExercicio tipo,
                           int dificuldade,
                           boolean boss,
                           String enunciado,
                           String codigoFonte,
                           String trecho,
                           String linguagem,
                           List<OpcaoDto> opcoes,
                           List<String> linhas,
                           int dicasDisponiveis,
                           List<String> conceitos,
                           String esqueleto,
                           List<String> etapas,
                           String pilha,
                           List<CasoVisivelDto> casosVisiveis) {

    /** Alternativa de uma questão. */
    public record OpcaoDto(String id, String texto) {
    }

    /** Caso de teste visível de exercício CODIGO/CORRIJA (doc 05, seção 4). */
    public record CasoVisivelDto(String entrada, String saidaEsperada) {
    }
}
