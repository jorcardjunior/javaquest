package br.com.academiadosdevs.javaquest.regras;

import br.com.academiadosdevs.javaquest.dominio.TipoExercicio;
import tools.jackson.databind.JsonNode;

import java.util.List;

/**
 * Corrige a resposta segundo o tipo do exercício (doc 05, seção 6). Classe pura, sem Spring.
 *
 * <ul>
 *   <li>MULTIPLA_ESCOLHA, VERDADEIRO_FALSO, SAIDA_DO_CODIGO, LACUNA, ACHE_O_BUG
 *       e DIAGNOSTICO (EVOLUCAO-3 E3-5 — a causa do erro é a opção certa):
 *       certo quando {@code resposta.id == gabarito.respostaCorreta}.</li>
 *   <li>ORDENAR_LINHAS: certo quando {@code resposta.ordem} é igual a
 *       {@code gabarito.ordemCorreta} (igualdade exata da lista).</li>
 * </ul>
 */
public final class AvaliadorDeResposta {

    private AvaliadorDeResposta() {
    }

    /**
     * Valida a requisição e devolve se está correta.
     *
     * @param tipo       tipo do exercício
     * @param resposta   nó {@code {id?, ordem?}} vindo do cliente
     * @param dicasUsadas 0 a 3 (0 em boss)
     * @param boss       se o exercício é de boss
     * @param gabarito   nó do gabarito do exercício
     * @return true se a resposta está correta
     * @throws RespostaInvalidaException em qualquer violação de formato (HTTP 422)
     */
    public static boolean corrigir(TipoExercicio tipo, JsonNode resposta, int dicasUsadas,
                                  boolean boss, JsonNode gabarito) {
        validar(tipo, resposta, dicasUsadas, boss, gabarito);
        return estaCorreto(tipo, resposta, gabarito);
    }

    /** Só valida o formato da requisição (lança {@link RespostaInvalidaException}). */
    public static void validar(TipoExercicio tipo, JsonNode resposta, int dicasUsadas,
                              boolean boss, JsonNode gabarito) {
        if (tipo == null) {
            throw new RespostaInvalidaException("Tipo de exercicio desconhecido.");
        }
        if (resposta == null || !resposta.isObject()) {
            throw new RespostaInvalidaException("Informe a resposta do exercicio.");
        }
        if (gabarito == null || !gabarito.isObject()) {
            throw new RespostaInvalidaException("Exercicio sem gabarito.");
        }
        if (dicasUsadas < 0 || dicasUsadas > 3) {
            throw new RespostaInvalidaException("Dicas usadas devem ser de 0 a 3.");
        }
        if (boss && dicasUsadas > 0) {
            throw new RespostaInvalidaException("Exercicio de boss nao permite dicas.");
        }

        if (tipo == TipoExercicio.ORDENAR_LINHAS) {
            validarPermutacao(resposta, gabarito);
        } else {
            String id = resposta.path("id").asString(null);
            if (id == null || id.isBlank()) {
                throw new RespostaInvalidaException("Informe a opcao escolhida.");
            }
        }
    }

    private static void validarPermutacao(JsonNode resposta, JsonNode gabarito) {
        JsonNode ordem = resposta.get("ordem");
        JsonNode esperado = gabarito.get("ordemCorreta");
        if (ordem == null || !ordem.isArray()) {
            throw new RespostaInvalidaException("Informe a ordem das linhas.");
        }
        if (esperado == null || !esperado.isArray()) {
            throw new RespostaInvalidaException("Exercicio sem ordem correta.");
        }
        int total = esperado.size();
        if (ordem.size() != total) {
            throw new RespostaInvalidaException("A ordem deve ter " + total + " posicoes.");
        }
        boolean[] visto = new boolean[total];
        for (JsonNode item : ordem) {
            if (!item.isNumber()) {
                throw new RespostaInvalidaException("A ordem deve conter numeros de 0 a " + (total - 1) + ".");
            }
            int posicao = item.asInt();
            if (posicao < 0 || posicao >= total || visto[posicao]) {
                throw new RespostaInvalidaException(
                        "A ordem deve ser uma permutacao de 0 a " + (total - 1) + ".");
            }
            visto[posicao] = true;
        }
    }

    /** Comparação do resultado (só depois da validação). */
    private static boolean estaCorreto(TipoExercicio tipo, JsonNode resposta, JsonNode gabarito) {
        if (tipo == TipoExercicio.ORDENAR_LINHAS) {
            return mesmaOrdem(resposta.get("ordem"), gabarito.get("ordemCorreta"));
        }
        String certa = gabarito.path("respostaCorreta").asString(null);
        String escolhida = resposta.path("id").asString(null);
        return certa != null && certa.equals(escolhida);
    }

    private static boolean mesmaOrdem(JsonNode enviada, JsonNode esperado) {
        if (enviada == null || esperado == null || enviada.size() != esperado.size()) {
            return false;
        }
        for (int i = 0; i < esperado.size(); i++) {
            if (enviada.get(i).asInt() != esperado.get(i).asInt()) {
                return false;
            }
        }
        return true;
    }
}
