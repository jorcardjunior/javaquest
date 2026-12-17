package br.com.academiadosdevs.javaquest.web;

import br.com.academiadosdevs.javaquest.dominio.StatusModulo;
import br.com.academiadosdevs.javaquest.dominio.TipoModulo;

import java.util.List;

/**
 * Trilha completa da API (doc 05, seção 4).
 */
public record TrilhaDto(List<NivelDto> niveis) {

    /** Um nível com seus módulos. */
    public record NivelDto(String codigo,
                           int ordem,
                           String titulo,
                           String subtitulo,
                           String cor,
                           String faixa,
                           StatusModulo status,
                           int modulosConcluidos,
                           int totalModulos,
                           List<ModuloResumoDto> modulos) {
    }

    /** Módulo resumido para o mapa da trilha. */
    public record ModuloResumoDto(String codigo,
                                  int ordem,
                                  TipoModulo tipo,
                                  String titulo,
                                  StatusModulo status,
                                  int respondidos,
                                  int totalRegulares,
                                  int percentualAcerto,
                                  boolean bossLiberado) {
    }
}
