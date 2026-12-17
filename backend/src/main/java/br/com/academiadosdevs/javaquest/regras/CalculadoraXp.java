package br.com.academiadosdevs.javaquest.regras;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;

/**
 * Regra de XP por resposta (doc 03, seção 6.5). Classe pura, sem Spring.
 *
 * <p>{@code xp = base × fator_tentativa × fator_dicas × fator_boss × fator_streak},
 * arredondado para baixo.</p>
 */
public final class CalculadoraXp {

    /** XP base por dificuldade: índice 1 a 5. */
    private static final int[] BASE_POR_DIFICULDADE = {0, 10, 15, 25, 40, 60};

    private static final BigDecimal UM_E_MEIO = new BigDecimal("1.5");
    private static final BigDecimal MEIO = new BigDecimal("0.5");
    private static final BigDecimal FATOR_DICAS_MINIMO = new BigDecimal("0.25");

    private CalculadoraXp() {
    }

    /**
     * Calcula o XP de uma resposta.
     *
     * @param dificuldade     1 a 5
     * @param numeroTentativa 1 = primeira tentativa daquele exercício
     * @param acertou         se a resposta está correta
     * @param dicasUsadas     0 a 3
     * @param boss            se o exercício é de boss
     * @param diasDeStreak    dias de sequência de estudo (0 = sem sequência)
     * @return XP arredondado para baixo (0 quando errou)
     */
    public static int calcular(int dificuldade, int numeroTentativa, boolean acertou,
                               int dicasUsadas, boolean boss, long diasDeStreak) {
        if (dificuldade < 1 || dificuldade > 5) {
            throw new IllegalArgumentException("Dificuldade deve ser de 1 a 5: " + dificuldade);
        }
        if (numeroTentativa < 1) {
            throw new IllegalArgumentException("Numero de tentativa minimo e 1: " + numeroTentativa);
        }
        if (dicasUsadas < 0 || dicasUsadas > 3) {
            throw new IllegalArgumentException("Dicas usadas devem ser de 0 a 3: " + dicasUsadas);
        }
        if (diasDeStreak < 0) {
            throw new IllegalArgumentException("Dias de streak nao podem ser negativos: " + diasDeStreak);
        }
        if (!acertou) {
            return 0;
        }

        BigDecimal base = BigDecimal.valueOf(BASE_POR_DIFICULDADE[dificuldade]);
        BigDecimal fatorTentativa = numeroTentativa == 1 ? BigDecimal.ONE : MEIO;
        BigDecimal fatorDicas = fatorDicas(dicasUsadas);
        BigDecimal fatorBoss = boss ? UM_E_MEIO : BigDecimal.ONE;
        BigDecimal fatorStreak = fatorStreak(diasDeStreak);

        return base.multiply(fatorTentativa)
                .multiply(fatorDicas)
                .multiply(fatorBoss)
                .multiply(fatorStreak)
                .setScale(0, RoundingMode.DOWN)
                .intValueExact();
    }

    /** max(0,25; 1 − 0,25 × dicasUsadas), em decimal exato. */
    private static BigDecimal fatorDicas(int dicasUsadas) {
        BigDecimal fator = new BigDecimal(BigInteger.valueOf(100 - 25 * dicasUsadas), 2);
        return fator.max(FATOR_DICAS_MINIMO);
    }

    /** 1 + min(0,5; 0,10 × diasDeStreak), em decimal exato. */
    private static BigDecimal fatorStreak(long diasDeStreak) {
        BigDecimal aumento = new BigDecimal(BigInteger.valueOf(Math.min(50, 10 * diasDeStreak)), 2);
        return BigDecimal.ONE.add(aumento);
    }
}
