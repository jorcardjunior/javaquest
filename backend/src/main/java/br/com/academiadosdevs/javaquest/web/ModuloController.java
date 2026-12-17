package br.com.academiadosdevs.javaquest.web;

import br.com.academiadosdevs.javaquest.servico.ExercicioService;
import br.com.academiadosdevs.javaquest.servico.ExercicioService.Fase;
import br.com.academiadosdevs.javaquest.servico.TrilhaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

/**
 * Detalhe do módulo e próximo exercício (doc 05, seção 4).
 */
@RestController
@RequestMapping("/api/modulos")
public class ModuloController {

    private final TrilhaService trilhaService;
    private final ExercicioService exercicioService;

    public ModuloController(TrilhaService trilhaService, ExercicioService exercicioService) {
        this.trilhaService = trilhaService;
        this.exercicioService = exercicioService;
    }

    @GetMapping("/{codigo}")
    public ModuloDetalheDto detalhe(@PathVariable String codigo) {
        return trilhaService.detalheModulo(codigo);
    }

    /** 200 com o exercício, 204 se não há próximo, 409 se o módulo está bloqueado. */
    @GetMapping("/{codigo}/proximo")
    public ResponseEntity<ExercicioDto> proximo(@PathVariable String codigo,
                                                @RequestParam(defaultValue = "NORMAL") Fase fase) {
        Optional<ExercicioDto> exercicio = exercicioService.proximo(codigo, fase);
        return exercicio.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }
}
