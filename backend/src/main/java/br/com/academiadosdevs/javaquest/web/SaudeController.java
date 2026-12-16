package br.com.academiadosdevs.javaquest.web;

import br.com.academiadosdevs.javaquest.servico.SaudeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoint de saúde da API: verifica se o banco responde.
 */
@RestController
@RequestMapping("/api")
public class SaudeController {

    private final SaudeService saudeService;

    public SaudeController(SaudeService saudeService) {
        this.saudeService = saudeService;
    }

    @GetMapping("/saude")
    public ResponseEntity<SaudeDto> saude() {
        String banco = saudeService.verificarBanco();
        return ResponseEntity.ok(new SaudeDto("ok", banco));
    }
}
