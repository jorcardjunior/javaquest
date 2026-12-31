package br.com.academiadosdevs.javaquest.web;

import br.com.academiadosdevs.javaquest.servico.DesafioDoDiaService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Desafio do dia (doc 05, seção 4.3 — EVOLUCAO-3 E3-7). A resposta do
 * desafio passa pelos endpoints de exercício existentes.
 */
@RestController
@RequestMapping("/api/desafio-do-dia")
public class DesafioDoDiaController {

    private final DesafioDoDiaService desafioDoDiaService;

    public DesafioDoDiaController(DesafioDoDiaService desafioDoDiaService) {
        this.desafioDoDiaService = desafioDoDiaService;
    }

    /** O problema de síntese de hoje + status de hoje + sequência de desafios. */
    @GetMapping
    public DesafioDoDiaDto hoje() {
        return desafioDoDiaService.hoje();
    }
}