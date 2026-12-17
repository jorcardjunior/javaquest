package br.com.academiadosdevs.javaquest.web;

import br.com.academiadosdevs.javaquest.servico.TrilhaService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Mapa da trilha: níveis, módulos e status (doc 05, seção 4).
 */
@RestController
@RequestMapping("/api/trilha")
public class TrilhaController {

    private final TrilhaService trilhaService;

    public TrilhaController(TrilhaService trilhaService) {
        this.trilhaService = trilhaService;
    }

    @GetMapping
    public TrilhaDto trilha() {
        return trilhaService.trilha();
    }
}
