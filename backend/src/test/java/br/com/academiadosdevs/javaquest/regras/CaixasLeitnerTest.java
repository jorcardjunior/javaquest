package br.com.academiadosdevs.javaquest.regras;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tabela de casos do Leitner (doc 03, seção 6.8).
 */
class CaixasLeitnerTest {

    private static final LocalDate HOJE = LocalDate.of(2026, 12, 16);

    @Test
    void errouVoltaParaACaixaUmComRevisaoAmanha() {
        CaixasLeitner.ItemRevisao item = CaixasLeitner.erro(HOJE);
        assertEquals(1, item.caixa());
        assertEquals(HOJE.plusDays(1), item.proximaRevisao());
    }

    /** Casos: caixa atual → caixa nova e intervalo esperado. */
    private record Caso(int caixaAtual, int caixaEsperada, int intervaloEsperado) {
    }

    private static final Caso[] CASOS = {
            new Caso(1, 2, 3),
            new Caso(2, 3, 7),
            new Caso(3, 4, 14),
            new Caso(4, 5, 30),
    };

    @Test
    void acertoSobeUmaCaixaComOIntervaloDaNovaCaixa() {
        for (Caso caso : CASOS) {
            CaixasLeitner.ItemRevisao item = CaixasLeitner.acerto(HOJE, caso.caixaAtual());
            assertEquals(caso.caixaEsperada(), item.caixa(), "caixa " + caso.caixaAtual());
            assertEquals(caso.intervaloEsperado(),
                    item.proximaRevisao().toEpochDay() - HOJE.toEpochDay(),
                    "intervalo da caixa " + item.caixa());
        }
    }

    @Test
    void acertoNaCaixaCincoSaiDaRevisao() {
        assertNull(CaixasLeitner.acerto(HOJE, 5));
    }

    @Test
    void intervalosDasCaixas() {
        assertEquals(1, CaixasLeitner.intervaloDaCaixa(1));
        assertEquals(3, CaixasLeitner.intervaloDaCaixa(2));
        assertEquals(7, CaixasLeitner.intervaloDaCaixa(3));
        assertEquals(14, CaixasLeitner.intervaloDaCaixa(4));
        assertEquals(30, CaixasLeitner.intervaloDaCaixa(5));
    }

    @Test
    void rejeitaArgumentosInvalidos() {
        assertThrows(IllegalArgumentException.class, () -> CaixasLeitner.erro(null));
        assertThrows(IllegalArgumentException.class, () -> CaixasLeitner.acerto(HOJE, 0));
        assertThrows(IllegalArgumentException.class, () -> CaixasLeitner.acerto(HOJE, 6));
        assertThrows(IllegalArgumentException.class, () -> CaixasLeitner.acerto(null, 1));
        assertThrows(IllegalArgumentException.class, () -> CaixasLeitner.intervaloDaCaixa(7));
    }
}
