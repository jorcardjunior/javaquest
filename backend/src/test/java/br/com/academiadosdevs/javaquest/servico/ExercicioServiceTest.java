package br.com.academiadosdevs.javaquest.servico;

import br.com.academiadosdevs.javaquest.dominio.Exercicio;
import br.com.academiadosdevs.javaquest.dominio.Tentativa;
import br.com.academiadosdevs.javaquest.dominio.Usuario;
import br.com.academiadosdevs.javaquest.repositorio.ExercicioRepository;
import br.com.academiadosdevs.javaquest.repositorio.TentativaRepository;
import br.com.academiadosdevs.javaquest.repositorio.UsuarioRepository;
import br.com.academiadosdevs.javaquest.servico.ExercicioService.Fase;
import br.com.academiadosdevs.javaquest.web.DicaDto;
import br.com.academiadosdevs.javaquest.web.ExercicioDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Próximo exercício, dicas e DTO público, contra o banco de verdade.
 */
@SpringBootTest
@Transactional
class ExercicioServiceTest {

    @DynamicPropertySource
    static void ligarExemplos(DynamicPropertyRegistry registro) {
        registro.add("app.conteudo.incluir-exemplos", () -> "true");
    }

    private final ObjectMapper mapper = new ObjectMapper();

    @Autowired
    private ExercicioService exercicioService;

    @Autowired
    private ExercicioRepository exercicioRepository;

    @Autowired
    private TentativaRepository tentativaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Test
    void proximoDevolveOPrimeiroRegularQuandoNadaFoiRespondido() {
        Optional<ExercicioDto> proximo = exercicioService.proximo("N1-M01", Fase.NORMAL);

        assertTrue(proximo.isPresent());
        assertEquals("N1-M01-001", proximo.get().codigo(), "empate de dificuldade: menor ordem");
        assertEquals(1, proximo.get().dificuldade());
        assertFalse(proximo.get().boss());
        assertNotNull(proximo.get().enunciado());
    }

    @Test
    void proximoRetornaVazioQuandoTodosForamRespondidos() {
        for (Exercicio exercicio
                : exercicioRepository.findByModuloCodigoAndBossFalseAndAtivoTrueOrderByOrdem("N1-M01")) {
            responder(exercicio, false);
        }

        assertTrue(exercicioService.proximo("N1-M01", Fase.NORMAL).isEmpty(),
                "2 exercicios nao satisfazem a regra de 2 outros respondidos");
    }

    @Test
    void moduloBloqueadoLancaConflito() {
        assertThrows(ModuloBloqueadoException.class,
                () -> exercicioService.proximo("N1-M02", Fase.NORMAL));
    }

    @Test
    void bossNaoLiberadoRetornaVazio() {
        assertTrue(exercicioService.proximo("N1-M01", Fase.BOSS).isEmpty());
    }

    @Test
    void dicaExisteDicaForaDoIntervaloNaoExiste() {
        DicaDto dica = exercicioService.dica("N1-M01-001", 1);
        assertEquals(1, dica.numero());
        assertFalse(dica.texto().isBlank());

        assertThrows(NaoEncontradoException.class,
                () -> exercicioService.dica("N1-M01-001", 4));
        assertThrows(NaoEncontradoException.class,
                () -> exercicioService.dica("NAO-EXISTE", 1));
    }

    @Test
    void dtoPublicoNaoCarregaNadaDoGabarito() throws Exception {
        Exercicio exercicio = exercicioRepository.findById("N1-M01-001").orElseThrow();
        String json = mapper.writeValueAsString(exercicioService.montarDto(exercicio));

        for (String proibido : SeparadorDeGabarito.CAMPOS_PROIBIDOS_NO_PUBLICO) {
            assertFalse(json.contains("\"" + proibido + "\""), "vazou " + proibido + " no DTO");
        }
        assertTrue(json.contains("\"enunciado\""));
        assertTrue(json.contains("\"opcoes\""));
        assertEquals(3, exercicioService.montarDto(exercicio).dicasDisponiveis());
    }

    @Test
    void bossDoModuloSoAbreComRegularesCom80PorCento() {
        List<Exercicio> regulares =
                exercicioRepository.findByModuloCodigoAndBossFalseAndAtivoTrueOrderByOrdem("N1-M01");
        assertEquals(2, regulares.size());
        for (Exercicio exercicio : regulares) {
            responder(exercicio, true);
        }

        assertTrue(exercicioService.proximo("N1-M01", Fase.BOSS).isEmpty(),
                "exemplos nao tem exercicio boss: continua 204");
    }

    private void responder(Exercicio exercicio, boolean correto) {
        Usuario usuario = usuarioRepository.findById(1L).orElseThrow();
        Tentativa tentativa = new Tentativa();
        tentativa.setUsuario(usuario);
        tentativa.setExercicio(exercicio);
        tentativa.setCorreto(correto);
        tentativa.setResposta("{}");
        tentativa.setDicasUsadas((short) 0);
        tentativa.setPrimeiraTentativa(true);
        tentativa.setXpGanho(0);
        tentativa.setCriadoEm(OffsetDateTime.now());
        tentativaRepository.save(tentativa);
    }
}
