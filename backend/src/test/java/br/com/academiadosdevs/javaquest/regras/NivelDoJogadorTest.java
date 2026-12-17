package br.com.academiadosdevs.javaquest.regras;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tabela de casos do nível do jogador (doc 03, seção 6.6).
 */
class NivelDoJogadorTest {

    /** Casos: XP total → nível esperado. */
    private record Caso(int xpTotal, int nivelEsperado) {
    }

    private static final Caso[] CASOS = {
            new Caso(0, 1),
            new Caso(1, 1),
            new Caso(99, 1),
            new Caso(100, 2),
            new Caso(101, 2),
            new Caso(299, 2),
            new Caso(300, 3),
            new Caso(599, 3),
            new Caso(600, 4),
            new Caso(999, 4),
            new Caso(1000, 5),
            new Caso(1500, 6),
            new Caso(4499, 9),
            new Caso(4500, 10),
            new Caso(5000, 10),
    };

    @Test
    void calculaNivelConformeTabela() {
        for (Caso caso : CASOS) {
            assertEquals(caso.nivelEsperado(), NivelDoJogador.nivelDoJogador(caso.xpTotal()),
                    "XP " + caso.xpTotal());
        }
    }

    @Test
    void xpMinimoDosNiveisConformeFormula() {
        assertEquals(0, NivelDoJogador.xpMinimoDoNivel(1));
        assertEquals(100, NivelDoJogador.xpMinimoDoNivel(2));
        assertEquals(300, NivelDoJogador.xpMinimoDoNivel(3));
        assertEquals(600, NivelDoJogador.xpMinimoDoNivel(4));
        assertEquals(1000, NivelDoJogador.xpMinimoDoNivel(5));
    }

    @Test
    void limitesDoNivelAtualEProximo() {
        assertEquals(0, NivelDoJogador.xpMinimoDoNivelAtual(0));
        assertEquals(100, NivelDoJogador.xpMinimoDoProximoNivel(0));

        assertEquals(100, NivelDoJogador.xpMinimoDoNivelAtual(150));
        assertEquals(300, NivelDoJogador.xpMinimoDoProximoNivel(150));

        assertEquals(1000, NivelDoJogador.xpMinimoDoNivelAtual(1000));
        assertEquals(1500, NivelDoJogador.xpMinimoDoProximoNivel(1000));
    }

    @Test
    void rejeitaArgumentosInvalidos() {
        assertThrows(IllegalArgumentException.class, () -> NivelDoJogador.xpMinimoDoNivel(0));
        assertThrows(IllegalArgumentException.class, () -> NivelDoJogador.nivelDoJogador(-1));
    }
}
