package br.com.academiadosdevs.javaquest.web;

import br.com.academiadosdevs.javaquest.dominio.StatusProjeto;
import br.com.academiadosdevs.javaquest.regras.RespostaInvalidaException;
import br.com.academiadosdevs.javaquest.servico.ProjetoMundoBloqueadoException;
import br.com.academiadosdevs.javaquest.servico.ProjetoNaoEncontradoException;
import br.com.academiadosdevs.javaquest.servico.ProjetoPassoForaDeOrdemException;
import br.com.academiadosdevs.javaquest.servico.ProjetoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Mapeamento HTTP dos mini-projetos guiados (doc 05, seção 4.5 —
 * EVOLUCAO-3 E3-9): GET lista/detalhe, POST passo (409 mundo/ordem, 404) e
 * POST checklist (corpo ausente vira 422 no serviço, padrão do tutor).
 */
@WebMvcTest(ProjetoController.class)
class ProjetoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProjetoService projetoService;

    @Test
    void listarResponde200ComProjetos() throws Exception {
        when(projetoService.listar()).thenReturn(new ProjetoDto(List.of(
                new ProjetoDto.Item("PRJ-N1-01", "N1", "Fundamentos de Logica",
                        "App de tarefas no console", "Resumo.",
                        StatusProjeto.DISPONIVEL, 3, 0, false))));

        mockMvc.perform(get("/api/projetos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projetos.length()").value(1))
                .andExpect(jsonPath("$.projetos[0].codigo").value("PRJ-N1-01"))
                .andExpect(jsonPath("$.projetos[0].status").value("DISPONIVEL"))
                .andExpect(jsonPath("$.projetos[0].totalPassos").value(3));
    }

    @Test
    void detalharInexistenteResponde404ComCodigoErro() throws Exception {
        when(projetoService.detalhar("ZZZ"))
                .thenThrow(new ProjetoNaoEncontradoException("Projeto 'ZZZ' nao encontrado."));

        mockMvc.perform(get("/api/projetos/ZZZ"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigoErro").value("projeto_nao_encontrado"));
    }

    @Test
    void detalharResponde200ComPassosEChecklist() throws Exception {
        when(projetoService.detalhar("PRJ-N1-01")).thenReturn(new ProjetoDto.Detalhe(
                "PRJ-N1-01", "N1", "Fundamentos de Logica", "App de tarefas no console", "Resumo.",
                StatusProjeto.EM_ANDAMENTO,
                List.of(new ProjetoDto.Passo(1, "Projeto e menu", "Faca o menu.", "Compila.", true)),
                new ProjetoDto.Checklist(false, false, false),
                false));

        mockMvc.perform(get("/api/projetos/PRJ-N1-01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.passos.length()").value(1))
                .andExpect(jsonPath("$.passos[0].concluido").value(true))
                .andExpect(jsonPath("$.checklist.roda").value(false));
    }

    @Test
    void marcarPassoResponde200ComProgresso() throws Exception {
        when(projetoService.marcarPasso("PRJ-N1-01", 1)).thenReturn(new ProjetoDto.Progresso(
                "PRJ-N1-01", StatusProjeto.EM_ANDAMENTO, 3, 1, false,
                new ProjetoDto.Checklist(false, false, false), false));

        mockMvc.perform(post("/api/projetos/PRJ-N1-01/passos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.codigo").value("PRJ-N1-01"))
                .andExpect(jsonPath("$.passosConcluidos").value(1))
                .andExpect(jsonPath("$.concluido").value(false));
    }

    @Test
    void marcarPassoForaDeOrdemResponde409ComCodigoErro() throws Exception {
        when(projetoService.marcarPasso("PRJ-N1-01", 2))
                .thenThrow(new ProjetoPassoForaDeOrdemException("Conclua o passo 1 antes do passo 2."));

        mockMvc.perform(post("/api/projetos/PRJ-N1-01/passos/2"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigoErro").value("projeto_passo_fora_de_ordem"));
    }

    @Test
    void mundoBloqueadoResponde409ComCodigoErro() throws Exception {
        when(projetoService.marcarPasso("PRJ-N2-99", 1))
                .thenThrow(new ProjetoMundoBloqueadoException("O mundo N2 ainda nao esta liberado."));

        mockMvc.perform(post("/api/projetos/PRJ-N2-99/passos/1"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigoErro").value("projeto_mundo_bloqueado"));
    }

    @Test
    void checklistAusenteChegaNoServicoEVira422() throws Exception {
        // required = false no controller: sem corpo o serviço valida e responde
        // 422 (padrão do projeto) em vez de 400 do Spring.
        when(projetoService.responderChecklist(eq("PRJ-N1-01"), isNull()))
                .thenThrow(new RespostaInvalidaException("O checklist precisa das tres perguntas."));

        mockMvc.perform(post("/api/projetos/PRJ-N1-01/checklist")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnprocessableContent());
    }

    @Test
    void checklistValidoResponde200ComProgresso() throws Exception {
        when(projetoService.responderChecklist("PRJ-N1-01", new ChecklistProjetoRequest(true, false, true)))
                .thenReturn(new ProjetoDto.Progresso("PRJ-N1-01", StatusProjeto.DISPONIVEL, 3, 0, false,
                        new ProjetoDto.Checklist(true, false, true), false));

        mockMvc.perform(post("/api/projetos/PRJ-N1-01/checklist")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"roda\":true,\"temTestes\":false,\"readmeExplica\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.checklist.roda").value(true))
                .andExpect(jsonPath("$.checklist.temTestes").value(false))
                .andExpect(jsonPath("$.checklist.readmeExplica").value(true))
                .andExpect(jsonPath("$.prontoParaPortfolio").value(false));
    }
}
