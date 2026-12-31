package br.com.academiadosdevs.javaquest.web;

import java.util.List;

/**
 * Corpo do {@code POST /api/exercicios/{codigo}/respostas} (doc 05, seção 4).
 *
 * <p>{@code id} para MULTIPLA_ESCOLHA, VERDADEIRO_FALSO, SAIDA_DO_CODIGO, LACUNA,
 * ACHE_O_BUG e DIAGNOSTICO; {@code ordem} para ORDENAR_LINHAS; {@code codigoFonte}
 * para CODIGO e CORRIJA (1 a 10000 caracteres, sem id/ordem).</p>
 *
 * <p>{@code confianca} (1 a 3, opcional) é a confiança declarada antes do
 * "Verificar" (EVOLUCAO-3 E3-2, doc 05 §4.2).</p>
 */
public record RespostaRequest(RespostaCampo resposta, int dicasUsadas, Integer tempoMs,
                              String codigoFonte, Integer confianca) {

    /** Pedidos sem confiança declarada seguem válidos (contrato E3-2, doc 05 §4). */
    public RespostaRequest(RespostaCampo resposta, int dicasUsadas, Integer tempoMs,
                           String codigoFonte) {
        this(resposta, dicasUsadas, tempoMs, codigoFonte, null);
    }

    /** O que o usuário enviou: a opção escolhida ou a ordem das linhas. */
    public record RespostaCampo(String id, List<Integer> ordem) {
    }
}
