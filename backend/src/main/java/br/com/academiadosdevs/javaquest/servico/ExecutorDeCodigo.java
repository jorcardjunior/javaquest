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

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.function.Supplier;

/**
 * O único componente que fala com o Judge0 (doc 05, seção 4.1).
 *
 * <p>Submete o código do usuário (Java — language_id 62) uma vez por caso, com o
 * stdin do caso, limites de CPU/parede/memória e sem rede. Compara a stdout com a
 * saída esperada depois de normalizar (CRLF→LF e espaços em branco do fim
 * removidos). Nunca registra o código nem a stdout em log (§7 do doc 05).
 * Judge0 indisponível ou lento: {@link Judge0IndisponivelException} (503).</p>
 *
 * <p>Os formatos HTTP usados aqui foram verificados empiricamente contra o
 * Judge0 1.13.1 e no código-fonte oficial (DECISOES, EVOLUCAO-2 passo 2.3):
 * status em {@code app/enumerations/status.rb}; {@code time} vem como string;
 * campos de texto vão em base64 com quebras de linha (o decodificador precisa
 * tolerar — {@link Base64#getMimeDecoder()}).</p>
 */
@Component
public class ExecutorDeCodigo {

    private static final Logger log = LoggerFactory.getLogger(ExecutorDeCodigo.class);

    /** Java (OpenJDK 13.0.1) no Judge0 1.13.1 — DECISOES, EVOLUCAO-2 passo 1. */
    private static final int LINGUAGEM_JAVA = 62;
    private static final double LIMITE_CPU_SEGUNDOS = 2.0;
    private static final double LIMITE_PAREDE_SEGUNDOS = 5.0;
    private static final int LIMITE_MEMORIA_KB = 5242880;

    /** Ids de status do Judge0 (fonte: judge0-src, app/enumerations/status.rb). */
    private static final int STATUS_NA_FILA = 1;
    private static final int STATUS_PROCESSANDO = 2;
    private static final int STATUS_ACEITO = 3;
    private static final int STATUS_ERRO_COMPILACAO = 6;
    private static final int STATUS_ERRO_INTERNO = 13;

    private static final int POLL_INTERVALO_MS = 500;
    private static final int POLL_TENTATIVAS = 20;

    private static final String MENSAGEM_DIVERGENCIA =
            "A saida do seu programa e diferente do esperado.";

    private final RestClient restClient;
    private final ObjectMapper mapper = new ObjectMapper();

    @Autowired
    public ExecutorDeCodigo(@Value("${app.judge0.url:http://127.0.0.1:2358}") String url) {
        this(construirRestClient(url));
    }

    ExecutorDeCodigo(RestClient restClient) {
        this.restClient = restClient;
    }

    private static RestClient construirRestClient(String url) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(2));
        factory.setReadTimeout(Duration.ofSeconds(15));
        return RestClient.builder().baseUrl(url).requestFactory(factory).build();
    }

    /**
     * Roda o código uma vez por caso e compara a saída normalizada.
     *
     * <p>Se a compilação falha, os casos restantes nem são submetidos (mesma
     * fonte, mesmo erro): todos ficam {@code passou=false} e
     * {@code erroCompilacao} é preenchido uma única vez.</p>
     */
    public Execucao executar(String codigoFonte, List<Caso> casos) {
        List<Resultado> resultados = new ArrayList<>();
        String erroCompilacao = null;
        for (int i = 0; i < casos.size(); i++) {
            int numero = i + 1;
            if (erroCompilacao != null) {
                resultados.add(new Resultado(numero, false, null, null, null, null));
                continue;
            }
            JsonNode submissao = submeter(codigoFonte, casos.get(i).entrada());
            int statusId = statusDa(submissao);
            log.debug("Caso {} no Judge0: status {}", numero, statusId);
            if (statusId == STATUS_ERRO_COMPILACAO) {
                erroCompilacao = erroDeCompilacao(submissao);
                resultados.add(new Resultado(numero, false, null, null, null, null));
                continue;
            }
            resultados.add(avaliarCaso(numero, submissao, casos.get(i)));
        }
        return new Execucao(erroCompilacao == null, erroCompilacao, resultados);
    }

    /**
     * POST /submissions?base64_encoded=true&amp;wait=true. Com wait=true o
     * Judge0 roda a submissão na hora; se ainda vier fila/processing (defensivo),
     * faz poll do token até o status final.
     */
    private JsonNode submeter(String codigoFonte, String entrada) {
        String corpo = mapper.createObjectNode()
                .put("language_id", LINGUAGEM_JAVA)
                .put("source_code", base64(codigoFonte))
                .put("stdin", base64(entrada))
                .put("cpu_time_limit", LIMITE_CPU_SEGUNDOS)
                .put("wall_time_limit", LIMITE_PAREDE_SEGUNDOS)
                .put("memory_limit", LIMITE_MEMORIA_KB)
                .toString();
        JsonNode resposta = chamar(() -> restClient.post()
                .uri("/submissions?base64_encoded=true&wait=true")
                .contentType(MediaType.APPLICATION_JSON)
                .body(corpo)
                .retrieve()
                .body(String.class));
        int statusId = statusDa(resposta);
        if (statusId != STATUS_NA_FILA && statusId != STATUS_PROCESSANDO) {
            return resposta;
        }
        String token = resposta.path("token").asString("");
        if (token.isBlank()) {
            throw new Judge0IndisponivelException("Judge0 nao devolveu o token da submissao.");
        }
        return aguardarFinal(token);
    }

    private JsonNode aguardarFinal(String token) {
        for (int tentativa = 0; tentativa < POLL_TENTATIVAS; tentativa++) {
            dormir(POLL_INTERVALO_MS);
            JsonNode resposta = chamar(() -> restClient.get()
                    .uri(uriBuilder -> uriBuilder.path("/submissions/{token}")
                            .queryParam("base64_encoded", "true")
                            .build(token))
                    .retrieve()
                    .body(String.class));
            int statusId = statusDa(resposta);
            if (statusId != STATUS_NA_FILA && statusId != STATUS_PROCESSANDO) {
                return resposta;
            }
        }
        throw new Judge0IndisponivelException("Judge0 nao concluiu a submissao a tempo.");
    }

    private Resultado avaliarCaso(int numero, JsonNode submissao, Caso caso) {
        if (submissao.path("status").isMissingNode()) {
            throw new Judge0IndisponivelException("Judge0 respondeu sem status.");
        }
        int statusId = statusDa(submissao);
        if (statusId == STATUS_ERRO_INTERNO) {
            throw new Judge0IndisponivelException("Judge0 reportou erro interno na submissao.");
        }
        String saida = decodar(submissao.path("stdout"));
        Integer tempoMs = tempoMs(submissao.path("time"));
        Integer memoriaKb = memoriaKb(submissao.path("memory"));

        if (statusId == STATUS_ACEITO) {
            boolean passou = comparar(saida, caso.saidaEsperada());
            return new Resultado(numero, passou, saida,
                    passou ? null : MENSAGEM_DIVERGENCIA, tempoMs, memoriaKb);
        }
        return new Resultado(numero, false, saida, mensagemDeFalha(statusId), tempoMs, memoriaKb);
    }

    /** Traduz qualquer falha de comunicação com o Judge0 em indisponibilidade (503). */
    private JsonNode chamar(Supplier<String> chamada) {
        String json;
        try {
            json = chamada.get();
        } catch (RestClientException e) {
            throw new Judge0IndisponivelException(
                    "Judge0 inacessivel ou com erro: " + e.getClass().getSimpleName(), e);
        }
        try {
            return mapper.readTree(json);
        } catch (JacksonException e) {
            throw new Judge0IndisponivelException("Judge0 respondeu um JSON invalido.", e);
        }
    }

    private static int statusDa(JsonNode submissao) {
        return submissao.path("status").path("id").asInt(0);
    }

    /** O javac escreve o erro em compile_output (fallback: stderr); nunca volta vazio. */
    private static String erroDeCompilacao(JsonNode submissao) {
        String erro = decodar(submissao.path("compile_output"));
        if (erro == null || erro.isBlank()) {
            erro = decodar(submissao.path("stderr"));
        }
        if (erro == null || erro.isBlank()) {
            erro = "Erro de compilacao.";
        }
        return erro;
    }

    /**
     * Mensagem curta por status, em português e sem dados do gabarito — segura
     * até para caso oculto (doc 05, seção 4.1: oculto só ganha numero, passou
     * e mensagem quando falha).
     */
    private static String mensagemDeFalha(int statusId) {
        return switch (statusId) {
            case 5 -> "Tempo limite de execucao excedido.";
            case 7 -> "Erro de execucao: acesso invalido a memoria.";
            case 8 -> "Erro de execucao: arquivo grande demais.";
            case 9 -> "Erro de execucao: operacao aritmetica invalida.";
            case 10 -> "Erro de execucao: programa abortado.";
            case 11 -> "Erro de execucao: excecao nao tratada ou codigo de saida com erro.";
            case 12 -> "Erro de execucao.";
            case 14 -> "Erro de execucao: formato invalido.";
            default -> "Erro de execucao.";
        };
    }

    /** Normaliza (CRLF→LF, branco do fim fora) e exige igualdade exata (doc 05, 4.1). */
    private static boolean comparar(String saidaUsuario, String saidaEsperada) {
        return normalizar(saidaUsuario).equals(normalizar(saidaEsperada));
    }

    private static String normalizar(String texto) {
        if (texto == null) {
            return "";
        }
        String semCrlf = texto.replace("\r\n", "\n");
        int fim = semCrlf.length();
        while (fim > 0 && Character.isWhitespace(semCrlf.charAt(fim - 1))) {
            fim--;
        }
        return semCrlf.substring(0, fim);
    }

    private static String base64(String texto) {
        return Base64.getEncoder().encodeToString(texto.getBytes(StandardCharsets.UTF_8));
    }

    /** Ruby's Base64.encode64 quebra a cada 60 chars; o decoder MIME tolera quebras. */
    private static String decodar(JsonNode node) {
        if (node.isMissingNode() || node.isNull()) {
            return null;
        }
        String valor = node.asString(null);
        if (valor == null) {
            return null;
        }
        return new String(Base64.getMimeDecoder().decode(valor), StandardCharsets.UTF_8);
    }

    /** O Judge0 manda time como string ("0.081") e memory como número; aceita os dois. */
    private static Integer tempoMs(JsonNode node) {
        Double segundos = numero(node);
        return segundos == null ? null : (int) Math.round(segundos * 1000);
    }

    private static Integer memoriaKb(JsonNode node) {
        Double valor = numero(node);
        return valor == null ? null : valor.intValue();
    }

    private static Double numero(JsonNode node) {
        if (node.isMissingNode() || node.isNull()) {
            return null;
        }
        if (node.isNumber()) {
            return node.asDouble();
        }
        String texto = node.asString(null);
        if (texto == null || texto.isBlank()) {
            return null;
        }
        try {
            return Double.parseDouble(texto.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static void dormir(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new Judge0IndisponivelException("Execucao interrompida.", e);
        }
    }

    /** Um caso a executar: entrada para o stdin e saída esperada. */
    public record Caso(String entrada, String saidaEsperada) {
    }

    /** Resultado de um caso; mensagem curta e segura (não revela o esperado de caso oculto). */
    public record Resultado(int numero, boolean passou, String saidaUsuario, String mensagem,
                            Integer tempoMs, Integer memoriaKb) {
    }

    /** Resultado da execução do código em todos os casos. */
    public record Execucao(boolean compilou, String erroCompilacao, List<Resultado> resultados) {
    }
}
