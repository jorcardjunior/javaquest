package br.com.academiadosdevs.javaquest.web;

import br.com.academiadosdevs.javaquest.servico.ConfiguracaoIaService;
import br.com.academiadosdevs.javaquest.servico.TutorService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Tutor de IA (doc 05, seção 4.4 / doc 03, seção 10 — EVOLUCAO-3 E3-8):
 * "Travei", "explique este erro" e a aba "Minha IA" (configuração de IA por
 * pessoa — pedido do Jorge, 2026-12-31). Toda a regra de negócio vive nos
 * serviços ({@link TutorService}: validação, rate limit, guarda R9, fallback
 * offline; {@link ConfiguracaoIaService}: gravação write-only da chave); o
 * controller só mapeia HTTP — corpo ausente/ilegível chega ao serviço e
 * vira 422 no padrão do projeto.
 */
@RestController
@RequestMapping("/api/tutor")
public class TutorController {

    private final TutorService tutorService;
    private final ConfiguracaoIaService configuracaoIaService;

    public TutorController(TutorService tutorService,
                           ConfiguracaoIaService configuracaoIaService) {
        this.tutorService = tutorService;
        this.configuracaoIaService = configuracaoIaService;
    }

    /** "Travei": perguntas socráticas sobre o exercício — nunca a resposta. */
    @PostMapping("/travei")
    public TutorDto travei(@RequestBody(required = false) TraveiRequest request) {
        return tutorService.travei(request);
    }

    /** "Explique este erro": explicação do engano (exige tentativa — R9). */
    @PostMapping("/explicar-erro")
    public TutorDto explicarErro(@RequestBody(required = false) ExplicarErroRequest request) {
        return tutorService.explicarErro(request);
    }

    /**
     * "Jorcard-AI" (pedido do Jorge, 2027-01-01): chat livre — pergunta com
     * contexto opcional do exercício (+ lição) e histórico da conversa;
     * guardas de sempre vivem no serviço.
     */
    @PostMapping("/perguntar")
    public TutorDto perguntar(@RequestBody(required = false) PerguntarTutorRequest request) {
        return tutorService.perguntar(request);
    }

    /** "Minha IA": o que a pessoa guardou — a chave nunca volta (write-only). */
    @GetMapping("/configuracao")
    public ConfiguracaoIaDto configuracao() {
        return configuracaoIaService.configuracao();
    }

    /** "Minha IA": salva a IA desta pessoa (URL/modelo; chave opcional). */
    @PutMapping("/configuracao")
    public ConfiguracaoIaDto salvarConfiguracao(
            @RequestBody(required = false) ConfiguracaoIaRequest request) {
        return configuracaoIaService.salvar(request);
    }
}
