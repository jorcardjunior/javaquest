package br.com.academiadosdevs.javaquest.regras;

import java.time.LocalDate;

/**
 * Revisão espaçada (Leitner) — doc 03, seção 6.8. Classe pura, sem Spring.
 *
 * <p>Caixas 1 a 5 com intervalos de 1, 3, 7, 14 e 30 dias. Errou: entra/volta
 * para a caixa 1, revisão em hoje + 1. Acertou na revisão: sobe uma caixa e
 * revisa de novo em hoje + intervalo da nova caixa. Acerto na caixa 5: o item
 * sai da revisão (dominado).</p>
 */
public final class CaixasLeitner {

    /** Intervalo em dias de cada caixa (índice 0 = caixa 1). */
    private static final int[] INTERVALOS = {1, 3, 7, 14, 30};

    private CaixasLeitner() {
    }

    /** Estado de um item na revisão. */
    public record ItemRevisao(int caixa, LocalDate proximaRevisao) {
    }

    /** Intervalo em dias da caixa informada (1 a 5). */
    public static int intervaloDaCaixa(int caixa) {
        validarCaixa(caixa);
        return INTERVALOS[caixa - 1];
    }

    /** Errou o exercício: caixa 1, próxima revisão amanhã. */
    public static ItemRevisao erro(LocalDate hoje) {
        validarHoje(hoje);
        return new ItemRevisao(1, hoje.plusDays(INTERVALOS[0]));
    }

    /**
     * Acertou na revisão.
     *
     * @return o item na caixa seguinte, ou {@code null} se estava na caixa 5
     *         (dominado, sai da revisão)
     */
    public static ItemRevisao acerto(LocalDate hoje, int caixaAtual) {
        validarHoje(hoje);
        validarCaixa(caixaAtual);
        if (caixaAtual == INTERVALOS.length) {
            return null;
        }
        int caixaNova = caixaAtual + 1;
        return new ItemRevisao(caixaNova, hoje.plusDays(INTERVALOS[caixaNova - 1]));
    }

    private static void validarCaixa(int caixa) {
        if (caixa < 1 || caixa > INTERVALOS.length) {
            throw new IllegalArgumentException("Caixa deve ser de 1 a " + INTERVALOS.length + ": " + caixa);
        }
    }

    private static void validarHoje(LocalDate hoje) {
        if (hoje == null) {
            throw new IllegalArgumentException("Data de hoje e obrigatoria");
        }
    }
}
