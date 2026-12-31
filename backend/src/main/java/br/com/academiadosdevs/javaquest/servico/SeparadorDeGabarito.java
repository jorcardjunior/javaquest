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
 * <p>Classe pura: não depende do Spring. Regra do doc 05, seção 3. Para os
 * tipos com código (doc 03, seção 5), valida a estrutura e deriva a lista
 * pública de casos visíveis: {@code CODIGO} e {@code CORRIJA} (EVOLUCAO-3
 * E3-5); {@code DIAGNOSTICO} exige a pilha de execução (campo público).</p>
 */
public final class SeparadorDeGabarito {

    /**
     * Campos que vão para as colunas da tabela {@code exercicio}.
     */
    public static final List<String> CAMPOS_DE_COLUNA = List.of(
            "codigo", "tipo", "dificuldade", "boss");

    /**
     * Campos que podem aparecer no JSON público servido ao frontend.
     * {@code casosVisiveis} (tipos CODIGO/CORRIJA) é derivado em {@link #separar},
     * não é campo de origem. {@code pilha} (tipo DIAGNOSTICO — EVOLUCAO-3 E3-5)
     * é a pilha de execução real, exibida junto do código com bug.
     * {@code rastreio} (tipo SAIDA_DO_CODIGO — EVOLUCAO-3 E3-6) é o traço
     * passo a passo, apoio de aprendizado sem correção.
     */
    public static final List<String> CAMPOS_PUBLICOS = List.of(
            "enunciado", "codigoFonte", "trecho", "linguagem", "opcoes",
            "linhas", "conceitos", "esqueleto", "etapas", "pilha", "rastreio");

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
     * vai para o gabarito (nada se perde e nada vaza). Para CODIGO e CORRIJA,
     * valida a estrutura e deriva {@code casosVisiveis} para o público (doc
     * 05, seção 3); para DIAGNOSTICO, exige a pilha de execução (E3-5); o
     * {@code rastreio} presente tem a estrutura validada (E3-6).
     *
     * @param exercicio nó JSON do exercício
     * @return os dois JSONs serializados
     * @throws IllegalArgumentException se o exercício não for um objeto ou se
     *                                  a estrutura do tipo for inválida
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

        String tipo = exercicio.path("tipo").asString(null);
        if (TipoExercicio.CODIGO.name().equals(tipo) || TipoExercicio.CORRIJA.name().equals(tipo)) {
            validarExercicioComCasos(exercicio, tipo);
            publico.set("casosVisiveis", derivarCasosVisiveis(exercicio.get("casos")));
        }
        if (TipoExercicio.DIAGNOSTICO.name().equals(tipo)) {
            validarExercicioDiagnostico(exercicio);
        }
        if (exercicio.has("rastreio")) {
            validarRastreio(exercicio);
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
     * estrutural (chaves a qualquer profundidade) — as exceções são os
     * itens de {@code casosVisiveis} (tipo CODIGO), onde {@code entrada} e
     * {@code saidaEsperada} fazem parte do enunciado (doc 05, seção 3;
     * DECISOES EVOLUCAO-2 passo 2.2), e o conteúdo de {@code rastreio}
     * (EVOLUCAO-3 E3-6), cuja estrutura — chaves exatas por passo — já foi
     * conferida em {@link #validarRastreio}; o {@code explicacao} do passo é
     * narração pública, não o gabarito do exercício.
     */
    private static void verificarVazamento(JsonNode publico) {
        verificarNo(publico, false);
    }

    private static void verificarNo(JsonNode no, boolean dentroDeCasoVisivel) {
        if (no.isObject()) {
            for (String campo : no.propertyNames()) {
                if ("rastreio".equals(campo)) {
                    continue; // estrutura conferida em validarRastreio (E3-6)
                }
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
     * Valida a estrutura dos exercícios com código (doc 03, seção 5): CODIGO
     * (esqueleto opcional, etapas, solução de referência, casos) e CORRIJA
     * (ponto de partida do editor é o {@code codigoFonte} COM BUG, sem
     * esqueleto/etapas — EVOLUCAO-3 E3-5). Casos bem-formados, com ao menos
     * 1 visível (o botão Executar precisa de alvo). A validação semântica
     * (compilar e rodar contra os casos) é do validador de conteúdo (R15).
     */
    private static void validarExercicioComCasos(JsonNode exercicio, String tipo) {
        if (TipoExercicio.CORRIJA.name().equals(tipo)) {
            // No CORRIJA o editor abre preenchido com o código com defeito:
            // sem codigoFonte não há ponto de partida (doc 05, §4.1).
            textoObrigatorio(exercicio, "codigoFonte", tipo);
        } else {
            // esqueleto é OPCIONAL (fading — EVOLUCAO-3 E3-4, doc 03 §5):
            // ausente, o editor abre vazio; presente, exige texto preenchido
            // (limites de linhas e recursos são verificados pelo validador
            // de conteúdo, R15).
            if (exercicio.has("esqueleto")) {
                textoObrigatorio(exercicio, "esqueleto", tipo);
            }
            validarEtapas(exercicio, tipo);
        }
        textoObrigatorio(exercicio, "solucaoReferencia", tipo);
        validarCasos(exercicio, tipo);
    }

    /**
     * Valida a estrutura de um exercício DIAGNOSTICO (doc 03, seção 5 —
     * EVOLUCAO-3 E3-5): a pilha de execução real é campo público e obrigatória
     * (é o enunciado). A conferência semântica (a pilha bate com a execução
     * do código com bug) é do validador de conteúdo (R15).
     */
    private static void validarExercicioDiagnostico(JsonNode exercicio) {
        textoObrigatorio(exercicio, "pilha", TipoExercicio.DIAGNOSTICO.name());
    }

    private static void validarCasos(JsonNode exercicio, String tipo) {
        JsonNode casos = exercicio.get("casos");
        if (casos == null || !casos.isArray() || casos.size() == 0) {
            throw new IllegalArgumentException(
                    "Exercicio " + tipo + " precisa de 'casos' (lista nao vazia)");
        }
        boolean temVisivel = false;
        for (JsonNode caso : casos) {
            if (!caso.isObject()) {
                throw new IllegalArgumentException("Cada caso do " + tipo + " deve ser um objeto");
            }
            textoPresente(caso, "entrada", tipo);
            textoPresente(caso, "saidaEsperada", tipo);
            JsonNode visivel = caso.get("visivel");
            if (visivel == null || !visivel.isBoolean()) {
                throw new IllegalArgumentException(
                        "Cada caso do " + tipo + " precisa de 'visivel' (booleano)");
            }
            temVisivel = temVisivel || visivel.asBoolean();
        }
        if (!temVisivel) {
            throw new IllegalArgumentException(
                    "Exercicio " + tipo + " precisa de ao menos 1 caso visivel");
        }
    }

    /**
     * {@code etapas} — planejamento do algoritmo (EVOLUCAO-3 E3-4, doc 03 §5):
     * campo público opcional do CODIGO, 2 a 8 textos não vazios. Sem correção:
     * o plano do aluno vale em qualquer ordem (não há campo de gabarito).
     * Só no CODIGO: o CORRIJA parte do código com defeito, não de planejamento.
     */
    private static void validarEtapas(JsonNode exercicio, String tipo) {
        if (!exercicio.has("etapas")) {
            return;
        }
        JsonNode etapas = exercicio.get("etapas");
        if (etapas == null || !etapas.isArray() || etapas.size() < 2 || etapas.size() > 8) {
            throw new IllegalArgumentException(
                    "etapas do " + tipo + " deve ser uma lista de 2 a 8 itens");
        }
        for (JsonNode etapa : etapas) {
            if (!etapa.isTextual() || etapa.asString().isBlank()) {
                throw new IllegalArgumentException(
                        "etapas do " + tipo + " precisa de textos não vazios");
            }
        }
    }

    /**
     * {@code rastreio} — traço passo a passo (EVOLUCAO-3 E3-6, doc 03 §5):
     * campo público opcional de SAIDA_DO_CODIGO, 2 a 40 passos em ordem
     * cronológica, cada um {@code {linha, explicacao, estado, saidaAcumulada}}.
     * Sem correção (igual {@code etapas}): aqui vale só a estrutura — a
     * semântica (a última {@code saidaAcumulada} bater com a execução real) é
     * do validador de conteúdo (R15).
     */
    private static void validarRastreio(JsonNode exercicio) {
        JsonNode rastreio = exercicio.get("rastreio");
        if (rastreio == null || !rastreio.isArray() || rastreio.size() < 2 || rastreio.size() > 40) {
            throw new IllegalArgumentException(
                    "rastreio deve ser uma lista de 2 a 40 passos");
        }
        for (JsonNode passo : rastreio) {
            if (!passo.isObject()) {
                throw new IllegalArgumentException("Cada passo do rastreio deve ser um objeto");
            }
            // Chaves exatas: o guard de vazamento pula a recursão dentro do
            // rastreio (o "explicacao" do passo é narração pública, não
            // gabarito), então a estrutura tem de garantir que nada proibido
            // entra por aqui.
            for (String chave : passo.propertyNames()) {
                if (!List.of("linha", "explicacao", "estado", "saidaAcumulada").contains(chave)) {
                    throw new IllegalArgumentException(
                            "Campo inesperado no passo do rastreio: " + chave);
                }
            }
            JsonNode linha = passo.get("linha");
            if (linha == null || !linha.isNumber() || linha.asInt() < 1) {
                throw new IllegalArgumentException(
                        "Cada passo do rastreio precisa de 'linha' (inteiro >= 1)");
            }
            String explicacao = passo.path("explicacao").asString(null);
            if (explicacao == null || explicacao.isBlank()) {
                throw new IllegalArgumentException(
                        "Cada passo do rastreio precisa de 'explicacao' preenchida");
            }
            JsonNode acumulada = passo.get("saidaAcumulada");
            if (acumulada == null || !acumulada.isTextual()) {
                throw new IllegalArgumentException(
                        "Cada passo do rastreio precisa de 'saidaAcumulada' (texto; vazio vale)");
            }
            JsonNode estado = passo.get("estado");
            if (estado == null || !estado.isArray()) {
                throw new IllegalArgumentException(
                        "Cada passo do rastreio precisa de 'estado' (lista de variavel/valor)");
            }
            for (JsonNode item : estado) {
                if (!item.isObject()) {
                    throw new IllegalArgumentException(
                            "Cada item de estado do rastreio precisa de {variavel, valor} texto");
                }
                for (String chave : item.propertyNames()) {
                    if (!List.of("variavel", "valor").contains(chave)) {
                        throw new IllegalArgumentException(
                                "Campo inesperado no item de estado do rastreio: " + chave);
                    }
                }
                if (!item.path("variavel").isTextual()
                        || item.path("variavel").asString().isBlank()
                        || !item.path("valor").isTextual()) {
                    throw new IllegalArgumentException(
                            "Cada item de estado do rastreio precisa de {variavel, valor} texto");
                }
            }
        }
    }

    private static void textoObrigatorio(JsonNode no, String campo, String tipo) {
        String valor = no.path(campo).asString(null);
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(
                    "Exercicio " + tipo + " precisa de '" + campo + "' preenchido");
        }
    }

    private static void textoPresente(JsonNode no, String campo, String tipo) {
        JsonNode valor = no.get(campo);
        if (valor == null || !valor.isString()) {
            throw new IllegalArgumentException(
                    "Cada caso do " + tipo + " precisa de '" + campo + "' (texto; vazio vale)");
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
