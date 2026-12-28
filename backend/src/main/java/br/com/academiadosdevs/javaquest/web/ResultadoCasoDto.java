package br.com.academiadosdevs.javaquest.web;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Resultado de um caso de execução (doc 05, seção 4).
 *
 * <p>Casos visíveis trazem entrada, saída esperada, saída do usuário, tempo e
 * memória; casos ocultos trazem só {@code numero}, {@code passou} e — quando
 * falham — {@code mensagem} (nunca entrada/saída; R9).</p>
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ResultadoCasoDto(int numero,
                               boolean passou,
                               String entrada,
                               String saidaEsperada,
                               String saidaUsuario,
                               Integer tempoMs,
                               Integer memoriaKb,
                               String mensagem) {
}
