package br.com.academiadosdevs.javaquest.web;

import br.com.academiadosdevs.javaquest.servico.BancoIndisponivelException;
import br.com.academiadosdevs.javaquest.servico.SaudeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SaudeController.class)
class SaudeControllerTest {

    @Autowired
    private org.springframework.test.web.servlet.MockMvc mockMvc;

    @MockitoBean
    private SaudeService saudeService;

    @Test
    void saudeOkQuandoBancoResponde() throws Exception {
        given(saudeService.verificarBanco()).willReturn("ok");

        mockMvc.perform(get("/api/saude"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value("ok"))
                .andExpect(jsonPath("$.banco").value("ok"));
    }

    @Test
    void saude503QuandoBancoFalha() throws Exception {
        given(saudeService.verificarBanco())
                .willThrow(new BancoIndisponivelException("Falha ao consultar o banco de dados",
                        new RuntimeException("conexao recusada")));

        mockMvc.perform(get("/api/saude"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(503))
                .andExpect(jsonPath("$.title").value("Servico indisponivel"));
    }
}
