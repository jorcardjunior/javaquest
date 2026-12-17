package br.com.academiadosdevs.javaquest.regras;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tabela de casos do streak (doc 03, seção 6.7).
 */
class RegrasDeStreakTest {

    private static final LocalDate HOJE = LocalDate.of(2026, 12, 16);

    /** Casos: último dia de estudo, streak atual, novo streak esperado. */
    private record Caso(LocalDate ultimoDia, int streakAtual, int esperado) {
    }

    private static final Caso[] CASOS = {
            new Caso(null, 0, 1),                          // primeiro dia
            new Caso(HOJE, 5, 5),                          // estudou hoje: mantém
            new Caso(HOJE, 0, 1),                          // estado inconsistente não zera
            new Caso(HOJE.minusDays(1), 5, 6),             // ontem: +1
            new Caso(HOJE.minusDays(1), 0, 1),             // ontem sem streak: começa
            new Caso(HOJE.minusDays(2), 5, 1),             // pulou um dia: volta a 1
            new Caso(HOJE.minusDays(30), 100, 1),          // longa pausa
    };

    @Test
    void calculaStreakConformeTabela() {
        for (Caso caso : CASOS) {
            int streak = RegrasDeStreak.calcularStreak(caso.ultimoDia(), caso.streakAtual(), HOJE);
            assertEquals(caso.esperado(), streak,
                    "ultimoDia=" + caso.ultimoDia() + " atual=" + caso.streakAtual());
        }
    }

    @Test
    void mantemOMaiorStreak() {
        assertEquals(7, RegrasDeStreak.atualizarMaiorStreak(7, 6));
        assertEquals(9, RegrasDeStreak.atualizarMaiorStreak(7, 9));
        assertEquals(0, RegrasDeStreak.atualizarMaiorStreak(0, 0));
        assertEquals(3, RegrasDeStreak.atualizarMaiorStreak(0, 3));
    }

    @Test
    void rejeitaArgumentosInvalidos() {
        assertThrows(IllegalArgumentException.class,
                () -> RegrasDeStreak.calcularStreak(HOJE, 1, null));
        assertThrows(IllegalArgumentException.class,
                () -> RegrasDeStreak.atualizarMaiorStreak(-1, 1));
        assertThrows(IllegalArgumentException.class,
                () -> RegrasDeStreak.atualizarMaiorStreak(1, -1));
    }
}
