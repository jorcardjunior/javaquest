package br.com.academiadosdevs.javaquest.regras;

import br.com.academiadosdevs.javaquest.dominio.TipoExercicio;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Banco socrático offline (doc 03 §10 — EVOLUCAO-3 E3-8): sempre 3 perguntas
 * não vazias, determinísticas pelo código do exercício e ancoradas nos
 * conceitos públicos — nunca campo de gabarito (R9).
 */
class PerguntasSocraticasTest {

    @Test
    void sempreTresPerguntasNaoVaziasParaTodoTipo() {
        for (TipoExercicio tipo : TipoExercicio.values()) {
            List<String> perguntas = PerguntasSocraticas.para(tipo, List.of("conceito"), "N1-M01-001");
            assertEquals(3, perguntas.size(), "tipo " + tipo);
            for (String pergunta : perguntas) {
                assertFalse(pergunta.isBlank(), "tipo " + tipo);
                assertTrue(pergunta.endsWith("?"), "tipo " + tipo + ": " + pergunta);
            }
        }
    }

    @Test
    void mesmaEscolhaParaOMesmoExercicio() {
        List<String> primeiro = PerguntasSocraticas.para(TipoExercicio.SAIDA_DO_CODIGO,
                List.of("variaveis", "println"), "N1-M05-001");
        List<String> segundo = PerguntasSocraticas.para(TipoExercicio.SAIDA_DO_CODIGO,
                List.of("variaveis", "println"), "N1-M05-001");
        assertEquals(primeiro, segundo, "determinístico pelo código do exercício");
    }

    @Test
    void ancoraNosConceitosPublicosQuandoHouver() {
        List<String> perguntas = PerguntasSocraticas.para(TipoExercicio.LACUNA,
                List.of("laços", "repetição", "acumuladores"), "N1-M04-001");
        assertTrue(perguntas.get(0).contains("laços"), "âncora cita os conceitos públicos");
        assertTrue(perguntas.get(0).contains("repetição"));
    }

    @Test
    void semConceitosUsaPerguntaGeral() {
        List<String> perguntas = PerguntasSocraticas.para(TipoExercicio.CODIGO, null, "N1-M01-016");
        assertEquals("O que voce ja sabe sobre esse problema?", perguntas.get(0));
        assertEquals(3, perguntas.size());
    }

    @Test
    void perguntasNaoCitamGabarito() {
        for (TipoExercicio tipo : TipoExercicio.values()) {
            List<String> perguntas = PerguntasSocraticas.para(tipo, List.of("x"), "TF-QUALQUER");
            for (String pergunta : perguntas) {
                String minuscula = pergunta.toLowerCase();
                assertFalse(minuscula.contains("respostaCorreta".toLowerCase()));
                assertFalse(minuscula.contains("codigoCorrigido".toLowerCase()));
                assertFalse(minuscula.contains("gabarito"));
            }
        }
    }
}
