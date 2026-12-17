package br.com.academiadosdevs.javaquest.regras;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tabela de casos do próximo exercício adaptativo (doc 03, seção 6.4).
 */
class SeletorDeProximoExercicioTest {

    @Test
    void alvoComecaEmUmEDesceNoMinimoUm() {
        SeletorDeProximoExercicio.Alvo alvo = SeletorDeProximoExercicio.Alvo.inicial();
        assertEquals(1, alvo.valor());

        alvo = alvo.avancar(false);
        alvo = alvo.avancar(false);
        assertEquals(1, alvo.valor(), "alvo nao desce de 1");
        assertEquals(0, alvo.acertosSeguidos());
        assertEquals(2, alvo.errosSeguidos(),
                "as sequencias so zeram quando o alvo muda; no piso ele nao muda");
    }

    @Test
    void alvoSobeAposDoisAcertosEGuardaNoMaximoCinco() {
        SeletorDeProximoExercicio.Alvo alvo = SeletorDeProximoExercicio.Alvo.inicial();

        alvo = alvo.avancar(true);
        assertEquals(1, alvo.valor(), "um acerto ainda nao muda o alvo");
        assertEquals(1, alvo.acertosSeguidos());

        alvo = alvo.avancar(true);
        assertEquals(2, alvo.valor(), "dois acertos sobem o alvo");
        assertEquals(0, alvo.acertosSeguidos(), "sequencia zerou ao mudar o alvo");
        assertEquals(0, alvo.errosSeguidos());

        alvo = alvo.avancar(true);
        alvo = alvo.avancar(true);
        assertEquals(3, alvo.valor());

        alvo = alvo.avancar(true);
        alvo = alvo.avancar(true);
        assertEquals(4, alvo.valor());

        alvo = alvo.avancar(true);
        alvo = alvo.avancar(true);
        assertEquals(5, alvo.valor(), "teto e 5");

        alvo = alvo.avancar(true);
        alvo = alvo.avancar(true);
        assertEquals(5, alvo.valor(), "continua no teto");
    }

    @Test
    void erroZeraAcertosEReversoTambemZera() {
        SeletorDeProximoExercicio.Alvo alvo = new SeletorDeProximoExercicio.Alvo(4, 1, 0);
        alvo = alvo.avancar(false);
        assertEquals(4, alvo.valor());
        assertEquals(0, alvo.acertosSeguidos(), "erro zera a sequencia de acertos");
        assertEquals(1, alvo.errosSeguidos());

        alvo = alvo.avancar(false);
        assertEquals(3, alvo.valor(), "dois erros descem o alvo");
        assertEquals(0, alvo.errosSeguidos());
    }

    @Test
    void escolheMenorDistanciaComEmpateNaMenorOrdem() {
        var candidatos = List.of(
                new SeletorDeProximoExercicio.Candidato("N1-M01-003", 3, 3),
                new SeletorDeProximoExercicio.Candidato("N1-M01-001", 1, 1),
                new SeletorDeProximoExercicio.Candidato("N1-M01-005", 5, 5));

        Optional<SeletorDeProximoExercicio.Candidato> escolhido =
                SeletorDeProximoExercicio.escolher(candidatos, 2);

        assertTrue(escolhido.isPresent());
        assertEquals("N1-M01-001", escolhido.get().codigo(),
                "empate em distancia 1: vence a menor ordem");
    }

    @Test
    void empateExatoUsaOrdemEDepoisOCodigo() {
        var candidatos = List.of(
                new SeletorDeProximoExercicio.Candidato("N1-M02-010", 4, 9),
                new SeletorDeProximoExercicio.Candidato("N1-M01-010", 4, 2));

        var escolhido = SeletorDeProximoExercicio.escolher(candidatos, 4);
        assertEquals("N1-M01-010", escolhido.orElseThrow().codigo());
    }

    @Test
    void semCandidatosDevolveVazio() {
        assertFalse(SeletorDeProximoExercicio.escolher(List.of(), 3).isPresent());
        assertFalse(SeletorDeProximoExercicio.escolher(List.of(), 1).isPresent());
    }

    @Test
    void rejeitaArgumentosInvalidos() {
        assertThrows(IllegalArgumentException.class,
                () -> SeletorDeProximoExercicio.escolher(null, 3));
        assertThrows(IllegalArgumentException.class,
                () -> SeletorDeProximoExercicio.escolher(List.of(), 0));
        assertThrows(IllegalArgumentException.class,
                () -> SeletorDeProximoExercicio.escolher(List.of(), 6));
    }
}
