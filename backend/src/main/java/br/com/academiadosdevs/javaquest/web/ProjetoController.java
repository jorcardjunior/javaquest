package br.com.academiadosdevs.javaquest.web;

import br.com.academiadosdevs.javaquest.servico.ProjetoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Mini-projetos guiados (doc 05, seção 4.5 — EVOLUCAO-3 E3-9). Sem regra de
 * negócio aqui: tudo vai para o {@link ProjetoService}. O corpo do
 * checklist é {@code required = false} para que a falta dele chegue ao
 * serviço e vire 422 no padrão do projeto (mesmo espírito do tutor).
 */
@RestController
@RequestMapping("/api/projetos")
public class ProjetoController {

    private final ProjetoService projetoService;

    public ProjetoController(ProjetoService projetoService) {
        this.projetoService = projetoService;
    }

    @GetMapping
    public ProjetoDto listar() {
        return projetoService.listar();
    }

    @GetMapping("/{codigo}")
    public ProjetoDto.Detalhe detalhar(@PathVariable String codigo) {
        return projetoService.detalhar(codigo);
    }

    @PostMapping("/{codigo}/passos/{ordem}")
    public ProjetoDto.Progresso marcarPasso(@PathVariable String codigo, @PathVariable int ordem) {
        return projetoService.marcarPasso(codigo, ordem);
    }

    @PostMapping("/{codigo}/checklist")
    public ProjetoDto.Progresso responderChecklist(@PathVariable String codigo,
                                                   @RequestBody(required = false) ChecklistProjetoRequest request) {
        return projetoService.responderChecklist(codigo, request);
    }
}
