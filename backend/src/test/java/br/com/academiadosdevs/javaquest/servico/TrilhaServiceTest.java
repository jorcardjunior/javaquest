package br.com.academiadosdevs.javaquest.servico;

import br.com.academiadosdevs.javaquest.dominio.Exercicio;
import br.com.academiadosdevs.javaquest.dominio.ProgressoModulo;
import br.com.academiadosdevs.javaquest.dominio.StatusModulo;
import br.com.academiadosdevs.javaquest.dominio.Tentativa;
import br.com.academiadosdevs.javaquest.dominio.Usuario;
import br.com.academiadosdevs.javaquest.repositorio.ExercicioRepository;
import br.com.academiadosdevs.javaquest.repositorio.ProgressoModuloRepository;
import br.com.academiadosdevs.javaquest.repositorio.TentativaRepository;
import br.com.academiadosdevs.javaquest.repositorio.UsuarioRepository;
import br.com.academiadosdevs.javaquest.servico.TrilhaService.EstadoModulo;
import br.com.academiadosdevs.javaquest.web.ModuloDetalheDto;
import br.com.academiadosdevs.javaquest.web.TrilhaDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Trilha contra o banco de verdade (conteúdo dos exemplos importado na subida).
 */
@SpringBootTest
@Transactional
class TrilhaServiceTest {

    @DynamicPropertySource
    static void ligarExemplos(DynamicPropertyRegistry registro) {
        registro.add("app.conteudo.incluir-exemplos", () -> "true");
    }

    @Autowired
    private TrilhaService trilhaService;

    @Autowired
    private ExercicioRepository exercicioRepository;

    @Autowired
    private TentativaRepository tentativaRepository;

    @Autowired
    private ProgressoModuloRepository progressoModuloRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Test
    void trilhaTemCincoNiveisE56Modulos() {
        TrilhaDto trilha = trilhaService.trilha();

        assertEquals(5, trilha.niveis().size());
        int total = trilha.niveis().stream().mapToInt(nivel -> nivel.modulos().size()).sum();
        assertEquals(56, total, "catalogo tem 56 modulos");
        assertEquals("N1", trilha.niveis().get(0).codigo());
        assertEquals(1, trilha.niveis().get(0).ordem());
    }

    @Test
    void apenasOPrimeiroModuloComecaDisponivel() {
        TrilhaDto trilha = trilhaService.trilha();
        TrilhaDto.NivelDto n1 = trilha.niveis().get(0);

        assertEquals(StatusModulo.DISPONIVEL, n1.status(), "nivel com 1 modulo disponivel");
        assertEquals(0, n1.modulosConcluidos());
        assertEquals(StatusModulo.DISPONIVEL, n1.modulos().get(0).status(), "N1-M01");
        assertEquals(StatusModulo.BLOQUEADO, n1.modulos().get(1).status(), "N1-M02");
        assertEquals(StatusModulo.BLOQUEADO,
                n1.modulos().get(n1.modulos().size() - 1).status(), "N1-BOSS");

        for (int i = 1; i < trilha.niveis().size(); i++) {
            assertEquals(StatusModulo.BLOQUEADO, trilha.niveis().get(i).status());
        }
    }

    @Test
    void primeiraRespostaDeixaModuloEmAndamento() {
        List<Exercicio> regulares =
                exercicioRepository.findByModuloCodigoAndBossFalseAndAtivoTrueOrderByOrdem("N1-M01");
        assertFalse(regulares.isEmpty(), "exemplos tem exercicios em N1-M01");
        Exercicio exercicio = regulares.get(0);

        Usuario usuario = usuarioRepository.findById(1L).orElseThrow();
        Tentativa tentativa = new Tentativa();
        tentativa.setUsuario(usuario);
        tentativa.setExercicio(exercicio);
        tentativa.setCorreto(false);
        tentativa.setResposta("{}");
        tentativa.setDicasUsadas((short) 0);
        tentativa.setPrimeiraTentativa(true);
        tentativa.setXpGanho(0);
        tentativa.setCriadoEm(OffsetDateTime.now());
        tentativaRepository.save(tentativa);

        EstadoModulo estado = trilhaService.estadoDoModulo("N1-M01");
        assertEquals(1, estado.respondidos());
        assertEquals(regulares.size(), estado.totalRegulares());
        assertEquals(0, estado.acertosRegulares());
        assertEquals(0, estado.percentualAcerto());
        assertEquals(StatusModulo.EM_ANDAMENTO, estado.status());
        assertFalse(estado.bossLiberado(), "boss so abre com todos os regulares + 80%");
    }

    @Test
    void bossAprovadoConcluiModuloEDesbloqueiaOProximo() {
        ProgressoModulo progresso = new ProgressoModulo();
        progresso.setUsuarioId(1L);
        progresso.setModuloCodigo("N1-M01");
        progresso.setBossAprovado(true);
        progresso.setConcluidoEm(OffsetDateTime.now());
        progressoModuloRepository.save(progresso);

        assertEquals(StatusModulo.CONCLUIDO, trilhaService.estadoDoModulo("N1-M01").status());
        assertEquals(StatusModulo.DISPONIVEL, trilhaService.estadoDoModulo("N1-M02").status());

        TrilhaDto trilha = trilhaService.trilha();
        TrilhaDto.NivelDto n1 = trilha.niveis().get(0);
        assertEquals(1, n1.modulosConcluidos());
        assertEquals(StatusModulo.DISPONIVEL, n1.status());
        assertEquals(StatusModulo.BLOQUEADO, trilha.niveis().get(1).status(),
                "N2 continua bloqueado sem o N1-BOSS");
    }

    @Test
    void detalheDoModuloEDoModuloInexistente() {
        ModuloDetalheDto detalhe = trilhaService.detalheModulo("N1-M01");
        assertEquals("N1-M01", detalhe.codigo());
        assertEquals(StatusModulo.DISPONIVEL, detalhe.status());
        assertEquals(0, detalhe.respondidos());
        assertFalse(detalhe.bossAprovado());
        assertNotNull(detalhe.contextoMercado(), "N1-M01 da fixture tem contextoMercado");
        assertNull(trilhaService.detalheModulo("N1-M02").contextoMercado(),
                "N1-M02 da fixture nao tem contextoMercado");

        assertThrows(NaoEncontradoException.class,
                () -> trilhaService.detalheModulo("ZZZ-99"));
        assertThrows(NaoEncontradoException.class,
                () -> trilhaService.estadoDoModulo("ZZZ-99"));
    }

    @Test
    void exerciciosSemRespostaContamZeroDeAcerto() {
        EstadoModulo estado = trilhaService.estadoDoModulo("N1-M01");
        assertTrue(estado.totalRegulares() > 0);
        assertEquals(0, estado.respondidos());
        assertEquals(0, estado.percentualAcerto());
    }
}
