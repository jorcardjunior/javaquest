package br.com.academiadosdevs.javaquest.regras;

import br.com.academiadosdevs.javaquest.dominio.StatusModulo;
import br.com.academiadosdevs.javaquest.dominio.TipoModulo;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tabela de casos do desbloqueio (doc 03, seções 6.1 e 6.2).
 */
class RegrasDeDesbloqueioTest {

    @Test
    void primeiroModuloSempreComecaDisponivel() {
        assertTrue(RegrasDeDesbloqueio.disponivel(0, false));
        assertTrue(RegrasDeDesbloqueio.disponivel(0, true));
    }

    @Test
    void proximoModuloSoLiberaComOAnteriorConcluido() {
        assertFalse(RegrasDeDesbloqueio.disponivel(1, false), "anterior nao concluido = bloqueado");
        assertTrue(RegrasDeDesbloqueio.disponivel(1, true));
        assertFalse(RegrasDeDesbloqueio.disponivel(10, false));
        assertTrue(RegrasDeDesbloqueio.disponivel(10, true));
    }

    @Test
    void statusDoModulo() {
        assertEquals(StatusModulo.CONCLUIDO, RegrasDeDesbloqueio.status(true, true, 0));
        assertEquals(StatusModulo.CONCLUIDO, RegrasDeDesbloqueio.status(false, true, 0),
                "concluido vence bloqueio (boss de nivel aprovado)");
        assertEquals(StatusModulo.BLOQUEADO, RegrasDeDesbloqueio.status(false, false, 0));
        assertEquals(StatusModulo.BLOQUEADO, RegrasDeDesbloqueio.status(false, false, 5),
                "bloqueado nao vira em andamento so por ter resposta");
        assertEquals(StatusModulo.DISPONIVEL, RegrasDeDesbloqueio.status(true, false, 0));
        assertEquals(StatusModulo.EM_ANDAMENTO, RegrasDeDesbloqueio.status(true, false, 1));
        assertEquals(StatusModulo.EM_ANDAMENTO, RegrasDeDesbloqueio.status(true, false, 9));
    }

    @Test
    void bossSoLiberaComTodosRespondidosE80PorCento() {
        assertTrue(RegrasDeDesbloqueio.bossLiberado(5, 5, 4), "4 de 5 = 80%");
        assertFalse(RegrasDeDesbloqueio.bossLiberado(5, 5, 3), "3 de 5 = 60%");
        assertFalse(RegrasDeDesbloqueio.bossLiberado(4, 5, 4), "falta 1 regular");
        assertFalse(RegrasDeDesbloqueio.bossLiberado(0, 5, 0), "nada respondido");

        assertTrue(RegrasDeDesbloqueio.bossLiberado(7, 7, 6), "6 de 7 = 85,7%");
        assertFalse(RegrasDeDesbloqueio.bossLiberado(7, 7, 5), "5 de 7 = 71,4%");

        assertTrue(RegrasDeDesbloqueio.bossLiberado(0, 0, 0), "modulo so de boss nao tem regulares");
    }

    @Test
    void aprovacaoDoBossDoModuloEDoNivel() {
        assertTrue(RegrasDeDesbloqueio.bossAprovado(TipoModulo.NORMAL, 4), "4 de 5");
        assertFalse(RegrasDeDesbloqueio.bossAprovado(TipoModulo.NORMAL, 3), "3 de 5");
        assertTrue(RegrasDeDesbloqueio.bossAprovado(TipoModulo.NORMAL, 5));

        assertTrue(RegrasDeDesbloqueio.bossAprovado(TipoModulo.BOSS, 7), "7 de 10");
        assertFalse(RegrasDeDesbloqueio.bossAprovado(TipoModulo.BOSS, 6), "6 de 10");
        assertTrue(RegrasDeDesbloqueio.bossAprovado(TipoModulo.BOSS, 10));
    }

    @Test
    void rejeitaArgumentosInvalidos() {
        assertThrows(IllegalArgumentException.class, () -> RegrasDeDesbloqueio.disponivel(-1, false));
        assertThrows(IllegalArgumentException.class, () -> RegrasDeDesbloqueio.status(true, false, -1));
        assertThrows(IllegalArgumentException.class, () -> RegrasDeDesbloqueio.bossLiberado(-1, 5, 0));
        assertThrows(IllegalArgumentException.class, () -> RegrasDeDesbloqueio.bossAprovado(TipoModulo.BOSS, -1));
    }
}
