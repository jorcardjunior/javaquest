package br.com.academiadosdevs.javaquest.web;

import java.time.LocalDate;
import java.util.List;

/**
 * Resumo semanal (doc 03, seção 9.5; doc 05, seção 4): os últimos 7 dias
 * (inclusive hoje) comparados aos 7 anteriores. {@code percentualAcerto} é
 * nulo quando não há respostas no período (sem divisão por zero);
 * {@code destaqueForte}/{@code destaqueFraco} só entre módulos com ao menos
 * 1 resposta no período.
 */
public record RecapSemanalDto(LocalDate inicio, LocalDate fim, int respondidas, int acertos,
                              Integer percentualAcerto, List<PorModulo> porModulo,
                              Destaque destaqueForte, Destaque destaqueFraco,
                              Anterior anterior) {

    /** Módulo com ao menos 1 resposta no período. */
    public record PorModulo(String codigo, String titulo, int respondidas, int acertos,
                            Integer percentual) {
    }

    /** Destaque do período: o mais forte e o mais fraco. */
    public record Destaque(String codigo, String titulo, Integer percentual) {
    }

    /** Os 7 dias anteriores, para comparação. */
    public record Anterior(int respondidas, Integer percentualAcerto) {
    }
}
