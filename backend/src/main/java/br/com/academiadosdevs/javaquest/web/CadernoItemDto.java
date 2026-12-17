package br.com.academiadosdevs.javaquest.web;

import java.time.LocalDate;
import java.util.List;

/**
 * Item do Caderno de erros (doc 05, seção 4).
 */
public record CadernoItemDto(String exercicioCodigo,
                             String moduloCodigo,
                             String enunciado,
                             List<String> conceitos,
                             int caixa,
                             LocalDate proximaRevisao) {
}
