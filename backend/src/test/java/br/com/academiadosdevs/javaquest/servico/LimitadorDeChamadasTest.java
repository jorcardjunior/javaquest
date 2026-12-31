package br.com.academiadosdevs.javaquest.servico;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Rate limit do tutor (doc 05, seção 4.4 — EVOLUCAO-3 E3-8): 10 requisições
 * por minuto por usuário, janela deslizante — conferida com relógio falso.
 */
class LimitadorDeChamadasTest {

    private final RelogioFalso relogio =
            new RelogioFalso(Instant.parse("2026-12-31T12:00:00Z"));
    private final LimitadorDeChamadas limitador =
            new LimitadorDeChamadas(10, Duration.ofMinutes(1), relogio);

    @Test
    void dezPorMinutoEEstouroNoOnce() {
        for (int i = 0; i < 10; i++) {
            assertTrue(limitador.permitir(1L), "chamada " + (i + 1));
        }
        assertFalse(limitador.permitir(1L), "a 1a na mesma janela e barrada");
    }

    @Test
    void janelaDeslizanteAbreEspacoDepoisDeUmMinuto() {
        for (int i = 0; i < 10; i++) {
            limitador.permitir(1L);
        }
        relogio.avancar(Duration.ofSeconds(61));
        assertTrue(limitador.permitir(1L), "apos 1 minuto a janela deslizou");
    }

    @Test
    void cadaUsuarioTemSuaPropriaJanela() {
        for (int i = 0; i < 10; i++) {
            limitador.permitir(1L);
        }
        assertFalse(limitador.permitir(1L));
        assertTrue(limitador.permitir(2L), "o usuario 2 tem cota propria");
    }

    @Test
    void chamadasEspalhadasConsomAAMesmaJanela() {
        for (int i = 0; i < 5; i++) {
            assertTrue(limitador.permitir(1L));
        }
        relogio.avancar(Duration.ofSeconds(30));
        for (int i = 0; i < 5; i++) {
            assertTrue(limitador.permitir(1L), "10 na janela ainda cabem");
        }
        assertFalse(limitador.permitir(1L));
        // Em t0+61 as cinco primeiras expiram: abre espaço de novo.
        relogio.avancar(Duration.ofSeconds(31));
        assertTrue(limitador.permitir(1L));
    }

    private static final class RelogioFalso extends Clock {

        private Instant agora;

        RelogioFalso(Instant agora) {
            this.agora = agora;
        }

        void avancar(Duration duracao) {
            agora = agora.plus(duracao);
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return agora;
        }
    }
}
