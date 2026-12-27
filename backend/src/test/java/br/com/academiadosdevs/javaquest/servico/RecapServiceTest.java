package br.com.academiadosdevs.javaquest.servico;

import br.com.academiadosdevs.javaquest.dominio.Tentativa;
import br.com.academiadosdevs.javaquest.repositorio.ExercicioRepository;
import br.com.academiadosdevs.javaquest.repositorio.TentativaRepository;
import br.com.academiadosdevs.javaquest.repositorio.UsuarioRepository;
import br.com.academiadosdevs.javaquest.web.RecapSemanalDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Resumo semanal (doc 03, seção 9.5; doc 05, seção 4), contra o banco de
 * verdade. A fixture traz exercícios de N1-M01, N1-M02 e N1-M03.
 */
@SpringBootTest
@Transactional
class RecapServiceTest {

    private static final ZoneId ZONA = ZoneId.of("America/Sao_Paulo");

    @DynamicPropertySource
    static void ligarExemplos(DynamicPropertyRegistry registro) {
        registro.add("app.conteudo.incluir-exemplos", () -> "true");
    }

    @Autowired
    private RecapService recapService;

    @Autowired
    private TentativaRepository tentativaRepository;

    @Autowired
    private ExercicioRepository exercicioRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Test
    void semRespostasDevolvePeriodoComPercentualNulo() {
        RecapSemanalDto resumo = recapService.semanal();

        LocalDate hoje = LocalDate.now(ZONA);
        assertEquals(hoje.minusDays(6), resumo.inicio(), "últimos 7 dias inclusive hoje");
        assertEquals(hoje, resumo.fim());
        assertEquals(0, resumo.respondidas());
        assertEquals(0, resumo.acertos());
        assertNull(resumo.percentualAcerto(), "sem divisão por zero");
        assertTrue(resumo.porModulo().isEmpty());
        assertNull(resumo.destaqueForte());
        assertNull(resumo.destaqueFraco());
        assertEquals(0, resumo.anterior().respondidas());
        assertNull(resumo.anterior().percentualAcerto());
    }

    @Test
    void contaPeriodoAtualEComparaComOsSeteAnteriores() {
        LocalDate hoje = LocalDate.now(ZONA);
        registrar("N1-M01-001", hoje, true);
        registrar("N1-M01-002", hoje, false);
        registrar("N1-M02-001", hoje, true);
        registrar("N1-M01-001", hoje.minusDays(3), true);
        registrar("N1-M01-002", hoje.minusDays(3), false);
        registrar("N1-M02-001", hoje.minusDays(10), true);
        registrar("N1-M01-001", hoje.minusDays(10), false);
        registrar("N1-M02-001", hoje.minusDays(20), true);

        RecapSemanalDto resumo = recapService.semanal();

        assertEquals(5, resumo.respondidas(), "3 de hoje + 2 de 3 dias atrás");
        assertEquals(3, resumo.acertos());
        assertEquals(60, resumo.percentualAcerto());
        assertEquals(2, resumo.anterior().respondidas(), "os de 10 dias atrás");
        assertEquals(50, resumo.anterior().percentualAcerto());
    }

    @Test
    void diaExatoDeSeteDiasAtrasCaiNoPeriodoAnterior() {
        LocalDate hoje = LocalDate.now(ZONA);
        registrar("N1-M01-001", hoje.minusDays(1), true);
        registrar("N1-M01-002", hoje.minusDays(7), false);

        RecapSemanalDto resumo = recapService.semanal();

        assertEquals(1, resumo.respondidas(), "hoje-1 conta no período atual");
        assertEquals(1, resumo.anterior().respondidas(), "hoje-7 é o limite: período anterior");
        assertEquals(0, resumo.anterior().percentualAcerto());
    }

    @Test
    void porModuloSoComRespostasNoPeriodoETitulosDoCatalogo() {
        LocalDate hoje = LocalDate.now(ZONA);
        registrar("N1-M01-001", hoje, true);
        registrar("N1-M01-002", hoje, true);
        registrar("N1-M02-001", hoje, false);

        RecapSemanalDto resumo = recapService.semanal();

        assertEquals(2, resumo.porModulo().size(), "módulo sem resposta no período não aparece");
        RecapSemanalDto.PorModulo m01 = resumo.porModulo().get(0);
        assertEquals("N1-M01", m01.codigo());
        assertEquals("Variáveis, tipos e atribuição", m01.titulo());
        assertEquals(2, m01.respondidas());
        assertEquals(2, m01.acertos());
        assertEquals(100, m01.percentual());
        assertEquals("N1-M02", resumo.porModulo().get(1).codigo());
        assertEquals(0, resumo.porModulo().get(1).acertos());
        assertEquals(0, resumo.porModulo().get(1).percentual());
    }

    @Test
    void destaquesSaoMaiorEMenorPercentualComDesempatePorRespostas() {
        LocalDate hoje = LocalDate.now(ZONA);
        registrar("N1-M01-001", hoje, true);
        registrar("N1-M01-002", hoje, true);
        registrar("N1-M02-001", hoje, true);
        registrar("N1-M03-001", hoje, false);
        registrar("N1-M03-001", hoje, false);

        RecapSemanalDto resumo = recapService.semanal();

        assertEquals("N1-M01", resumo.destaqueForte().codigo(),
                "empate em 100%: ganha quem tem mais respostas");
        assertEquals(100, resumo.destaqueForte().percentual());
        assertEquals("N1-M03", resumo.destaqueFraco().codigo(), "0% é o mais fraco");
        assertEquals(0, resumo.destaqueFraco().percentual());
    }

    private void registrar(String codigoExercicio, LocalDate dia, boolean correto) {
        Tentativa tentativa = new Tentativa();
        tentativa.setUsuario(usuarioRepository.findById(1L).orElseThrow());
        tentativa.setExercicio(exercicioRepository.findById(codigoExercicio).orElseThrow());
        tentativa.setCorreto(correto);
        tentativa.setResposta("{\"id\":\"A\"}");
        tentativa.setDicasUsadas((short) 0);
        tentativa.setPrimeiraTentativa(true);
        tentativa.setXpGanho(0);
        tentativa.setCriadoEm(dia.atTime(12, 0).atZone(ZONA).toOffsetDateTime());
        tentativaRepository.save(tentativa);
    }
}
