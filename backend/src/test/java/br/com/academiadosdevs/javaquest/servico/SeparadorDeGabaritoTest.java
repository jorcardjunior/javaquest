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
}
