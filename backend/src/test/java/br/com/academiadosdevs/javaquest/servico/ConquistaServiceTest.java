package br.com.academiadosdevs.javaquest.servico;

import br.com.academiadosdevs.javaquest.dominio.Exercicio;
import br.com.academiadosdevs.javaquest.dominio.ProgressoModulo;
import br.com.academiadosdevs.javaquest.dominio.Tentativa;
import br.com.academiadosdevs.javaquest.dominio.Usuario;
import br.com.academiadosdevs.javaquest.repositorio.ExercicioRepository;
import br.com.academiadosdevs.javaquest.repositorio.ProgressoModuloRepository;
import br.com.academiadosdevs.javaquest.repositorio.TentativaRepository;
import br.com.academiadosdevs.javaquest.repositorio.UsuarioRepository;
import br.com.academiadosdevs.javaquest.web.ConquistaDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Conquistas contra o banco de verdade (catálogo da migração V3).
 */
@SpringBootTest
@Transactional
class ConquistaServiceTest {

    @DynamicPropertySource
    static void ligarExemplos(DynamicPropertyRegistry registro) {
        registro.add("app.conteudo.incluir-exemplos", () -> "true");
    }

    @Autowired
    private ConquistaService conquistaService;

    @Autowired
    private ExercicioRepository exercicioRepository;

    @Autowired
    private TentativaRepository tentativaRepository;

    @Autowired
    private ProgressoModuloRepository progressoModuloRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Test
    void semCondicaoSatisfeitaNaoConcedeNada() {
        assertTrue(conquistaService.verificarNovas(1L, 0).isEmpty());
    }

    @Test
    void primeiraRespostaConcedeEPersisteSemDuplicar() {
        responder("N1-M01-001", true);

        List<ConquistaDto> novas = conquistaService.verificarNovas(1L, 1);
        assertEquals(1, novas.size(), "so PRIMEIRO_PASSO no primeiro acerto");
        assertEquals("PRIMEIRO_PASSO", novas.get(0).codigo());
        assertNotNull(novas.get(0).obtidaEm());
        assertNotNull(novas.get(0).titulo());

        assertTrue(conquistaService.verificarNovas(1L, 1).isEmpty(),
                "conquista ja obtida nao pode ser concedida de novo");
    }

    @Test
    void streakDe7ConcedeSeq3ESeq7() {
        Set<String> codigos = codigosDe(conquistaService.verificarNovas(1L, 7));

        assertTrue(codigos.contains("SEQ_3"));
        assertTrue(codigos.contains("SEQ_7"));
        assertFalse(codigos.contains("SEQ_30"));
        assertFalse(codigos.contains("PRIMEIRO_PASSO"), "sem resposta nao ha primeiro passo");
    }

    @Test
    void dezAcertosSeguidosConcedeEmChamas() {
        List<Exercicio> todos = exercicioRepository.findAll();
        assertTrue(todos.size() >= 2);
        for (int i = 0; i < 10; i++) {
            responder(todos.get(i % todos.size()).getCodigo(), true);
        }

        Set<String> codigos = codigosDe(conquistaService.verificarNovas(1L, 1));
        assertTrue(codigos.contains("DEZ_SEGUIDOS"));
        assertTrue(codigos.contains("PRIMEIRO_PASSO"));
    }

    @Test
    void moduloConcluidoSemDicaConcedeModulo1ESemDicas() {
        ProgressoModulo progresso = new ProgressoModulo();
        progresso.setUsuarioId(1L);
        progresso.setModuloCodigo("N1-M01");
        progresso.setBossAprovado(true);
        progresso.setConcluidoEm(OffsetDateTime.now());
        progressoModuloRepository.save(progresso);

        Set<String> codigos = codigosDe(conquistaService.verificarNovas(1L, 1));
        assertTrue(codigos.contains("MODULO_1"));
        assertTrue(codigos.contains("SEM_DICAS"));
        assertFalse(codigos.contains("NIVEL_1"), "boss de nivel nao foi concluido");
    }

    @Test
    void erroAcertadoDepoisDeTresFalhasConcedeResiliente() {
        String codigo = "N1-M01-001";
        responder(codigo, false);
        responder(codigo, false);
        responder(codigo, false);
        responder(codigo, true);

        Set<String> codigos = codigosDe(conquistaService.verificarNovas(1L, 1));
        assertTrue(codigos.contains("RESILIENTE"));
    }

    private Set<String> codigosDe(List<ConquistaDto> conquistas) {
        return conquistas.stream().map(ConquistaDto::codigo).collect(Collectors.toSet());
    }

    private void responder(String codigoExercicio, boolean correto) {
        Exercicio exercicio = exercicioRepository.findById(codigoExercicio).orElseThrow();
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
