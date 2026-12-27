package br.com.academiadosdevs.javaquest.web;

import br.com.academiadosdevs.javaquest.servico.RecapService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Resumo semanal de estudo (doc 05, seção 4). Regra de negócio fica no
 * {@link RecapService}; aqui só mapeia HTTP.
 */
@RestController
@RequestMapping("/api/recap")
public class RecapController {

    private final RecapService recapService;

    public RecapController(RecapService recapService) {
        this.recapService = recapService;
    }

    /** Os últimos 7 dias (inclusive hoje) versus os 7 anteriores. */
    @GetMapping("/semanal")
    public RecapSemanalDto semanal() {
        return recapService.semanal();
    }
}
