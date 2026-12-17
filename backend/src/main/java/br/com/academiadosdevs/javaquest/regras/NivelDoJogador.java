package br.com.academiadosdevs.javaquest.regras;

/**
 * Nível do jogador a partir do XP total (doc 03, seção 6.6). Classe pura, sem Spring.
 *
 * <p>XP total necessário para o nível {@code L} = {@code 50 × L × (L − 1)}
 * (L1 = 0, L2 = 100, L3 = 300, L4 = 600, L5 = 1000, …). O nível é o maior
 * {@code L} cujo mínimo foi atingido.</p>
 */
public final class NivelDoJogador {

    private NivelDoJogador() {
    }

    /** XP mínimo para estar no nível informado (satura em {@link Integer#MAX_VALUE}). */
    public static int xpMinimoDoNivel(int nivel) {
        if (nivel < 1) {
            throw new IllegalArgumentException("Nivel minimo e 1: " + nivel);
        }
        long valor = 50L * nivel * (nivel - 1);
        return (int) Math.min(Integer.MAX_VALUE, valor);
    }

    /** Nível do jogador para um total de XP. */
    public static int nivelDoJogador(int xpTotal) {
        if (xpTotal < 0) {
            throw new IllegalArgumentException("XP total nao pode ser negativo: " + xpTotal);
        }
        long alvo = xpTotal;
        int nivel = 1;
        while (50L * (nivel + 1) * nivel <= alvo) {
            nivel++;
        }
        return nivel;
    }

    /** XP mínimo do nível em que o jogador está agora. */
    public static int xpMinimoDoNivelAtual(int xpTotal) {
        return xpMinimoDoNivel(nivelDoJogador(xpTotal));
    }

    /** XP mínimo do nível seguinte (quanto falta, em XP total, para subir). */
    public static int xpMinimoDoProximoNivel(int xpTotal) {
        return xpMinimoDoNivel(nivelDoJogador(xpTotal) + 1);
    }
}
