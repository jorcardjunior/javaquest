package br.com.academiadosdevs.javaquest.web;

import java.util.List;

/**
 * Dose diária de cartões de teoria (doc 03, seção 9.5; doc 05, seção 4):
 * até 10 cartões, vencidos mais antigos primeiro e depois novos de módulos
 * já iniciados pelo usuário.
 */
public record CartoesHojeDto(int total, List<CartaoHojeDto> itens) {
}
