package br.com.academiadosdevs.javaquest.regras;

import br.com.academiadosdevs.javaquest.dominio.StatusModulo;
import br.com.academiadosdevs.javaquest.dominio.TipoModulo;

/**
 * Desbloqueio e estado dos módulos (doc 03, seção 6.1 e 6.2). Classe pura, sem Spring.
 *
 * <p>Na ordem global da trilha (N1-M01 … N1-BOSS, N2-M01 …), um módulo fica
 * {@code DISPONIVEL} quando é o primeiro ou quando o anterior está
 * {@code CONCLUIDO}. Isso cobre os três casos do doc 03: módulo seguinte, boss
 * do nível (o anterior é o último módulo regular do nível) e primeiro módulo do
 * nível seguinte (o anterior é o boss do nível anterior).</p>
 */
public final class RegrasDeDesbloqueio {

    /** Exigido para aprovar o boss de um módulo (5 exercícios): 4. */
    public static final int ACERTOS_MINIMOS_BOSS_MODULO = 4;

    /** Exigido para aprovar o boss de um nível (10 exercícios): 7. */
    public static final int ACERTOS_MINIMOS_BOSS_NIVEL = 7;

    private RegrasDeDesbloqueio() {
    }

    /**
     * O módulo está liberado?
     *
     * @param indiceGlobal      posição do módulo na ordem da trilha (0 = primeiro)
     * @param anteriorConcluido se o módulo anterior da ordem global está CONCLUIDO
     */
    public static boolean disponivel(int indiceGlobal, boolean anteriorConcluido) {
        if (indiceGlobal < 0) {
            throw new IllegalArgumentException("Indice global nao pode ser negativo: " + indiceGlobal);
        }
        return indiceGlobal == 0 || anteriorConcluido;
    }

    /**
     * Status do módulo.
     *
     * @param disponivel se o módulo está liberado
     * @param concluido  se o boss do módulo foi aprovado
     * @param respondidos quantos exercícios do módulo já têm ao menos 1 resposta
     */
    public static StatusModulo status(boolean disponivel, boolean concluido, int respondidos) {
        if (respondidos < 0) {
            throw new IllegalArgumentException("Respondidos nao pode ser negativo: " + respondidos);
        }
        if (concluido) {
            return StatusModulo.CONCLUIDO;
        }
        if (!disponivel) {
            return StatusModulo.BLOQUEADO;
        }
        return respondidos > 0 ? StatusModulo.EM_ANDAMENTO : StatusModulo.DISPONIVEL;
    }

    /**
     * O boss do módulo está liberado: todos os regulares respondidos ao menos
     * uma vez e, pelo último resultado de cada um, ≥ 80% corretos.
     *
     * @param respondidosRegulares regulares com ao menos 1 resposta
     * @param totalRegulares       total de exercícios regulares do módulo
     * @param acertosRegulares     regulares cujo último resultado foi acerto
     */
    public static boolean bossLiberado(int respondidosRegulares, int totalRegulares, int acertosRegulares) {
        if (respondidosRegulares < 0 || totalRegulares < 0 || acertosRegulares < 0) {
            throw new IllegalArgumentException("Contadores nao podem ser negativos");
        }
        if (totalRegulares == 0) {
            return true;
        }
        if (respondidosRegulares < totalRegulares) {
            return false;
        }
        // acertos / total >= 0,80 sem ponto flutuante
        return acertosRegulares * 5 >= totalRegulares * 4;
    }

    /**
     * O boss foi aprovado? Módulo normal: ≥ 4 de 5. Boss de nível: ≥ 7 de 10.
     *
     * @param tipoDoModulo NORMAL (boss de módulo) ou BOSS (boss de nível)
     * @param acertosNoBoss exercícios certos na sequência do boss
     */
    public static boolean bossAprovado(TipoModulo tipoDoModulo, int acertosNoBoss) {
        if (acertosNoBoss < 0) {
            throw new IllegalArgumentException("Acertos nao podem ser negativos: " + acertosNoBoss);
        }
        int exigidos = tipoDoModulo == TipoModulo.BOSS
                ? ACERTOS_MINIMOS_BOSS_NIVEL
                : ACERTOS_MINIMOS_BOSS_MODULO;
        return acertosNoBoss >= exigidos;
    }
}
