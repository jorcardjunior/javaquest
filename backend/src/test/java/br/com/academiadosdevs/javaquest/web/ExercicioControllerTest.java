package br.com.academiadosdevs.javaquest.web;

import br.com.academiadosdevs.javaquest.dominio.TipoExercicio;
import br.com.academiadosdevs.javaquest.regras.RespostaInvalidaException;
import br.com.academiadosdevs.javaquest.servico.ExercicioService;
import br.com.academiadosdevs.javaquest.servico.Judge0IndisponivelException;
import br.com.academiadosdevs.javaquest.servico.NaoEncontradoException;
import br.com.academiadosdevs.javaquest.servico.RespostaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Mapeamento HTTP dos endpoints de exercício, com os serviços simulados
 * (doc 05, seção 4): /execucoes responde 200, 404, 422 e 503 com
 * {@code codigoErro: "judge0_indisponivel"}.
 */
@WebMvcTest(ExercicioController.class)
class ExercicioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ExercicioService exercicioService;

    @MockitoBean
    private RespostaService respostaService;

    @Test
    void execucaoComSucessoResponde200() throws Exception {
        when(exercicioService.executar(eq("N1-M01-001"), any(ExecucaoRequest.class)))
                .thenReturn(new ExecucaoResultadoDto(true, null, List.of(
                        new ResultadoCasoDto(1, true, "7", "14", "14\n", 82, 38688, null))));

        mockMvc.perform(post("/api/exercicios/N1-M01-001/execucoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigoFonte\":\"public class Main { }\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.compilou").value(true))
                .andExpect(jsonPath("$.erroCompilacao").doesNotExist())
                .andExpect(jsonPath("$.resultados[0].numero").value(1))
                .andExpect(jsonPath("$.resultados[0].passou").value(true))
                .andExpect(jsonPath("$.resultados[0].entrada").value("7"))
                .andExpect(jsonPath("$.resultados[0].saidaUsuario").value("14\n"))
                .andExpect(jsonPath("$.resultados[0].mensagem").doesNotExist());
    }

    @Test
    void execucaoComErroDeCompilacaoResponde200() throws Exception {
        when(exercicioService.executar(eq("N1-M01-001"), any(ExecucaoRequest.class)))
                .thenReturn(new ExecucaoResultadoDto(false, "Main.java:1: error: illegal start of expression",
                        List.of(new ResultadoCasoDto(1, false, "7", "14", null, null, null, null))));

        mockMvc.perform(post("/api/exercicios/N1-M01-001/execucoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigoFonte\":\"lixo\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.compilou").value(false))
                .andExpect(jsonPath("$.erroCompilacao").value("Main.java:1: error: illegal start of expression"))
                .andExpect(jsonPath("$.resultados[0].passou").value(false))
                .andExpect(jsonPath("$.resultados[0].saidaUsuario").doesNotExist());
    }

    @Test
    void execucaoEmExercicioInexistenteResponde404() throws Exception {
        when(exercicioService.executar(eq("ZZZ"), any(ExecucaoRequest.class)))
                .thenThrow(new NaoEncontradoException("Exercicio nao encontrado."));

        mockMvc.perform(post("/api/exercicios/ZZZ/execucoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigoFonte\":\"x\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.type").value("urn:javaquest:problema:nao-encontrado"));
    }

    @Test
    void execucaoInvalidaResponde422() throws Exception {
        when(exercicioService.executar(eq("N1-M01-001"), any(ExecucaoRequest.class)))
                .thenThrow(new RespostaInvalidaException("Envie o codigoFonte do seu programa."));

        mockMvc.perform(post("/api/exercicios/N1-M01-001/execucoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.type").value("urn:javaquest:problema:resposta-invalida"));
    }

    @Test
    void judge0IndisponivelResponde503ComCodigoErro() throws Exception {
        when(exercicioService.executar(eq("N1-M01-001"), any(ExecucaoRequest.class)))
                .thenThrow(new Judge0IndisponivelException("Judge0 inacessivel"));

        mockMvc.perform(post("/api/exercicios/N1-M01-001/execucoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigoFonte\":\"x\"}"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.type").value("urn:javaquest:problema:judge0-indisponivel"))
                .andExpect(jsonPath("$.codigoErro").value("judge0_indisponivel"));
    }

    @Test
    void autoexplicacaoResponde204() throws Exception {
        mockMvc.perform(post("/api/exercicios/N1-M01-001/autoexplicacao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"opcao\":\"LEI_COM_PRESSA\"}"))
                .andExpect(status().isNoContent());
    }

    @Test
    void autoexplicacaoEmExercicioInexistenteResponde404() throws Exception {
        doThrow(new NaoEncontradoException("Exercicio nao encontrado."))
                .when(respostaService)
                .registrarAutoexplicacao(eq("ZZZ"), any(AutoexplicacaoRequest.class));

        mockMvc.perform(post("/api/exercicios/ZZZ/autoexplicacao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"texto\":\"li com pressa\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.type").value("urn:javaquest:problema:nao-encontrado"));
    }

    @Test
    void autoexplicacaoInvalidaResponde422() throws Exception {
        doThrow(new RespostaInvalidaException("Envie ao menos uma opcao ou um texto."))
                .when(respostaService)
                .registrarAutoexplicacao(eq("N1-M01-001"), any(AutoexplicacaoRequest.class));

        mockMvc.perform(post("/api/exercicios/N1-M01-001/autoexplicacao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.type").value("urn:javaquest:problema:resposta-invalida"));
    }

    @Test
    void exercicioPorCodigoResponde200ComSoPublico() throws Exception {
        when(exercicioService.porCodigo("N1-M01-001"))
                .thenReturn(new ExercicioDto("N1-M01-001", TipoExercicio.MULTIPLA_ESCOLHA, 1, false,
                        "Qual o tipo de x?", null, null, null,
                        List.of(new ExercicioDto.OpcaoDto("A", "int"),
                                new ExercicioDto.OpcaoDto("B", "double")),
                        List.of(), 2, List.of("variaveis"), null, null, null, null, null));

        mockMvc.perform(get("/api/exercicios/N1-M01-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.codigo").value("N1-M01-001"))
                .andExpect(jsonPath("$.tipo").value("MULTIPLA_ESCOLHA"))
                .andExpect(jsonPath("$.enunciado").value("Qual o tipo de x?"))
                .andExpect(jsonPath("$.opcoes[0].id").value("A"));
    }

    @Test
    void exercicioPorCodigoInexistenteResponde404() throws Exception {
        when(exercicioService.porCodigo("ZZZ"))
                .thenThrow(new NaoEncontradoException("Exercicio nao encontrado."));

        mockMvc.perform(get("/api/exercicios/ZZZ"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.type").value("urn:javaquest:problema:nao-encontrado"));
    }
}
