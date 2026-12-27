package br.com.academiadosdevs.javaquest.servico;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

import java.util.List;

/**
 * Divide o JSON de um exercício em {@code publico} (pode ir para o frontend)
 * e {@code gabarito} (nunca vai antes da resposta do usuário).
 *
 * <p>Classe pura: não depende do Spring. Regra do doc 05, seção 3.</p>
 */
public final class SeparadorDeGabarito {

    /**
     * Campos que vão para as colunas da tabela {@code exercicio}.
     */
    public static final List<String> CAMPOS_DE_COLUNA = List.of(
            "codigo", "tipo", "dificuldade", "boss");

    /**
     * Campos que podem aparecer no JSON público servido ao frontend.
     */
    public static final List<String> CAMPOS_PUBLICOS = List.of(
            "enunciado", "codigoFonte", "trecho", "linguagem", "opcoes",
            "linhas", "conceitos");

    /**
     * Campos que jamais podem aparecer no JSON público.
     */
    public static final List<String> CAMPOS_PROIBIDOS_NO_PUBLICO = List.of(
            "respostaCorreta", "explicacao", "saidaEsperada", "codigoCorrigido",
            "ordemCorreta", "linhaDoBug", "dicas");

    /**
     * Campos que podem aparecer no JSON público de um cartão de teoria
     * (doc 05, seção 3). A resposta do cartão jamais entra aqui (R9).
     */
    public static final List<String> CAMPOS_PUBLICOS_DO_CARTAO = List.of(
            "codigo", "pergunta", "conceitos");

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private SeparadorDeGabarito() {
    }

    /**
     * Resultado da divisão: dois JSONs serializados.
     *
     * @param publico  JSON seguro para o frontend
     * @param gabarito JSON com a resposta, a explicação e as dicas
     */
    public record Separacao(String publico, String gabarito) {
    }

    /**
     * Separa o exercício. Tudo que não é campo de coluna nem campo público
     * vai para o gabarito (nada se perde e nada vaza).
     *
     * @param exercicio nó JSON do exercício
     * @return os dois JSONs serializados
     * @throws IllegalArgumentException se o exercício não for um objeto
     */
    public static Separacao separar(JsonNode exercicio) {
        if (exercicio == null || !exercicio.isObject()) {
            throw new IllegalArgumentException("Exercicio deve ser um objeto JSON");
        }

        ObjectNode publico = MAPPER.createObjectNode();
        ObjectNode gabarito = MAPPER.createObjectNode();

        for (String campo : exercicio.propertyNames()) {
            if (CAMPOS_DE_COLUNA.contains(campo)) {
                continue;
            }
            if (CAMPOS_PUBLICOS.contains(campo)) {
                publico.set(campo, exercicio.get(campo));
            } else {
                gabarito.set(campo, exercicio.get(campo));
            }
        }

        publico.put("dicasDisponiveis", contarDicas(exercicio));

        String textoPublico = MAPPER.writeValueAsString(publico);
        String textoGabarito = MAPPER.writeValueAsString(gabarito);

        verificarVazamento(textoPublico);

        return new Separacao(textoPublico, textoGabarito);
    }

    /**
     * Separa o cartão de teoria (doc 03, seção 9.2; doc 05, seção 3): código,
     * pergunta e conceitos vão para o público; a resposta jamais aparece antes
     * de o usuário responder (R9). Tudo que não é campo público vai para o
     * gabarito (nada se perde e nada vaza).
     *
     * @param cartao nó JSON do cartão
     * @return os dois JSONs serializados
     * @throws IllegalArgumentException se o cartão não for um objeto
     */
    public static Separacao separarCartao(JsonNode cartao) {
        if (cartao == null || !cartao.isObject()) {
            throw new IllegalArgumentException("Cartao deve ser um objeto JSON");
        }

        ObjectNode publico = MAPPER.createObjectNode();
        ObjectNode gabarito = MAPPER.createObjectNode();

        for (String campo : cartao.propertyNames()) {
            if (CAMPOS_PUBLICOS_DO_CARTAO.contains(campo)) {
                publico.set(campo, cartao.get(campo));
            } else {
                gabarito.set(campo, cartao.get(campo));
            }
        }

        String textoPublico = MAPPER.writeValueAsString(publico);
        String textoGabarito = MAPPER.writeValueAsString(gabarito);

        if (publico.has("resposta")) {
            throw new IllegalStateException("Campo 'resposta' vazou para o conteudo publico");
        }

        return new Separacao(textoPublico, textoGabarito);
    }

    private static int contarDicas(JsonNode exercicio) {
        if (!exercicio.has("dicas") || !exercicio.get("dicas").isArray()) {
            return 0;
        }
        return exercicio.get("dicas").size();
    }

    private static void verificarVazamento(String textoPublico) {
        for (String proibido : CAMPOS_PROIBIDOS_NO_PUBLICO) {
            if (textoPublico.contains("\"" + proibido + "\"")) {
                throw new IllegalStateException(
                        "Campo '" + proibido + "' vazou para o conteudo publico");
            }
        }
    }
}
