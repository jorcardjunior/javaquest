package br.com.academiadosdevs.javaquest.web;

import br.com.academiadosdevs.javaquest.regras.RespostaInvalidaException;
import br.com.academiadosdevs.javaquest.servico.CartaoService;
import br.com.academiadosdevs.javaquest.servico.NaoEncontradoException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Mapeamento HTTP dos endpoints de cartão, com o serviço simulado.
 */
@WebMvcTest(CartaoController.class)
class CartaoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CartaoService cartaoService;

    @Test
    void doseDeHojeResponde200ESemGabarito() throws Exception {
        when(cartaoService.hoje()).thenReturn(new CartoesHojeDto(1, List.of(
                new CartaoHojeDto("N1-M01-C01", "N1-M01", "O que é uma variável?",
                        List.of("variável"), true, null, null))));

        mockMvc.perform(get("/api/cartoes/hoje"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.itens[0].codigo").value("N1-M01-C01"))
                .andExpect(jsonPath("$.itens[0].moduloCodigo").value("N1-M01"))
                .andExpect(jsonPath("$.itens[0].pergunta").value("O que é uma variável?"))
                .andExpect(jsonPath("$.itens[0].novo").value(true))
                .andExpect(jsonPath("$.itens[0].resposta").doesNotExist())
                .andExpect(jsonPath("$.itens[0].caixa").doesNotExist())
                .andExpect(jsonPath("$.itens[0].proximaRevisao").doesNotExist());
    }

    @Test
    void autoavaliacaoResponde200ComRespostaRevelada() throws Exception {
        when(cartaoService.responder(eq("N1-M01-C01"), any())).thenReturn(new CartaoResultadoDto(
                "N1-M01-C01", true, "É um nome que dá a um valor na memória.",
                2, false, LocalDate.of(2027, 1, 1), 3));

        mockMvc.perform(post("/api/cartoes/N1-M01-C01/resposta")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"acertou\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.codigo").value("N1-M01-C01"))
                .andExpect(jsonPath("$.correto").value(true))
                .andExpect(jsonPath("$.resposta").value("É um nome que dá a um valor na memória."))
                .andExpect(jsonPath("$.caixa").value(2))
                .andExpect(jsonPath("$.dominado").value(false))
                .andExpect(jsonPath("$.proximaRevisao").value("2027-01-01"))
                .andExpect(jsonPath("$.streakAtual").value(3));
    }

    @Test
    void cartaoInexistenteResponde404ComProblemDetail() throws Exception {
        when(cartaoService.responder(eq("ZZZ"), any()))
                .thenThrow(new NaoEncontradoException("Cartao nao encontrado."));

        mockMvc.perform(post("/api/cartoes/ZZZ/resposta")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"acertou\":true}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.type").value("urn:javaquest:problema:nao-encontrado"))
                .andExpect(jsonPath("$.title").value("Recurso nao encontrado"));
    }

    @Test
    void semAcertouResponde422() throws Exception {
        when(cartaoService.responder(any(), any())).thenThrow(
                new RespostaInvalidaException("Informe se voce acertou o cartao."));

        mockMvc.perform(post("/api/cartoes/N1-M01-C01/resposta")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.type").value("urn:javaquest:problema:resposta-invalida"));
    }

    @Test
    void corpoAusenteResponde422() throws Exception {
        when(cartaoService.responder(eq("N1-M01-C01"), isNull())).thenThrow(
                new RespostaInvalidaException("Informe se voce acertou o cartao."));

        mockMvc.perform(post("/api/cartoes/N1-M01-C01/resposta"))
                .andExpect(status().is(422));
    }
}
