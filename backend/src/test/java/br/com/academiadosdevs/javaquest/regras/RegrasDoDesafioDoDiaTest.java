package br.com.academiadosdevs.javaquest.regras;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tabela de casos do desafio do dia (doc 05, seção 4.3 — EVOLUCAO-3 E3-7):
 * escolha determinística pela data, fallback de dificuldade e sequência.
 */
class RegrasDoDesafioDoDiaTest {

    private static final LocalDate HOJE = LocalDate.of(2026, 12, 31);

    // ------------------------------------------------------------ poolDoDia

    @Test
    void poolDoDiaPrefereSinteseEFazFallback() {
        Map<Integer, List<String>> pools = Map.of(
                5, List.of("A", "B"),
                3, List.of("C"));
        assertEquals(List.of("A", "B"), RegrasDoDesafioDoDia.poolDoDia(pools));

        // d5 vazio e ausente: cai no primeiro não vazio da ordem (4 → 3)
        assertEquals(List.of("C"),
                RegrasDoDesafioDoDia.poolDoDia(Map.of(3, List.of("C"))));
        assertEquals(List.of("C"),
                RegrasDoDesafioDoDia.poolDoDia(Map.of(5, List.of(), 3, List.of("C"))));
    }

    @Test
    void poolDoDiaVazioQuandoNadaExiste() {
        assertTrue(RegrasDoDesafioDoDia.poolDoDia(Map.of()).isEmpty());
        assertTrue(RegrasDoDesafioDoDia.poolDoDia(Map.of(5, List.of(), 4, List.of())).isEmpty());
        assertThrows(IllegalArgumentException.class,
                () -> RegrasDoDesafioDoDia.poolDoDia(null));
    }

    // --------------------------------------------------------- indiceDoDia

    @Test
    void indiceDoDiaERestavelPorDiaRotacionaNoDiaSeguinte() {
        int tamanho = 5;
        int indiceHoje = RegrasDoDesafioDoDia.indiceDoDia(HOJE, tamanho);
        // Mesmo dia, mesma escolha (chamadas repetidas — o contrato do dia).
        assertEquals(indiceHoje, RegrasDoDesafioDoDia.indiceDoDia(HOJE, tamanho));
        assertTrue(indiceHoje >= 0 && indiceHoje < tamanho);
        // O dia seguinte rotaciona (pode cair no mesmo índice só se o pool
        // tiver tamanho 1; com tamanho > 1, epochDay avança 1 e o índice muda).
        assertEquals((indiceHoje + 1) % tamanho,
                RegrasDoDesafioDoDia.indiceDoDia(HOJE.plusDays(1), tamanho));
    }

    @Test
    void indiceDoDiaFuncionaComPoolUnitarioEDatasAntigas() {
        assertEquals(0, RegrasDoDesafioDoDia.indiceDoDia(HOJE, 1));
        // 1970-01-01 menos um dia: epochDay negativo — floorMod mantém o
        // índice dentro do pool.
        LocalDate antesDaEra = LocalDate.of(1969, 12, 31);
        int indice = RegrasDoDesafioDoDia.indiceDoDia(antesDaEra, 5);
        assertTrue(indice >= 0 && indice < 5);
        assertEquals(4, RegrasDoDesafioDoDia.indiceDoDia(antesDaEra, 5));
    }

    @Test
    void indiceDoDiaRejeitaArgumentosInvalidos() {
        assertThrows(IllegalArgumentException.class,
                () -> RegrasDoDesafioDoDia.indiceDoDia(null, 3));
        assertThrows(IllegalArgumentException.class,
                () -> RegrasDoDesafioDoDia.indiceDoDia(HOJE, 0));
        assertThrows(IllegalArgumentException.class,
                () -> RegrasDoDesafioDoDia.indiceDoDia(HOJE, -2));
    }

    // ----------------------------------------------------- contarSequencia

    /** Casos: acerto hoje, dias com desafio feito (a partir de ontem), esperado. */
    private record CasoSequencia(boolean acertouHoje, Set<LocalDate> feitos, int esperado) {
    }

    @Test
    void sequenciaContaDiasConsecutivosEHojeEmAndamentoNaoQuebra() {
        LocalDate ontem = HOJE.minusDays(1);
        LocalDate anteontem = HOJE.minusDays(2);
        LocalDate tresDias = HOJE.minusDays(3);

        CasoSequencia[] casos = {
                // acertou hoje + ontem + anteontem: 3
                new CasoSequencia(true, Set.of(ontem, anteontem), 3),
                // acertou hoje, ontem errou: só hoje conta
                new CasoSequencia(true, Set.of(), 1),
                // hoje em andamento, ontem + anteontem certos: mantém 2
                new CasoSequencia(false, Set.of(ontem, anteontem), 2),
                // hoje em andamento, ontem errou: sequência zerada
                new CasoSequencia(false, Set.of(tresDias), 0),
                // nunca fez desafio: 0
                new CasoSequencia(false, Set.of(), 0),
        };
        for (CasoSequencia caso : casos) {
            Predicate<LocalDate> feito = caso.feitos()::contains;
            assertEquals(caso.esperado(),
                    RegrasDoDesafioDoDia.contarSequencia(HOJE, caso.acertouHoje(), feito, 365),
                    "acertouHoje=" + caso.acertouHoje() + " feitos=" + caso.feitos());
        }
    }

    @Test
    void sequenciaRespeitaOTetoDeDias() {
        Predicate<LocalDate> sempreFeito = dia -> true;
        // 400 dias certos caminhados para trás, teto 365: para em 365.
        assertEquals(365, RegrasDoDesafioDoDia.contarSequencia(
                HOJE, false, sempreFeito, 365));
        // Com teto 3 e acertou hoje: 1 (hoje) + 2 (ontem, anteontem) = 3.
        assertEquals(3, RegrasDoDesafioDoDia.contarSequencia(
                HOJE, true, sempreFeito, 3));
    }

    @Test
    void contarSequenciaRejeitaArgumentosInvalidos() {
        Predicate<LocalDate> nunca = dia -> false;
        assertThrows(IllegalArgumentException.class,
                () -> RegrasDoDesafioDoDia.contarSequencia(null, false, nunca, 10));
        assertThrows(IllegalArgumentException.class,
                () -> RegrasDoDesafioDoDia.contarSequencia(HOJE, false, nunca, 0));
        assertThrows(IllegalArgumentException.class,
                () -> RegrasDoDesafioDoDia.contarSequencia(HOJE, false, null, 10));
    }
}