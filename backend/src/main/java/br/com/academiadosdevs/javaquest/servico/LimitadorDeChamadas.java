package br.com.academiadosdevs.javaquest.servico;

import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

/**
 * Rate limit do tutor (doc 05, seção 4.4 — EVOLUCAO-3 E3-8): 10 requisições
 * por minuto por usuário, janela deslizante, em memória (instância única —
 * DECISOES; rever se o JavaQuest escalar para mais de uma instância).
 * Protege o endpoint local de IA quando a chave existir; o modo offline
 * passa pelo mesmo limite (contrato uniforme dos dois endpoints).
 */
@Component
public class LimitadorDeChamadas {

    static final int LIMITE = 10;
    static final Duration JANELA = Duration.ofMinutes(1);

    private final int limite;
    private final Duration janela;
    private final Clock relogio;
    private final Map<Long, Deque<Instant>> chamadasPorUsuario = new HashMap<>();

    public LimitadorDeChamadas() {
        this(LIMITE, JANELA, Clock.systemUTC());
    }

    LimitadorDeChamadas(int limite, Duration janela, Clock relogio) {
        this.limite = limite;
        this.janela = janela;
        this.relogio = relogio;
    }

    /**
     * Registra a chamada do usuário e diz se ela cabe na janela.
     * {@code false} = estourou o limite (o serviço responde 429).
     */
    public synchronized boolean permitir(Long usuarioId) {
        Instant agora = relogio.instant();
        Instant corte = agora.minus(janela);
        Deque<Instant> doUsuario =
                chamadasPorUsuario.computeIfAbsent(usuarioId, chave -> new ArrayDeque<>());
        while (!doUsuario.isEmpty() && !doUsuario.peekFirst().isAfter(corte)) {
            doUsuario.removeFirst();
        }
        if (doUsuario.size() >= limite) {
            return false;
        }
        doUsuario.addLast(agora);
        return true;
    }
}
