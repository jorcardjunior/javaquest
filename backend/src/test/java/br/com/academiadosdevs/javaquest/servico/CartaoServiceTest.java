package br.com.academiadosdevs.javaquest.servico;

import br.com.academiadosdevs.javaquest.dominio.Cartao;
import br.com.academiadosdevs.javaquest.dominio.CartaoRevisao;
import br.com.academiadosdevs.javaquest.dominio.Tentativa;
import br.com.academiadosdevs.javaquest.dominio.Usuario;
import br.com.academiadosdevs.javaquest.regras.RespostaInvalidaException;
import br.com.academiadosdevs.javaquest.repositorio.CartaoRepository;
import br.com.academiadosdevs.javaquest.repositorio.CartaoRevisaoRepository;
import br.com.academiadosdevs.javaquest.repositorio.ExercicioRepository;
import br.com.academiadosdevs.javaquest.repositorio.ModuloRepository;
import br.com.academiadosdevs.javaquest.repositorio.TentativaRepository;
import br.com.academiadosdevs.javaquest.repositorio.UsuarioConquistaRepository;
import br.com.academiadosdevs.javaquest.repositorio.UsuarioRepository;
import br.com.academiadosdevs.javaquest.web.CartaoHojeDto;
import br.com.academiadosdevs.javaquest.web.CartaoRespostaRequest;
import br.com.academiadosdevs.javaquest.web.CartaoResultadoDto;
import br.com.academiadosdevs.javaquest.web.CartoesHojeDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Dose diária e autoavaliação Leitner dos cartões de teoria (doc 03, seções
 * 9.4 e 9.5), contra o banco de verdade. A fixture traz N1-M01 com 2 cartões
 * (C01 e C02) e N1-M02 com exercícios.
 */
@SpringBootTest
@Transactional
class CartaoServiceTest {

    private static final ZoneId ZONA = ZoneId.of("America/Sao_Paulo");

    @DynamicPropertySource
    static void ligarExemplos(DynamicPropertyRegistry registro) {
        registro.add("app.conteudo.incluir-exemplos", () -> "true");
    }

    @Autowired
    private CartaoService cartaoService;

    @Autowired
    private CartaoRepository cartaoRepository;

    @Autowired
    private CartaoRevisaoRepository cartaoRevisaoRepository;

    @Autowired
    private TentativaRepository tentativaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ModuloRepository moduloRepository;

    @Autowired
    private ExercicioRepository exercicioRepository;

    @Autowired
    private UsuarioConquistaRepository usuarioConquistaRepository;

    @Test
    void semHistoricoADoseVemDeN1M01ComCartoesNovos() {
        CartoesHojeDto dose = cartaoService.hoje();

        assertEquals(2, dose.total(), "os 2 cartoes da fixture N1-M01");
        assertEquals("N1-M01-C01", dose.itens().get(0).codigo(), "ordem segue a ordem do arquivo");
        assertEquals("N1-M01-C02", dose.itens().get(1).codigo());
        for (CartaoHojeDto cartao : dose.itens()) {
            assertEquals("N1-M01", cartao.moduloCodigo());
            assertTrue(cartao.novo());
            assertNull(cartao.caixa(), "cartao novo nao tem caixa");
            assertNull(cartao.proximaRevisao(), "cartao novo nao tem revisao agendada");
            assertTrue(cartao.pergunta().endsWith("?"));
            assertFalse(cartao.conceitos().isEmpty());
        }
    }

    @Test
    void vencidosVemPrimeiroEFuturosNaoAparecem() {
        LocalDate hoje = LocalDate.now(ZONA);
        criarRevisao("N1-M01-C01", 2, hoje.minusDays(1));
        criarRevisao("N1-M01-C02", 1, hoje.plusDays(1));

        CartoesHojeDto dose = cartaoService.hoje();

        assertEquals(1, dose.total(), "o vencido aparece; o futuro nao e vencido nem novo");
        CartaoHojeDto cartao = dose.itens().get(0);
        assertEquals("N1-M01-C01", cartao.codigo());
        assertFalse(cartao.novo());
        assertEquals(2, cartao.caixa());
        assertEquals(hoje.minusDays(1), cartao.proximaRevisao());
    }

    @Test
    void doseLimitaDezCartoes() {
        for (int i = 3; i <= 14; i++) {
            criarCartao("N1-M01-C%02d".formatted(i), "N1-M01", i);
        }

        CartoesHojeDto dose = cartaoService.hoje();

        assertEquals(10, dose.total(), "a dose para em 10 mesmo havendo 14 novos");
        assertEquals("N1-M01-C01", dose.itens().get(0).codigo());
        assertEquals("N1-M01-C10", dose.itens().get(9).codigo(), "o resto segue a ordem");
    }

    @Test
    void novosSaemSoDeModulosIniciados() {
        criarCartao("N1-M02-C01", "N1-M02", 1);
        registrarTentativa("N1-M02-001");

        CartoesHojeDto dose = cartaoService.hoje();

        assertEquals(1, dose.total(), "iniciado e N1-M02; cartoes de N1-M01 nao vem");
        assertEquals("N1-M02-C01", dose.itens().get(0).codigo());
        assertTrue(dose.itens().get(0).novo());
    }

    @Test
    void cartaoNovoErradoVaiParaCaixaUMSemXp() {
        int xpAntes = usuarioRepository.findById(1L).orElseThrow().getXpTotal();

        CartaoResultadoDto resultado =
                cartaoService.responder("N1-M01-C01", new CartaoRespostaRequest(false));

        assertFalse(resultado.correto());
        assertEquals(1, resultado.caixa());
        assertEquals(LocalDate.now(ZONA).plusDays(1), resultado.proximaRevisao());
        assertFalse(resultado.dominado());
        assertTrue(resultado.resposta().contains("caixa etiquetada"),
                "a resposta e revelada depois de responder (R9)");
        assertEquals(1, resultado.streakAtual());

        CartaoRevisao linha = cartaoRevisaoRepository
                .findByUsuarioIdAndCartaoCodigo(1L, "N1-M01-C01").orElseThrow();
        assertEquals(1, linha.getCaixa());

        Usuario usuario = usuarioRepository.findById(1L).orElseThrow();
        assertEquals(xpAntes, usuario.getXpTotal(), "cartao nao da XP");
        assertEquals(LocalDate.now(ZONA), usuario.getUltimoDiaEstudo());
        assertEquals(1, usuario.getStreakAtual());
        assertEquals(1, usuario.getMaiorStreak());
    }

    @Test
    void cartaoNovoCertoVaiParaCaixaDois() {
        CartaoResultadoDto resultado =
                cartaoService.responder("N1-M01-C02", new CartaoRespostaRequest(true));

        assertTrue(resultado.correto());
        assertEquals(2, resultado.caixa(), "cartao novo certo comeca na caixa 2");
        assertEquals(LocalDate.now(ZONA).plusDays(3), resultado.proximaRevisao());
        assertFalse(resultado.dominado());
    }

    @Test
    void errarCartaoEmRevisaoVoltaParaCaixaUM() {
        criarRevisao("N1-M01-C01", 3, LocalDate.now(ZONA).minusDays(1));

        CartaoResultadoDto resultado =
                cartaoService.responder("N1-M01-C01", new CartaoRespostaRequest(false));

        assertEquals(1, resultado.caixa());
        assertEquals(LocalDate.now(ZONA).plusDays(1), resultado.proximaRevisao());
    }

    @Test
    void acertarRevisaoSobeUmaCaixa() {
        criarRevisao("N1-M01-C01", 2, LocalDate.now(ZONA).minusDays(1));

        CartaoResultadoDto resultado =
                cartaoService.responder("N1-M01-C01", new CartaoRespostaRequest(true));

        assertEquals(3, resultado.caixa());
        assertEquals(LocalDate.now(ZONA).plusDays(7), resultado.proximaRevisao(), "caixa 3: 7 dias");
    }

    @Test
    void acertarCaixaCincoDominaOCartao() {
        criarRevisao("N1-M01-C01", 5, LocalDate.now(ZONA).minusDays(1));

        CartaoResultadoDto resultado =
                cartaoService.responder("N1-M01-C01", new CartaoRespostaRequest(true));

        assertTrue(resultado.dominado());
        assertEquals(5, resultado.caixa());
        assertNull(resultado.proximaRevisao(), "dominado nao volta para a revisao");
        assertTrue(cartaoRevisaoRepository
                .findByUsuarioIdAndCartaoCodigo(1L, "N1-M01-C01").isEmpty(),
                "cartao dominado sai da revisao");
    }

    @Test
    void streakDeOntemIncrementaEConquistaDeStreakValeEmDiaDeCartao() {
        Usuario usuario = usuarioRepository.findById(1L).orElseThrow();
        usuario.setStreakAtual(2);
        usuario.setMaiorStreak(2);
        usuario.setUltimoDiaEstudo(LocalDate.now(ZONA).minusDays(1));
        usuarioRepository.save(usuario);

        CartaoResultadoDto resultado =
                cartaoService.responder("N1-M01-C01", new CartaoRespostaRequest(true));

        assertEquals(3, resultado.streakAtual());
        assertEquals(3, usuario.getMaiorStreak());
        assertTrue(usuarioConquistaRepository.findByUsuarioIdOrderByObtidaEmDesc(1L).stream()
                        .anyMatch(uc -> "SEQ_3".equals(uc.getConquistaCodigo())),
                "conquista de streak vale tambem em dia so de cartoes");
    }

    @Test
    void cartaoInexistenteDa404() {
        assertThrows(NaoEncontradoException.class,
                () -> cartaoService.responder("N1-M01-C99", new CartaoRespostaRequest(true)));
    }

    @Test
    void semAutoavaliacaoDa422() {
        assertThrows(RespostaInvalidaException.class,
                () -> cartaoService.responder("N1-M01-C01", null));
        assertThrows(RespostaInvalidaException.class,
                () -> cartaoService.responder("N1-M01-C01", new CartaoRespostaRequest(null)));
    }

    private void criarCartao(String codigo, String codigoModulo, int ordem) {
        Cartao cartao = new Cartao();
        cartao.setCodigo(codigo);
        cartao.setModulo(moduloRepository.findById(codigoModulo).orElseThrow());
        cartao.setOrdem(ordem);
        cartao.setPublico("{\"codigo\":\"" + codigo + "\",\"pergunta\":\"Pergunta de teste "
                + codigo + "?\",\"conceitos\":[\"conceito\"]}");
        cartao.setGabarito("{\"resposta\":\"Resposta de teste " + codigo + ".\"}");
        cartao.setAtivo(true);
        cartaoRepository.save(cartao);
    }

    private void criarRevisao(String codigoCartao, int caixa, LocalDate proximaRevisao) {
        CartaoRevisao linha = new CartaoRevisao();
        linha.setUsuarioId(1L);
        linha.setCartaoCodigo(codigoCartao);
        linha.setCaixa((short) caixa);
        linha.setProximaRevisao(proximaRevisao);
        cartaoRevisaoRepository.save(linha);
    }

    private void registrarTentativa(String codigoExercicio) {
        Tentativa tentativa = new Tentativa();
        tentativa.setUsuario(usuarioRepository.findById(1L).orElseThrow());
        tentativa.setExercicio(exercicioRepository.findById(codigoExercicio).orElseThrow());
        tentativa.setCorreto(true);
        tentativa.setResposta("{\"id\":\"A\"}");
        tentativa.setDicasUsadas((short) 0);
        tentativa.setPrimeiraTentativa(true);
        tentativa.setXpGanho(0);
        tentativa.setCriadoEm(OffsetDateTime.now(ZONA));
        tentativaRepository.save(tentativa);
    }
}
