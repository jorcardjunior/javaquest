package br.com.academiadosdevs.javaquest.servico;

import br.com.academiadosdevs.javaquest.dominio.Exercicio;
import br.com.academiadosdevs.javaquest.dominio.Modulo;
import br.com.academiadosdevs.javaquest.dominio.ProgressoModulo;
import br.com.academiadosdevs.javaquest.dominio.Tentativa;
import br.com.academiadosdevs.javaquest.dominio.TipoExercicio;
import br.com.academiadosdevs.javaquest.dominio.Usuario;
import br.com.academiadosdevs.javaquest.regras.RegrasDoDesafioDoDia;
import br.com.academiadosdevs.javaquest.repositorio.ExercicioRepository;
import br.com.academiadosdevs.javaquest.repositorio.ModuloRepository;
import br.com.academiadosdevs.javaquest.repositorio.ProgressoModuloRepository;
import br.com.academiadosdevs.javaquest.repositorio.TentativaRepository;
import br.com.academiadosdevs.javaquest.repositorio.UsuarioRepository;
import br.com.academiadosdevs.javaquest.web.DesafioDoDiaDto;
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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Desafio do dia (doc 05, seção 4.3 — EVOLUCAO-3 E3-7), contra o banco de
 * verdade: pool dos módulos disponíveis (fallback de dificuldade), escolha
 * determinística pela data, reconstrução da disponibilidade por
 * {@code concluido_em}, status de hoje e sequência de desafios.
 *
 * <p>O fixture de teste não tem d5/d4 em lugar nenhum: num estado fresco o
 * pool cai no d2 do único módulo disponível (N1-M01 tem 001 d1 e 002 d2).
 * Os exercícios "DF-" criados nos testes controlam o pool (rollback do
 * {@code @Transactional} os remove).</p>
 */
@SpringBootTest
@Transactional
class DesafioDoDiaServiceTest {

    private static final ZoneId ZONA = ZoneId.of("America/Sao_Paulo");

    @DynamicPropertySource
    static void ligarExemplos(DynamicPropertyRegistry registro) {
        registro.add("app.conteudo.incluir-exemplos", () -> "true");
    }

    @Autowired
    private DesafioDoDiaService desafioDoDiaService;

    @Autowired
    private ExercicioRepository exercicioRepository;

    @Autowired
    private ModuloRepository moduloRepository;

    @Autowired
    private ProgressoModuloRepository progressoModuloRepository;

    @Autowired
    private TentativaRepository tentativaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Test
    void semSinteseLibradaCAiNoFallbackDeDificuldade() {
        // Fixture sem d5/d4/d3 no módulo disponível: o pool cai no d2 —
        // N1-M01-002 é o único exercício disponível no estado fresco.
        DesafioDoDiaDto dto = desafioDoDiaService.hoje();

        assertEquals("N1-M01-002", dto.exercicio().codigo());
        assertEquals("N1-M01", dto.moduloCodigo());
        assertFalse(dto.respondidoHoje());
        assertFalse(dto.acertouHoje());
        assertEquals(0, dto.sequenciaDesafios());
        // Mesmo dia, mesma escolha (o contrato do dia é estável).
        assertEquals(dto.exercicio().codigo(), desafioDoDiaService.hoje().exercicio().codigo());
    }

    @Test
    void poolDeSinteseVenceExcluiModulosBloqueadosEEhDeterministico() {
        LocalDate hoje = LocalDate.now(ZONA);
        criarExercicio("DF-01", "N1-M01", 301, 5);
        criarExercicio("DF-02", "N1-M01", 302, 5);
        criarExercicio("DF-03", "N1-M01", 303, 5);
        criarExercicio("DF-B1", "N1-M02", 301, 5); // módulo bloqueado: fora do pool

        List<String> pool = List.of("DF-01", "DF-02", "DF-03");
        String esperado = pool.get(RegrasDoDesafioDoDia.indiceDoDia(hoje, pool.size()));

        DesafioDoDiaDto dto = desafioDoDiaService.hoje();
        assertEquals(esperado, dto.exercicio().codigo(), "pool d5 dos módulos disponíveis");
        assertEquals("N1-M01", dto.moduloCodigo());
        assertEquals(esperado, desafioDoDiaService.hoje().exercicio().codigo(), "estável no dia");
        assertEquals(0, desafioDoDiaService.sequenciaDeDesafios(), "sem tentativas: sequência 0");
    }

    @Test
    void concluirOModuloAnteriorAmpliaOPool() {
        LocalDate hoje = LocalDate.now(ZONA);
        criarExercicio("DF-01", "N1-M01", 301, 5);
        criarExercicio("DF-02", "N1-M01", 302, 5);
        criarExercicio("DF-B1", "N1-M02", 301, 5);

        // N1-M01 concluído hoje: N1-M02 fica disponível e entra no pool.
        concluirModulo("N1-M01", hoje);

        List<String> pool = List.of("DF-01", "DF-02", "DF-B1");
        String esperado = pool.get(RegrasDoDesafioDoDia.indiceDoDia(hoje, pool.size()));
        assertEquals(esperado, desafioDoDiaService.hoje().exercicio().codigo());
    }

    @Test
    void statusDeHojeESequenciaSeguemAsTentativas() {
        LocalDate hoje = LocalDate.now(ZONA);
        criarExercicio("DF-01", "N1-M01", 301, 5);
        criarExercicio("DF-02", "N1-M01", 302, 5);
        List<String> pool = List.of("DF-01", "DF-02");
        String desafioHoje = pool.get(RegrasDoDesafioDoDia.indiceDoDia(hoje, pool.size()));
        String desafioOntem = pool.get(RegrasDoDesafioDoDia.indiceDoDia(hoje.minusDays(1), pool.size()));

        // Errou hoje: respondido, não acertado, sequência zerada.
        criarTentativa(desafioHoje, false, hoje);
        DesafioDoDiaDto dto = desafioDoDiaService.hoje();
        assertTrue(dto.respondidoHoje());
        assertFalse(dto.acertouHoje());
        assertEquals(0, dto.sequenciaDesafios());

        // Acertou hoje (+ ontem): sequência 2 — e o perfil enxerga o mesmo número.
        criarTentativa(desafioHoje, true, hoje);
        criarTentativa(desafioOntem, true, hoje.minusDays(1));
        dto = desafioDoDiaService.hoje();
        assertTrue(dto.respondidoHoje());
        assertTrue(dto.acertouHoje());
        assertEquals(2, dto.sequenciaDesafios());
        assertEquals(2, desafioDoDiaService.sequenciaDeDesafios());
    }

    @Test
    void hojeEmAndamentoNaoQuebraASequencia() {
        LocalDate hoje = LocalDate.now(ZONA);
        criarExercicio("DF-01", "N1-M01", 301, 5);
        criarExercicio("DF-02", "N1-M01", 302, 5);
        List<String> pool = List.of("DF-01", "DF-02");
        String desafioOntem = pool.get(RegrasDoDesafioDoDia.indiceDoDia(hoje.minusDays(1), pool.size()));
        String desafioAnteontem = pool.get(RegrasDoDesafioDoDia.indiceDoDia(hoje.minusDays(2), pool.size()));

        criarTentativa(desafioOntem, true, hoje.minusDays(1));
        criarTentativa(desafioAnteontem, true, hoje.minusDays(2));

        // Nada hoje ainda: a sequência conta até ontem (mesma semântica do
        // streak de estudo).
        assertEquals(2, desafioDoDiaService.hoje().sequenciaDesafios());
    }

    @Test
    void diaSemPoolEmNenhumaDificuldadeLanca404() {
        // Tira os únicos exercícios do módulo disponível: pool vazio em toda
        // a dificuldade (os demais módulos do fixture estão bloqueados).
        for (String codigo : List.of("N1-M01-001", "N1-M01-002")) {
            Exercicio exercicio = exercicioRepository.findById(codigo).orElseThrow();
            exercicio.setAtivo(false);
            exercicioRepository.save(exercicio);
        }
        assertThrows(NaoEncontradoException.class, () -> desafioDoDiaService.hoje());
        // O perfil não quebra: sequência 0 quando não há desafio.
        assertEquals(0, desafioDoDiaService.sequenciaDeDesafios());
    }

    private void criarExercicio(String codigo, String codigoModulo, int ordem, int dificuldade) {
        Modulo modulo = moduloRepository.findById(codigoModulo).orElseThrow();
        Exercicio exercicio = new Exercicio();
        exercicio.setCodigo(codigo);
        exercicio.setModulo(modulo);
        exercicio.setOrdem(ordem);
        exercicio.setTipo(TipoExercicio.MULTIPLA_ESCOLHA);
        exercicio.setDificuldade((short) dificuldade);
        exercicio.setBoss(false);
        exercicio.setPublico("{\"enunciado\":\"enunciado " + codigo
                + "\",\"conceitos\":[\"conceito\"],\"dicasDisponiveis\":0}");
        exercicio.setGabarito("{\"respostaCorreta\":\"A\",\"explicacao\":\"ok\"}");
        exercicio.setAtivo(true);
        exercicioRepository.save(exercicio);
    }

    private void concluirModulo(String codigoModulo, LocalDate dia) {
        ProgressoModulo progresso = new ProgressoModulo();
        progresso.setUsuarioId(1L);
        progresso.setModuloCodigo(codigoModulo);
        progresso.setBossAprovado(true);
        progresso.setConcluidoEm(dia.atTime(9, 0).atZone(ZONA).toOffsetDateTime());
        progressoModuloRepository.save(progresso);
    }

    private void criarTentativa(String codigoExercicio, boolean correto, LocalDate dia) {
        Usuario usuario = usuarioRepository.findById(1L).orElseThrow();
        Exercicio exercicio = exercicioRepository.findById(codigoExercicio).orElseThrow();
        Tentativa tentativa = new Tentativa();
        tentativa.setUsuario(usuario);
        tentativa.setExercicio(exercicio);
        tentativa.setCorreto(correto);
        tentativa.setResposta("{}");
        tentativa.setDicasUsadas((short) 0);
        tentativa.setPrimeiraTentativa(true);
        tentativa.setXpGanho(0);
        tentativa.setCriadoEm(dia.atTime(10, 0).atZone(ZONA).toOffsetDateTime());
        tentativaRepository.save(tentativa);
    }
}