package br.com.academiadosdevs.javaquest.regras;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/**
 * Desafio do dia (doc 05, seção 4.3 — EVOLUCAO-3 E3-7): problema de síntese
 * diário + sequência de desafios. Classe pura, sem Spring.
 *
 * <p>A escolha é determinística pela data: o pool do dia (módulos disponíveis,
 * dificuldade d5 primeiro com fallback d4→d1) é ordenado por código e a
 * posição é {@code floorMod(dia.toEpochDay(), tamanho)} — o mesmo dia sempre
 * devolve o mesmo exercício e o dia seguinte rotaciona. A sequência conta os
 * dias consecutivos com acerto no desafio; hoje em andamento não quebra a
 * sequência (mesma semântica do {@link RegrasDeStreak}).</p>
 */
public final class RegrasDoDesafioDoDia {

    /** Ordem de dificuldade do pool: síntese (5) primeiro, depois os fallbacks. */
    public static final int[] ORDEM_DE_DIFICULDADES = {5, 4, 3, 2, 1};

    private RegrasDoDesafioDoDia() {
    }

    /**
     * Pool do dia: a primeira lista não vazia na ordem
     * {@link #ORDEM_DE_DIFICULDADES}. O chamador entrega o pool já ordenado
     * por código (a determinismo da escolha).
     *
     * @param porDificuldade pools por dificuldade (5 a 1); chaves ausentes
     *                       contam como vazias
     * @return o pool do dia ou lista vazia se não houver nada em nenhuma
     *         dificuldade
     */
    public static <T> List<T> poolDoDia(Map<Integer, ? extends List<T>> porDificuldade) {
        if (porDificuldade == null) {
            throw new IllegalArgumentException("Mapa de pools por dificuldade e obrigatorio");
        }
        for (int dificuldade : ORDEM_DE_DIFICULDADES) {
            List<T> pool = porDificuldade.get(dificuldade);
            if (pool != null && !pool.isEmpty()) {
                return pool;
            }
        }
        return List.of();
    }

    /**
     * Índice do desafio do dia dentro do pool escolhido.
     *
     * @param dia           dia do desafio (fuso do projeto)
     * @param tamanhoDoPool tamanho do pool escolhido (maior que zero)
     */
    public static int indiceDoDia(LocalDate dia, int tamanhoDoPool) {
        if (dia == null) {
            throw new IllegalArgumentException("Data do desafio e obrigatoria");
        }
        if (tamanhoDoPool <= 0) {
            throw new IllegalArgumentException("Pool do desafio vazio: " + tamanhoDoPool);
        }
        return Math.floorMod(dia.toEpochDay(), tamanhoDoPool);
    }

    /**
     * Sequência de desafios: dias consecutivos com acerto, terminando no dia
     * concluído mais recente. Hoje em andamento não quebra a sequência: sem
     * acerto hoje, a sequência conta até ontem (como no streak de estudo).
     *
     * @param hoje         dia de hoje (fuso do projeto)
     * @param acertouHoje  o desafio de hoje já foi acertado
     * @param desafioFeito o desafio do dia informado foi acertado?
     * @param limiteDeDias teto de dias caminhados para trás (proteção de custo)
     */
    public static int contarSequencia(LocalDate hoje, boolean acertouHoje,
                                      Predicate<LocalDate> desafioFeito, int limiteDeDias) {
        if (hoje == null) {
            throw new IllegalArgumentException("Data de hoje e obrigatoria");
        }
        if (limiteDeDias <= 0) {
            throw new IllegalArgumentException("Limite de dias deve ser positivo: " + limiteDeDias);
        }
        if (desafioFeito == null) {
            throw new IllegalArgumentException("Predicado do desafio e obrigatorio");
        }
        int sequencia = acertouHoje ? 1 : 0;
        LocalDate dia = hoje.minusDays(1);
        while (sequencia < limiteDeDias && desafioFeito.test(dia)) {
            sequencia++;
            dia = dia.minusDays(1);
        }
        return sequencia;
    }
}