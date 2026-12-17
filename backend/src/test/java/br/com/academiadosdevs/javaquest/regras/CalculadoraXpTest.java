package br.com.academiadosdevs.javaquest.regras;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tabela de casos da regra de XP (doc 03, seção 6.5).
 */
class CalculadoraXpTest {

    /**
     * Casos: dificuldade, tentativa, acertou, dicas, boss, streak, XP esperado.
     */
    private record Caso(int dificuldade, int tentativa, boolean acertou, int dicas,
                        boolean boss, long streak, int esperado) {
    }

    private static final Caso[] CASOS = {
            // base por dificuldade, sem bônus
            new Caso(1, 1, true, 0, false, 0, 10),
            new Caso(2, 1, true, 0, false, 0, 15),
            new Caso(3, 1, true, 0, false, 0, 25),
            new Caso(4, 1, true, 0, false, 0, 40),
            new Caso(5, 1, true, 0, false, 0, 60),

            // fator_tentativa: 1,0 na primeira; 0,5 depois; 0 se errou
            new Caso(3, 2, true, 0, false, 0, 12),   // 12,5 -> 12
            new Caso(5, 3, true, 0, false, 0, 30),   // 30
            new Caso(3, 1, false, 0, false, 0, 0),
            new Caso(5, 3, false, 2, true, 10, 0),

            // fator_dicas: max(0,25; 1 - 0,25 × dicas)
            new Caso(3, 1, true, 1, false, 0, 18),   // 18,75 -> 18
            new Caso(3, 1, true, 2, false, 0, 12),   // 12,5 -> 12
            new Caso(3, 1, true, 3, false, 0, 6),    // 6,25 -> 6

            // fator_boss: 1,5
            new Caso(5, 1, true, 0, true, 0, 90),    // 90
            new Caso(2, 1, true, 0, true, 0, 22),    // 22,5 -> 22

            // fator_streak: 1 + min(0,5; 0,10 × dias)
            new Caso(3, 1, true, 0, false, 1, 27),   // 27,5 -> 27
            new Caso(3, 1, true, 0, false, 3, 32),   // 32,5 -> 32
            new Caso(3, 1, true, 0, false, 5, 37),   // 37,5 -> 37
            new Caso(1, 1, true, 0, false, 99, 15),  // teto 1,5 -> 15

            // tudo junto
            new Caso(2, 1, true, 0, true, 1, 24),    // 15 × 1,5 × 1,1 = 24,75
            new Caso(1, 1, true, 3, false, 10, 3),   // 10 × 0,25 × 1,5 = 3,75
    };

    @Test
    void calculaXPConformeTabela() {
        for (Caso caso : CASOS) {
            int xp = CalculadoraXp.calcular(caso.dificuldade(), caso.tentativa(),
                    caso.acertou(), caso.dicas(), caso.boss(), caso.streak());
            assertEquals(caso.esperado(), xp,
                    "caso " + caso);
        }
    }

    @Test
    void rejeitaArgumentosInvalidos() {
        assertThrows(IllegalArgumentException.class, () -> CalculadoraXp.calcular(0, 1, true, 0, false, 0));
        assertThrows(IllegalArgumentException.class, () -> CalculadoraXp.calcular(6, 1, true, 0, false, 0));
        assertThrows(IllegalArgumentException.class, () -> CalculadoraXp.calcular(3, 0, true, 0, false, 0));
        assertThrows(IllegalArgumentException.class, () -> CalculadoraXp.calcular(3, 1, true, 4, false, 0));
        assertThrows(IllegalArgumentException.class, () -> CalculadoraXp.calcular(3, 1, true, -1, false, 0));
        assertThrows(IllegalArgumentException.class, () -> CalculadoraXp.calcular(3, 1, true, 0, false, -1));
    }
}
