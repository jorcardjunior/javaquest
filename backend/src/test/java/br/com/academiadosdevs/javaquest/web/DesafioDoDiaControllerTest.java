package br.com.academiadosdevs.javaquest.web;

import br.com.academiadosdevs.javaquest.dominio.TipoExercicio;
import br.com.academiadosdevs.javaquest.servico.DesafioDoDiaService;
import br.com.academiadosdevs.javaquest.servico.NaoEncontradoException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Mapeamento HTTP do desafio do dia (doc 05, seção 4.3 — EVOLUCAO-3 E3-7):
 * GET /api/desafio-do-dia responde 200 com só conteúdo público (R9) e 404
 * quando não há pool em nenhuma dificuldade.
 */
@WebMvcTest(DesafioDoDiaController.class)
class DesafioDoDiaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DesafioDoDiaService desafioDoDiaService;

    @Test
    void desafioDoDiaResponde200ComSoPublico() throws Exception {
        when(desafioDoDiaService.hoje()).thenReturn(new DesafioDoDiaDto(
                new ExercicioDto("N1-M01-002", TipoExercicio.MULTIPLA_ESCOLHA, 2, false,
                        "Qual o tipo de x?", null, null, null,
                        List.of(new ExercicioDto.OpcaoDto("A", "int"),
                                new ExercicioDto.OpcaoDto("B", "double")),
                        List.of(), 2, List.of("variaveis"), null, null, null, null, null),
                "N1-M01", false, false, 0));

        mockMvc.perform(get("/api/desafio-do-dia"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.exercicio.codigo").value("N1-M01-002"))
                .andExpect(jsonPath("$.exercicio.enunciado").value("Qual o tipo de x?"))
                .andExpect(jsonPath("$.moduloCodigo").value("N1-M01"))
                .andExpect(jsonPath("$.respondidoHoje").value(false))
                .andExpect(jsonPath("$.acertouHoje").value(false))
                .andExpect(jsonPath("$.sequenciaDesafios").value(0));
    }

    @Test
    void semPoolEmNenhumaDificuldadeResponde404() throws Exception {
        when(desafioDoDiaService.hoje())
                .thenThrow(new NaoEncontradoException(
                        "Desafio do dia indisponivel: nenhum exercicio liberado ainda."));

        mockMvc.perform(get("/api/desafio-do-dia"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.type").value("urn:javaquest:problema:nao-encontrado"));
    }
}