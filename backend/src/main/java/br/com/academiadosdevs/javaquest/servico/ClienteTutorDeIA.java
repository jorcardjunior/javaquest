package br.com.academiadosdevs.javaquest.servico;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

import java.time.Duration;

/**
 * O único componente que fala com a IA do tutor (doc 05, seção 4.4 —
 * EVOLUCAO-3 E3-8): endpoint compatível com OpenAI ({@code chat/completions}),
 * chave no {@code .env} (gitignored — R7). Configurável por variável de
 * ambiente: {@code TUTOR_API_URL} (base, ex. {@code http://localhost:4000/v1}),
 * {@code TUTOR_API_KEY}, {@code TUTOR_MODELO} e {@code TUTOR_TIMEOUT_MS}
 * (padrão 8000 ms).
 *
 * <p>Sem configuração — ou com qualquer falha (inacessível, timeout, HTTP de
 * erro, JSON inválido, resposta vazia) — o {@link TutorService} cai no modo
 * offline: o site funciona sempre (decisão do Jorge, DECISOES). O teor da
 * conversa (prompts e resposta) nunca vai para log (R11 + doc 05 §7): só
 * estado e motivo da falha.</p>
 *
 * <p>O formato do pedido/resposta segue o padrão OpenAI ({@code model} +
 * {@code messages} → {@code choices[0].message.content}) — o mesmo contrato
 * que a stack local do Jorge (LiteLLM/freellmapi) expõe.</p>
 */
@Component
public class ClienteTutorDeIA {

    private static final Logger log = LoggerFactory.getLogger(ClienteTutorDeIA.class);

    private final RestClient restClient;
    private final String modelo;
    private final boolean configurado;
    private final ObjectMapper mapper = new ObjectMapper();

    @Autowired
    public ClienteTutorDeIA(@Value("${TUTOR_API_URL:}") String url,
                            @Value("${TUTOR_API_KEY:}") String apiKey,
                            @Value("${TUTOR_MODELO:}") String modelo,
                            @Value("${TUTOR_TIMEOUT_MS:8000}") long timeoutMs) {
        this(construir(url, apiKey, timeoutMs), apiKey, modelo);
    }

    ClienteTutorDeIA(RestClient restClient, String apiKey, String modelo) {
        this.restClient = restClient;
        this.modelo = modelo;
        this.configurado = restClient != null
                && apiKey != null && !apiKey.isBlank()
                && modelo != null && !modelo.isBlank();
    }

    private static RestClient construir(String url, String apiKey, long timeoutMs) {
        if (url == null || url.isBlank()) {
            return null;
        }
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(2));
        factory.setReadTimeout(Duration.ofMillis(timeoutMs));
        return RestClient.builder()
                .baseUrl(url)
                .requestFactory(factory)
                .defaultHeader("Authorization", "Bearer " + apiKey)
                .build();
    }

    /** Se o tutor tem IA configurada (URL + chave + modelo no `.env`). */
    public boolean estaConfigurado() {
        return configurado;
    }

    /**
     * Pergunta à IA (prompt de sistema + prompt do usuário) e devolve o texto
     * da resposta. Qualquer falha vira {@link TutorIaFalhouException} — quem
     * decide o fallback offline é o serviço. Nunca loga o teor da conversa
     * (R11): só o tamanho da resposta em debug.
     */
    public String pedir(String promptSistema, String promptUsuario) {
        if (!configurado) {
            throw new TutorIaFalhouException("IA do tutor nao configurada.");
        }
        String json;
        try {
            json = restClient.post()
                    .uri("/chat/completions")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(corpoDoPedido(promptSistema, promptUsuario))
                    .retrieve()
                    .body(String.class);
        } catch (RestClientException e) {
            throw new TutorIaFalhouException(
                    "IA inacessivel ou com erro: " + e.getClass().getSimpleName(), e);
        }
        JsonNode resposta;
        try {
            resposta = mapper.readTree(json);
        } catch (JacksonException e) {
            throw new TutorIaFalhouException("IA respondeu um JSON invalido.", e);
        }
        String conteudo = resposta.path("choices").path(0)
                .path("message").path("content").asString(null);
        if (conteudo == null || conteudo.isBlank()) {
            throw new TutorIaFalhouException("IA respondeu sem conteudo.");
        }
        log.debug("Tutor IA respondeu ({} caracteres).", conteudo.length());
        return conteudo.trim();
    }

    private String corpoDoPedido(String promptSistema, String promptUsuario) {
        ObjectNode no = mapper.createObjectNode();
        no.put("model", modelo);
        ArrayNode mensagens = no.putArray("messages");
        ObjectNode sistema = mapper.createObjectNode();
        sistema.put("role", "system");
        sistema.put("content", promptSistema);
        mensagens.add(sistema);
        ObjectNode usuario = mapper.createObjectNode();
        usuario.put("role", "user");
        usuario.put("content", promptUsuario);
        mensagens.add(usuario);
        return no.toString();
    }
}
