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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Mapeamento HTTP do tutor (doc 05, seção 4.4 — EVOLUCAO-3 E3-8):
 * POST /api/tutor/travei e /api/tutor/explicar-erro com o contrato de
 * respostas do contrato — 200 ({@code modo} + 1 a 3 mensagens), 404
 * inexistente, 409 sem tentativa (R9), 422 corpo inválido e 429 rate limit.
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
}
