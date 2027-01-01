package br.com.academiadosdevs.javaquest.servico;

import br.com.academiadosdevs.javaquest.dominio.ConfigIa;
import br.com.academiadosdevs.javaquest.regras.RespostaInvalidaException;
import br.com.academiadosdevs.javaquest.repositorio.ConfigIaRepository;
import br.com.academiadosdevs.javaquest.web.ConfiguracaoIaDto;
import br.com.academiadosdevs.javaquest.web.ConfiguracaoIaRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.time.OffsetDateTime;
import java.util.Locale;
import java.util.Optional;

/**
 * "Minha IA" do tutor (doc 05, secao 4.4 — aba Tutor, pedido do Jorge,
 * 2026-12-31): a pessoa guarda a propria IA (URL/chave/modelo em
 * {@code config_ia}) e ela passa a ter prioridade sobre o {@code .env} do
 * site no {@link TutorService}.
 *
 * <p>A chave e <b>write-only</b> (R11): nunca sai no {@link ConfiguracaoIaDto}
 * nem vai para log; no {@code PUT}, chave vazia mantem a atual. Chave em
 * texto puro no banco local do MVP — cifragem em repouso entra com o deploy
 * publico (Fase 5, DECISOES).</p>
 */
@Service
public class ConfiguracaoIaService {

    private static final int MAX_URL = 500;
    private static final int MAX_MODELO = 200;
    private static final int MAX_CHAVE = 500;

    private final ConfigIaRepository configIaRepository;
    private final ClienteTutorDeIA clienteTutorDeIA;
    private final UsuarioAtual usuarioAtual;

    public ConfiguracaoIaService(ConfigIaRepository configIaRepository,
                                 ClienteTutorDeIA clienteTutorDeIA,
                                 UsuarioAtual usuarioAtual) {
        this.configIaRepository = configIaRepository;
        this.clienteTutorDeIA = clienteTutorDeIA;
        this.usuarioAtual = usuarioAtual;
    }

    /** O que a pessoa guardou + se o site tem IA global (a chave nunca sai). */
    @Transactional(readOnly = true)
    public ConfiguracaoIaDto configuracao() {
        return dto(usuarioAtual.id());
    }

    /**
     * Salva a IA desta pessoa (1 linha por usuario — upsert). Valida URL e
     * modelo; chave vazia/nula mantem a atual.
     *
     * @throws RespostaInvalidaException corpo invalido (422)
     */
    @Transactional
    public ConfiguracaoIaDto salvar(ConfiguracaoIaRequest request) {
        String apiUrl = validarUrl(request == null ? null : request.apiUrl());
        String modelo = validarModelo(request == null ? null : request.modelo());
        String chave = request == null ? null : request.apiKey();
        if (chave != null && chave.length() > MAX_CHAVE) {
            throw new RespostaInvalidaException("A chave da IA deve ter no maximo "
                    + MAX_CHAVE + " caracteres.");
        }
        ConfigIa config = configIaRepository.findById(usuarioAtual.id())
                .orElseGet(() -> new ConfigIa(usuarioAtual.id(), apiUrl, null,
                        modelo, OffsetDateTime.now()));
        config.setApiUrl(apiUrl);
        config.setModelo(modelo);
        if (chave != null && !chave.isBlank()) {
            config.setApiKey(chave.trim());
        }
        // Chave vazia/nula: mantem a atual (write-only — o formulario nunca
        // ve a chave para reapresenta-la).
        config.setAtualizadoEm(OffsetDateTime.now());
        configIaRepository.save(config);
        return dto(usuarioAtual.id());
    }

    private ConfiguracaoIaDto dto(Long usuarioId) {
        boolean global = clienteTutorDeIA.estaConfigurado();
        Optional<ConfigIa> config = configIaRepository.findById(usuarioId);
        if (config.isEmpty()) {
            return new ConfiguracaoIaDto(null, null, false, global);
        }
        ConfigIa atual = config.get();
        return new ConfiguracaoIaDto(atual.getApiUrl(), atual.getModelo(),
                atual.getApiKey() != null && !atual.getApiKey().isBlank(), global);
    }

    private static String validarUrl(String apiUrl) {
        if (apiUrl == null || apiUrl.isBlank()) {
            throw new RespostaInvalidaException(
                    "Informe a URL da IA (ex. http://localhost:11434/v1).");
        }
        String limpo = apiUrl.trim();
        if (limpo.length() > MAX_URL) {
            throw new RespostaInvalidaException("A URL da IA deve ter no maximo "
                    + MAX_URL + " caracteres.");
        }
        // Barras no fim saem: o baseUrl do RestClient + /chat/completions nao
        // pode duplicar barra ("http://" vira "http:" e cai no cheque abaixo).
        while (limpo.endsWith("/")) {
            limpo = limpo.substring(0, limpo.length() - 1);
        }
        String minusculo = limpo.toLowerCase(Locale.ROOT);
        if (!minusculo.startsWith("http://") && !minusculo.startsWith("https://")) {
            throw new RespostaInvalidaException(
                    "A URL da IA deve comecar com http:// ou https://.");
        }
        // Base sem caminho ganha /v1 (convencao OpenAI-compativel: Ollama,
        // LM Studio e LiteLLM usam /v1 — e o cliente pede {base}/chat/completions).
        // O Jorge gravou http://127.0.0.1:8084 em 2027-01-01, bateu 404 no
        // caminho sem /v1 e o chat respondeu "Sem IA ligada" (bug corrigido
        // no mesmo dia — DECISOES). Caminho existente nao e tocado.
        URI uri;
        try {
            uri = URI.create(limpo);
        } catch (IllegalArgumentException e) {
            throw new RespostaInvalidaException("A URL da IA e invalida.");
        }
        String caminho = uri.getPath();
        if (caminho == null || caminho.isEmpty()) {
            limpo = limpo + "/v1";
        }
        return limpo;
    }

    private static String validarModelo(String modelo) {
        if (modelo == null || modelo.isBlank()) {
            throw new RespostaInvalidaException(
                    "Informe o modelo da IA (ex. llama3.2).");
        }
        if (modelo.trim().length() > MAX_MODELO) {
            throw new RespostaInvalidaException("O modelo da IA deve ter no maximo "
                    + MAX_MODELO + " caracteres.");
        }
        return modelo.trim();
    }
}
