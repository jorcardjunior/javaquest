package br.com.academiadosdevs.javaquest.servico;

import br.com.academiadosdevs.javaquest.dominio.Cartao;
import br.com.academiadosdevs.javaquest.dominio.CartaoRevisao;
import br.com.academiadosdevs.javaquest.dominio.Usuario;
import br.com.academiadosdevs.javaquest.regras.CaixasLeitner;
import br.com.academiadosdevs.javaquest.regras.RegrasDeStreak;
import br.com.academiadosdevs.javaquest.regras.RespostaInvalidaException;
import br.com.academiadosdevs.javaquest.repositorio.CartaoRepository;
import br.com.academiadosdevs.javaquest.repositorio.CartaoRevisaoRepository;
import br.com.academiadosdevs.javaquest.repositorio.TentativaRepository;
import br.com.academiadosdevs.javaquest.repositorio.UsuarioRepository;
import br.com.academiadosdevs.javaquest.web.CartaoHojeDto;
import br.com.academiadosdevs.javaquest.web.CartaoRespostaRequest;
import br.com.academiadosdevs.javaquest.web.CartaoResultadoDto;
import br.com.academiadosdevs.javaquest.web.CartoesHojeDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Cartões de teoria (doc 03, seção 9): dose diária (9.5) e autoavaliação
 * Leitner (9.4; doc 05, seção 4). Responder cartão NÃO dá XP — XP continua
 * sendo dos exercícios — mas conta como dia de estudo para o streak (6.7).
 */
@Service
public class CartaoService {

    /** A dose de hoje entrega no máximo 10 cartões (mesma regra dos exercícios, doc 03 6.8). */
    public static final int LIMITE_DE_HOJE = 10;

    /** Sem nenhum módulo iniciado, a dose nova vem deste módulo (doc 03 9.5). */
    static final String MODULO_PADRAO = "N1-M01";

    private static final Logger log = LoggerFactory.getLogger(CartaoService.class);

    private final CartaoRepository cartaoRepository;
    private final CartaoRevisaoRepository cartaoRevisaoRepository;
    private final TentativaRepository tentativaRepository;
    private final UsuarioRepository usuarioRepository;
    private final ConquistaService conquistaService;
    private final UsuarioAtual usuarioAtual;
    private final ObjectMapper mapper = new ObjectMapper();
    private final ZoneId zona;

    public CartaoService(CartaoRepository cartaoRepository,
                         CartaoRevisaoRepository cartaoRevisaoRepository,
                         TentativaRepository tentativaRepository,
                         UsuarioRepository usuarioRepository,
                         ConquistaService conquistaService,
                         UsuarioAtual usuarioAtual,
                         @Value("${app.fuso:America/Sao_Paulo}") String fuso) {
        this.cartaoRepository = cartaoRepository;
        this.cartaoRevisaoRepository = cartaoRevisaoRepository;
        this.tentativaRepository = tentativaRepository;
        this.usuarioRepository = usuarioRepository;
        this.conquistaService = conquistaService;
        this.usuarioAtual = usuarioAtual;
        this.zona = ZoneId.of(fuso);
    }

    /**
     * Dose de hoje (doc 03 9.5): cartões vencidos (mais antigos primeiro) +
     * cartões novos de módulos que o usuário já iniciou (ao menos 1 resposta);
     * sem nenhum iniciado, os novos vêm de {@value MODULO_PADRAO}. Até 10.
     */
    @Transactional(readOnly = true)
    public CartoesHojeDto hoje() {
        LocalDate hoje = LocalDate.now(zona);
        Long usuarioId = usuarioAtual.id();
        List<CartaoRevisao> revisoes =
                cartaoRevisaoRepository.findByUsuarioIdOrderByProximaRevisao(usuarioId);

        List<CartaoHojeDto> itens = new ArrayList<>();
        Set<String> codigosComRevisao = new HashSet<>();
        for (CartaoRevisao revisao : revisoes) {
            codigosComRevisao.add(revisao.getCartaoCodigo());
            if (itens.size() < LIMITE_DE_HOJE && !revisao.getProximaRevisao().isAfter(hoje)) {
                itens.add(dtoComRevisao(buscarCartao(revisao.getCartaoCodigo()), revisao));
            }
        }
        if (itens.size() < LIMITE_DE_HOJE) {
            completarComNovos(itens, codigosComRevisao, usuarioId);
        }

        log.debug("Cartoes de hoje: {} itens ({} com revisao)", itens.size(), codigosComRevisao.size());
        return new CartoesHojeDto(itens.size(), itens);
    }

    /**
     * Autoavaliação do cartão (doc 03 9.4): cartão novo errado → caixa 1;
     * cartão novo certo → caixa 2; em revisão, errado → volta à caixa 1;
     * certo → sobe uma caixa; caixa 5 certa → dominado (sai da revisão).
     * Não dá XP, mas atualiza o streak.
     *
     * @throws NaoEncontradoException    cartão inexistente (404)
     * @throws RespostaInvalidaException autoavaliação não informada (422)
     */
    @Transactional
    public CartaoResultadoDto responder(String codigoCartao, CartaoRespostaRequest request) {
        Cartao cartao = cartaoRepository.findById(codigoCartao)
                .filter(Cartao::isAtivo)
                .orElseThrow(() -> new NaoEncontradoException("Cartao nao encontrado."));
        if (request == null || request.acertou() == null) {
            throw new RespostaInvalidaException("Informe se voce acertou o cartao.");
        }
        boolean acertou = request.acertou();

        Long usuarioId = usuarioAtual.id();
        LocalDate hoje = LocalDate.now(zona);
        Optional<CartaoRevisao> existente =
                cartaoRevisaoRepository.findByUsuarioIdAndCartaoCodigo(usuarioId, codigoCartao);

        int caixa;
        LocalDate proximaRevisao;
        boolean dominado = false;
        if (!acertou) {
            CaixasLeitner.ItemRevisao item = CaixasLeitner.erro(hoje);
            gravarRevisao(usuarioId, codigoCartao, existente, item);
            caixa = item.caixa();
            proximaRevisao = item.proximaRevisao();
        } else if (existente.isEmpty()) {
            CaixasLeitner.ItemRevisao item = CaixasLeitner.acerto(hoje, 1);
            gravarRevisao(usuarioId, codigoCartao, existente, item);
            caixa = item.caixa();
            proximaRevisao = item.proximaRevisao();
        } else {
            CaixasLeitner.ItemRevisao proximo =
                    CaixasLeitner.acerto(hoje, existente.get().getCaixa());
            if (proximo == null) {
                cartaoRevisaoRepository.delete(existente.get());
                dominado = true;
                caixa = 5;
                proximaRevisao = null;
            } else {
                gravarRevisao(usuarioId, codigoCartao, existente, proximo);
                caixa = proximo.caixa();
                proximaRevisao = proximo.proximaRevisao();
            }
        }

        int streakNovo = atualizarStreak(usuarioId, hoje);
        conquistaService.verificarNovas(usuarioId, streakNovo);

        log.info("Cartao {} do usuario {} | acertou {} | caixa {} | streak {}",
                codigoCartao, usuarioId, acertou ? "sim" : "nao", caixa, streakNovo);

        return new CartaoResultadoDto(codigoCartao, acertou, respostaDo(cartao),
                caixa, dominado, proximaRevisao, streakNovo);
    }

    private void gravarRevisao(Long usuarioId, String codigoCartao,
                               Optional<CartaoRevisao> existente,
                               CaixasLeitner.ItemRevisao item) {
        CartaoRevisao linha = existente.orElseGet(CartaoRevisao::new);
        linha.setUsuarioId(usuarioId);
        linha.setCartaoCodigo(codigoCartao);
        linha.setCaixa((short) item.caixa());
        linha.setProximaRevisao(item.proximaRevisao());
        cartaoRevisaoRepository.save(linha);
    }

    /** Cartão conta como dia de estudo (doc 03 6.7 + 9.4); o XP não é tocado. */
    private int atualizarStreak(Long usuarioId, LocalDate hoje) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new NaoEncontradoException("Usuario nao encontrado."));
        int streakNovo = RegrasDeStreak.calcularStreak(
                usuario.getUltimoDiaEstudo(), usuario.getStreakAtual(), hoje);
        usuario.setStreakAtual(streakNovo);
        usuario.setUltimoDiaEstudo(hoje);
        usuario.setMaiorStreak(RegrasDeStreak.atualizarMaiorStreak(usuario.getMaiorStreak(), streakNovo));
        usuarioRepository.save(usuario);
        return streakNovo;
    }

    /** Completa a dose com cartões novos (sem revisão) de módulos iniciados, em ordem. */
    private void completarComNovos(List<CartaoHojeDto> itens, Set<String> comRevisao, Long usuarioId) {
        List<String> iniciados = tentativaRepository.modulosComRespostaDoUsuario(usuarioId);
        if (iniciados.isEmpty()) {
            iniciados = List.of(MODULO_PADRAO);
        }
        List<String> ordenados = new ArrayList<>(iniciados);
        Collections.sort(ordenados);
        for (String codigoModulo : ordenados) {
            if (itens.size() >= LIMITE_DE_HOJE) {
                return;
            }
            for (Cartao cartao
                    : cartaoRepository.findByModuloCodigoAndAtivoTrueOrderByOrdem(codigoModulo)) {
                if (itens.size() >= LIMITE_DE_HOJE) {
                    return;
                }
                if (!comRevisao.contains(cartao.getCodigo())) {
                    itens.add(dtoNovo(cartao));
                }
            }
        }
    }

    private Cartao buscarCartao(String codigo) {
        return cartaoRepository.findById(codigo)
                .orElseThrow(() -> new NaoEncontradoException("Cartao nao encontrado."));
    }

    private CartaoHojeDto dtoComRevisao(Cartao cartao, CartaoRevisao revisao) {
        JsonNode publico = ler(cartao.getPublico(), cartao.getCodigo());
        return new CartaoHojeDto(cartao.getCodigo(), cartao.getModulo().getCodigo(),
                publico.path("pergunta").asString(null), conceitos(publico), false,
                (int) revisao.getCaixa(), revisao.getProximaRevisao());
    }

    private CartaoHojeDto dtoNovo(Cartao cartao) {
        JsonNode publico = ler(cartao.getPublico(), cartao.getCodigo());
        return new CartaoHojeDto(cartao.getCodigo(), cartao.getModulo().getCodigo(),
                publico.path("pergunta").asString(null), conceitos(publico), true, null, null);
    }

    private static List<String> conceitos(JsonNode publico) {
        List<String> saida = new ArrayList<>();
        for (JsonNode no : publico.path("conceitos")) {
            saida.add(no.asString());
        }
        return saida;
    }

    /** A resposta só sai do gabarito aqui — depois de o usuário responder (R9). */
    private String respostaDo(Cartao cartao) {
        return ler(cartao.getGabarito(), cartao.getCodigo()).path("resposta").asString(null);
    }

    private JsonNode ler(String json, String codigoCartao) {
        try {
            return mapper.readTree(json);
        } catch (JacksonException e) {
            throw new IllegalStateException("JSON invalido no cartao " + codigoCartao, e);
        }
    }
}
