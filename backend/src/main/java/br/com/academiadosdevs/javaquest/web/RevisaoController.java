package br.com.academiadosdevs.javaquest.web;

import br.com.academiadosdevs.javaquest.servico.RevisaoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Revisão diária e Caderno de erros (doc 05, seção 4).
 */
@RestController
@RequestMapping("/api/revisao")
public class RevisaoController {

    private final RevisaoService revisaoService;

    public RevisaoController(RevisaoService revisaoService) {
        this.revisaoService = revisaoService;
    }

    /** Até 10 itens vencidos, mais antigos primeiro. */
    @GetMapping("/hoje")
    public RevisaoHojeDto hoje() {
        return revisaoService.hoje();
    }

    @GetMapping("/caderno")
    public List<CadernoItemDto> caderno() {
        return revisaoService.caderno();
    }
}
