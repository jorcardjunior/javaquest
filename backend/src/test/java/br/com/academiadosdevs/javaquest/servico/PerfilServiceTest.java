package br.com.academiadosdevs.javaquest.servico;

import br.com.academiadosdevs.javaquest.dominio.Exercicio;
import br.com.academiadosdevs.javaquest.dominio.Tentativa;
import br.com.academiadosdevs.javaquest.dominio.Usuario;
import br.com.academiadosdevs.javaquest.dominio.UsuarioConquista;
import br.com.academiadosdevs.javaquest.repositorio.ExercicioRepository;
import br.com.academiadosdevs.javaquest.repositorio.TentativaRepository;
import br.com.academiadosdevs.javaquest.repositorio.UsuarioConquistaRepository;
import br.com.academiadosdevs.javaquest.repositorio.UsuarioRepository;
import br.com.academiadosdevs.javaquest.web.PerfilDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Perfil do usuário, contra o banco de verdade.
 */
@SpringBootTest
@Transactional
class PerfilServiceTest {

    @DynamicPropertySource
    static void ligarExemplos(DynamicPropertyRegistry registro) {
        registro.add("app.conteudo.incluir-exemplos", () -> "true");
    }

    @Autowired
    private PerfilService perfilService;

    @Autowired
    private DesafioDoDiaService desafioDoDiaService;

    @Autowired
    private ExercicioRepository exercicioRepository;

    @Autowired
    private TentativaRepository tentativaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private UsuarioConquistaRepository usuarioConquistaRepository;

    @Test
    void perfilComecaZeradoComOsNiveisDeXpCertos() {
        PerfilDto perfil = perfilService.perfil();

        assertNotNull(perfil.nome());
        assertEquals(0, perfil.xpTotal());
        assertEquals(1, perfil.nivelJogador());
        assertEquals(0, perfil.xpNivelAtual());
        assertEquals(100, perfil.xpProximoNivel());
        assertEquals(0, perfil.streakAtual());
        assertEquals(0, perfil.maiorStreak());
        assertTrue(perfil.metaDiaria() > 0, "meta diaria vem da migracao");
        assertEquals(0, perfil.respondidasHoje());
        assertEquals(0, perfil.sequenciaDesafios(), "sem tentativas: sequencia de desafios 0");
        assertFalse(perfil.conquistas().isEmpty(), "a grade mostra todas as conquistas");
        assertTrue(perfil.conquistas().stream().allMatch((c) -> c.obtidaEm() == null),
                "comeco sem nenhuma conquista obtida");
    }

    @Test
    void contaRespostasDeHojeENaoDeOntem() {
        Usuario usuario = usuarioRepository.findById(1L).orElseThrow();
        Exercicio exercicio = exercicioRepository.findAll().get(0);

        tentativaRepository.save(tentativa(usuario, exercicio, OffsetDateTime.now()));
        tentativaRepository.save(tentativa(usuario, exercicio, OffsetDateTime.now().minusDays(1)));

        assertEquals(1, perfilService.perfil().respondidasHoje());
    }

    @Test
    void sequenciaDeDesafiosVemDoDesafioDoDia() {
        Usuario usuario = usuarioRepository.findById(1L).orElseThrow();
        String codigoDoDesafio = desafioDoDiaService.hoje().exercicio().codigo();
        Exercicio doDesafio = exercicioRepository.findById(codigoDoDesafio).orElseThrow();

        assertEquals(0, perfilService.perfil().sequenciaDesafios(),
                "sem tentativas: sequencia de desafios 0");

        // Acerto no desafio de hoje: a sequência do perfil passa a 1.
        tentativaRepository.save(tentativa(usuario, doDesafio, OffsetDateTime.now()));
        assertEquals(1, perfilService.perfil().sequenciaDesafios());
    }

    @Test
    void devolveConquistasJaObtidasComTituloEDataEBloqueadasSemData() {
        UsuarioConquista registro = new UsuarioConquista();
        registro.setUsuarioId(1L);
        registro.setConquistaCodigo("PRIMEIRO_PASSO");
        registro.setObtidaEm(OffsetDateTime.now());
        usuarioConquistaRepository.save(registro);

        PerfilDto perfil = perfilService.perfil();
        assertTrue(perfil.conquistas().size() > 1, "volta o catalogo inteiro para a grade");
        assertEquals("PRIMEIRO_PASSO", perfil.conquistas().get(0).codigo());
        assertEquals("Primeiro passo", perfil.conquistas().get(0).titulo());
        assertNotNull(perfil.conquistas().get(0).obtidaEm());
        assertTrue(perfil.conquistas().stream()
                .filter((c) -> !c.codigo().equals("PRIMEIRO_PASSO"))
                .allMatch((c) -> c.obtidaEm() == null), "bloqueadas sem data de obtencao");
        assertTrue(perfil.conquistas().stream().anyMatch((c) -> c.codigo().equals("NIVEL_5")),
                "a condicao das bloqueadas tambem sai (titulo + descricao)");
    }

    @Test
    void sobeDeNivelComXp() {
        Usuario usuario = usuarioRepository.findById(1L).orElseThrow();
        usuario.setXpTotal(150);
        usuarioRepository.save(usuario);

        PerfilDto perfil = perfilService.perfil();
        assertEquals(2, perfil.nivelJogador());
        assertEquals(100, perfil.xpNivelAtual());
        assertEquals(300, perfil.xpProximoNivel());
        assertEquals(150, perfil.xpTotal());
    }

    private Tentativa tentativa(Usuario usuario, Exercicio exercicio, OffsetDateTime quando) {
        Tentativa tentativa = new Tentativa();
        tentativa.setUsuario(usuario);
        tentativa.setExercicio(exercicio);
        tentativa.setCorreto(true);
        tentativa.setResposta("{}");
        tentativa.setDicasUsadas((short) 0);
        tentativa.setPrimeiraTentativa(true);
        tentativa.setXpGanho(10);
        tentativa.setCriadoEm(quando);
        return tentativa;
    }
}
