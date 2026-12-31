package br.com.academiadosdevs.javaquest.web;

import br.com.academiadosdevs.javaquest.servico.TutorService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Tutor de IA (doc 05, seção 4.4 / doc 03, seção 10 — EVOLUCAO-3 E3-8):
 * "Travei" e "explique este erro". Toda a regra de negócio vive no
 * {@link TutorService} (validação, rate limit, guarda R9, fallback offline);
 * o controller só mapeia HTTP — corpo ausente/ilegível chega ao serviço e
 * vira 422 no padrão do projeto.
 */
@RestController
@RequestMapping("/api/tutor")
public class TutorController {

    private final TutorService tutorService;

    public TutorController(TutorService tutorService) {
        this.tutorService = tutorService;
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
}
