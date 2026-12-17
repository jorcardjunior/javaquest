package br.com.academiadosdevs.javaquest.regras;

import java.time.LocalDate;

/**
 * Sequência diária de estudo (doc 03, seção 6.7). Classe pura, sem Spring.
 *
 * <p>Conta o dia em que houve ao menos 1 resposta. Se o último dia estudado
 * foi ontem: {@code +1}; se foi hoje: mantém; caso contrário: volta a 1.
 * O maior streak é guardado à parte.</p>
 */
public final class RegrasDeStreak {

    private RegrasDeStreak() {
    }

    /**
     * Novo streak depois de registrar uma resposta em {@code hoje}.
     *
     * @param ultimoDiaEstudo último dia com ao menos 1 resposta (null = nunca estudou)
     * @param streakAtual     sequência gravada até agora
     * @param hoje            dia de hoje no fuso do projeto
     * @return nova sequência (mínimo 1)
     */
    public static int calcularStreak(LocalDate ultimoDiaEstudo, int streakAtual, LocalDate hoje) {
        if (hoje == null) {
            throw new IllegalArgumentException("Data de hoje e obrigatoria");
        }
        if (ultimoDiaEstudo == null) {
            return 1;
        }
        if (ultimoDiaEstudo.equals(hoje)) {
            return Math.max(streakAtual, 1);
        }
        if (ultimoDiaEstudo.equals(hoje.minusDays(1))) {
            return Math.max(streakAtual, 0) + 1;
        }
        return 1;
    }

    /** Maior sequência já registrada: fica o maior entre o guardado e o atual. */
    public static int atualizarMaiorStreak(int maiorStreak, int streakAtual) {
        if (maiorStreak < 0 || streakAtual < 0) {
            throw new IllegalArgumentException("Streak nao pode ser negativo");
        }
        return Math.max(maiorStreak, streakAtual);
    }
}
