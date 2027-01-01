package br.com.academiadosdevs.javaquest.web;

import br.com.academiadosdevs.javaquest.regras.RespostaInvalidaException;
import br.com.academiadosdevs.javaquest.servico.ConfiguracaoIaService;
import br.com.academiadosdevs.javaquest.servico.NaoEncontradoException;
import br.com.academiadosdevs.javaquest.servico.TutorRateLimitException;
import br.com.academiadosdevs.javaquest.servico.TutorRespondaPrimeiroException;
import br.com.academiadosdevs.javaquest.servico.TutorService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Mapeamento HTTP do tutor (doc 05, seção 4.4 — EVOLUCAO-3 E3-8; aba Tutor
 * de 2026-12-31): POST /api/tutor/travei e /api/tutor/explicar-erro com o
 * contrato de respostas — 200 ({@code modo} + 1 a 3 mensagens), 404
 * inexistente, 409 sem tentativa (R9), 422 corpo inválido e 429 rate limit —
 * e GET/PUT /api/tutor/configuracao ("Minha IA": 200 sem a chave, 422 corpo
 * inválido).
 */
@WebMvcTest(TutorController.class)
class TutorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TutorService tutorService;

    @MockitoBean
    private ConfiguracaoIaService configuracaoIaService;

    @Test
    void traveiResponde200ComModoEMensagens() throws Exception {
        when(tutorService.travei(new TraveiRequest("N1-M01-001", "onde travo?")))
                .thenReturn(new TutorDto(TutorDto.Modo.OFFLINE,
                        List.of("O que o enunciado pede exatamente?",
                                "Qual e o primeiro passo?")));

        mockMvc.perform(post("/api/tutor/travei")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigoExercicio\":\"N1-M01-001\",\"mensagem\":\"onde travo?\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.modo").value("OFFLINE"))
                .andExpect(jsonPath("$.mensagens.length()").value(2))
                .andExpect(jsonPath("$.mensagens[0]").value("O que o enunciado pede exatamente?"));
    }

    @Test
    void perguntarResponde200ComModoEMensagens() throws Exception {
        // Jorcard-AI (pedido do Jorge, 2027-01-01): chat livre.
        when(tutorService.perguntar(new PerguntarTutorRequest("o que e uma variavel?", null, null)))
                .thenReturn(new TutorDto(TutorDto.Modo.IA,
                        List.of("Uma variavel e um espaco nomeado na memoria.")));

        mockMvc.perform(post("/api/tutor/perguntar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"mensagem\":\"o que e uma variavel?\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.modo").value("IA"))
                .andExpect(jsonPath("$.mensagens[0]").value("Uma variavel e um espaco nomeado na memoria."));
    }

    @Test
    void perguntarComHistoricoEExercicioChegaNoServico() throws Exception {
        when(tutorService.perguntar(new PerguntarTutorRequest(
                "e agora?", "N1-M01-001",
                List.of(new PerguntarTutorRequest.ParHistorico("p1", "r1")))))
                .thenReturn(new TutorDto(TutorDto.Modo.OFFLINE, List.of("ok")));

        mockMvc.perform(post("/api/tutor/perguntar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"mensagem\":\"e agora?\","
                                + "\"codigoExercicio\":\"N1-M01-001\","
                                + "\"historico\":[{\"pergunta\":\"p1\",\"resposta\":\"r1\"}]}"))
                .andExpect(status().isOk());
    }

    @Test
    void perguntarComTelaECodigoModuloChegaNoServico() throws Exception {
        // Consciência de tela (pedido do Jorge, 2027-01-01): tela e módulo
        // em tela chegam ao serviço.
        when(tutorService.perguntar(new PerguntarTutorRequest(
                "e agora?", null, null, "Trilha", "N1-M03")))
                .thenReturn(new TutorDto(TutorDto.Modo.IA, List.of("ok")));

        mockMvc.perform(post("/api/tutor/perguntar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"mensagem\":\"e agora?\","
                                + "\"tela\":\"Trilha\",\"codigoModulo\":\"N1-M03\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void perguntarCorpoInvalidoResponde422() throws Exception {
        when(tutorService.perguntar(new PerguntarTutorRequest("", null, null)))
                .thenThrow(new RespostaInvalidaException("Informe a mensagem para o tutor."));

        mockMvc.perform(post("/api/tutor/perguntar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"mensagem\":\"\"}"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.type")
                        .value("urn:javaquest:problema:resposta-invalida"));
    }

    @Test
    void exercicioInexistenteResponde404() throws Exception {
        when(tutorService.travei(new TraveiRequest("ZZZ", null)))
                .thenThrow(new NaoEncontradoException("Exercicio nao encontrado."));

        mockMvc.perform(post("/api/tutor/travei")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigoExercicio\":\"ZZZ\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.type")
                        .value("urn:javaquest:problema:nao-encontrado"));
    }

    @Test
    void explicarErroSemTentativaResponde409ComCodigoErro() throws Exception {
        when(tutorService.explicarErro(new ExplicarErroRequest("N1-M01-001", null)))
                .thenThrow(new TutorRespondaPrimeiroException(
                        "Responda o exercicio primeiro."));

        mockMvc.perform(post("/api/tutor/explicar-erro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigoExercicio\":\"N1-M01-001\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigoErro").value("tutor_responda_primeiro"));
    }

    @Test
    void corpoInvalidoResponde422() throws Exception {
        when(tutorService.travei(new TraveiRequest("  ", null)))
                .thenThrow(new RespostaInvalidaException("Informe o codigo do exercicio."));

        mockMvc.perform(post("/api/tutor/travei")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigoExercicio\":\"  \"}"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.type")
                        .value("urn:javaquest:problema:resposta-invalida"));
    }

    @Test
    void corpoAusenteChegaNoServicoEVira422() throws Exception {
        // required = false no controller: sem corpo o serviço valida e responde
        // 422 (padrão do projeto) em vez de 400 do Spring.
        when(tutorService.travei(null))
                .thenThrow(new RespostaInvalidaException("Informe o codigo do exercicio."));

        mockMvc.perform(post("/api/tutor/travei")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnprocessableContent());
    }

    @Test
    void rateLimitEstouradoResponde429ComCodigoErro() throws Exception {
        when(tutorService.explicarErro(new ExplicarErroRequest("N1-M01-001", null)))
                .thenThrow(new TutorRateLimitException(
                        "Limite de chamadas ao tutor estourado."));

        mockMvc.perform(post("/api/tutor/explicar-erro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigoExercicio\":\"N1-M01-001\"}"))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.codigoErro").value("tutor_rate_limit"));
    }

    @Test
    void configuracaoResponde200SemDevolverAChave() throws Exception {
        when(configuracaoIaService.configuracao())
                .thenReturn(new ConfiguracaoIaDto("http://localhost:11434/v1", "llama3.2", true, false));

        mockMvc.perform(get("/api/tutor/configuracao"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.apiUrl").value("http://localhost:11434/v1"))
                .andExpect(jsonPath("$.modelo").value("llama3.2"))
                .andExpect(jsonPath("$.chaveConfigurada").value(true))
                .andExpect(jsonPath("$.globalConfigurada").value(false))
                .andExpect(jsonPath("$.apiKey").doesNotExist());
    }

    @Test
    void salvarConfiguracaoResponde200() throws Exception {
        // Corpo sem apiKey: Jackson desserializa o campo como null (o record
        // compara por valor — o stub precisa bater com o que o controller chama).
        when(configuracaoIaService.salvar(
                new ConfiguracaoIaRequest("http://localhost:11434/v1", null, "llama3.2")))
                .thenReturn(new ConfiguracaoIaDto("http://localhost:11434/v1", "llama3.2", false, false));

        mockMvc.perform(put("/api/tutor/configuracao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"apiUrl\":\"http://localhost:11434/v1\",\"modelo\":\"llama3.2\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.apiUrl").value("http://localhost:11434/v1"));
    }

    @Test
    void salvarComUrlInvalidaResponde422() throws Exception {
        when(configuracaoIaService.salvar(new ConfiguracaoIaRequest("localhost:11434", null, "m")))
                .thenThrow(new RespostaInvalidaException(
                        "A URL da IA deve comecar com http:// ou https://."));

        mockMvc.perform(put("/api/tutor/configuracao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"apiUrl\":\"localhost:11434\",\"modelo\":\"m\"}"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.type")
                        .value("urn:javaquest:problema:resposta-invalida"));
    }

    @Test
    void corpoAusenteNoPutChegaNoServicoEVira422() throws Exception {
        // required = false no controller: sem corpo o serviço valida e
        // responde 422 (padrão do projeto), como nos POSTs do tutor.
        when(configuracaoIaService.salvar(null))
                .thenThrow(new RespostaInvalidaException("Informe a URL da IA."));

        mockMvc.perform(put("/api/tutor/configuracao")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnprocessableContent());
    }
}
