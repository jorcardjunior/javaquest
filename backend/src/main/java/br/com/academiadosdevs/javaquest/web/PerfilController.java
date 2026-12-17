package br.com.academiadosdevs.javaquest.web;

import br.com.academiadosdevs.javaquest.servico.PerfilService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Perfil do usuário: XP, nível, sequência e conquistas (doc 05, seção 4).
 */
@RestController
@RequestMapping("/api/perfil")
public class PerfilController {

    private final PerfilService perfilService;

    public PerfilController(PerfilService perfilService) {
        this.perfilService = perfilService;
    }

    @GetMapping
    public PerfilDto perfil() {
        return perfilService.perfil();
    }
}
