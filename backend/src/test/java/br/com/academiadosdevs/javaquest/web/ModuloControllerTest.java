package br.com.academiadosdevs.javaquest.web;

import br.com.academiadosdevs.javaquest.dominio.StatusModulo;
import br.com.academiadosdevs.javaquest.servico.ExercicioService;
import br.com.academiadosdevs.javaquest.servico.ExercicioService.Fase;
import br.com.academiadosdevs.javaquest.servico.ModuloBloqueadoException;
import br.com.academiadosdevs.javaquest.servico.NaoEncontradoException;
import br.com.academiadosdevs.javaquest.servico.TrilhaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Mapeamento HTTP dos endpoints de módulo, com os serviços simulados.
 */
@WebMvcTest(ModuloController.class)
class ModuloControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TrilhaService trilhaService;

    @MockitoBean
    private ExercicioService exercicioService;

    @Test
    void detalheDoModuloResponde200() throws Exception {
        when(trilhaService.detalheModulo("N1-M01")).thenReturn(new ModuloDetalheDto(
                "N1-M01", "Variaveis", "descricao", "contexto de mercado",
                StatusModulo.DISPONIVEL, 0, 3, 0, false, false));

        mockMvc.perform(get("/api/modulos/N1-M01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.codigo").value("N1-M01"))
                .andExpect(jsonPath("$.contextoMercado").value("contexto de mercado"))
                .andExpect(jsonPath("$.status").value("DISPONIVEL"));
    }

    @Test
    void moduloInexistenteResponde404ComProblemDetail() throws Exception {
        when(trilhaService.detalheModulo("ZZZ")).thenThrow(new NaoEncontradoException("Modulo nao encontrado."));

        mockMvc.perform(get("/api/modulos/ZZZ"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.type").value("urn:javaquest:problema:nao-encontrado"))
                .andExpect(jsonPath("$.title").value("Recurso nao encontrado"));
    }

    @Test
    void proximoComExercicioResponde200() throws Exception {
        when(exercicioService.proximo(eq("N1-M01"), any(Fase.class)))
                .thenReturn(Optional.of(new ExercicioDto("N1-M01-001",
                        br.com.academiadosdevs.javaquest.dominio.TipoExercicio.MULTIPLA_ESCOLHA,
                        1, false, "enunciado", null, null, null, null, null, 3, null, null, null, null, null, null)));

        mockMvc.perform(get("/api/modulos/N1-M01/proximo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.codigo").value("N1-M01-001"))
                .andExpect(jsonPath("$.respostaCorreta").doesNotExist())
                .andExpect(jsonPath("$.explicacao").doesNotExist());
    }

    @Test
    void proximoSemConteudoResponde204() throws Exception {
        when(exercicioService.proximo(eq("N1-M01"), any(Fase.class))).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/modulos/N1-M01/proximo"))
                .andExpect(status().isNoContent());
    }

    @Test
    void moduloBloqueadoResponde409() throws Exception {
        when(exercicioService.proximo(eq("N1-M02"), any(Fase.class)))
                .thenThrow(new ModuloBloqueadoException("Modulo bloqueado. Conclua o modulo anterior."));

        mockMvc.perform(get("/api/modulos/N1-M02/proximo"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.type").value("urn:javaquest:problema:modulo-bloqueado"));
    }

    @Test
    void faseInvalidaResponde400() throws Exception {
        mockMvc.perform(get("/api/modulos/N1-M01/proximo?fase=QUALQUER"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void bossComoFaseChegaComoEnum() throws Exception {
        when(exercicioService.proximo(eq("N1-M01"), eq(Fase.BOSS))).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/modulos/N1-M01/proximo?fase=BOSS"))
                .andExpect(status().isNoContent());
    }

    @Test
    void respostaJsonNaoVaiEmHtml() throws Exception {
        when(trilhaService.detalheModulo("N1-M01")).thenReturn(new ModuloDetalheDto(
                "N1-M01", "Variaveis", null, null, StatusModulo.BLOQUEADO,
                0, 0, 0, false, false));

        mockMvc.perform(get("/api/modulos/N1-M01").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.descricao").doesNotExist())
                .andExpect(jsonPath("$.contextoMercado").doesNotExist());
    }
}
