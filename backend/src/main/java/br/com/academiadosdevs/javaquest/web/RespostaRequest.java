package br.com.academiadosdevs.javaquest.web;

import java.util.List;

/**
 * Corpo do {@code POST /api/exercicios/{codigo}/respostas} (doc 05, seção 4).
 *
 * <p>{@code id} para MULTIPLA_ESCOLHA, VERDADEIRO_FALSO, SAIDA_DO_CODIGO, LACUNA
 * e ACHE_O_BUG; {@code ordem} para ORDENAR_LINHAS.</p>
 */
public record RespostaRequest(RespostaCampo resposta, int dicasUsadas, Integer tempoMs) {

    /** O que o usuário enviou: a opção escolhida ou a ordem das linhas. */
    public record RespostaCampo(String id, List<Integer> ordem) {
    }
}
