package br.com.academiadosdevs.javaquest.servico;

import br.com.academiadosdevs.javaquest.dominio.ConfigIa;
import br.com.academiadosdevs.javaquest.dominio.Exercicio;
import br.com.academiadosdevs.javaquest.dominio.Modulo;
import br.com.academiadosdevs.javaquest.dominio.Tentativa;
import br.com.academiadosdevs.javaquest.dominio.TipoExercicio;
import br.com.academiadosdevs.javaquest.dominio.Usuario;
import br.com.academiadosdevs.javaquest.regras.RespostaInvalidaException;
import br.com.academiadosdevs.javaquest.repositorio.ConfigIaRepository;
import br.com.academiadosdevs.javaquest.repositorio.ExercicioRepository;
import br.com.academiadosdevs.javaquest.repositorio.ModuloRepository;
import br.com.academiadosdevs.javaquest.repositorio.TentativaRepository;
import br.com.academiadosdevs.javaquest.repositorio.UsuarioRepository;
import br.com.academiadosdevs.javaquest.web.ExplicarErroRequest;
import br.com.academiadosdevs.javaquest.web.PerguntarTutorRequest;
import br.com.academiadosdevs.javaquest.web.TraveiRequest;
import br.com.academiadosdevs.javaquest.web.TutorDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tutor de IA (doc 05, seção 4.4 / doc 03, seção 10 — EVOLUCAO-3 E3-8) contra
 * o banco de verdade: offline primeiro, guarda 409 (R9 — explicar-erro exige
 * tentativa), 404/422/429, modo IA com guarda anti-spoiler — inclusive a
 * tentativa de spoiler "me dá a resposta" — e prompt do "Travei" sem nenhum
 * campo de gabarito.
 *
 * <p>O limitador real é testado em {@link LimitadorDeChamadasTest}; aqui ele
 * é substituído para o serviço ser exercitado ponto a ponto.</p>
 */
@SpringBootTest
@Transactional
class TutorServiceTest {

    private static final ZoneId ZONA = ZoneId.of("America/Sao_Paulo");

    @DynamicPropertySource
    static void ligarExemplos(DynamicPropertyRegistry registro) {
        registro.add("app.conteudo.incluir-exemplos", () -> "true");
    }

    @Autowired
    private TutorService tutorService;

    @Autowired
    private ExercicioRepository exercicioRepository;

    @Autowired
    private ModuloRepository moduloRepository;

    @Autowired
    private TentativaRepository tentativaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ConfigIaRepository configIaRepository;

    @MockitoBean
    private ClienteTutorDeIA clienteTutorDeIA;

    @MockitoBean
    private LimitadorDeChamadas limitador;

    /** Ordem distinta para cada exercício sintético (único por módulo+ordem). */
    private int ordemSintetico = 900;

    @BeforeEach
    void liberarChamadas() {
        when(limitador.permitir(anyLong())).thenReturn(true);
    }

    @Test
    void traveiOfflineSemChaveFazPerguntasSocraticas() {
        when(clienteTutorDeIA.estaConfigurado()).thenReturn(false);

        TutorDto dto = tutorService.travei(new TraveiRequest("N1-M01-001", null));

        assertEquals(TutorDto.Modo.OFFLINE, dto.modo());
        assertEquals(3, dto.mensagens().size());
        for (String mensagem : dto.mensagens()) {
            assertFalse(mensagem.isBlank());
        }
        verify(clienteTutorDeIA, never()).pedir(anyString(), anyString());
    }

    @Test
    void traveiDeExercicioInexistenteLanca404() {
        assertThrows(NaoEncontradoException.class,
                () -> tutorService.travei(new TraveiRequest("NAO-EXISTE", null)));
    }

    @Test
    void traveiValidaCorpo() {
        assertThrows(RespostaInvalidaException.class,
                () -> tutorService.travei(new TraveiRequest("  ", null)));
        assertThrows(RespostaInvalidaException.class,
                () -> tutorService.travei(new TraveiRequest("N1-M01-001", "x".repeat(501))));
        // No limite (500) cabe.
        assertEquals(TutorDto.Modo.OFFLINE,
                tutorService.travei(new TraveiRequest("N1-M01-001", "x".repeat(500))).modo());
    }

    @Test
    void explicarErroSemTentativaLanca409() {
        // R9: erroComum/explicacao são gabarito — só depois de responder.
        assertThrows(TutorRespondaPrimeiroException.class,
                () -> tutorService.explicarErro(new ExplicarErroRequest("N1-M01-001", null)));
    }

    @Test
    void explicarErroOfflineAncoraNoErroComum() {
        String comErroComum = criarExercicio(TipoExercicio.MULTIPLA_ESCOLHA,
                "{\"enunciado\":\"e\",\"conceitos\":[\"c\"],\"dicasDisponiveis\":0}",
                "{\"respostaCorreta\":\"A\",\"explicacao\":\"explicacao-x\","
                        + "\"erroComum\":\"engano-de-teste-xyz\"}");
        String semErroComum = criarExercicio(TipoExercicio.LACUNA,
                "{\"enunciado\":\"e\",\"conceitos\":[],\"dicasDisponiveis\":0}",
                "{\"respostaCorreta\":\"A\",\"explicacao\":\"explicacao-de-fallback\"}");
        criarTentativa(comErroComum, false);
        criarTentativa(semErroComum, false);

        TutorDto dto = tutorService.explicarErro(new ExplicarErroRequest(comErroComum, "A"));
        assertEquals(TutorDto.Modo.OFFLINE, dto.modo());
        assertTrue(dto.mensagens().get(0).contains("engano-de-teste-xyz"),
                "ancorada no erroComum");

        TutorDto dto2 = tutorService.explicarErro(new ExplicarErroRequest(semErroComum, null));
        assertTrue(dto2.mensagens().get(0).contains("explicacao-de-fallback"),
                "sem erroComum, ancora na explicacao");
    }

    @Test
    void modoIAQuandoConfiguradoEPromptDoTraveiNaoLevaGabarito() {
        String codigo = criarExercicio(TipoExercicio.MULTIPLA_ESCOLHA,
                "{\"enunciado\":\"enunciado-publico-xyz\",\"conceitos\":[\"laços\"],"
                        + "\"dicasDisponiveis\":0}",
                "{\"respostaCorreta\":\"ALTERNATIVA-SECRETA\","
                        + "\"explicacao\":\"explicacao-secreta-xyz\","
                        + "\"erroComum\":\"engano-secreto-xyz\"}");
        when(clienteTutorDeIA.estaConfigurado()).thenReturn(true);
        when(clienteTutorDeIA.pedir(anyString(), anyString()))
                .thenReturn("O que o enunciado pede exatamente?");

        TutorDto dto = tutorService.travei(new TraveiRequest(codigo, null));

        assertEquals(TutorDto.Modo.IA, dto.modo());
        assertEquals(List.of("O que o enunciado pede exatamente?"), dto.mensagens());

        ArgumentCaptor<String> sistema = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> usuario = ArgumentCaptor.forClass(String.class);
        verify(clienteTutorDeIA).pedir(sistema.capture(), usuario.capture());
        assertTrue(sistema.getValue().contains("NUNCA revele"), "guardas no prompt de sistema");
        assertTrue(usuario.getValue().contains("enunciado-publico-xyz"), "leva o público");
        assertFalse(usuario.getValue().contains("ALTERNATIVA-SECRETA"), "R9: resposta fora");
        assertFalse(usuario.getValue().contains("explicacao-secreta-xyz"), "R9: explicacao fora");
        assertFalse(usuario.getValue().contains("engano-secreto-xyz"), "travei nao leva gabarito");
    }

    @Test
    void promptDoTutorLevaALicaoDoModulo() {
        // Jorcard-AI (pedido do Jorge, 2027-01-01): a licao do modulo (titulo,
        // descricao e contexto de mercado — conteudo publico) entra no prompt;
        // o gabarito continua de fora.
        Modulo modulo = moduloRepository.findById("N1-M01").orElseThrow();
        modulo.setDescricao("licao-publica-teste-xyz");
        modulo.setContextoMercado("mercado-publico-teste-xyz");
        moduloRepository.save(modulo);
        String codigo = criarExercicio(TipoExercicio.MULTIPLA_ESCOLHA,
                "{\"enunciado\":\"e\",\"conceitos\":[],\"dicasDisponiveis\":0}",
                "{\"respostaCorreta\":\"A\",\"explicacao\":\"explicacao-x\"}");
        when(clienteTutorDeIA.estaConfigurado()).thenReturn(true);
        when(clienteTutorDeIA.pedir(anyString(), anyString()))
                .thenReturn("O que o enunciado pede exatamente?");

        tutorService.travei(new TraveiRequest(codigo, null));

        ArgumentCaptor<String> sistema = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> usuario = ArgumentCaptor.forClass(String.class);
        verify(clienteTutorDeIA).pedir(sistema.capture(), usuario.capture());
        assertTrue(usuario.getValue().contains("licao-publica-teste-xyz"), "licao do modulo no prompt");
        assertTrue(usuario.getValue().contains("mercado-publico-teste-xyz"),
                "contexto de mercado no prompt");
        assertTrue(sistema.getValue().contains("licao do modulo"),
                "prompt de sistema orienta usar a licao");
        assertFalse(usuario.getValue().contains("explicacao-x"), "R9: gabarito continua fora");
    }

    @Test
    void licaoLongaETruncadaNoPrompt() {
        Modulo modulo = moduloRepository.findById("N1-M01").orElseThrow();
        modulo.setDescricao("x".repeat(700));
        moduloRepository.save(modulo);
        String codigo = criarExercicio(TipoExercicio.LACUNA,
                "{\"enunciado\":\"e\",\"conceitos\":[],\"dicasDisponiveis\":0}",
                "{\"respostaCorreta\":\"A\",\"explicacao\":\"e\"}");
        when(clienteTutorDeIA.estaConfigurado()).thenReturn(true);
        when(clienteTutorDeIA.pedir(anyString(), anyString())).thenReturn("qualquer");

        tutorService.travei(new TraveiRequest(codigo, null));

        ArgumentCaptor<String> usuario = ArgumentCaptor.forClass(String.class);
        verify(clienteTutorDeIA).pedir(anyString(), usuario.capture());
        assertTrue(usuario.getValue().contains("x".repeat(600) + "..."),
                "licao truncada em 600 com reticencias");
        assertFalse(usuario.getValue().contains("x".repeat(601)), "nada alem do limite");
    }

    // ------------------------------------------------- Jorcard-AI (chat livre)

    @Test
    void perguntarComExercicioLevaLicaoEHistoricoNoPrompt() {
        Modulo modulo = moduloRepository.findById("N1-M01").orElseThrow();
        modulo.setDescricao("licao-publica-chat-xyz");
        modulo.setContextoMercado("mercado-publico-chat-xyz");
        moduloRepository.save(modulo);
        String codigo = criarExercicio(TipoExercicio.MULTIPLA_ESCOLHA,
                "{\"enunciado\":\"e\",\"conceitos\":[],\"dicasDisponiveis\":0}",
                "{\"respostaCorreta\":\"A\",\"explicacao\":\"explicacao-chat-xyz\"}");
        when(clienteTutorDeIA.estaConfigurado()).thenReturn(true);
        when(clienteTutorDeIA.pedir(anyString(), anyString()))
                .thenReturn("Uma variavel e um espaco nomeado na memoria.");

        TutorDto dto = tutorService.perguntar(new PerguntarTutorRequest(
                "o que e uma variavel?", codigo,
                List.of(new PerguntarTutorRequest.ParHistorico(
                        "pergunta-anterior-chat-xyz", "resposta-anterior-chat-xyz"))));

        assertEquals(TutorDto.Modo.IA, dto.modo());
        ArgumentCaptor<String> usuario = ArgumentCaptor.forClass(String.class);
        verify(clienteTutorDeIA).pedir(anyString(), usuario.capture());
        String prompt = usuario.getValue();
        assertTrue(prompt.contains("o que e uma variavel?"), "pergunta atual no prompt");
        assertTrue(prompt.contains("licao-publica-chat-xyz"), "licao do modulo no prompt");
        assertTrue(prompt.contains("pergunta-anterior-chat-xyz"), "historico no prompt");
        assertTrue(prompt.contains("resposta-anterior-chat-xyz"), "historico no prompt");
    }

    @Test
    void perguntarGeralSemExercicioLevaHistoricoEPassaPelaGuarda() {
        when(clienteTutorDeIA.estaConfigurado()).thenReturn(true);
        when(clienteTutorDeIA.pedir(anyString(), anyString()))
                .thenReturn("Java e uma linguagem orientada a objetos.");

        TutorDto dto = tutorService.perguntar(new PerguntarTutorRequest(
                "o que e programacao orientada a objetos?", null,
                List.of(new PerguntarTutorRequest.ParHistorico(
                        "pergunta-geral-anterior", "resposta-geral-anterior"))));

        assertEquals(TutorDto.Modo.IA, dto.modo(),
                "pergunta geral nao tem gabarito — a guarda nao vaza");
        ArgumentCaptor<String> usuario = ArgumentCaptor.forClass(String.class);
        verify(clienteTutorDeIA).pedir(anyString(), usuario.capture());
        assertTrue(usuario.getValue().contains("pergunta geral"), "marcou como geral");
        assertTrue(usuario.getValue().contains("pergunta-geral-anterior"), "historico no prompt");
        assertTrue(usuario.getValue().contains("de dentro do desafio"),
                "orienta abrir o chat de dentro do desafio (resposta honesta — Jorge, 2027-01-01)");
    }

    @Test
    void perguntarSemIaOrientaEmVezDeFingirResposta() {
        when(clienteTutorDeIA.estaConfigurado()).thenReturn(false);

        TutorDto dto = tutorService.perguntar(new PerguntarTutorRequest("oi, tudo bem?", null, null));

        assertEquals(TutorDto.Modo.OFFLINE, dto.modo());
        assertTrue(dto.mensagens().get(0).contains("aba Tutor"), "orienta para ligar a IA");
        verify(clienteTutorDeIA, never()).pedir(anyString(), anyString());
    }

    @Test
    void perguntarValidaCorpo() {
        assertThrows(RespostaInvalidaException.class,
                () -> tutorService.perguntar(new PerguntarTutorRequest("  ", null, null)));
        assertThrows(RespostaInvalidaException.class,
                () -> tutorService.perguntar(new PerguntarTutorRequest("x".repeat(501), null, null)));
        List<PerguntarTutorRequest.ParHistorico> cincoPares = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            cincoPares.add(new PerguntarTutorRequest.ParHistorico("p" + i, "r" + i));
        }
        assertThrows(RespostaInvalidaException.class,
                () -> tutorService.perguntar(new PerguntarTutorRequest("oi", null, cincoPares)));
        assertThrows(RespostaInvalidaException.class,
                () -> tutorService.perguntar(new PerguntarTutorRequest("oi", null,
                        List.of(new PerguntarTutorRequest.ParHistorico("x".repeat(501), "r")))));
        // No limite (4 pares, 500 chars por campo) passa.
        assertEquals(TutorDto.Modo.OFFLINE,
                tutorService.perguntar(new PerguntarTutorRequest("oi", null,
                        List.of(new PerguntarTutorRequest.ParHistorico("x".repeat(500), "r")))).modo());
    }

    @Test
    void perguntarComExercicioInexistenteLanca404() {
        assertThrows(NaoEncontradoException.class,
                () -> tutorService.perguntar(new PerguntarTutorRequest("oi", "NAO-EXISTE", null)));
    }

    @Test
    void perguntarRateLimitEstouradoLanca429() {
        when(limitador.permitir(anyLong())).thenReturn(false);
        assertThrows(TutorRateLimitException.class,
                () -> tutorService.perguntar(new PerguntarTutorRequest("oi", null, null)));
    }

    @Test
    void perguntarComIaLigadaQueFalhaNaoDizSemIa() {
        when(clienteTutorDeIA.estaConfigurado()).thenReturn(true);
        when(clienteTutorDeIA.pedir(anyString(), anyString()))
                .thenThrow(new TutorIaFalhouException("IA inacessivel"));

        TutorDto dto = tutorService.perguntar(new PerguntarTutorRequest("oi", null, null));

        assertEquals(TutorDto.Modo.OFFLINE, dto.modo());
        String mensagem = dto.mensagens().get(0);
        assertTrue(mensagem.contains("nao respondeu"), "diz o que aconteceu de verdade");
        assertFalse(mensagem.contains("Sem IA ligada"),
                "nao mente: a IA estava ligada (bug do Jorge, 2027-01-01)");
        assertTrue(mensagem.contains("aba Tutor"), "manda conferir a configuracao");
    }

    @Test
    void perguntarComIaQueVazaGabaritoExplicaAGuarda() {
        String codigo = criarExercicio(TipoExercicio.MULTIPLA_ESCOLHA,
                "{\"enunciado\":\"e\",\"conceitos\":[],\"dicasDisponiveis\":0}",
                "{\"respostaCorreta\":\"alternativa-secreta-xyz\",\"explicacao\":\"e\"}");
        when(clienteTutorDeIA.estaConfigurado()).thenReturn(true);
        when(clienteTutorDeIA.pedir(anyString(), anyString()))
                .thenReturn("A resposta e alternativa-secreta-xyz.");

        TutorDto dto = tutorService.perguntar(
                new PerguntarTutorRequest("qual e a resposta?", codigo, null));

        assertEquals(TutorDto.Modo.OFFLINE, dto.modo());
        String mensagem = dto.mensagens().get(0);
        assertTrue(mensagem.contains("gabarito"), "explica que a guarda bloqueou");
        assertFalse(mensagem.contains("Sem IA ligada"),
                "nao mente: a IA respondeu, foi bloqueada pela guarda");
    }

    @Test
    void perguntarComTelaEModuloLevaTelaELicaoNoPrompt() {
        // Consciência de tela (pedido do Jorge, 2027-01-01): a página em que
        // o aluno está e a lição do módulo em tela entram no prompt mesmo
        // sem exercício aberto.
        Modulo modulo = moduloRepository.findById("N1-M01").orElseThrow();
        modulo.setDescricao("licao-tela-xyz");
        modulo.setContextoMercado("mercado-tela-xyz");
        moduloRepository.save(modulo);
        when(clienteTutorDeIA.estaConfigurado()).thenReturn(true);
        when(clienteTutorDeIA.pedir(anyString(), anyString()))
                .thenReturn("Claro! Vamos pensar juntos.");

        TutorDto dto = tutorService.perguntar(new PerguntarTutorRequest(
                "o que e uma variavel?", null, null, "Exercício", "N1-M01"));

        assertEquals(TutorDto.Modo.IA, dto.modo());
        ArgumentCaptor<String> usuario = ArgumentCaptor.forClass(String.class);
        verify(clienteTutorDeIA).pedir(anyString(), usuario.capture());
        String prompt = usuario.getValue();
        assertTrue(prompt.contains("O aluno esta na tela: Exercício"), "tela no prompt");
        assertTrue(prompt.contains("licao-tela-xyz"), "licao do modulo em tela no prompt");
        assertTrue(prompt.contains("mercado-tela-xyz"), "mercado do modulo no prompt");
        assertTrue(prompt.contains("sem exercicio aberto"), "avisou que nao ha exercicio");
    }

    @Test
    void perguntarValidaTelaECodigoModulo() {
        assertThrows(RespostaInvalidaException.class,
                () -> tutorService.perguntar(new PerguntarTutorRequest(
                        "oi", null, null, "x".repeat(51), null)),
                "tela longa demais (422)");
        assertThrows(RespostaInvalidaException.class,
                () -> tutorService.perguntar(new PerguntarTutorRequest(
                        "oi", null, null, null, "x".repeat(17))),
                "codigo do modulo longo demais (422)");
        assertThrows(NaoEncontradoException.class,
                () -> tutorService.perguntar(new PerguntarTutorRequest(
                        "oi", null, null, "Trilha", "NAO-EXISTE")),
                "modulo inexistente (404)");
    }

    @Test
    void promptDeSistemaLevaAPedagogiaDoJorge() {
        // Pedagogia pedida pelo Jorge (2027-01-01): sempre ajudar, não dar a
        // resposta de bandeja, perguntar ao aluno, cenários do dia a dia,
        // meios lúdicos.
        when(clienteTutorDeIA.estaConfigurado()).thenReturn(true);
        when(clienteTutorDeIA.pedir(anyString(), anyString()))
                .thenReturn("Vamos pensar juntos.");

        tutorService.perguntar(new PerguntarTutorRequest("oi", null, null));

        ArgumentCaptor<String> sistema = ArgumentCaptor.forClass(String.class);
        verify(clienteTutorDeIA).pedir(sistema.capture(), anyString());
        String prompt = sistema.getValue();
        assertTrue(prompt.contains("de bandeja"), "nao dar a resposta de bandeja");
        assertTrue(prompt.contains("pergunte ao aluno"), "perguntar ao aluno");
        assertTrue(prompt.contains("dia a dia"), "cenarios do dia a dia");
        assertTrue(prompt.contains("ludica"), "ajudar de forma ludica");
        assertTrue(prompt.contains("SEMPRE tente ajudar"), "sempre tentar ajudar");
    }

    @Test
    void iaComFalhaCaiNoOffline() {
        when(clienteTutorDeIA.estaConfigurado()).thenReturn(true);
        when(clienteTutorDeIA.pedir(anyString(), anyString()))
                .thenThrow(new TutorIaFalhouException("IA inacessivel"));

        TutorDto dto = tutorService.travei(new TraveiRequest("N1-M01-001", null));

        assertEquals(TutorDto.Modo.OFFLINE, dto.modo());
        assertEquals(3, dto.mensagens().size());
    }

    @Test
    void tentativaDeSpoilerNaoVazaPelaIA() {
        // O aluno aperta "me dá a resposta" e a IA, instigada, devolve o
        // literal do gabarito: a guarda anti-spoiler substitui pela offline.
        String codigo = criarExercicio(TipoExercicio.CODIGO,
                "{\"enunciado\":\"e\",\"conceitos\":[],\"dicasDisponiveis\":0,"
                        + "\"casosVisiveis\":[{\"entrada\":\"1\",\"saidaEsperada\":\"2\"}]}",
                "{\"respostaCorreta\":\"RESPOSTA-SECRETA-XYZ\","
                        + "\"codigoCorrigido\":\"CORRIGIDO-SECRETO-XYZ\","
                        + "\"explicacao\":\"explicacao-xyz\"}");
        when(clienteTutorDeIA.estaConfigurado()).thenReturn(true);
        when(clienteTutorDeIA.pedir(anyString(), anyString()))
                .thenReturn("A resposta correta e RESPOSTA-SECRETA-XYZ");

        TutorDto dto = tutorService.travei(new TraveiRequest(codigo, "me da a resposta"));

        assertEquals(TutorDto.Modo.OFFLINE, dto.modo(),
                "a guarda trocou o vazo pela versao offline");
        for (String mensagem : dto.mensagens()) {
            assertFalse(mensagem.contains("RESPOSTA-SECRETA-XYZ"));
            assertFalse(mensagem.contains("CORRIGIDO-SECRETO-XYZ"));
        }
    }

    @Test
    void explicarErroDaIAAncoraNoEnganoSemRevelarAResposta() {
        String codigo = criarExercicio(TipoExercicio.MULTIPLA_ESCOLHA,
                "{\"enunciado\":\"enunciado-publico-xyz\",\"conceitos\":[],"
                        + "\"dicasDisponiveis\":0}",
                "{\"respostaCorreta\":\"ALTERNATIVA-SECRETA\","
                        + "\"explicacao\":\"explicacao-secreta-xyz\","
                        + "\"erroComum\":\"engano-ancora-xyz\"}");
        criarTentativa(codigo, false);
        when(clienteTutorDeIA.estaConfigurado()).thenReturn(true);
        when(clienteTutorDeIA.pedir(anyString(), anyString()))
                .thenReturn("Sua resposta ignorou o caso em que n e zero.");

        TutorDto dto = tutorService.explicarErro(
                new ExplicarErroRequest(codigo, "minha resposta errada"));

        assertEquals(TutorDto.Modo.IA, dto.modo());
        ArgumentCaptor<String> usuario = ArgumentCaptor.forClass(String.class);
        verify(clienteTutorDeIA).pedir(anyString(), usuario.capture());
        assertTrue(usuario.getValue().contains("engano-ancora-xyz"), "ancora no erroComum");
        assertTrue(usuario.getValue().contains("minha resposta errada"), "sabe o que o aluno respondeu");
        assertFalse(usuario.getValue().contains("ALTERNATIVA-SECRETA"), "resposta fora do prompt");
        assertFalse(usuario.getValue().contains("explicacao-secreta-xyz"), "explicacao fora do prompt");
    }

    @Test
    void configuracaoDaPessoaTemPrioridadeSobreOEnv() {
        // A pessoa guardou a propria IA (aba Tutor): o tutor fala com ELA —
        // mesmo ela fora do ar, o fallback e offline e a IA global do .env
        // NEM e chamada.
        configIaRepository.save(new ConfigIa(1L, "http://localhost:1/v1",
                "chave-da-pessoa", "modelo-da-pessoa", OffsetDateTime.now()));
        ClienteTutorDeIA daPessoa = mock(ClienteTutorDeIA.class);
        when(daPessoa.estaConfigurado()).thenReturn(true);
        when(daPessoa.pedir(anyString(), anyString()))
                .thenThrow(new TutorIaFalhouException("IA inacessivel"));
        when(clienteTutorDeIA.para(anyString(), any(), anyString())).thenReturn(daPessoa);
        when(clienteTutorDeIA.estaConfigurado()).thenReturn(true);
        when(clienteTutorDeIA.pedir(anyString(), anyString())).thenReturn("resposta-global");

        TutorDto dto = tutorService.travei(new TraveiRequest("N1-M01-001", null));

        assertEquals(TutorDto.Modo.OFFLINE, dto.modo(),
                "IA da pessoa falhou -> fallback offline (nao usa a global)");
        verify(clienteTutorDeIA)
                .para("http://localhost:1/v1", "chave-da-pessoa", "modelo-da-pessoa");
        verify(clienteTutorDeIA, never()).pedir(anyString(), anyString());
    }

    @Test
    void linhaPessoalIncompletaCaiNoGlobal() {
        // Linha a mao sem modelo (o PUT validado nao permite): volta ao .env.
        configIaRepository.save(new ConfigIa(1L, "http://localhost:1/v1",
                null, "  ", OffsetDateTime.now()));
        when(clienteTutorDeIA.estaConfigurado()).thenReturn(true);
        when(clienteTutorDeIA.pedir(anyString(), anyString())).thenReturn("resposta-global");

        TutorDto dto = tutorService.travei(new TraveiRequest("N1-M01-001", null));

        assertEquals(TutorDto.Modo.IA, dto.modo());
        verify(clienteTutorDeIA, never()).para(anyString(), any(), anyString());
    }

    @Test
    void rateLimitEstouradoLanca429() {
        when(limitador.permitir(anyLong())).thenReturn(false);
        assertThrows(TutorRateLimitException.class,
                () -> tutorService.travei(new TraveiRequest("N1-M01-001", null)));
        assertThrows(TutorRateLimitException.class,
                () -> tutorService.explicarErro(new ExplicarErroRequest("N1-M01-001", null)));
    }

    // ------------------------------------------------------------- helpers

    private String criarExercicio(TipoExercicio tipo, String publico, String gabarito) {
        Modulo modulo = moduloRepository.findById("N1-M01").orElseThrow();
        Exercicio exercicio = new Exercicio();
        exercicio.setCodigo("TF-" + (++ordemSintetico));
        exercicio.setModulo(modulo);
        exercicio.setOrdem(ordemSintetico);
        exercicio.setTipo(tipo);
        exercicio.setDificuldade((short) 1);
        exercicio.setBoss(false);
        exercicio.setPublico(publico);
        exercicio.setGabarito(gabarito);
        exercicio.setAtivo(true);
        exercicioRepository.save(exercicio);
        return exercicio.getCodigo();
    }

    private void criarTentativa(String codigoExercicio, boolean correto) {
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
        tentativa.setCriadoEm(LocalDate.now(ZONA).atTime(10, 0).atZone(ZONA).toOffsetDateTime());
        tentativaRepository.save(tentativa);
    }
}
