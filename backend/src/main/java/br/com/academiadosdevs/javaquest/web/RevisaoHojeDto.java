package br.com.academiadosdevs.javaquest.web;

import java.util.List;

/**
 * Revisão de hoje (doc 05, seção 4): até 10 itens vencidos, mais antigos primeiro.
 */
public record RevisaoHojeDto(int total, List<ExercicioDto> itens) {
}
