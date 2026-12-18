package br.com.academiadosdevs.javaquest.servico;

import br.com.academiadosdevs.javaquest.dominio.Exercicio;
import br.com.academiadosdevs.javaquest.dominio.Modulo;
import br.com.academiadosdevs.javaquest.dominio.ProgressoModulo;
import br.com.academiadosdevs.javaquest.dominio.Tentativa;
import br.com.academiadosdevs.javaquest.dominio.TipoExercicio;
import br.com.academiadosdevs.javaquest.dominio.Usuario;
import br.com.academiadosdevs.javaquest.repositorio.ExercicioRepository;
import br.com.academiadosdevs.javaquest.repositorio.ModuloRepository;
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
    private ModuloRepository moduloRepository;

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

    @Test
    void cemExerciciosConcedeMaratonista() {
        criarExercicios(100, TipoExercicio.MULTIPLA_ESCOLHA);
        for (int i = 1; i <= 99; i++) {
            responder(String.format("N1-M01-T%04d", i), true);
        }
        Set<String> com99 = codigosDe(conquistaService.verificarNovas(1L, 1));
        assertFalse(com99.contains("CEM_EXERCICIOS"), "99 exercicios distintos nao e 100");

        responder("N1-M01-T0100", true);
        Set<String> com100 = codigosDe(conquistaService.verificarNovas(1L, 1));
        assertTrue(com100.contains("CEM_EXERCICIOS"));
    }

    @Test
    void quinhentosExerciciosConcedeVeterano() {
        criarExercicios(500, TipoExercicio.MULTIPLA_ESCOLHA);
        for (int i = 1; i <= 500; i++) {
            responder(String.format("N1-M01-T%04d", i), true);
        }

        Set<String> codigos = codigosDe(conquistaService.verificarNovas(1L, 1));
        assertTrue(codigos.contains("QUINHENTOS"));
        assertTrue(codigos.contains("CEM_EXERCICIOS"));
    }

    @Test
    void streakDe30ConcedeHabitoDeFerro() {
        Set<String> codigos = codigosDe(conquistaService.verificarNovas(1L, 30));

        assertTrue(codigos.contains("SEQ_30"));
        assertTrue(codigos.contains("SEQ_7"));
        assertFalse(codigos.contains("CEM_EXERCICIOS"), "streak nao conta exercicios");
    }

    @Test
    void vinteAcertosEmSaidaDoCodigoConcedeRastreador() {
        Exercicio saida = exercicioRepository.findAll().stream()
                .filter((exercicio) -> exercicio.getTipo() == TipoExercicio.SAIDA_DO_CODIGO)
                .findFirst()
                .orElseThrow();
        for (int i = 0; i < 20; i++) {
            responder(saida.getCodigo(), true);
        }

        Set<String> codigos = codigosDe(conquistaService.verificarNovas(1L, 1));
        assertTrue(codigos.contains("RASTREADOR"));
        assertFalse(codigos.contains("CACADOR_DE_BUGS"), "so SAIDA_DO_CODIGO foi acertada");
    }

    @Test
    void vinteAcertosEmAcheOBugConcedeCacadorDeBugs() {
        Exercicio bug = exercicioRepository.findAll().stream()
                .filter((exercicio) -> exercicio.getTipo() == TipoExercicio.ACHE_O_BUG)
                .findFirst()
                .orElseThrow();
        for (int i = 0; i < 20; i++) {
            responder(bug.getCodigo(), true);
        }

        Set<String> codigos = codigosDe(conquistaService.verificarNovas(1L, 1));
        assertTrue(codigos.contains("CACADOR_DE_BUGS"));
        assertFalse(codigos.contains("RASTREADOR"), "so ACHE_O_BUG foi acertado");
    }

    @Test
    void cinquentaAcertosDepoisDeErroConcedeRevisor() {
        String codigo = "N1-M01-001";
        responder(codigo, false);
        for (int i = 0; i < 50; i++) {
            responder(codigo, true);
        }

        Set<String> codigos = codigosDe(conquistaService.verificarNovas(1L, 1));
        assertTrue(codigos.contains("REVISOR"));
    }

    @Test
    void bossDeCincoPerfeitosConcedePerfeicao() {
        criarBossDoModulo(5);
        for (int i = 1; i <= 5; i++) {
            responder("N1-M01-B0" + i, true);
        }

        Set<String> codigos = codigosDe(conquistaService.verificarNovas(1L, 1));
        assertTrue(codigos.contains("PERFEICAO"));
        assertFalse(codigos.contains("MODULO_1"), "progresso do modulo nao foi gravado");
    }

    @Test
    void bossDeNivelConcluidoConcedeNivel1() {
        ProgressoModulo progresso = new ProgressoModulo();
        progresso.setUsuarioId(1L);
        progresso.setModuloCodigo("N1-BOSS");
        progresso.setBossAprovado(true);
        progresso.setConcluidoEm(OffsetDateTime.now());
        progressoModuloRepository.save(progresso);

        Set<String> codigos = codigosDe(conquistaService.verificarNovas(1L, 1));
        assertTrue(codigos.contains("NIVEL_1"));
        assertTrue(codigos.contains("MODULO_1"), "todo progresso aprovado conta como modulo");
        assertFalse(codigos.contains("NIVEL_2"), "so o boss de N1 foi concluido");
    }

    private Set<String> codigosDe(List<ConquistaDto> conquistas) {
        return conquistas.stream().map(ConquistaDto::codigo).collect(Collectors.toSet());
    }

    private void criarExercicios(int quantidade, TipoExercicio tipo) {
        Modulo modulo = moduloRepository.findById("N1-M01").orElseThrow();
        for (int i = 1; i <= quantidade; i++) {
            Exercicio exercicio = new Exercicio();
            exercicio.setCodigo(String.format("N1-M01-T%04d", i));
            exercicio.setModulo(modulo);
            exercicio.setOrdem(1000 + i);
            exercicio.setTipo(tipo);
            exercicio.setDificuldade((short) 1);
            exercicio.setBoss(false);
            exercicio.setPublico("{\"enunciado\":\"treino " + i + "\",\"opcoes\":["
                    + "{\"id\":\"A\",\"texto\":\"a\"}],\"dicasDisponiveis\":0,"
                    + "\"conceitos\":[\"treino\"]}");
            exercicio.setGabarito("{\"respostaCorreta\":\"A\",\"explicacao\":\"ok\"}");
            exercicio.setAtivo(true);
            exercicioRepository.save(exercicio);
        }
    }

    private void criarBossDoModulo(int quantidade) {
        Modulo modulo = moduloRepository.findById("N1-M01").orElseThrow();
        for (int i = 1; i <= quantidade; i++) {
            Exercicio boss = new Exercicio();
            boss.setCodigo("N1-M01-B0" + i);
            boss.setModulo(modulo);
            boss.setOrdem(10 + i);
            boss.setTipo(TipoExercicio.MULTIPLA_ESCOLHA);
            boss.setDificuldade((short) 1);
            boss.setBoss(true);
            boss.setPublico("{\"enunciado\":\"boss " + i + "\",\"opcoes\":["
                    + "{\"id\":\"A\",\"texto\":\"a\"},{\"id\":\"B\",\"texto\":\"b\"}],"
                    + "\"dicasDisponiveis\":0,\"conceitos\":[\"boss\"]}");
            boss.setGabarito("{\"respostaCorreta\":\"B\",\"explicacao\":\"ok\"}");
            boss.setAtivo(true);
            exercicioRepository.save(boss);
        }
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
