package br.com.academiadosdevs.javaquest.web;

import br.com.academiadosdevs.javaquest.servico.RecapService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Mapeamento HTTP do resumo semanal, com o serviço simulado.
 */
@WebMvcTest(RecapController.class)
class RecapControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RecapService recapService;

    @Test
    void semanalResponde200ComResumoCompleto() throws Exception {
        when(recapService.semanal()).thenReturn(new RecapSemanalDto(
                LocalDate.of(2026, 12, 21), LocalDate.of(2026, 12, 27),
                5, 3, 60,
                List.of(new RecapSemanalDto.PorModulo(
                        "N1-M01", "Variáveis, tipos e atribuição", 2, 2, 100)),
                new RecapSemanalDto.Destaque("N1-M01", "Variáveis, tipos e atribuição", 100),
                new RecapSemanalDto.Destaque("N1-M01", "Variáveis, tipos e atribuição", 100),
                new RecapSemanalDto.Anterior(2, 50)));

        mockMvc.perform(get("/api/recap/semanal"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.inicio").value("2026-12-21"))
                .andExpect(jsonPath("$.fim").value("2026-12-27"))
                .andExpect(jsonPath("$.respondidas").value(5))
                .andExpect(jsonPath("$.acertos").value(3))
                .andExpect(jsonPath("$.percentualAcerto").value(60))
                .andExpect(jsonPath("$.porModulo[0].codigo").value("N1-M01"))
                .andExpect(jsonPath("$.porModulo[0].titulo").value("Variáveis, tipos e atribuição"))
                .andExpect(jsonPath("$.porModulo[0].percentual").value(100))
                .andExpect(jsonPath("$.destaqueForte.codigo").value("N1-M01"))
                .andExpect(jsonPath("$.destaqueFraco.codigo").value("N1-M01"))
                .andExpect(jsonPath("$.anterior.respondidas").value(2))
                .andExpect(jsonPath("$.anterior.percentualAcerto").value(50));
    }

    @Test
    void semRespostasPercentualFicaNuloESemDestaque() throws Exception {
        when(recapService.semanal()).thenReturn(new RecapSemanalDto(
                LocalDate.of(2026, 12, 21), LocalDate.of(2026, 12, 27),
                0, 0, null, List.of(), null, null,
                new RecapSemanalDto.Anterior(0, null)));

        mockMvc.perform(get("/api/recap/semanal"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.respondidas").value(0))
                .andExpect(jsonPath("$.percentualAcerto").doesNotExist())
                .andExpect(jsonPath("$.destaqueForte").doesNotExist())
                .andExpect(jsonPath("$.destaqueFraco").doesNotExist())
                .andExpect(jsonPath("$.porModulo").isEmpty())
                .andExpect(jsonPath("$.anterior.respondidas").value(0))
                .andExpect(jsonPath("$.anterior.percentualAcerto").doesNotExist());
    }
}
