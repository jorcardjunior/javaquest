package br.com.academiadosdevs.javaquest.regras;

import br.com.academiadosdevs.javaquest.dominio.TipoExercicio;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tabela de casos da avaliação por tipo (doc 05, seção 6).
 */
class AvaliadorDeRespostaTest {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private static JsonNode no(String json) {
        return MAPPER.readTree(json);
    }

    private static boolean corrigir(TipoExercicio tipo, String resposta, String gabarito) {
        JsonNode noResposta = resposta == null ? null : MAPPER.readTree(resposta);
        return AvaliadorDeResposta.corrigir(tipo, noResposta, 0, false, no(gabarito));
    }

    @Test
    void multiplaEscolhaComparaAOpcao() {
        assertTrue(corrigir(TipoExercicio.MULTIPLA_ESCOLHA, "{\"id\":\"B\"}",
                "{\"respostaCorreta\":\"B\"}"));
        assertFalse(corrigir(TipoExercicio.MULTIPLA_ESCOLHA, "{\"id\":\"A\"}",
                "{\"respostaCorreta\":\"B\"}"));
    }

    @Test
    void verdadeiroFalsoComparaAOpcao() {
        assertTrue(corrigir(TipoExercicio.VERDADEIRO_FALSO, "{\"id\":\"F\"}",
                "{\"respostaCorreta\":\"F\"}"));
        assertFalse(corrigir(TipoExercicio.VERDADEIRO_FALSO, "{\"id\":\"V\"}",
                "{\"respostaCorreta\":\"F\"}"));
    }

    @Test
    void saidaDoCodigoComparaAOpcao() {
        assertTrue(corrigir(TipoExercicio.SAIDA_DO_CODIGO, "{\"id\":\"A\"}",
                "{\"respostaCorreta\":\"A\",\"saidaEsperada\":\"3\"}"));
        assertFalse(corrigir(TipoExercicio.SAIDA_DO_CODIGO, "{\"id\":\"B\"}",
                "{\"respostaCorreta\":\"A\",\"saidaEsperada\":\"3\"}"));
    }

    @Test
    void lacunaComparaAOpcao() {
        assertTrue(corrigir(TipoExercicio.LACUNA, "{\"id\":\"B\"}",
                "{\"respostaCorreta\":\"B\"}"));
        assertFalse(corrigir(TipoExercicio.LACUNA, "{\"id\":\"A\"}",
                "{\"respostaCorreta\":\"B\"}"));
    }

    @Test
    void acheOBugComparaALinhaEscolhida() {
        assertTrue(corrigir(TipoExercicio.ACHE_O_BUG, "{\"id\":\"A\"}",
                "{\"respostaCorreta\":\"A\",\"linhaDoBug\":\"1\"}"));
        assertFalse(corrigir(TipoExercicio.ACHE_O_BUG, "{\"id\":\"C\"}",
                "{\"respostaCorreta\":\"A\",\"linhaDoBug\":\"1\"}"));
    }

    @Test
    void ordenarLinhasComparaAListaInteira() {
        assertTrue(corrigir(TipoExercicio.ORDENAR_LINHAS, "{\"ordem\":[1,0,2]}",
                "{\"ordemCorreta\":[1,0,2]}"));
        assertFalse(corrigir(TipoExercicio.ORDENAR_LINHAS, "{\"ordem\":[0,1,2]}",
                "{\"ordemCorreta\":[1,0,2]}"));
        assertFalse(corrigir(TipoExercicio.ORDENAR_LINHAS, "{\"ordem\":[2,1,0]}",
                "{\"ordemCorreta\":[1,0,2]}"));
    }

    @Test
    void ordemPrecisaSerPermutacaoDeZeroAN() {
        String gabarito = "{\"ordemCorreta\":[1,0,2]}";

        assertThrows(RespostaInvalidaException.class,
                () -> corrigir(TipoExercicio.ORDENAR_LINHAS, "{\"ordem\":[0,0,2]}", gabarito),
                "repetido");
        assertThrows(RespostaInvalidaException.class,
                () -> corrigir(TipoExercicio.ORDENAR_LINHAS, "{\"ordem\":[0,1,3]}", gabarito),
                "fora do intervalo");
        assertThrows(RespostaInvalidaException.class,
                () -> corrigir(TipoExercicio.ORDENAR_LINHAS, "{\"ordem\":[0,1]}", gabarito),
                "tamanho errado");
        assertThrows(RespostaInvalidaException.class,
                () -> corrigir(TipoExercicio.ORDENAR_LINHAS, "{\"ordem\":[\"a\",\"b\",\"c\"]}", gabarito),
                "nao numerico");
        assertThrows(RespostaInvalidaException.class,
                () -> corrigir(TipoExercicio.ORDENAR_LINHAS, "{\"id\":\"A\"}", gabarito),
                "respondeu id em vez de ordem");
    }

    @Test
    void campoErradoParaOTipoDa422() {
        assertThrows(RespostaInvalidaException.class,
                () -> corrigir(TipoExercicio.MULTIPLA_ESCOLHA, "{\"ordem\":[0]}",
                        "{\"respostaCorreta\":\"A\"}"),
                "MC precisa de id");
        assertThrows(RespostaInvalidaException.class,
                () -> corrigir(TipoExercicio.MULTIPLA_ESCOLHA, "{}",
                        "{\"respostaCorreta\":\"A\"}"),
                "MC sem id");
        assertThrows(RespostaInvalidaException.class,
                () -> corrigir(TipoExercicio.VERDADEIRO_FALSO, "{\"id\":\"\"}",
                        "{\"respostaCorreta\":\"V\"}"),
                "id em branco");
        assertThrows(RespostaInvalidaException.class,
                () -> corrigir(TipoExercicio.MULTIPLA_ESCOLHA, null, "{\"respostaCorreta\":\"A\"}"));
        assertThrows(RespostaInvalidaException.class,
                () -> corrigir(TipoExercicio.MULTIPLA_ESCOLHA, "\"so texto\"", "{\"respostaCorreta\":\"A\"}"));
        assertThrows(RespostaInvalidaException.class,
                () -> corrigir(null, "{\"id\":\"A\"}", "{\"respostaCorreta\":\"A\"}"));
    }

    @Test
    void dicasRespeitamOsLimites() {
        JsonNode gabarito = no("{\"respostaCorreta\":\"A\"}");

        assertThrows(RespostaInvalidaException.class,
                () -> AvaliadorDeResposta.corrigir(TipoExercicio.MULTIPLA_ESCOLHA,
                        no("{\"id\":\"A\"}"), 4, false, gabarito),
                "mais de 3 dicas");
        assertThrows(RespostaInvalidaException.class,
                () -> AvaliadorDeResposta.corrigir(TipoExercicio.MULTIPLA_ESCOLHA,
                        no("{\"id\":\"A\"}"), -1, false, gabarito));
        assertThrows(RespostaInvalidaException.class,
                () -> AvaliadorDeResposta.corrigir(TipoExercicio.MULTIPLA_ESCOLHA,
                        no("{\"id\":\"A\"}"), 1, true, gabarito),
                "boss nao permite dicas");

        assertTrue(AvaliadorDeResposta.corrigir(TipoExercicio.MULTIPLA_ESCOLHA,
                no("{\"id\":\"A\"}"), 3, false, gabarito));
        assertTrue(AvaliadorDeResposta.corrigir(TipoExercicio.MULTIPLA_ESCOLHA,
                no("{\"id\":\"A\"}"), 0, true, gabarito));
    }

    @Test
    void soValidaSemCorrigir() {
        assertThrows(RespostaInvalidaException.class,
                () -> AvaliadorDeResposta.validar(TipoExercicio.MULTIPLA_ESCOLHA,
                        no("{}"), 0, false, no("{\"respostaCorreta\":\"A\"}")));
        AvaliadorDeResposta.validar(TipoExercicio.MULTIPLA_ESCOLHA,
                no("{\"id\":\"A\"}"), 0, false, no("{\"respostaCorreta\":\"A\"}"));
    }
}
