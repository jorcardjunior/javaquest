package br.com.academiadosdevs.javaquest.regras;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Próximo exercício regular adaptativo (doc 03, seção 6.4). Classe pura, sem Spring.
 *
 * <p>O alvo começa em 1. Depois de 2 acertos seguidos: alvo + 1 (máx. 5).
 * Depois de 2 erros seguidos: alvo − 1 (mín. 1). As sequências zeram quando o
 * alvo muda. Escolhe o candidato com menor {@code |dificuldade − alvo|}; empate:
 * menor {@code ordem}.</p>
 */
public final class SeletorDeProximoExercicio {

    private static final int ALVO_MINIMO = 1;
    private static final int ALVO_MAXIMO = 5;

    private SeletorDeProximoExercicio() {
    }

    /** Estado do alvo de dificuldade e das sequências de acerto/erro. */
    public record Alvo(int valor, int acertosSeguidos, int errosSeguidos) {

        public static Alvo inicial() {
            return new Alvo(ALVO_MINIMO, 0, 0);
        }

        /** Aplica o resultado da última resposta e devolve o próximo estado. */
        public Alvo avancar(boolean acertou) {
            int acertos = acertou ? acertosSeguidos + 1 : 0;
            int erros = acertou ? 0 : errosSeguidos + 1;

            int novoAlvo = valor;
            if (acertos == 2) {
                novoAlvo = Math.min(ALVO_MAXIMO, valor + 1);
            } else if (erros == 2) {
                novoAlvo = Math.max(ALVO_MINIMO, valor - 1);
            }

            if (novoAlvo != valor) {
                return new Alvo(novoAlvo, 0, 0);
            }
            return new Alvo(novoAlvo, acertos, erros);
        }
    }

    /** Exercício regular que pode ser servido agora. */
    public record Candidato(String codigo, int dificuldade, int ordem) {
    }

    /**
     * Escolhe o próximo exercício entre os candidatos.
     *
     * @return o melhor candidato ou vazio se não há próximo regular (204)
     */
    public static Optional<Candidato> escolher(List<Candidato> candidatos, int alvo) {
        if (candidatos == null) {
            throw new IllegalArgumentException("Lista de candidatos e obrigatoria");
        }
        if (alvo < ALVO_MINIMO || alvo > ALVO_MAXIMO) {
            throw new IllegalArgumentException("Alvo deve ser de " + ALVO_MINIMO + " a " + ALVO_MAXIMO + ": " + alvo);
        }
        return candidatos.stream()
                .min(Comparator.comparingInt((Candidato c) -> Math.abs(c.dificuldade() - alvo))
                        .thenComparingInt(Candidato::ordem)
                        .thenComparing(Candidato::codigo));
    }
}
