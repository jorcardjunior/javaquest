package br.com.academiadosdevs.javaquest.servico;

import br.com.academiadosdevs.javaquest.dominio.Exercicio;
import br.com.academiadosdevs.javaquest.dominio.Modulo;
import br.com.academiadosdevs.javaquest.dominio.RevisaoItem;
import br.com.academiadosdevs.javaquest.dominio.Tentativa;
import br.com.academiadosdevs.javaquest.dominio.TipoExercicio;
import br.com.academiadosdevs.javaquest.dominio.Usuario;
import br.com.academiadosdevs.javaquest.regras.RespostaInvalidaException;
import br.com.academiadosdevs.javaquest.repositorio.ExercicioRepository;
import br.com.academiadosdevs.javaquest.repositorio.ModuloRepository;
import br.com.academiadosdevs.javaquest.repositorio.RevisaoItemRepository;
import br.com.academiadosdevs.javaquest.repositorio.TentativaRepository;
import br.com.academiadosdevs.javaquest.repositorio.UsuarioRepository;
import br.com.academiadosdevs.javaquest.servico.ExercicioService.Fase;
import br.com.academiadosdevs.javaquest.web.DicaDto;
import br.com.academiadosdevs.javaquest.web.ExecucaoRequest;
import br.com.academiadosdevs.javaquest.web.ExecucaoResultadoDto;
import br.com.academiadosdevs.javaquest.web.ExercicioDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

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
    private ModuloRepository moduloRepository;

    @Autowired
    private RevisaoItemRepository revisaoItemRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @MockitoBean
    private ExecutorDeCodigo executorDeCodigo;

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
    void porCodigoDevolveODtoPublicoDoExercicioExistente() throws Exception {
        ExercicioDto dto = exercicioService.porCodigo("N1-M01-001");

        assertEquals("N1-M01-001", dto.codigo());
        assertNotNull(dto.enunciado());
        // O deep link do desafio (E3-7) serve o mesmo contrato público do
        // /proximo: nada do gabarito (R9).
        String json = mapper.writeValueAsString(dto);
        for (String proibido : SeparadorDeGabarito.CAMPOS_PROIBIDOS_NO_PUBLICO) {
            assertFalse(json.contains("\"" + proibido + "\""), "vazou " + proibido + " no DTO");
        }
    }

    @Test
    void porCodigoDeExercicioInexistenteLanca404() {
        assertThrows(NaoEncontradoException.class,
                () -> exercicioService.porCodigo("NAO-EXISTE"));
    }

    @Test
    void montarDtoCodigoCarregaEsqueletoECasosVisiveis() {
        Exercicio exercicio = new Exercicio();
        exercicio.setCodigo("N1-M04-090");
        exercicio.setTipo(TipoExercicio.CODIGO);
        exercicio.setDificuldade((short) 3);
        exercicio.setBoss(false);
        exercicio.setPublico("""
                {"enunciado":"Some dois numeros.",
                 "esqueleto":"public class Main { }",
                 "dicasDisponiveis":2,
                 "conceitos":["Scanner"],
                 "casosVisiveis":[{"entrada":"3 5","saidaEsperada":"8"},
                                  {"entrada":"1 1","saidaEsperada":"2"}]}
                """);

        ExercicioDto dto = exercicioService.montarDto(exercicio);

        assertEquals("public class Main { }", dto.esqueleto());
        assertNotNull(dto.casosVisiveis());
        assertEquals(2, dto.casosVisiveis().size());
        assertEquals("3 5", dto.casosVisiveis().get(0).entrada());
        assertEquals("8", dto.casosVisiveis().get(0).saidaEsperada());

        String json = mapper.writeValueAsString(dto);
        assertTrue(json.contains("\"esqueleto\""));
        assertTrue(json.contains("\"casosVisiveis\""));
        assertFalse(json.contains("\"solucaoReferencia\""));
        assertFalse(json.contains("\"respostaCorreta\""));
    }

    @Test
    void montarDtoCodigoSemEsqueletoCarregaEtapas() {
        // Fading + planejamento (EVOLUCAO-3 E3-4): sem esqueleto a chave some
        // do DTO; as etapas (opcional) chegam ao frontend.
        Exercicio exercicio = new Exercicio();
        exercicio.setCodigo("N1-M03-017");
        exercicio.setTipo(TipoExercicio.CODIGO);
        exercicio.setDificuldade((short) 2);
        exercicio.setBoss(false);
        exercicio.setPublico("""
                {"enunciado":"Problema real sem esqueleto.",
                 "dicasDisponiveis":3,
                 "conceitos":["condicionais"],
                 "etapas":["ler o valor","decidir","imprimir"],
                 "casosVisiveis":[{"entrada":"10","saidaEsperada":"10"}]}
                """);

        ExercicioDto dto = exercicioService.montarDto(exercicio);

        assertNull(dto.esqueleto(), "sem esqueleto o DTO não tem a chave");
        assertNotNull(dto.etapas());
        assertEquals(3, dto.etapas().size());
        assertEquals("decidir", dto.etapas().get(1));

        String json = mapper.writeValueAsString(dto);
        assertTrue(json.contains("\"etapas\""));
        assertFalse(json.contains("\"esqueleto\""));
    }

    @Test
    void montarDtoDeTipoSimplesNaoCarregaCamposDeCodigo() {
        Exercicio exercicio = exercicioRepository.findById("N1-M01-001").orElseThrow();

        ExercicioDto dto = exercicioService.montarDto(exercicio);

        assertNull(dto.esqueleto());
        assertNull(dto.casosVisiveis());
        assertNull(dto.rastreio(), "tipo simples não traz traço passo a passo");
    }

    @Test
    void montarDtoDiagnosticoCarregaPilhaECodigoComBug() {
        // EVOLUCAO-3 E3-5: a pilha de execução real é pública (é o enunciado);
        // respostaCorreta/explicacao nunca chegam ao DTO.
        Exercicio exercicio = new Exercicio();
        exercicio.setCodigo("N1-M06-090");
        exercicio.setTipo(TipoExercicio.DIAGNOSTICO);
        exercicio.setDificuldade((short) 3);
        exercicio.setBoss(false);
        exercicio.setPublico("""
                {"enunciado":"Leia a pilha e escolha a causa do erro.",
                 "codigoFonte":"public class Main { /* com bug */ }",
                 "pilha":"Exception in thread \\"main\\" java.lang.NullPointerException\\n\\tat Main.main(Main.java:7)",
                 "dicasDisponiveis":2,
                 "conceitos":["depuração"],
                 "opcoes":[{"id":"A","texto":"causa um"},{"id":"B","texto":"causa dois"}]}
                """);

        ExercicioDto dto = exercicioService.montarDto(exercicio);

        assertEquals("Exception in thread \"main\" java.lang.NullPointerException",
                dto.pilha().split("\n")[0], "a pilha chega inteira ao frontend");
        assertEquals(2, dto.opcoes().size());

        String json = mapper.writeValueAsString(dto);
        assertTrue(json.contains("\"pilha\""));
        assertFalse(json.contains("\"respostaCorreta\""));
        assertFalse(json.contains("\"explicacao\""));
    }

    @Test
    void montarDtoSaidaDoCodigoCarregaRastreio() {
        // EVOLUCAO-3 E3-6: o traço passo a passo é apoio público (sem
        // correção); chega ao frontend com linha, explicacao, estado e
        // saidaAcumulada de cada passo.
        Exercicio exercicio = new Exercicio();
        exercicio.setCodigo("N1-M05-090");
        exercicio.setTipo(TipoExercicio.SAIDA_DO_CODIGO);
        exercicio.setDificuldade((short) 1);
        exercicio.setBoss(false);
        exercicio.setPublico("""
                {"enunciado":"O que o programa imprime?",
                  "codigoFonte":"public class Main { /* ... */ }",
                  "opcoes":[{"id":"A","texto":"12"},{"id":"B","texto":"11"}],
                  "dicasDisponiveis":3,
                  "conceitos":["rastreio"],
                  "rastreio":[
                    {"linha":3,"explicacao":"x começa valendo 5.",
                     "estado":[{"variavel":"x","valor":"5"}],"saidaAcumulada":""},
                    {"linha":6,"explicacao":"imprime o valor de x.",
                     "estado":[{"variavel":"x","valor":"12"}],"saidaAcumulada":"12"}]}
                """);

        ExercicioDto dto = exercicioService.montarDto(exercicio);

        assertNotNull(dto.rastreio());
        assertEquals(2, dto.rastreio().size());
        assertEquals(3, dto.rastreio().get(0).linha());
        assertEquals("x começa valendo 5.", dto.rastreio().get(0).explicacao());
        assertEquals("x", dto.rastreio().get(0).estado().get(0).variavel());
        assertEquals("5", dto.rastreio().get(0).estado().get(0).valor());
        assertEquals("", dto.rastreio().get(0).saidaAcumulada());
        assertEquals("12", dto.rastreio().get(1).saidaAcumulada());

        String json = mapper.writeValueAsString(dto);
        assertTrue(json.contains("\"rastreio\""));
        assertFalse(json.contains("\"respostaCorreta\""));
    }

    @Test
    void executarRodaSoOsCasosVisiveisEDevolveTudoPorCaso() {
        criarExercicioCodigo("N1-M01-COD9", 990);
        given(executorDeCodigo.executar(anyString(), anyList()))
                .willReturn(new ExecutorDeCodigo.Execucao(true, null, List.of(
                        new ExecutorDeCodigo.Resultado(1, true, "8\n", null, 82, 38688),
                        new ExecutorDeCodigo.Resultado(2, true, "2\n", null, 90, 38500))));

        ExecucaoResultadoDto dto = exercicioService.executar("N1-M01-COD9",
                new ExecucaoRequest("public class Main { }"));

        verify(executorDeCodigo).executar("public class Main { }",
                List.of(new ExecutorDeCodigo.Caso("3 5", "8"),
                        new ExecutorDeCodigo.Caso("1 1", "2")));
        assertTrue(dto.compilou());
        assertNull(dto.erroCompilacao());
        assertEquals(2, dto.resultados().size());
        assertEquals("3 5", dto.resultados().get(0).entrada());
        assertEquals("8", dto.resultados().get(0).saidaEsperada());
        assertEquals("8\n", dto.resultados().get(0).saidaUsuario());
        assertEquals(Integer.valueOf(82), dto.resultados().get(0).tempoMs());
        assertEquals(Integer.valueOf(38688), dto.resultados().get(0).memoriaKb());
        assertNull(dto.resultados().get(0).mensagem());
    }

    @Test
    void executarEmExercicioDeOutroTipoERespostaInvalida() {
        assertThrows(RespostaInvalidaException.class,
                () -> exercicioService.executar("N1-M01-001", new ExecucaoRequest("qualquer coisa")));
    }

    @Test
    void executarRejeitaCodigoVazioEDemasiadoGrande() {
        criarExercicioCodigo("N1-M01-COD9", 990);

        assertThrows(RespostaInvalidaException.class,
                () -> exercicioService.executar("N1-M01-COD9", new ExecucaoRequest("")));
        assertThrows(RespostaInvalidaException.class,
                () -> exercicioService.executar("N1-M01-COD9", new ExecucaoRequest("x".repeat(10001))));
        verifyNoInteractions(executorDeCodigo);
    }

    @Test
    void executarEmExercicioInexistenteLanca404() {
        assertThrows(NaoEncontradoException.class,
                () -> exercicioService.executar("ZZZ-9999", new ExecucaoRequest("x")));
    }

    @Test
    void executarEmCorrijaRodaOsCasosVisiveis() {
        // EVOLUCAO-3 E3-5: CORRIJA reusa o pipeline do CODIGO no botão Executar
        // (casos visíveis, Judge0) — sem XP, sem streak, sem revisão.
        criarExercicioCorrija("N1-M01-COR9", 991);
        given(executorDeCodigo.executar(anyString(), anyList()))
                .willReturn(new ExecutorDeCodigo.Execucao(true, null, List.of(
                        new ExecutorDeCodigo.Resultado(1, false, "6\n", "diferente", 80, 38000),
                        new ExecutorDeCodigo.Resultado(2, true, "1\n", null, 90, 38500))));

        ExecucaoResultadoDto dto = exercicioService.executar("N1-M01-COR9",
                new ExecucaoRequest("public class Main { }"));

        verify(executorDeCodigo).executar("public class Main { }",
                List.of(new ExecutorDeCodigo.Caso("4", "10"),
                        new ExecutorDeCodigo.Caso("1", "1")));
        assertEquals(2, dto.resultados().size());
        assertFalse(dto.resultados().get(0).passou());
        assertTrue(dto.resultados().get(1).passou());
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

    @Test
    void bossReprovadoLiberaNovaTentativaAposCincoRevisoesDoCaderno() {
        criarBossDoModulo(5);
        for (Exercicio regular
                : exercicioRepository.findByModuloCodigoAndBossFalseAndAtivoTrueOrderByOrdem("N1-M01")) {
            responder(regular, true);
        }

        // 5 itens do Caderno criados ANTES da tentativa de boss: nao contam.
        List<Exercicio> paraRever = new ArrayList<>();
        for (String codigo : List.of("N1-M02", "N1-M03", "N1-M04")) {
            paraRever.addAll(exercicioRepository
                    .findByModuloCodigoAndBossFalseAndAtivoTrueOrderByOrdem(codigo));
        }
        assertEquals(6, paraRever.size(), "os exemplos tem 6 exercicios fora de N1-M01");
        paraRever = paraRever.subList(0, 5);
        for (Exercicio exercicio : paraRever) {
            responder(exercicio, false);
            RevisaoItem item = new RevisaoItem();
            item.setUsuarioId(1L);
            item.setExercicioCodigo(exercicio.getCodigo());
            item.setCaixa((short) 1);
            item.setProximaRevisao(LocalDate.now().plusDays(1));
            revisaoItemRepository.save(item);
        }

        // Tentativa 1 do boss: 3 de 5, reprovada (insercao direta: sem aprovacao).
        for (int i = 1; i <= 5; i++) {
            Exercicio boss = exercicioRepository.findById("N1-M01-B0" + i).orElseThrow();
            responder(boss, i <= 3);
        }

        assertTrue(exercicioService.proximo("N1-M01", Fase.BOSS).isEmpty(),
                "sem 5 revisoes depois da tentativa: so amanhã");

        // 5 revisoes do Caderno depois da tentativa: nova tentativa hoje.
        for (Exercicio exercicio : paraRever) {
            responder(exercicio, true);
        }

        Optional<ExercicioDto> reaberto = exercicioService.proximo("N1-M01", Fase.BOSS);
        assertTrue(reaberto.isPresent(), "5 revisoes depois da tentativa liberam de novo");
        assertEquals("N1-M01-B01", reaberto.get().codigo(), "recomeça do primeiro");

        responder(exercicioRepository.findById("N1-M01-B01").orElseThrow(), true);
        Optional<ExercicioDto> seguinte = exercicioService.proximo("N1-M01", Fase.BOSS);
        assertTrue(seguinte.isPresent());
        assertEquals("N1-M01-B02", seguinte.get().codigo(),
                "a resposta nova de B01 fica apos o desbloqueio; B02 ainda vale");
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

    private void criarExercicioCodigo(String codigo, int ordem) {
        Modulo modulo = moduloRepository.findById("N1-M01").orElseThrow();
        Exercicio exercicio = new Exercicio();
        exercicio.setCodigo(codigo);
        exercicio.setModulo(modulo);
        exercicio.setOrdem(ordem);
        exercicio.setTipo(TipoExercicio.CODIGO);
        exercicio.setDificuldade((short) 1);
        exercicio.setBoss(false);
        exercicio.setPublico("""
                {"enunciado":"Some dois numeros.",
                 "esqueleto":"public class Main { }",
                 "dicasDisponiveis":1,
                 "conceitos":["Scanner"],
                 "casosVisiveis":[{"entrada":"3 5","saidaEsperada":"8"},
                                  {"entrada":"1 1","saidaEsperada":"2"}]}
                """);
        exercicio.setGabarito("""
                {"casos":[{"entrada":"3 5","saidaEsperada":"8","visivel":true},
                          {"entrada":"1 1","saidaEsperada":"2","visivel":true},
                          {"entrada":"2 3","saidaEsperada":"5","visivel":false}],
                 "solucaoReferencia":"public class Main { }",
                 "explicacao":"Use a soma com +.",
                 "dicas":["Procure pelo operador +."]}
                """);
        exercicio.setAtivo(true);
        exercicioRepository.save(exercicio);
    }

    private void criarExercicioCorrija(String codigo, int ordem) {
        // EVOLUCAO-3 E3-5: CORRIJA — o público traz o codigoFonte COM BUG
        // (ponto de partida do editor) e os casos visíveis derivados.
        Modulo modulo = moduloRepository.findById("N1-M01").orElseThrow();
        Exercicio exercicio = new Exercicio();
        exercicio.setCodigo(codigo);
        exercicio.setModulo(modulo);
        exercicio.setOrdem(ordem);
        exercicio.setTipo(TipoExercicio.CORRIJA);
        exercicio.setDificuldade((short) 2);
        exercicio.setBoss(false);
        exercicio.setPublico("""
                {"enunciado":"O programa tem um defeito: os testes falham. Conserte.",
                 "codigoFonte":"public class Main { /* com bug */ }",
                 "dicasDisponiveis":1,
                 "conceitos":["laços"],
                 "casosVisiveis":[{"entrada":"4","saidaEsperada":"10"},
                                  {"entrada":"1","saidaEsperada":"1"}]}
                """);
        exercicio.setGabarito("""
                {"casos":[{"entrada":"4","saidaEsperada":"10","visivel":true},
                          {"entrada":"1","saidaEsperada":"1","visivel":true},
                          {"entrada":"2","saidaEsperada":"2","visivel":false}],
                 "solucaoReferencia":"public class Main { /* consertado */ }",
                 "explicacao":"O laco parou antes do n.",
                 "dicas":["Procure o <= no laco."]}
                """);
        exercicio.setAtivo(true);
        exercicioRepository.save(exercicio);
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
