package br.com.academiadosdevs.javaquest.servico;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SeparadorDeGabaritoTest {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private ObjectNode exercicio(String json) {
        JsonNode no = MAPPER.readTree(json);
        assertTrue(no.isObject(), "fixture deve ser um objeto JSON");
        return (ObjectNode) no;
    }

    private JsonNode publico(SeparadorDeGabarito.Separacao separacao) {
        return MAPPER.readTree(separacao.publico());
    }

    private JsonNode gabarito(SeparadorDeGabarito.Separacao separacao) {
        return MAPPER.readTree(separacao.gabarito());
    }

    private void assertSemCamposProibidos(String publico) {
        for (String proibido : SeparadorDeGabarito.CAMPOS_PROIBIDOS_NO_PUBLICO) {
            assertFalse(publico.contains("\"" + proibido + "\""),
                    "campo proibido '" + proibido + "' apareceu no publico: " + publico);
        }
    }

    @Test
    void multiplaEscolhaMandaRespostaParaOGabarito() {
        String json = """
                {"codigo":"N1-M01-001","tipo":"MULTIPLA_ESCOLHA","dificuldade":1,
                 "enunciado":"Qual tipo guarda 19.90?","conceitos":["double"],
                 "opcoes":[{"id":"A","texto":"int"},{"id":"B","texto":"double"}],
                 "respostaCorreta":"B","dicas":["d1","d2","d3"],
                 "explicacao":"double guarda casas decimais.","erroComum":"Escolher int."}
                """;

        SeparadorDeGabarito.Separacao s = SeparadorDeGabarito.separar(exercicio(json));
        JsonNode publico = publico(s);
        JsonNode gabarito = gabarito(s);

        assertEquals("Qual tipo guarda 19.90?", publico.get("enunciado").asString());
        assertEquals(2, publico.get("opcoes").size());
        assertEquals(3, publico.get("dicasDisponiveis").asInt());
        assertEquals("B", gabarito.get("respostaCorreta").asString());
        assertEquals("double guarda casas decimais.", gabarito.get("explicacao").asString());
        assertEquals(3, gabarito.get("dicas").size());
        assertEquals("Escolher int.", gabarito.get("erroComum").asString());
        assertNull(publico.get("respostaCorreta"));
        assertSemCamposProibidos(s.publico());
    }

    @Test
    void verdadeiroFalsoMandaDeveCompilarParaOGabarito() {
        String json = """
                {"codigo":"N1-M01-002","tipo":"VERDADEIRO_FALSO","dificuldade":2,
                 "enunciado":"O codigo abaixo compila.","codigoFonte":"int x = 3.5;",
                 "deveCompilar":false,"opcoes":[{"id":"V","texto":"Verdadeiro"},{"id":"F","texto":"Falso"}],
                 "respostaCorreta":"F","dicas":["d1"],
                 "explicacao":"double em int exige cast."}
                """;

        SeparadorDeGabarito.Separacao s = SeparadorDeGabarito.separar(exercicio(json));
        JsonNode publico = publico(s);
        JsonNode gabarito = gabarito(s);

        assertEquals("int x = 3.5;", publico.get("codigoFonte").asString());
        assertEquals(false, gabarito.get("deveCompilar").asBoolean());
        assertEquals("F", gabarito.get("respostaCorreta").asString());
        assertEquals(1, publico.get("dicasDisponiveis").asInt());
        assertSemCamposProibidos(s.publico());
    }

    @Test
    void saidaDoCodigoMandaSaidaEsperadaParaOGabarito() {
        String json = """
                {"codigo":"N1-M02-001","tipo":"SAIDA_DO_CODIGO","dificuldade":1,
                 "enunciado":"Qual a saida?","codigoFonte":"System.out.println(7/2);",
                 "opcoes":[{"id":"A","texto":"3"},{"id":"B","texto":"3.5"}],
                 "respostaCorreta":"A","saidaEsperada":"3","dicas":["d1"],
                 "explicacao":"Divisao inteira."}
                """;

        SeparadorDeGabarito.Separacao s = SeparadorDeGabarito.separar(exercicio(json));
        JsonNode publico = publico(s);
        JsonNode gabarito = gabarito(s);

        assertEquals("System.out.println(7/2);", publico.get("codigoFonte").asString());
        assertEquals("3", gabarito.get("saidaEsperada").asString());
        assertEquals("A", gabarito.get("respostaCorreta").asString());
        assertNull(publico.get("saidaEsperada"));
        assertSemCamposProibidos(s.publico());
    }

    @Test
    void lacunaMandaRespostaEDicasParaOGabarito() {
        String json = """
                {"codigo":"N1-M04-002","tipo":"LACUNA","dificuldade":2,
                 "enunciado":"Complete a lacuna.","codigoFonte":"for (int i = 0; i < n; i++) {}",
                 "opcoes":[{"id":"A","texto":"<="},{"id":"B","texto":"<"}],
                 "respostaCorreta":"B","dicas":["d1","d2"],
                 "explicacao":"O laço vai ate n-1.","erroComum":"Usar <=."}
                """;

        SeparadorDeGabarito.Separacao s = SeparadorDeGabarito.separar(exercicio(json));
        JsonNode publico = publico(s);
        JsonNode gabarito = gabarito(s);

        assertEquals(2, publico.get("opcoes").size());
        assertEquals(2, publico.get("dicasDisponiveis").asInt());
        assertEquals("B", gabarito.get("respostaCorreta").asString());
        assertEquals(2, gabarito.get("dicas").size());
        assertSemCamposProibidos(s.publico());
    }

    @Test
    void acheOBugMandaCodigoCorrigidoELinhaDoBugParaOGabarito() {
        String json = """
                {"codigo":"N1-M03-001","tipo":"ACHE_O_BUG","dificuldade":3,
                 "enunciado":"Encontre o bug.","codigoFonte":"if (x = 1) {}",
                 "codigoCorrigido":"if (x == 1) {}","linhaDoBug":"1",
                 "opcoes":[{"id":"A","texto":"Linha 1"},{"id":"B","texto":"Linha 2"}],
                 "respostaCorreta":"A","saidaEsperada":"","dicas":["d1"],
                 "explicacao":"Atribuicao em vez de comparacao.","erroComum":"Confundir = com =="}
                """;

        SeparadorDeGabarito.Separacao s = SeparadorDeGabarito.separar(exercicio(json));
        JsonNode publico = publico(s);
        JsonNode gabarito = gabarito(s);

        assertEquals("if (x = 1) {}", publico.get("codigoFonte").asString());
        assertEquals("if (x == 1) {}", gabarito.get("codigoCorrigido").asString());
        assertEquals("1", gabarito.get("linhaDoBug").asString());
        assertNull(publico.get("codigoCorrigido"));
        assertNull(publico.get("linhaDoBug"));
        assertSemCamposProibidos(s.publico());
    }

    @Test
    void ordenarLinhasMandaLinhasNoPublicoEOrdemCorretaNoGabarito() {
        String json = """
                {"codigo":"N1-M04-003","tipo":"ORDENAR_LINHAS","dificuldade":3,
                 "enunciado":"Ordene as linhas.","codigoFonte":"// codigo",
                 "linhas":["b","a","c"],"ordemCorreta":["2","1","3"],
                 "saidaEsperada":"a b c","dicas":["d1"],
                 "explicacao":"Ordem alfabetica."}
                """;

        SeparadorDeGabarito.Separacao s = SeparadorDeGabarito.separar(exercicio(json));
        JsonNode publico = publico(s);
        JsonNode gabarito = gabarito(s);

        assertEquals(3, publico.get("linhas").size());
        assertEquals("b", publico.get("linhas").get(0).asString());
        assertEquals(3, gabarito.get("ordemCorreta").size());
        assertEquals("2", gabarito.get("ordemCorreta").get(0).asString());
        assertNull(publico.get("ordemCorreta"));
        assertSemCamposProibidos(s.publico());
    }

    @Test
    void nenhumDosSeisTiposVazaCamposProibidos() {
        String[] fixtures = {
                """
                {"codigo":"X-001","tipo":"MULTIPLA_ESCOLHA","dificuldade":1,"enunciado":"e?",
                 "opcoes":[{"id":"A","texto":"a"}],"respostaCorreta":"A","dicas":["d1"],
                 "explicacao":"ok","erroComum":"erro"}
                """,
                """
                {"codigo":"X-002","tipo":"VERDADEIRO_FALSO","dificuldade":1,"enunciado":"e?",
                 "codigoFonte":"int x = 0;","deveCompilar":true,
                 "opcoes":[{"id":"V","texto":"V"}],"respostaCorreta":"V","dicas":["d1"],
                 "explicacao":"ok"}
                """,
                """
                {"codigo":"X-003","tipo":"SAIDA_DO_CODIGO","dificuldade":1,"enunciado":"e?",
                 "codigoFonte":"System.out.println(1);","opcoes":[{"id":"A","texto":"1"}],
                 "respostaCorreta":"A","saidaEsperada":"1","dicas":["d1"],"explicacao":"ok"}
                """,
                """
                {"codigo":"X-004","tipo":"LACUNA","dificuldade":1,"enunciado":"e?",
                 "codigoFonte":"int i = 0;","opcoes":[{"id":"A","texto":"a"}],
                 "respostaCorreta":"A","dicas":["d1"],"explicacao":"ok"}
                """,
                """
                {"codigo":"X-005","tipo":"ACHE_O_BUG","dificuldade":1,"enunciado":"e?",
                 "codigoFonte":"if (a = 1) {}","codigoCorrigido":"if (a == 1) {}",
                 "linhaDoBug":"1","opcoes":[{"id":"A","texto":"L1"}],"respostaCorreta":"A",
                 "saidaEsperada":"","dicas":["d1"],"explicacao":"ok"}
                """,
                """
                {"codigo":"X-006","tipo":"ORDENAR_LINHAS","dificuldade":1,"enunciado":"e?",
                 "linhas":["a","b"],"ordemCorreta":["1","2"],"saidaEsperada":"a b",
                 "dicas":["d1"],"explicacao":"ok"}
                """};

        for (String json : fixtures) {
            SeparadorDeGabarito.Separacao s = SeparadorDeGabarito.separar(exercicio(json));
            assertSemCamposProibidos(s.publico());
        }
    }

    @Test
    void camposDeColunaNaoAparecemEmNenhumLado() {
        String json = """
                {"codigo":"N1-M01-001","tipo":"MULTIPLA_ESCOLHA","dificuldade":1,"boss":false,
                 "enunciado":"e?","opcoes":[{"id":"A","texto":"a"}],
                 "respostaCorreta":"A","dicas":[],"explicacao":"ok"}
                """;

        SeparadorDeGabarito.Separacao s = SeparadorDeGabarito.separar(exercicio(json));
        for (String coluna : SeparadorDeGabarito.CAMPOS_DE_COLUNA) {
            assertFalse(s.publico().contains("\"" + coluna + "\""),
                    "coluna '" + coluna + "' nao deveria estar no publico");
            assertFalse(s.gabarito().contains("\"" + coluna + "\""),
                    "coluna '" + coluna + "' nao deveria estar no gabarito");
        }
    }

    @Test
    void campoDesconhecidoVaiParaOGabarito() {
        String json = """
                {"codigo":"X-001","tipo":"MULTIPLA_ESCOLHA","dificuldade":1,"enunciado":"e?",
                 "respostaCorreta":"A","campoFuturo":"valor-secreto"}
                """;

        SeparadorDeGabarito.Separacao s = SeparadorDeGabarito.separar(exercicio(json));
        assertFalse(s.publico().contains("valor-secreto"));
        assertTrue(s.gabarito().contains("valor-secreto"));
        assertSemCamposProibidos(s.publico());
    }

    @Test
    void semDicasZeraDicasDisponiveis() {
        String json = """
                {"codigo":"X-001","tipo":"MULTIPLA_ESCOLHA","dificuldade":1,
                 "enunciado":"e?","respostaCorreta":"A"}
                """;

        SeparadorDeGabarito.Separacao s = SeparadorDeGabarito.separar(exercicio(json));
        assertEquals(0, publico(s).get("dicasDisponiveis").asInt());
    }

    @Test
    void entradaNulaOuNaoObjetoERejeitada() {
        assertThrows(IllegalArgumentException.class, () -> SeparadorDeGabarito.separar(null));
        assertThrows(IllegalArgumentException.class,
                () -> SeparadorDeGabarito.separar(MAPPER.readTree("[1,2]")));
        assertThrows(IllegalArgumentException.class,
                () -> SeparadorDeGabarito.separar(MAPPER.readTree("\"texto\"")));
    }

    @Test
    void cartaoMandaRespostaParaOGabaritoEPerguntaParaOPublico() {
        String json = """
                {"codigo":"N1-M01-C01","pergunta":"O que é uma variável?","resposta":"Um nome para um valor.",
                 "conceitos":["variável"]}
                """;

        SeparadorDeGabarito.Separacao s = SeparadorDeGabarito.separarCartao(exercicio(json));

        assertEquals("N1-M01-C01", publico(s).get("codigo").asString());
        assertEquals("O que é uma variável?", publico(s).get("pergunta").asString());
        assertEquals(1, publico(s).get("conceitos").size());
        assertNull(publico(s).get("resposta"));
        assertEquals("Um nome para um valor.", gabarito(s).get("resposta").asString());
    }

    @Test
    void cartaoComCampoDesconhecidoMandaParaOGabarito() {
        String json = """
                {"codigo":"N1-M01-C02","pergunta":"Pergunta?","resposta":"Resposta qualquer.",
                 "conceitos":["a"],"campoFuturo":"valor-secreto"}
                """;

        SeparadorDeGabarito.Separacao s = SeparadorDeGabarito.separarCartao(exercicio(json));

        assertFalse(s.publico().contains("valor-secreto"));
        assertTrue(s.gabarito().contains("valor-secreto"));
    }

    @Test
    void cartaoNuloOuNaoObjetoERejeitado() {
        assertThrows(IllegalArgumentException.class, () -> SeparadorDeGabarito.separarCartao(null));
        assertThrows(IllegalArgumentException.class,
                () -> SeparadorDeGabarito.separarCartao(MAPPER.readTree("[1,2]")));
    }

    private static final String CODIGO_BASE = """
            {"codigo":"N1-M04-010","tipo":"CODIGO","dificuldade":3,
             "enunciado":"Leia dois numeros e imprima a soma.",
             "esqueleto":"public class Main { public static void main(String[] args) { } }",
             "casos":[
               {"entrada":"3 5","saidaEsperada":"8","visivel":true},
               {"entrada":"-2 2","saidaEsperada":"0","visivel":false},
               {"entrada":"7 1","saidaEsperada":"8","visivel":true}
             ],
             "solucaoReferencia":"public class Main { /* solucao de referencia */ }",
             "dicas":["d1","d2","d3"],
             "explicacao":"O Scanner le os dois numeros e a soma vai para o println."}
            """;

    @Test
    void codigoDerivaEsqueletoECasosVisiveisParaOPublico() {
        SeparadorDeGabarito.Separacao s = SeparadorDeGabarito.separar(exercicio(CODIGO_BASE));
        JsonNode publico = publico(s);
        JsonNode gabarito = gabarito(s);

        assertTrue(publico.get("esqueleto").asString().contains("class Main"));
        assertEquals(3, publico.get("dicasDisponiveis").asInt());

        JsonNode visiveis = publico.get("casosVisiveis");
        assertTrue(visiveis.isArray());
        assertEquals(2, visiveis.size(), "somente os casos visiveis, na ordem original");
        assertEquals("3 5", visiveis.get(0).get("entrada").asString());
        assertEquals("8", visiveis.get(0).get("saidaEsperada").asString());
        assertEquals("7 1", visiveis.get(1).get("entrada").asString());
        assertFalse(visiveis.get(0).has("visivel"), "derivado sem a chave visivel");

        assertEquals(3, gabarito.get("casos").size(), "o gabarito recebe todos os casos");
        assertFalse(gabarito.get("casos").get(1).get("visivel").asBoolean());
        assertTrue(gabarito.get("solucaoReferencia").asString().contains("class Main"));
        assertNull(publico.get("solucaoReferencia"));
        assertNull(publico.get("casos"));
    }

    @Test
    void codigoNaoVazaCasoOcultoNemSolucaoReferencia() {
        String json = """
                {"codigo":"N1-M04-011","tipo":"CODIGO","dificuldade":2,
                 "enunciado":"e?","esqueleto":"class Main",
                 "casos":[{"entrada":"ENTRADA-OCULTA-XYZ","saidaEsperada":"SAIDA-OCULTA-XYZ","visivel":false},
                          {"entrada":"1","saidaEsperada":"1","visivel":true}],
                 "solucaoReferencia":"SOLUCAO-SECRETA-XYZ",
                 "dicas":["d"],"explicacao":"EXPLICACAO-XYZ"}
                """;
        SeparadorDeGabarito.Separacao s = SeparadorDeGabarito.separar(exercicio(json));

        assertFalse(s.publico().contains("ENTRADA-OCULTA-XYZ"), "caso oculto vazou");
        assertFalse(s.publico().contains("SAIDA-OCULTA-XYZ"), "caso oculto vazou");
        assertFalse(s.publico().contains("SOLUCAO-SECRETA-XYZ"), "solucao vazou");
        assertFalse(s.publico().contains("\"solucaoReferencia\""));
        assertFalse(s.publico().contains("\"visivel\""));
        assertFalse(s.publico().contains("\"explicacao\""));
        assertFalse(s.publico().contains("\"dicas\""));
        assertTrue(s.gabarito().contains("ENTRADA-OCULTA-XYZ"), "gabarito preserva o oculto");
        assertTrue(s.gabarito().contains("SOLUCAO-SECRETA-XYZ"));
    }

    @Test
    void codigoMalFormadoERejeitado() {
        // X-C1 (CODIGO sem esqueleto) saiu desta lista: desde o E3-4 o
        // esqueleto é OPCIONAL (fading — DECISOES 2026-12-31); o caso virou
        // "esqueleto presente, mas vazio", que continua inválido.
        String[] invalidas = {
                """
                {"codigo":"X-C1","tipo":"CODIGO","dificuldade":2,"enunciado":"e?","esqueleto":"  ",
                 "casos":[{"entrada":"1","saidaEsperada":"1","visivel":true}],
                 "solucaoReferencia":"s","dicas":[],"explicacao":"ok"}
                """,
                """
                {"codigo":"X-C2","tipo":"CODIGO","dificuldade":2,"enunciado":"e?","esqueleto":"s",
                 "solucaoReferencia":"s","dicas":[],"explicacao":"ok"}
                """,
                """
                {"codigo":"X-C3","tipo":"CODIGO","dificuldade":2,"enunciado":"e?","esqueleto":"s",
                 "casos":[],"solucaoReferencia":"s","dicas":[],"explicacao":"ok"}
                """,
                """
                {"codigo":"X-C4","tipo":"CODIGO","dificuldade":2,"enunciado":"e?","esqueleto":"s",
                 "casos":[{"entrada":"1","saidaEsperada":"1"}],"solucaoReferencia":"s",
                 "dicas":[],"explicacao":"ok"}
                """,
                """
                {"codigo":"X-C5","tipo":"CODIGO","dificuldade":2,"enunciado":"e?","esqueleto":"s",
                 "casos":[{"entrada":"1","saidaEsperada":"1","visivel":"sim"}],
                 "solucaoReferencia":"s","dicas":[],"explicacao":"ok"}
                """,
                """
                {"codigo":"X-C6","tipo":"CODIGO","dificuldade":2,"enunciado":"e?","esqueleto":"s",
                 "casos":[{"entrada":123,"saidaEsperada":"1","visivel":true}],
                 "solucaoReferencia":"s","dicas":[],"explicacao":"ok"}
                """,
                """
                {"codigo":"X-C7","tipo":"CODIGO","dificuldade":2,"enunciado":"e?","esqueleto":"s",
                 "casos":[{"entrada":"1","saidaEsperada":"1","visivel":false}],
                 "solucaoReferencia":"s","dicas":[],"explicacao":"ok"}
                """,
                """
                {"codigo":"X-C8","tipo":"CODIGO","dificuldade":2,"enunciado":"e?","esqueleto":"s",
                 "casos":[{"entrada":"1","saidaEsperada":"1","visivel":true}],
                 "dicas":[],"explicacao":"ok"}
                """};

        for (String json : invalidas) {
            assertThrows(IllegalArgumentException.class,
                    () -> SeparadorDeGabarito.separar(exercicio(json)),
                    "deveria rejeitar: " + json);
        }
    }

    @Test
    void codigoSemEsqueletoEAceitoESemChaveNoPublico() {
        // Fading (EVOLUCAO-3 E3-4): problema real sem esqueleto — a chave nem
        // aparece no público; os casos visíveis continuam derivados.
        String json = """
                {"codigo":"N1-M03-017","tipo":"CODIGO","dificuldade":2,
                 "enunciado":"e?","casos":[{"entrada":"1","saidaEsperada":"1","visivel":true}],
                 "solucaoReferencia":"class Main","dicas":[],"explicacao":"ok"}
                """;
        SeparadorDeGabarito.Separacao s = SeparadorDeGabarito.separar(exercicio(json));
        JsonNode publico = publico(s);

        assertFalse(publico.has("esqueleto"), "sem esqueleto, a chave nem aparece no público");
        assertEquals(1, publico.get("casosVisiveis").size());
    }

    @Test
    void etapasVaoParaOPublicoESoNoPublico() {
        String json = """
                {"codigo":"N1-M04-019","tipo":"CODIGO","dificuldade":2,
                 "enunciado":"e?","esqueleto":"class Main",
                 "etapas":["ler as notas","somar","imprimir a média"],
                 "casos":[{"entrada":"1","saidaEsperada":"1","visivel":true}],
                 "solucaoReferencia":"class Main","dicas":[],"explicacao":"ok"}
                """;
        SeparadorDeGabarito.Separacao s = SeparadorDeGabarito.separar(exercicio(json));

        JsonNode publico = publico(s);
        assertTrue(publico.get("etapas").isArray());
        assertEquals(3, publico.get("etapas").size());
        assertEquals("somar", publico.get("etapas").get(1).asString());
        assertFalse(gabarito(s).has("etapas"), "etapas não é gabarito (planejamento sem correção)");
    }

    @Test
    void etapasMalFormadasSaoRejeitadas() {
        String[] invalidas = {
                """
                {"codigo":"X-E1","tipo":"CODIGO","dificuldade":2,"enunciado":"e?",
                 "etapas":["só uma etapa"],"casos":[{"entrada":"1","saidaEsperada":"1","visivel":true}],
                 "solucaoReferencia":"s","dicas":[],"explicacao":"ok"}
                """,
                """
                {"codigo":"X-E2","tipo":"CODIGO","dificuldade":2,"enunciado":"e?",
                 "etapas":["ler","  ","imprimir"],"casos":[{"entrada":"1","saidaEsperada":"1","visivel":true}],
                 "solucaoReferencia":"s","dicas":[],"explicacao":"ok"}
                """,
                """
                {"codigo":"X-E3","tipo":"CODIGO","dificuldade":2,"enunciado":"e?",
                 "etapas":"ler, decidir, imprimir","casos":[{"entrada":"1","saidaEsperada":"1","visivel":true}],
                 "solucaoReferencia":"s","dicas":[],"explicacao":"ok"}
                """};

        for (String json : invalidas) {
            assertThrows(IllegalArgumentException.class,
                    () -> SeparadorDeGabarito.separar(exercicio(json)),
                    "deveria rejeitar: " + json);
        }
    }

    @Test
    void campoExtraDentroDeCasoFicaSoNoGabarito() {
        String json = """
                {"codigo":"N1-M04-012","tipo":"CODIGO","dificuldade":2,
                 "enunciado":"e?","esqueleto":"class Main",
                 "casos":[{"entrada":"1","saidaEsperada":"1","visivel":true,
                           "dicaExtra":"PEPA-XYZ"}],
                 "solucaoReferencia":"class Main","dicas":[],"explicacao":"ok"}
                """;
        SeparadorDeGabarito.Separacao s = SeparadorDeGabarito.separar(exercicio(json));

        assertFalse(s.publico().contains("PEPA-XYZ"), "campo extra nao deriva para casosVisiveis");
        assertTrue(s.gabarito().contains("PEPA-XYZ"), "gabarito preserva o caso inteiro");
    }

    @Test
    void vazamentoEstruturalProfundoContinuaRejeitado() {
        String json = """
                {"codigo":"N1-M04-013","tipo":"CODIGO","dificuldade":2,
                 "enunciado":"e?","esqueleto":"class Main",
                 "conceitos":[{"saidaEsperada":"VAZOU-XYZ"}],
                 "casos":[{"entrada":"1","saidaEsperada":"1","visivel":true}],
                 "solucaoReferencia":"class Main","dicas":[],"explicacao":"ok"}
                """;
        assertThrows(IllegalStateException.class,
                () -> SeparadorDeGabarito.separar(exercicio(json)));
    }
}
