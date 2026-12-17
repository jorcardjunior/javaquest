package br.com.academiadosdevs.javaquest.servico;

import br.com.academiadosdevs.javaquest.dominio.Exercicio;
import br.com.academiadosdevs.javaquest.dominio.Modulo;
import br.com.academiadosdevs.javaquest.dominio.RevisaoItem;
import br.com.academiadosdevs.javaquest.dominio.TipoExercicio;
import br.com.academiadosdevs.javaquest.repositorio.ExercicioRepository;
import br.com.academiadosdevs.javaquest.repositorio.ModuloRepository;
import br.com.academiadosdevs.javaquest.repositorio.RevisaoItemRepository;
import br.com.academiadosdevs.javaquest.web.CadernoItemDto;
import br.com.academiadosdevs.javaquest.web.RevisaoHojeDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Revisão de hoje e Caderno de erros, contra o banco de verdade.
 */
@SpringBootTest
@Transactional
class RevisaoServiceTest {

    private static final ZoneId ZONA = ZoneId.of("America/Sao_Paulo");
    private static final String MODULO = "N1-M04";

    @DynamicPropertySource
    static void ligarExemplos(DynamicPropertyRegistry registro) {
        registro.add("app.conteudo.incluir-exemplos", () -> "true");
    }

    @Autowired
    private RevisaoService revisaoService;

    @Autowired
    private RevisaoItemRepository revisaoItemRepository;

    @Autowired
    private ExercicioRepository exercicioRepository;

    @Autowired
    private ModuloRepository moduloRepository;

    @Test
    void hojeEntregaNoMaximoDezItensMaisAntigosPrimeiro() {
        LocalDate hoje = LocalDate.now(ZONA);
        for (int i = 0; i < 12; i++) {
            criarItem("RV-%02d".formatted(i), 1, hoje.minusDays(12 - i));
        }

        RevisaoHojeDto resultado = revisaoService.hoje();

        assertEquals(10, resultado.total());
        assertEquals(10, resultado.itens().size());
        assertEquals("RV-00", resultado.itens().get(0).codigo(), "mais antigo primeiro");
        assertEquals("RV-09", resultado.itens().get(9).codigo());
        assertEquals("enunciado RV-00", resultado.itens().get(0).enunciado());
        assertFalse(resultado.itens().get(0).conceitos().isEmpty());
    }

    @Test
    void itensAindaNaoVencidosNaoAparecemHoje() {
        criarItem("RV-20", 1, LocalDate.now(ZONA).plusDays(1));

        assertTrue(revisaoService.hoje().itens().isEmpty());
        assertEquals(1, revisaoService.caderno().size(), "mas esta no caderno");
    }

    @Test
    void cadernoListaTodosItensOrdenados() {
        LocalDate hoje = LocalDate.now(ZONA);
        criarItem("RV-30", 3, hoje.minusDays(2));
        criarItem("RV-31", 1, hoje.minusDays(1));

        List<CadernoItemDto> caderno = revisaoService.caderno();

        assertEquals(2, caderno.size());
        assertEquals("RV-30", caderno.get(0).exercicioCodigo());
        assertEquals(3, caderno.get(0).caixa());
        assertEquals(MODULO, caderno.get(0).moduloCodigo());
        assertNotNull(caderno.get(0).enunciado());
        assertEquals(hoje.minusDays(2), caderno.get(0).proximaRevisao());
        assertEquals("RV-31", caderno.get(1).exercicioCodigo());
    }

    @Test
    void semItensDevolveTudoVazio() {
        assertEquals(0, revisaoService.hoje().total());
        assertTrue(revisaoService.caderno().isEmpty());
    }

    private void criarItem(String codigoExercicio, int caixa, LocalDate proximaRevisao) {
        Modulo modulo = moduloRepository.findById(MODULO).orElseThrow();

        Exercicio exercicio = new Exercicio();
        exercicio.setCodigo(codigoExercicio);
        exercicio.setModulo(modulo);
        exercicio.setOrdem(200 + Integer.parseInt(codigoExercicio.substring(3)));
        exercicio.setTipo(TipoExercicio.MULTIPLA_ESCOLHA);
        exercicio.setDificuldade((short) 1);
        exercicio.setBoss(false);
        exercicio.setPublico("{\"enunciado\":\"enunciado " + codigoExercicio
                + "\",\"conceitos\":[\"conceito\"],\"dicasDisponiveis\":0}");
        exercicio.setGabarito("{\"respostaCorreta\":\"A\",\"explicacao\":\"ok\"}");
        exercicio.setAtivo(true);
        exercicioRepository.save(exercicio);

        RevisaoItem item = new RevisaoItem();
        item.setUsuarioId(1L);
        item.setExercicioCodigo(codigoExercicio);
        item.setCaixa((short) caixa);
        item.setProximaRevisao(proximaRevisao);
        revisaoItemRepository.save(item);
    }
}
