package br.com.academiadosdevs.javaquest.servico;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

/**
 * Cliente da IA do tutor (doc 05, seção 4.4 — EVOLUCAO-3 E3-8) contra um
 * endpoint OpenAI-compatível simulado (MockRestServiceServer): corpo do
 * pedido ({@code model} + {@code messages}), chave no header, extração de
 * {@code choices[0].message.content} e cada falha virando
 * {@link TutorIaFalhouException} (o serviço cai no offline — o site funciona
 * sempre).
 */
class ClienteTutorDeIATest {

    private static final String URL = "http://tutor.falso/v1";
    private static final String CHAVE = "chave-de-teste";
    private static final String MODELO = "modelo-de-teste";

    private final ObjectMapper mapper = new ObjectMapper();

    private MockRestServiceServer servidor;
    private ClienteTutorDeIA cliente;

    @BeforeEach
    void montar() {
        RestClient.Builder builder = RestClient.builder()
                .baseUrl(URL)
                .defaultHeader("Authorization", "Bearer " + CHAVE);
        servidor = MockRestServiceServer.bindTo(builder).build();
        cliente = new ClienteTutorDeIA(builder.build(), CHAVE, MODELO);
    }

    @Test
    void semUrlOuChaveNaoEstaConfigurado() {
        assertFalse(new ClienteTutorDeIA(null, "", MODELO).estaConfigurado(),
                "sem URL, sem IA");
        assertFalse(new ClienteTutorDeIA(RestClient.builder().baseUrl(URL).build(),
                "  ", MODELO).estaConfigurado(), "chave em branco nao configura");
        assertFalse(new ClienteTutorDeIA(RestClient.builder().baseUrl(URL).build(),
                CHAVE, "").estaConfigurado(), "sem modelo nao configura");
        assertTrue(cliente.estaConfigurado());
        // Pedir sem configuração nunca sai como erro 500: vira falha tratável.
        assertThrows(TutorIaFalhouException.class,
                () -> new ClienteTutorDeIA(null, "", "").pedir("s", "u"));
    }

    @Test
    void pedidoNoFormatoOpenAEErroDeConteudoExtraido() {
        esperarPost("voce e o tutor", conteudo("  Pense no que o laco faz.  "));

        String resposta = cliente.pedir("voce e o tutor", "onde travei?");

        assertEquals("Pense no que o laco faz.", resposta, "conteudo com as bordas aparadas");
        servidor.verify();
    }

    @Test
    void falhasDeComunicacaoViramTutorIaFalhou() {
        // HTTP de erro.
        servidor.expect(requestTo(URL + "/chat/completions"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.INTERNAL_SERVER_ERROR));
        assertThrows(TutorIaFalhouException.class, () -> cliente.pedir("s", "u"));

        // Endpoint fora do ar (IOException bruta).
        servidor.reset();
        servidor.expect(requestTo(URL + "/chat/completions"))
                .andRespond(request -> {
                    throw new IOException("connect refused");
                });
        TutorIaFalhouException semRede = assertThrows(TutorIaFalhouException.class,
                () -> cliente.pedir("s", "u"));
        assertTrue(semRede.getMessage().contains("IA inacessivel"),
                "motivo sem teor da conversa (R11): " + semRede.getMessage());

        // JSON inválido.
        servidor.reset();
        esperarResposta("nao sou json", MediaType.APPLICATION_JSON);
        assertThrows(TutorIaFalhouException.class, () -> cliente.pedir("s", "u"));

        // Resposta sem conteudo.
        servidor.reset();
        esperarResposta("{\"choices\":[]}", MediaType.APPLICATION_JSON);
        assertThrows(TutorIaFalhouException.class, () -> cliente.pedir("s", "u"));

        servidor.verify();
    }

    private void esperarPost(String promptSistema, String conteudoResposta) {
        servidor.expect(requestTo(URL + "/chat/completions"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Authorization", "Bearer " + CHAVE))
                .andExpect(content().json(corpoEsperado(promptSistema, "onde travei?")))
                .andRespond(withSuccess(conteudoResposta, MediaType.APPLICATION_JSON));
    }

    private void esperarResposta(String corpo, MediaType tipo) {
        servidor.expect(requestTo(URL + "/chat/completions"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess(corpo, tipo));
    }

    /** Corpo esperado do POST — mesma ordem de chaves do ClienteTutorDeIA. */
    private String corpoEsperado(String promptSistema, String promptUsuario) {
        ObjectNode no = mapper.createObjectNode();
        no.put("model", MODELO);
        no.putArray("messages")
                .add(mensagem("system", promptSistema))
                .add(mensagem("user", promptUsuario));
        return no.toString();
    }

    private ObjectNode mensagem(String papel, String texto) {
        ObjectNode no = mapper.createObjectNode();
        no.put("role", papel);
        no.put("content", texto);
        return no;
    }

    private static String conteudo(String texto) {
        return "{\"choices\":[{\"message\":{\"role\":\"assistant\",\"content\":"
                + "\"" + texto.replace("\"", "\\\"") + "\"}}]}";
    }
}
