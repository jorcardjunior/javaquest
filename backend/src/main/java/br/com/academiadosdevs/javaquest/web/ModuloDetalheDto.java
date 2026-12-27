package br.com.academiadosdevs.javaquest.web;

import br.com.academiadosdevs.javaquest.dominio.StatusModulo;
import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Detalhe de um módulo (doc 05, seção 4).
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ModuloDetalheDto(String codigo,
                               String titulo,
                               String descricao,
                               String contextoMercado,
                               StatusModulo status,
                               int respondidos,
                               int totalRegulares,
                               int percentualAcerto,
                               boolean bossLiberado,
                               boolean bossAprovado) {
}
