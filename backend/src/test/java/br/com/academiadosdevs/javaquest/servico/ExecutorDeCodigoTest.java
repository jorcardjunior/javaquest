package br.com.academiadosdevs.javaquest.servico;

import br.com.academiadosdevs.javaquest.servico.ExecutorDeCodigo.Caso;
import br.com.academiadosdevs.javaquest.servico.ExecutorDeCodigo.Execucao;
import br.com.academiadosdevs.javaquest.servico.ExecutorDeCodigo.Resultado;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

/**
 * ExecutorDeCodigo contra um Judge0 simulado (MockRestServiceServer). Os
 * formatos das respostas reproduzem o Judge0 1.13.1 verificado empiricamente
 * (DECISOES, EVOLUCAO-2 passo 2.3): sucesso, erro de compilação, TLE, NZEC,
 * erro interno, indisponibilidade e poll.
 */
class ExecutorDeCodigoTest {

    private static final String URL = "http://judge0.falso";
    private static final String CODIGO =
            "public class Main { public static void main(String[] args) { } }";

    private final ObjectMapper mapper = new ObjectMapper();

    private MockRestServiceServer servidor;
    private ExecutorDeCodigo executor;

    @BeforeEach
    void montar() {
        RestClient.Builder builder = RestClient.builder().baseUrl(URL);
        servidor = MockRestServiceServer.bindTo(builder).build();
        executor = new ExecutorDeCodigo(builder.build());
    }

    @Test
    void comparacaoNormalizaCrlfEBrancoDoFim() {
        esperarPost("7", submissao(3, "Accepted", "42\r\n\n", null, null, "0.081", 38568));
        esperarPost("21", submissao(3, "Accepted", "419\n", null, null, "0.05", 38000));

        Execucao execucao = executor.executar(CODIGO, List.of(
                new Caso("7", "42"),
                new Caso("21", "420")));

        assertTrue(execucao.compilou());
        assertNull(execucao.erroCompilacao());
        assertEquals(2, execucao.resultados().size());

        Resultado primeiro = execucao.resultados().get(0);
        assertEquals(1, primeiro.numero());
        assertTrue(primeiro.passou(), "CRLF e branco do fim nao podem reprovar");
        assertEquals("42\r\n\n", primeiro.saidaUsuario(), "a saida crua e a que se mostra");
        assertNull(primeiro.mensagem());
        assertEquals(Integer.valueOf(81), primeiro.tempoMs());
        assertEquals(Integer.valueOf(38568), primeiro.memoriaKb());

        Resultado segundo = execucao.resultados().get(1);
        assertEquals(2, segundo.numero());
        assertFalse(segundo.passou());
        assertEquals("A saida do seu programa e diferente do esperado.", segundo.mensagem());
        servidor.verify();
    }

    @Test
    void erroDeCompilacaoReprovaTodosCSemRodarODemais() {
        String erroJavac = """
                Main.java:1: error: illegal start of expression
                public class Main { public static void main(String[] args) { System.out.println(; } }
                                     ^
                1 error
                """;
        esperarPost("7", submissao(6, "Compilation Error", null, erroJavac, null, null, null));

        Execucao execucao = executor.executar(CODIGO, List.of(
                new Caso("7", "42"),
                new Caso("21", "420")));

        assertFalse(execucao.compilou());
        assertNotNull(execucao.erroCompilacao());
        assertTrue(execucao.erroCompilacao().contains("error: illegal start of expression"));
        assertEquals(2, execucao.resultados().size());
        for (Resultado resultado : execucao.resultados()) {
            assertFalse(resultado.passou());
            assertNull(resultado.mensagem(), "o motivo ja esta em erroCompilacao");
            assertNull(resultado.tempoMs());
        }
        // Uma só expectation de POST: se o executor submetesse o caso 2, o
        // MockRestServiceServer reclamaria (mesma fonte, mesmo erro de compilacao).
        servidor.verify();
    }

    @Test
    void tempoLimiteEExecucaoComErroViramMensagensAmigaveis() {
        esperarPost("7", submissao(5, "Time Limit Exceeded", null, null,
                "Time limit exceeded (wall clock)", "0.002", 3176));
        esperarPost("21", submissao(11, "Runtime Error (NZEC)", "1\n", null,
                "Exited with error status 1", "0.081", 38392));

        Execucao execucao = executor.executar(CODIGO, List.of(
                new Caso("7", "42"),
                new Caso("21", "420")));

        assertTrue(execucao.compilou());
        Resultado tle = execucao.resultados().get(0);
        assertFalse(tle.passou());
        assertEquals("Tempo limite de execucao excedido.", tle.mensagem());
        assertNull(tle.saidaUsuario());

        Resultado nzec = execucao.resultados().get(1);
        assertFalse(nzec.passou());
        assertEquals("Erro de execucao: excecao nao tratada ou codigo de saida com erro.",
                nzec.mensagem());
        assertEquals("1\n", nzec.saidaUsuario(), "a saida parcial antes do erro continua util");
    }

    @Test
    void judge0IndisponivelViraExcecao() {
        servidor.expect(requestTo(URL + "/submissions?base64_encoded=true&wait=true"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.SERVICE_UNAVAILABLE));
        assertThrows(Judge0IndisponivelException.class,
                () -> executor.executar(CODIGO, List.of(new Caso("7", "42"))));

        servidor.reset();
        esperarPost("7", submissao(13, "Internal Error", null, null,
                "something went wrong", null, null));
        assertThrows(Judge0IndisponivelException.class,
                () -> executor.executar(CODIGO, List.of(new Caso("7", "42"))));
    }

    @Test
    void pollAteStatusFinalQuandoSubmissaoNaoResolveNaHora() {
        esperarPost("7", submissao(2, "Processing", null, null, null, null, null));
        servidor.expect(requestTo(URL + "/submissions/token-de-teste?base64_encoded=true"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(submissao(3, "Accepted", "42\n", null, null,
                        "0.081", 38568), MediaType.APPLICATION_JSON));

        Execucao execucao = executor.executar(CODIGO, List.of(new Caso("7", "42")));

        assertTrue(execucao.resultados().get(0).passou());
        servidor.verify();
    }

    private void esperarPost(String entrada, String corpoResposta) {
        servidor.expect(requestTo(URL + "/submissions?base64_encoded=true&wait=true"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().json(corpoEsperado(entrada)))
                .andRespond(withSuccess(corpoResposta, MediaType.APPLICATION_JSON));
    }

    /** Corpo esperado do POST — mesma ordem de chaves do ExecutorDeCodigo. */
    private String corpoEsperado(String entrada) {
        return mapper.createObjectNode()
                .put("language_id", 62)
                .put("source_code", base64(CODIGO))
                .put("stdin", base64(entrada))
                .put("cpu_time_limit", 2.0)
                .put("wall_time_limit", 5.0)
                .put("memory_limit", 5242880)
                .toString();
    }

    /** Resposta no formato do Judge0: texto em base64 com quebras (como o encode64 do Ruby). */
    private String submissao(int statusId, String descricao, String stdout, String compileOutput,
                             String message, String time, Integer memoria) {
        ObjectNode no = mapper.createObjectNode();
        ObjectNode status = no.putObject("status");
        status.put("id", statusId);
        status.put("description", descricao);
        no.put("token", "token-de-teste");
        if (stdout != null) {
            no.put("stdout", base64Mime(stdout));
        }
        if (compileOutput != null) {
            no.put("compile_output", base64Mime(compileOutput));
        }
        if (message != null) {
            no.put("message", message);
        }
        if (time != null) {
            no.put("time", time);
        }
        if (memoria != null) {
            no.put("memory", memoria);
        }
        return mapper.writeValueAsString(no);
    }

    private static String base64(String texto) {
        return Base64.getEncoder().encodeToString(texto.getBytes(StandardCharsets.UTF_8));
    }

    /** Encoder MIME quebra a cada 76 chars — exercita a tolerância do decoder. */
    private static String base64Mime(String texto) {
        return Base64.getMimeEncoder().encodeToString(texto.getBytes(StandardCharsets.UTF_8));
    }
}
