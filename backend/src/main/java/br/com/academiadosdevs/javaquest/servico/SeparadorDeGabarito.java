package br.com.academiadosdevs.javaquest.servico;

import br.com.academiadosdevs.javaquest.dominio.TipoExercicio;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

import java.util.List;

/**
 * Divide o JSON de um exercício em {@code publico} (pode ir para o frontend)
 * e {@code gabarito} (nunca vai antes da resposta do usuário).
 *
 * <p>Classe pura: não depende do Spring. Regra do doc 05, seção 3. Para o
 * tipo {@code CODIGO} (doc 03, seção 5), valida a estrutura e deriva a lista
 * pública de casos visíveis.</p>
 */
public final class SeparadorDeGabarito {

    /**
     * Campos que vão para as colunas da tabela {@code exercicio}.
     */
    public static final List<String> CAMPOS_DE_COLUNA = List.of(
            "codigo", "tipo", "dificuldade", "boss");

    /**
     * Campos que podem aparecer no JSON público servido ao frontend.
     * {@code casosVisiveis} (tipo CODIGO) é derivado em {@link #separar},
     * não é campo de origem.
     */
    public static final List<String> CAMPOS_PUBLICOS = List.of(
            "enunciado", "codigoFonte", "trecho", "linguagem", "opcoes",
            "linhas", "conceitos", "esqueleto", "etapas");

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
     * vai para o gabarito (nada se perde e nada vaza). Para CODIGO, valida a
     * estrutura e deriva {@code casosVisiveis} para o público (doc 05,
     * seção 3).
     *
     * @param exercicio nó JSON do exercício
     * @return os dois JSONs serializados
     * @throws IllegalArgumentException se o exercício não for um objeto ou se
     *                                  a estrutura de CODIGO for inválida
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

        if (TipoExercicio.CODIGO.name().equals(exercicio.path("tipo").asString(null))) {
            validarExercicioCodigo(exercicio);
            publico.set("casosVisiveis", derivarCasosVisiveis(exercicio.get("casos")));
        }

        String textoPublico = MAPPER.writeValueAsString(publico);
        String textoGabarito = MAPPER.writeValueAsString(gabarito);

        verificarVazamento(publico);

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

    /**
     * Garante que campos de gabarito não vazaram para o público. Verificação
     * estrutural (chaves a qualquer profundidade) — a única exceção são os
     * itens de {@code casosVisiveis} (tipo CODIGO), onde {@code entrada} e
     * {@code saidaEsperada} fazem parte do enunciado (doc 05, seção 3;
     * DECISOES EVOLUCAO-2 passo 2.2).
     */
    private static void verificarVazamento(JsonNode publico) {
        verificarNo(publico, false);
    }

    private static void verificarNo(JsonNode no, boolean dentroDeCasoVisivel) {
        if (no.isObject()) {
            for (String campo : no.propertyNames()) {
                boolean permitidoNoCaso = dentroDeCasoVisivel
                        && ("entrada".equals(campo) || "saidaEsperada".equals(campo));
                if (CAMPOS_PROIBIDOS_NO_PUBLICO.contains(campo) && !permitidoNoCaso) {
                    throw new IllegalStateException(
                            "Campo '" + campo + "' vazou para o conteudo publico");
                }
                verificarNo(no.get(campo),
                        dentroDeCasoVisivel || "casosVisiveis".equals(campo));
            }
        } else if (no.isArray()) {
            for (JsonNode item : no) {
                verificarNo(item, dentroDeCasoVisivel);
            }
        }
    }

    /**
     * Valida a estrutura de um exercício CODIGO (doc 03, seção 5): esqueleto,
     * solução de referência e casos bem-formados, com ao menos 1 visível (o
     * botão Executar precisa de alvo). A validação semântica (compilar e rodar
     * a referência contra os casos) é do validador de conteúdo (R15).
     */
    private static void validarExercicioCodigo(JsonNode exercicio) {
        // esqueleto é OPCIONAL (fading — EVOLUCAO-3 E3-4, doc 03 §5): ausente,
        // o editor abre vazio; presente, exige texto preenchido (limites de
        // linhas e recursos são verificados pelo validador de conteúdo, R15).
        if (exercicio.has("esqueleto")) {
            textoObrigatorio(exercicio, "esqueleto");
        }
        textoObrigatorio(exercicio, "solucaoReferencia");
        validarEtapas(exercicio);

        JsonNode casos = exercicio.get("casos");
        if (casos == null || !casos.isArray() || casos.size() == 0) {
            throw new IllegalArgumentException(
                    "Exercicio CODIGO precisa de 'casos' (lista nao vazia)");
        }
        boolean temVisivel = false;
        for (JsonNode caso : casos) {
            if (!caso.isObject()) {
                throw new IllegalArgumentException("Cada caso do CODIGO deve ser um objeto");
            }
            textoPresente(caso, "entrada");
            textoPresente(caso, "saidaEsperada");
            JsonNode visivel = caso.get("visivel");
            if (visivel == null || !visivel.isBoolean()) {
                throw new IllegalArgumentException(
                        "Cada caso do CODIGO precisa de 'visivel' (booleano)");
            }
            temVisivel = temVisivel || visivel.asBoolean();
        }
        if (!temVisivel) {
            throw new IllegalArgumentException(
                    "Exercicio CODIGO precisa de ao menos 1 caso visivel");
        }
    }

    /**
     * {@code etapas} — planejamento do algoritmo (EVOLUCAO-3 E3-4, doc 03 §5):
     * campo público opcional do CODIGO, 2 a 8 textos não vazios. Sem correção:
     * o plano do aluno vale em qualquer ordem (não há campo de gabarito).
     */
    private static void validarEtapas(JsonNode exercicio) {
        if (!exercicio.has("etapas")) {
            return;
        }
        JsonNode etapas = exercicio.get("etapas");
        if (etapas == null || !etapas.isArray() || etapas.size() < 2 || etapas.size() > 8) {
            throw new IllegalArgumentException(
                    "etapas do CODIGO deve ser uma lista de 2 a 8 itens");
        }
        for (JsonNode etapa : etapas) {
            if (!etapa.isTextual() || etapa.asString().isBlank()) {
                throw new IllegalArgumentException(
                        "etapas do CODIGO precisa de textos não vazios");
            }
        }
    }

    private static void textoObrigatorio(JsonNode no, String campo) {
        String valor = no.path(campo).asString(null);
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(
                    "Exercicio CODIGO precisa de '" + campo + "' preenchido");
        }
    }

    private static void textoPresente(JsonNode no, String campo) {
        JsonNode valor = no.get(campo);
        if (valor == null || !valor.isString()) {
            throw new IllegalArgumentException(
                    "Cada caso do CODIGO precisa de '" + campo + "' (texto; vazio vale)");
        }
    }

    /**
     * Deriva a lista pública de casos visíveis: mantém só {@code entrada} e
     * {@code saidaEsperada}, na ordem original, sem a chave {@code visivel}
     * (doc 05, seção 3). Campos extras de um caso ficam só no gabarito —
     * nada vaza, nada se perde.
     */
    private static ArrayNode derivarCasosVisiveis(JsonNode casos) {
        ArrayNode visiveis = MAPPER.createArrayNode();
        for (JsonNode caso : casos) {
            if (caso.path("visivel").asBoolean(false)) {
                ObjectNode item = MAPPER.createObjectNode();
                item.set("entrada", caso.get("entrada"));
                item.set("saidaEsperada", caso.get("saidaEsperada"));
                visiveis.add(item);
            }
        }
        return visiveis;
    }
}
