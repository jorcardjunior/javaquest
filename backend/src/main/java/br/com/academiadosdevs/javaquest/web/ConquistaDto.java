package br.com.academiadosdevs.javaquest.web;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.OffsetDateTime;

/**
 * Conquista do catálogo, com a data em que foi obtida (quando já foi obtida).
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ConquistaDto(String codigo,
                          String titulo,
                          String descricao,
                          String icone,
                          OffsetDateTime obtidaEm) {
}
