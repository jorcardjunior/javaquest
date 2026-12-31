package br.com.academiadosdevs.javaquest.web;

import java.util.List;

/**
 * Perfil do usuário (doc 05, seção 4).
 */
public record PerfilDto(String nome,
                        int xpTotal,
                        int nivelJogador,
                        int xpNivelAtual,
                        int xpProximoNivel,
                        int streakAtual,
                        int maiorStreak,
                        int metaDiaria,
                        int respondidasHoje,
                        int sequenciaDesafios,
                        List<ConquistaDto> conquistas) {
}
