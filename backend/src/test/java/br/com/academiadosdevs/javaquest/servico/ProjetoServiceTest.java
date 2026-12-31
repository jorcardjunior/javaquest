package br.com.academiadosdevs.javaquest.servico;

import br.com.academiadosdevs.javaquest.dominio.Projeto;
import br.com.academiadosdevs.javaquest.dominio.ProgressoModulo;
import br.com.academiadosdevs.javaquest.dominio.StatusProjeto;
import br.com.academiadosdevs.javaquest.regras.RespostaInvalidaException;
import br.com.academiadosdevs.javaquest.repositorio.NivelRepository;
import br.com.academiadosdevs.javaquest.repositorio.ProgressoModuloRepository;
import br.com.academiadosdevs.javaquest.repositorio.ProjetoRepository;
import br.com.academiadosdevs.javaquest.web.ChecklistProjetoRequest;
import br.com.academiadosdevs.javaquest.web.ProjetoDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Serviço de mini-projetos guiados (doc 03, seção 11; doc 05, seção 4.5 —
 * EVOLUCAO-3 E3-9): lista com desbloqueio por mundo, detalhe, marcação de
 * passo com ordem guiada e idempotência, checklist do recrutador e
 * "pronto para portfólio". O {@code @Transactional} desfaça os dados
 * sintéticos de cada teste.
 */
@SpringBootTest
@Transactional
class ProjetoServiceTest {

    @Autowired
    private ProjetoService projetoService;

    @Autowired
    private ProjetoRepository projetoRepository;

    @Autowired
    private NivelRepository nivelRepository;

    @Autowired
    private ProgressoModuloRepository progressoModuloRepository;

    @Test
    void listarMostraN1DisponivelEProjetoDeOutroMundoBloqueado() {
        projetoSinteticoN2();
        ProjetoDto lista = projetoService.listar();

        ProjetoDto.Item n1 = achar(lista, "PRJ-N1-01");
        assertEquals(StatusProjeto.DISPONIVEL, n1.status(), "usuario novo comeca no N1");
        assertEquals("Fundamentos de Lógica", n1.nivelTitulo());
        assertEquals(3, n1.totalPassos());
        assertEquals(0, n1.passosConcluidos());
        assertFalse(n1.prontoParaPortfolio());

        ProjetoDto.Item n2 = achar(lista, "PRJ-N2-99");
        assertEquals(StatusProjeto.BLOQUEADO, n2.status(), "N2 exige o boss do N1 concluido");
    }

    @Test
    void concluirBossDoN1LiberaOMundoN2() {
        projetoSinteticoN2();
        concluirBoss("N1-BOSS");

        ProjetoDto.Item n2 = achar(projetoService.listar(), "PRJ-N2-99");
        assertEquals(StatusProjeto.DISPONIVEL, n2.status());
    }

    @Test
    void detalharTrazPassosEChecklistZerado() {
        ProjetoDto.Detalhe detalhe = projetoService.detalhar("PRJ-N1-01");

        assertEquals("App de tarefas no console", detalhe.titulo());
        assertEquals(StatusProjeto.DISPONIVEL, detalhe.status());
        assertEquals(3, detalhe.passos().size());
        assertEquals(1, detalhe.passos().get(0).ordem());
        assertEquals("Projeto e menu", detalhe.passos().get(0).titulo());
        assertFalse(detalhe.passos().get(0).concluido());
        assertFalse(detalhe.checklist().roda());
        assertFalse(detalhe.prontoParaPortfolio());
    }

    @Test
    void marcarPassoForaDeOrdemDa409() {
        assertThrows(ProjetoPassoForaDeOrdemException.class,
                () -> projetoService.marcarPasso("PRJ-N1-01", 2));
    }

    @Test
    void marcarPassoEModoEmAndamentoEIdempotente() {
        ProjetoDto.Progresso primeiro = projetoService.marcarPasso("PRJ-N1-01", 1);
        assertEquals(StatusProjeto.EM_ANDAMENTO, primeiro.status());
        assertEquals(1, primeiro.passosConcluidos());
        assertFalse(primeiro.concluido());

        ProjetoDto.Progresso repetido = projetoService.marcarPasso("PRJ-N1-01", 1);
        assertEquals(1, repetido.passosConcluidos(), "repetir nao pode duplicar");
    }

    @Test
    void todosPassosConcluemEChecklistCompletoDeixaProntoParaPortfolio() {
        marcarTodosPassos();
        ProjetoDto.Progresso concluido = projetoService.marcarPasso("PRJ-N1-01", 3);

        assertEquals(StatusProjeto.CONCLUIDO, concluido.status());
        assertTrue(concluido.concluido());
        assertFalse(concluido.prontoParaPortfolio(), "sem checklist completo nao esta pronto");

        projetoService.responderChecklist("PRJ-N1-01", new ChecklistProjetoRequest(true, true, true));
        ProjetoDto.Detalhe detalhe = projetoService.detalhar("PRJ-N1-01");
        assertTrue(detalhe.prontoParaPortfolio());
        assertTrue(detalhe.checklist().roda());
        assertTrue(detalhe.checklist().temTestes());
        assertTrue(detalhe.checklist().readmeExplica());
    }

    @Test
    void checklistParcialNaoDeixaPronto() {
        marcarTodosPassos();
        projetoService.responderChecklist("PRJ-N1-01", new ChecklistProjetoRequest(true, false, true));

        assertFalse(projetoService.detalhar("PRJ-N1-01").prontoParaPortfolio());
    }

    @Test
    void passoInexistenteDa404() {
        assertThrows(ProjetoNaoEncontradoException.class,
                () -> projetoService.marcarPasso("PRJ-N1-01", 99));
    }

    @Test
    void projetoInexistenteDa404() {
        assertThrows(ProjetoNaoEncontradoException.class, () -> projetoService.detalhar("ZZZ"));
        assertThrows(ProjetoNaoEncontradoException.class, () -> projetoService.marcarPasso("ZZZ", 1));
        assertThrows(ProjetoNaoEncontradoException.class,
                () -> projetoService.responderChecklist("ZZZ", new ChecklistProjetoRequest(true, true, true)));
    }

    @Test
    void mundoBloqueadoRecusaMutacoesCom409EGETContinuaAberto() {
        projetoSinteticoN2();

        assertThrows(ProjetoMundoBloqueadoException.class,
                () -> projetoService.marcarPasso("PRJ-N2-99", 1));
        assertThrows(ProjetoMundoBloqueadoException.class,
                () -> projetoService.responderChecklist("PRJ-N2-99", new ChecklistProjetoRequest(true, true, true)));
        // GET não recusa: o detalhe vem com status BLOQUEADO (não há gabarito a esconder).
        assertEquals(StatusProjeto.BLOQUEADO, projetoService.detalhar("PRJ-N2-99").status());
    }

    @Test
    void checklistInvalidoDa422() {
        assertThrows(RespostaInvalidaException.class, () -> projetoService.responderChecklist("PRJ-N1-01", null));
        assertThrows(RespostaInvalidaException.class,
                () -> projetoService.responderChecklist("PRJ-N1-01", new ChecklistProjetoRequest(true, null, true)));
    }

    @Test
    void checklistSalvaBandierasERespondeProgresso() {
        ProjetoDto.Progresso progresso =
                projetoService.responderChecklist("PRJ-N1-01", new ChecklistProjetoRequest(true, false, true));

        assertEquals("PRJ-N1-01", progresso.codigo());
        assertEquals(StatusProjeto.DISPONIVEL, progresso.status());
        assertTrue(progresso.checklist().roda());
        assertFalse(progresso.checklist().temTestes());
        assertTrue(progresso.checklist().readmeExplica());
        assertFalse(progresso.prontoParaPortfolio());
    }

    // ---- auxiliares ----

    private void marcarTodosPassos() {
        for (int ordem = 1; ordem <= 3; ordem++) {
            projetoService.marcarPasso("PRJ-N1-01", ordem);
        }
    }

    private ProjetoDto.Item achar(ProjetoDto lista, String codigo) {
        return lista.projetos().stream()
                .filter(item -> item.codigo().equals(codigo))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Projeto " + codigo + " ausente da lista"));
    }

    private Projeto projetoSinteticoN2() {
        Projeto projeto = new Projeto();
        projeto.setCodigo("PRJ-N2-99");
        projeto.setNivel(nivelRepository.findById("N2").orElseThrow());
        projeto.setOrdem(99);
        projeto.setTitulo("Projeto sintetico do N2");
        projeto.setResumo("Existencia apenas para testar o desbloqueio por mundo.");
        projeto.setPassos("[{\"ordem\":1,\"titulo\":\"P1\",\"instrucao\":\"I1\",\"criterio\":\"C1\"},"
                + "{\"ordem\":2,\"titulo\":\"P2\",\"instrucao\":\"I2\",\"criterio\":\"C2\"}]");
        projeto.setAtivo(true);
        return projetoRepository.save(projeto);
    }

    private void concluirBoss(String codigoModulo) {
        ProgressoModulo progresso = new ProgressoModulo();
        progresso.setUsuarioId(1L);
        progresso.setModuloCodigo(codigoModulo);
        progresso.setBossAprovado(true);
        progresso.setConcluidoEm(OffsetDateTime.now());
        progressoModuloRepository.save(progresso);
    }
}
