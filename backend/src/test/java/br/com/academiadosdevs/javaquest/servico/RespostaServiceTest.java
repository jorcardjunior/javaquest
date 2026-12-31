package br.com.academiadosdevs.javaquest.servico;

import br.com.academiadosdevs.javaquest.dominio.Exercicio;
import br.com.academiadosdevs.javaquest.dominio.Modulo;
import br.com.academiadosdevs.javaquest.dominio.RevisaoItem;
import br.com.academiadosdevs.javaquest.dominio.StatusModulo;
import br.com.academiadosdevs.javaquest.dominio.Tentativa;
import br.com.academiadosdevs.javaquest.dominio.TipoExercicio;
import br.com.academiadosdevs.javaquest.dominio.TipoModulo;
import br.com.academiadosdevs.javaquest.dominio.Usuario;
import br.com.academiadosdevs.javaquest.regras.RespostaInvalidaException;
import br.com.academiadosdevs.javaquest.repositorio.ExercicioRepository;
import br.com.academiadosdevs.javaquest.repositorio.ModuloRepository;
import br.com.academiadosdevs.javaquest.repositorio.RevisaoItemRepository;
import br.com.academiadosdevs.javaquest.repositorio.TentativaRepository;
import br.com.academiadosdevs.javaquest.repositorio.UsuarioRepository;
import br.com.academiadosdevs.javaquest.web.AutoexplicacaoRequest;
import br.com.academiadosdevs.javaquest.web.RespostaRequest;
import br.com.academiadosdevs.javaquest.web.ResultadoCasoDto;
import br.com.academiadosdevs.javaquest.web.ResultadoDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Fluxo completo de resposta: correção, XP, streak, revisão e progresso.
 */
@SpringBootTest
@Transactional
class RespostaServiceTest {

    private static final ZoneId ZONA = ZoneId.of("America/Sao_Paulo");
    private static final String EXERCICIO = "N1-M01-001";
    private static final String EXERCICIO_2 = "N1-M01-002";

    @DynamicPropertySource
    static void ligarExemplos(DynamicPropertyRegistry registro) {
        registro.add("app.conteudo.incluir-exemplos", () -> "true");
    }

    private final ObjectMapper mapper = new ObjectMapper();

    @Autowired
    private RespostaService respostaService;

    @Autowired
    private ExercicioRepository exercicioRepository;

    @Autowired
    private TentativaRepository tentativaRepository;

    @Autowired
    private RevisaoItemRepository revisaoItemRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ModuloRepository moduloRepository;

    @Autowired
    private TrilhaService trilhaService;

    @MockitoBean
    private ExecutorDeCodigo executorDeCodigo;

    @Test
    void respostaErradaNaoDaXpEVaiParaARevisao() {
        ResultadoDto resultado = respostaService.responder(EXERCICIO, enviar("A", 0));

        assertFalse(resultado.correto());
        assertEquals(0, resultado.xpGanho());
        assertEquals(0, resultado.xpTotal());
        assertEquals(1, resultado.nivelJogador());
        assertFalse(resultado.subiuDeNivel());
        assertEquals(1, resultado.streakAtual());
        assertTrue(resultado.entrouNaRevisao());
        assertFalse(resultado.moduloConcluido());
        assertFalse(resultado.bossLiberado());

        assertNotNull(resultado.respostaCorreta(), "a resposta certa so sai depois de responder");
        assertEquals("B", resultado.respostaCorreta().id());
        assertFalse(resultado.explicacao().isBlank());

        assertEquals(1, resultado.conquistasNovas().size());
        assertEquals("PRIMEIRO_PASSO", resultado.conquistasNovas().get(0).codigo());

        RevisaoItem item = revisaoItemRepository
                .findByUsuarioIdAndExercicioCodigo(1L, EXERCICIO).orElseThrow();
        assertEquals(1, item.getCaixa());
        assertEquals(LocalDate.now(ZONA).plusDays(1), item.getProximaRevisao());

        List<Tentativa> tentativas = tentativaRepository
                .findByUsuarioIdAndExercicioCodigoOrderByCriadoEmDesc(1L, EXERCICIO);
        assertEquals(1, tentativas.size());
        assertFalse(tentativas.get(0).isCorreto());
        assertTrue(tentativas.get(0).isPrimeiraTentativa());
    }

    @Test
    void confiancaDeclaradaEhPersistidaNaTentativa() {
        RespostaRequest pedido = new RespostaRequest(
                new RespostaRequest.RespostaCampo("A", null), 0, 1500, null, 3);

        respostaService.responder(EXERCICIO, pedido);

        Tentativa tentativa = tentativaRepository
                .findByUsuarioIdAndExercicioCodigoOrderByCriadoEmDesc(1L, EXERCICIO).get(0);
        assertEquals(3, tentativa.getConfianca().shortValue(), "confianca declarada fica na tentativa (E3-2)");
    }

    @Test
    void confiancaForaDaFaixaEhRejeitada() {
        RespostaRequest pedido = new RespostaRequest(
                new RespostaRequest.RespostaCampo("A", null), 0, 1500, null, 4);

        assertThrows(RespostaInvalidaException.class,
                () -> respostaService.responder(EXERCICIO, pedido));
    }

    @Test
    void autoexplicacaoAtualizaAUltimaTentativaErrada() {
        respostaService.responder(EXERCICIO, enviar("A", 0)); // errada

        respostaService.registrarAutoexplicacao(EXERCICIO,
                new AutoexplicacaoRequest("LEI_COM_PRESSA", "Li com pressa e esqueci a condicao."));

        Tentativa tentativa = tentativaRepository
                .findByUsuarioIdAndExercicioCodigoOrderByCriadoEmDesc(1L, EXERCICIO).get(0);
        assertEquals("LEI_COM_PRESSA", tentativa.getAutoexplicacaoOpcao(),
                "opcao da autoexplicacao fica na tentativa (E3-3)");
        assertEquals("Li com pressa e esqueci a condicao.", tentativa.getAutoexplicacaoTexto());
    }

    @Test
    void autoexplicacaoVaiParaAErradaMaisRecenteMesmoDepoisDeAcerto() {
        respostaService.responder(EXERCICIO, enviar("A", 0)); // errada (1a)
        respostaService.responder(EXERCICIO, enviar("B", 0)); // certa (2a)

        respostaService.registrarAutoexplicacao(EXERCICIO,
                new AutoexplicacaoRequest(null, "so texto livre"));

        Tentativa errada = tentativaRepository
                .findByUsuarioIdAndExercicioCodigoOrderByCriadoEmDesc(1L, EXERCICIO).stream()
                .filter(tentativa -> !tentativa.isCorreto())
                .findFirst()
                .orElseThrow();
        assertEquals("so texto livre", errada.getAutoexplicacaoTexto(),
                "a autoexplicacao vai para a tentativa ERRADA mais recente (E3-3)");
    }

    @Test
    void autoexplicacaoSemTentativaErradaDa404() {
        respostaService.responder(EXERCICIO, enviar("B", 0)); // certa

        assertThrows(NaoEncontradoException.class,
                () -> respostaService.registrarAutoexplicacao(EXERCICIO,
                        new AutoexplicacaoRequest("LEI_COM_PRESSA", null)));
    }

    @Test
    void autoexplicacaoExigeAoMenosUmaOpcaoOuTexto() {
        assertThrows(RespostaInvalidaException.class,
                () -> respostaService.registrarAutoexplicacao(EXERCICIO,
                        new AutoexplicacaoRequest(null, null)));
        assertThrows(RespostaInvalidaException.class,
                () -> respostaService.registrarAutoexplicacao(EXERCICIO,
                        new AutoexplicacaoRequest("   ", "  ")));
    }

    @Test
    void autoexplicacaoRespeitaLimitesDeTamanho() {
        assertThrows(RespostaInvalidaException.class,
                () -> respostaService.registrarAutoexplicacao(EXERCICIO,
                        new AutoexplicacaoRequest("x".repeat(65), null)));
        assertThrows(RespostaInvalidaException.class,
                () -> respostaService.registrarAutoexplicacao(EXERCICIO,
                        new AutoexplicacaoRequest(null, "x".repeat(2001))));
    }

    @Test
    void autoexplicacaoDeExercicioInexistenteDa404() {
        assertThrows(NaoEncontradoException.class,
                () -> respostaService.registrarAutoexplicacao("N1-M01-ZZZ",
                        new AutoexplicacaoRequest("LEI_COM_PRESSA", null)));
    }

    @Test
    void respostaCertaNaPrimeiraTentativaGanhaXp() {
        ResultadoDto resultado = respostaService.responder(EXERCICIO, enviar(respostaCerta(EXERCICIO), 0));

        assertTrue(resultado.correto());
        assertEquals(11, resultado.xpGanho(), "10 x 1,1 de streak");
        assertEquals(11, resultado.xpTotal());
        assertEquals(1, resultado.streakAtual());
        assertFalse(resultado.entrouNaRevisao());
        assertFalse(resultado.moduloConcluido());
        assertFalse(resultado.bossLiberado(), "falta o segundo regular");
        assertTrue(revisaoItemRepository.findByUsuarioIdAndExercicioCodigo(1L, EXERCICIO).isEmpty());
    }

    @Test
    void bossLiberaDepoisDeTodosRegularesCom80PorCento() {
        respostaService.responder(EXERCICIO, enviar(respostaCerta(EXERCICIO), 0));
        ResultadoDto segundo = respostaService.responder(EXERCICIO_2, enviar(respostaCerta(EXERCICIO_2), 0));

        assertTrue(segundo.correto());
        assertTrue(segundo.bossLiberado(), "2 de 2 corretos = 100%");
        assertTrue(segundo.xpGanho() > 0);
        assertEquals(11 + segundo.xpGanho(), segundo.xpTotal());
    }

    @Test
    void bossSoLiberaComTodosRegularesRespondidos() {
        respostaService.responder(EXERCICIO, enviar("A", 0));

        assertFalse(respostaService.responder(EXERCICIO_2, enviar("A", 0)).bossLiberado(),
                "errou o segundo: 50% < 80%");
    }

    @Test
    void formatoInvalidoRetorna422() {
        assertThrows(RespostaInvalidaException.class,
                () -> respostaService.responder(EXERCICIO, new RespostaRequest(null, 0, null, null)));
        assertThrows(RespostaInvalidaException.class,
                () -> respostaService.responder(EXERCICIO,
                        new RespostaRequest(new RespostaRequest.RespostaCampo(null, null), 5, null, null)));
        assertThrows(RespostaInvalidaException.class,
                () -> respostaService.responder(EXERCICIO,
                        new RespostaRequest(new RespostaRequest.RespostaCampo(null, List.of(0, 1)), 0, null, null)));
        assertTrue(tentativaRepository.findAll().isEmpty(), "nada pode ser gravado em 422");
    }

    @Test
    void exercicioInexistenteRetorna404() {
        assertThrows(NaoEncontradoException.class,
                () -> respostaService.responder("ZZZ-999", enviar("A", 0)));
    }

    @Test
    void streakDeOntemIncrementaEUsaFatorNoXp() {
        Usuario usuario = usuarioRepository.findById(1L).orElseThrow();
        usuario.setStreakAtual(3);
        usuario.setMaiorStreak(3);
        usuario.setUltimoDiaEstudo(LocalDate.now(ZONA).minusDays(1));
        usuarioRepository.save(usuario);

        ResultadoDto resultado = respostaService.responder(EXERCICIO, enviar(respostaCerta(EXERCICIO), 0));

        assertEquals(4, resultado.streakAtual());
        assertEquals(4, usuario.getMaiorStreak());
        assertEquals(14, resultado.xpGanho(), "10 x 1,4 de streak");
        assertEquals(1, resultado.nivelJogador());
    }

    @Test
    void acertoEmItemRevisadoSobeDeCaixa() {
        respostaService.responder(EXERCICIO, enviar("A", 0));
        ResultadoDto segundo = respostaService.responder(EXERCICIO, enviar(respostaCerta(EXERCICIO), 0));

        assertTrue(segundo.correto());
        assertTrue(segundo.entrouNaRevisao(), "item continua na revisao, subiu de caixa");
        assertEquals(5, segundo.xpGanho(), "segunda tentativa: metade do base");

        RevisaoItem item = revisaoItemRepository
                .findByUsuarioIdAndExercicioCodigo(1L, EXERCICIO).orElseThrow();
        assertEquals(2, item.getCaixa());
        assertEquals(LocalDate.now(ZONA).plusDays(3), item.getProximaRevisao());
    }

    @Test
    void dicaReduzXP() {
        ResultadoDto comDica = respostaService.responder(EXERCICIO, enviar(respostaCerta(EXERCICIO), 1));

        assertEquals(8, comDica.xpGanho(), "10 x 0,75 x 1,1");
    }

    @Test
    void bossDoModuloConcluiComQuatroDeCincoEDesbloqueiaOProximo() {
        criarBossDoModulo(5);

        respostaService.responder(EXERCICIO, enviar(respostaCerta(EXERCICIO), 0));
        assertTrue(respostaService.responder(EXERCICIO_2, enviar(respostaCerta(EXERCICIO_2), 0))
                .bossLiberado(), "regulares com 100% liberam o boss");

        ResultadoDto ultimo = null;
        for (int i = 1; i <= 5; i++) {
            String escolha = i <= 4 ? "B" : "A";
            ultimo = respostaService.responder("N1-M01-B0" + i, enviar(escolha, 0));
        }

        assertNotNull(ultimo);
        assertTrue(ultimo.moduloConcluido(), "4 de 5 no boss aprova o modulo");
        assertTrue(ultimo.xpGanho() >= 50, "inclui o bonus de modulo concluido");
        assertEquals(StatusModulo.CONCLUIDO, trilhaService.estadoDoModulo("N1-M01").status());
        assertTrue(trilhaService.estadoDoModulo("N1-M02").disponivel(),
                "modulo seguinte so desbloqueia com o anterior concluido");
        assertTrue(trilhaService.estadoDoModulo("N1-M02").disponivel()
                && !trilhaService.estadoDoModulo("N1-M02").concluido());
    }

    @Test
    void bossDoModuloReprovaComTresDeCincoENaoConclui() {
        criarBossDoModulo(5);
        respostaService.responder(EXERCICIO, enviar(respostaCerta(EXERCICIO), 0));
        respostaService.responder(EXERCICIO_2, enviar(respostaCerta(EXERCICIO_2), 0));

        ResultadoDto ultimo = null;
        for (int i = 1; i <= 5; i++) {
            String escolha = i <= 3 ? "B" : "A";
            ultimo = respostaService.responder("N1-M01-B0" + i, enviar(escolha, 0));
        }

        assertNotNull(ultimo);
        assertFalse(ultimo.moduloConcluido(), "3 de 5 reprova o boss");
        assertFalse(trilhaService.estadoDoModulo("N1-M01").concluido());
        assertFalse(trilhaService.estadoDoModulo("N1-M02").disponivel(),
                "sem aprovacao no boss o modulo seguinte continua bloqueado");
        assertEquals(0, ultimo.xpGanho(), "resposta errada nao da XP nem bonus");
    }

    @Test
    void bossDeNivelConcluidoDaBonusDe200() {
        // Decisao do Jorge (2026-12-27): modulo tipo BOSS concluido da o bonus
        // BONUS_NIVEL (200), em vez do BONUS_MODULO (50) do modulo normal.
        // Cenario: N1-M01 e o primeiro da trilha (sempre disponivel) e, para
        // modulo BOSS, o boss liberado = modulo disponivel (sem exigir os
        // regulares). Os 3 ultimos boss vem errados de proposito: resposta
        // errada nao da XP, entao o xpGanho final e o bonus puro (200 exatos).
        Modulo modulo = moduloRepository.findById("N1-M01").orElseThrow();
        modulo.setTipo(TipoModulo.BOSS);
        moduloRepository.save(modulo);
        criarBossDoModulo(10);

        ResultadoDto ultimo = null;
        for (int i = 1; i <= 10; i++) {
            String escolha = i <= 7 ? "B" : "A"; // 7 de 10 = minimo do boss de nivel
            ultimo = respostaService.responder(String.format("N1-M01-B%02d", i), enviar(escolha, 0));
        }

        assertNotNull(ultimo);
        assertTrue(ultimo.moduloConcluido(), "7 de 10 no boss de nivel aprova o modulo");
        assertEquals(200, RespostaService.BONUS_NIVEL, "bonus de boss de nivel e 200 (decisao do Jorge)");
        assertEquals(RespostaService.BONUS_NIVEL, ultimo.xpGanho(),
                "ultimo errado nao da XP: o ganho e o bonus puro de 200");
        assertEquals(StatusModulo.CONCLUIDO, trilhaService.estadoDoModulo("N1-M01").status());
    }

    @Test
    void respostaCodigoCertaGanhaXpRodaTodosOsCasosInclusiveOculto() {
        criarExercicioCodigoSintetico("N1-M01-CODX");
        String codigo = "public class Main { }";
        when(executorDeCodigo.executar(anyString(), anyList()))
                .thenReturn(new ExecutorDeCodigo.Execucao(true, null, List.of(
                        new ExecutorDeCodigo.Resultado(1, true, "14\n", null, 82, 38688),
                        new ExecutorDeCodigo.Resultado(2, true, "42\n", null, 90, 38500),
                        new ExecutorDeCodigo.Resultado(3, true, "10\n", null, 70, 38000))));

        ResultadoDto resultado = respostaService.responder("N1-M01-CODX",
                new RespostaRequest(null, 0, 8000, codigo));

        assertTrue(resultado.correto());
        assertEquals(11, resultado.xpGanho(), "10 x 1,1 de streak");
        assertEquals(1, resultado.streakAtual());
        assertFalse(resultado.entrouNaRevisao());
        assertNull(resultado.respostaCorreta(), "gabarito CODIGO nao tem respostaCorreta");
        assertNotNull(resultado.codigoReferencia(), "solucao de referencia so depois de responder");
        assertEquals("Multiplique n por 2.", resultado.explicacao());

        assertEquals(3, resultado.resultadosPorCaso().size(), "todos os casos, inclusive o oculto");
        ResultadoCasoDto visivel = resultado.resultadosPorCaso().get(0);
        assertEquals("7", visivel.entrada());
        assertEquals("14", visivel.saidaEsperada());
        assertEquals("14\n", visivel.saidaUsuario());
        ResultadoCasoDto oculto = resultado.resultadosPorCaso().get(2);
        assertEquals(3, oculto.numero());
        assertTrue(oculto.passou());
        assertNull(oculto.entrada(), "caso oculto nunca vaza entrada/saida (R9)");
        assertNull(oculto.saidaEsperada());
        assertNull(oculto.saidaUsuario());
        assertNull(oculto.tempoMs());
        assertNull(oculto.memoriaKb());
        assertNull(oculto.mensagem());

        Tentativa tentativa = tentativaRepository
                .findByUsuarioIdAndExercicioCodigoOrderByCriadoEmDesc(1L, "N1-M01-CODX").get(0);
        assertEquals(codigo,
                mapper.readTree(tentativa.getResposta()).path("codigoFonte").asString(),
                "a tentativa guarda o codigo do usuario");
        verify(executorDeCodigo).executar(codigo, List.of(
                new ExecutorDeCodigo.Caso("7", "14"),
                new ExecutorDeCodigo.Caso("21", "42"),
                new ExecutorDeCodigo.Caso("5", "10")));
    }

    @Test
    void respostaCodigoErradaVaiParaARevisaoEOcultoSoDaNumeroPassouMensagem() {
        criarExercicioCodigoSintetico("N1-M01-CODX");
        String mensagem = "A saida do seu programa e diferente do esperado.";
        when(executorDeCodigo.executar(anyString(), anyList()))
                .thenReturn(new ExecutorDeCodigo.Execucao(true, null, List.of(
                        new ExecutorDeCodigo.Resultado(1, false, "21\n", mensagem, 80, 38000),
                        new ExecutorDeCodigo.Resultado(2, false, "63\n", mensagem, 90, 38000),
                        new ExecutorDeCodigo.Resultado(3, false, "12\n", mensagem, 70, 38000))));

        ResultadoDto resultado = respostaService.responder("N1-M01-CODX",
                new RespostaRequest(null, 0, 8000, "public class Main { }"));

        assertFalse(resultado.correto());
        assertEquals(0, resultado.xpGanho(), "errado nao da XP");
        assertTrue(resultado.entrouNaRevisao());

        RevisaoItem item = revisaoItemRepository
                .findByUsuarioIdAndExercicioCodigo(1L, "N1-M01-CODX").orElseThrow();
        assertEquals(1, item.getCaixa(), "erro comeca na caixa 1 do Leitner");

        ResultadoCasoDto oculto = resultado.resultadosPorCaso().get(2);
        assertEquals(3, oculto.numero());
        assertFalse(oculto.passou());
        assertEquals(mensagem, oculto.mensagem(), "oculto falho ganha mensagem curta e segura");
        assertNull(oculto.entrada(), "caso oculto nunca vaza entrada/saida (R9)");
        assertNull(oculto.saidaEsperada());
        assertNull(oculto.saidaUsuario());
        assertNull(oculto.tempoMs());
        assertNull(oculto.memoriaKb());
    }

    @Test
    void respostaCodigoQueNaoCompilaReprova() {
        criarExercicioCodigoSintetico("N1-M01-CODX");
        when(executorDeCodigo.executar(anyString(), anyList()))
                .thenReturn(new ExecutorDeCodigo.Execucao(false,
                        "Main.java:1: error: illegal start of expression",
                        List.of(
                                new ExecutorDeCodigo.Resultado(1, false, null, null, null, null),
                                new ExecutorDeCodigo.Resultado(2, false, null, null, null, null),
                                new ExecutorDeCodigo.Resultado(3, false, null, null, null, null))));

        ResultadoDto resultado = respostaService.responder("N1-M01-CODX",
                new RespostaRequest(null, 0, 8000, "public class Main {"));

        assertFalse(resultado.correto());
        assertEquals(0, resultado.xpGanho());
        assertTrue(resultado.entrouNaRevisao());
        assertEquals(3, resultado.resultadosPorCaso().size());
        for (ResultadoCasoDto caso : resultado.resultadosPorCaso()) {
            assertFalse(caso.passou());
            assertNull(caso.saidaUsuario());
        }
        assertEquals("7", resultado.resultadosPorCaso().get(0).entrada(),
                "caso visivel continua com entrada/saida esperada");
        assertEquals("14", resultado.resultadosPorCaso().get(0).saidaEsperada());
        assertNull(resultado.resultadosPorCaso().get(2).entrada(), "oculto nunca vaza");
    }

    @Test
    void respostaCodigoInvalidaLanca422SemEncostarNoJudge0() {
        criarExercicioCodigoSintetico("N1-M01-CODX");

        assertThrows(RespostaInvalidaException.class, () -> respostaService.responder(
                "N1-M01-CODX", new RespostaRequest(null, 0, 8000, null)));
        assertThrows(RespostaInvalidaException.class, () -> respostaService.responder(
                "N1-M01-CODX", new RespostaRequest(null, 0, 8000, "")));
        assertThrows(RespostaInvalidaException.class, () -> respostaService.responder(
                "N1-M01-CODX", new RespostaRequest(null, 0, 8000, "x".repeat(10001))));

        verifyNoInteractions(executorDeCodigo);
    }

    // ------------------------------------------------------------- E3-5

    @Test
    void respostaCorrijaCertaRodaTodosOsCasosComoCodigo() {
        // EVOLUCAO-3 E3-5: CORRIJA reusa todo o pipeline do CODIGO — roda os
        // casos do gabarito (inclusive o oculto) no Judge0; correto só se todos
        // passarem. O código que chega é o consertado pelo aluno.
        criarExercicioCorrijaSintetico("N1-M01-CORX");
        String codigo = "public class Main { /* consertado pelo aluno */ }";
        when(executorDeCodigo.executar(anyString(), anyList()))
                .thenReturn(new ExecutorDeCodigo.Execucao(true, null, List.of(
                        new ExecutorDeCodigo.Resultado(1, true, "14\n", null, 82, 38688),
                        new ExecutorDeCodigo.Resultado(2, true, "42\n", null, 90, 38500),
                        new ExecutorDeCodigo.Resultado(3, true, "10\n", null, 70, 38000))));

        ResultadoDto resultado = respostaService.responder("N1-M01-CORX",
                new RespostaRequest(null, 0, 8000, codigo));

        assertTrue(resultado.correto());
        assertEquals(11, resultado.xpGanho(), "10 x 1,1 de streak");
        assertFalse(resultado.entrouNaRevisao());
        assertNotNull(resultado.codigoReferencia(), "solução de referência só depois de responder");

        assertEquals(3, resultado.resultadosPorCaso().size(), "todos os casos, inclusive o oculto");
        assertNull(resultado.resultadosPorCaso().get(2).entrada(), "caso oculto nunca vaza (R9)");

        Tentativa tentativa = tentativaRepository
                .findByUsuarioIdAndExercicioCodigoOrderByCriadoEmDesc(1L, "N1-M01-CORX").get(0);
        assertEquals(codigo,
                mapper.readTree(tentativa.getResposta()).path("codigoFonte").asString(),
                "a tentativa guarda o código consertado do aluno");
        verify(executorDeCodigo).executar(codigo, List.of(
                new ExecutorDeCodigo.Caso("7", "14"),
                new ExecutorDeCodigo.Caso("21", "42"),
                new ExecutorDeCodigo.Caso("5", "10")));
    }

    @Test
    void respostaDiagnosticoECorrigidaPelaOpcaoComoMultiplaEscolha() {
        // EVOLUCAO-3 E3-5: DIAGNOSTICO passa pelo AvaliadorDeResposta —
        // certo quando a causa escolhida é a respostaCorreta do gabarito.
        Modulo modulo = moduloRepository.findById("N1-M01").orElseThrow();
        Exercicio exercicio = new Exercicio();
        exercicio.setCodigo("N1-M01-DIAGX");
        exercicio.setModulo(modulo);
        exercicio.setOrdem(991);
        exercicio.setTipo(TipoExercicio.DIAGNOSTICO);
        exercicio.setDificuldade((short) 1);
        exercicio.setBoss(false);
        exercicio.setPublico("{\"enunciado\":\"Qual a causa do erro?\","
                + "\"codigoFonte\":\"class Main { }\",\"pilha\":\"Exception in thread \\\"main\\\" X\","
                + "\"opcoes\":[{\"id\":\"A\",\"texto\":\"causa um\"},"
                + "{\"id\":\"B\",\"texto\":\"causa dois\"}],"
                + "\"dicasDisponiveis\":1,\"conceitos\":[\"depuração\"]}");
        exercicio.setGabarito("{\"respostaCorreta\":\"B\",\"explicacao\":\"A causa é a duas.\","
                + "\"dicas\":[\"Leia a pilha.\"]}");
        exercicio.setAtivo(true);
        exercicioRepository.save(exercicio);

        ResultadoDto certa = respostaService.responder("N1-M01-DIAGX", enviar("B", 0));
        assertTrue(certa.correto());
        assertEquals(11, certa.xpGanho(), "10 x 1,1 de streak");
        assertFalse(certa.entrouNaRevisao());
        assertNotNull(certa.respostaCorreta());
        assertEquals("B", certa.respostaCorreta().id(), "a causa certa chega depois de responder");

        ResultadoDto errada = respostaService.responder("N1-M01-DIAGX", enviar("A", 0));
        assertFalse(errada.correto());
        assertEquals(0, errada.xpGanho());
        assertTrue(errada.entrouNaRevisao(), "causa errada vai para a revisão (Leitner)");
    }

    private void criarExercicioCorrijaSintetico(String codigo) {
        // EVOLUCAO-3 E3-5: CORRIJA sintético — público com o codigoFonte COM
        // BUG (ponto de partida do editor) e casos visíveis derivados.
        Modulo modulo = moduloRepository.findById("N1-M01").orElseThrow();
        Exercicio exercicio = new Exercicio();
        exercicio.setCodigo(codigo);
        exercicio.setModulo(modulo);
        exercicio.setOrdem(990);
        exercicio.setTipo(TipoExercicio.CORRIJA);
        exercicio.setDificuldade((short) 1);
        exercicio.setBoss(false);
        exercicio.setPublico("{\"enunciado\":\"O programa tem um defeito: os testes falham. Conserte.\","
                + "\"codigoFonte\":\"public class Main { /* com bug */ }\","
                + "\"dicasDisponiveis\":1,\"conceitos\":[\"laços\"],"
                + "\"casosVisiveis\":[{\"entrada\":\"7\",\"saidaEsperada\":\"14\"},"
                + "{\"entrada\":\"21\",\"saidaEsperada\":\"42\"}]}");
        exercicio.setGabarito("{\"casos\":["
                + "{\"entrada\":\"7\",\"saidaEsperada\":\"14\",\"visivel\":true},"
                + "{\"entrada\":\"21\",\"saidaEsperada\":\"42\",\"visivel\":true},"
                + "{\"entrada\":\"5\",\"saidaEsperada\":\"10\",\"visivel\":false}],"
                + "\"solucaoReferencia\":\"public class Main { /* n * 2 */ }\","
                + "\"explicacao\":\"Multiplique n por 2.\","
                + "\"dicas\":[\"Procure por n * 2.\"]}");
        exercicio.setAtivo(true);
        exercicioRepository.save(exercicio);
    }

    private void criarExercicioCodigoSintetico(String codigo) {
        Modulo modulo = moduloRepository.findById("N1-M01").orElseThrow();
        Exercicio exercicio = new Exercicio();
        exercicio.setCodigo(codigo);
        exercicio.setModulo(modulo);
        exercicio.setOrdem(990);
        exercicio.setTipo(TipoExercicio.CODIGO);
        exercicio.setDificuldade((short) 1);
        exercicio.setBoss(false);
        exercicio.setPublico("{\"enunciado\":\"Leia um inteiro e imprima o dobro.\","
                + "\"esqueleto\":\"public class Main { }\",\"dicasDisponiveis\":1,"
                + "\"conceitos\":[\"Scanner\"],"
                + "\"casosVisiveis\":[{\"entrada\":\"7\",\"saidaEsperada\":\"14\"},"
                + "{\"entrada\":\"21\",\"saidaEsperada\":\"42\"}]}");
        exercicio.setGabarito("{\"casos\":["
                + "{\"entrada\":\"7\",\"saidaEsperada\":\"14\",\"visivel\":true},"
                + "{\"entrada\":\"21\",\"saidaEsperada\":\"42\",\"visivel\":true},"
                + "{\"entrada\":\"5\",\"saidaEsperada\":\"10\",\"visivel\":false}],"
                + "\"solucaoReferencia\":\"public class Main { /* n * 2 */ }\","
                + "\"explicacao\":\"Multiplique n por 2.\","
                + "\"dicas\":[\"Procure por n * 2.\"]}");
        exercicio.setAtivo(true);
        exercicioRepository.save(exercicio);
    }

    private void criarBossDoModulo(int quantidade) {
        Modulo modulo = moduloRepository.findById("N1-M01").orElseThrow();
        for (int i = 1; i <= quantidade; i++) {
            Exercicio boss = new Exercicio();
            boss.setCodigo(String.format("N1-M01-B%02d", i));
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

    private RespostaRequest enviar(String id, int dicasUsadas) {
        return new RespostaRequest(new RespostaRequest.RespostaCampo(id, null), dicasUsadas, 1500, null);
    }

    private String respostaCerta(String codigoExercicio) {
        try {
            Exercicio exercicio = exercicioRepository.findById(codigoExercicio).orElseThrow();
            JsonNode gabarito = mapper.readTree(exercicio.getGabarito());
            return gabarito.path("respostaCorreta").asString();
        } catch (Exception e) {
            throw new IllegalStateException("nao consegui ler o gabarito de " + codigoExercicio, e);
        }
    }
}
