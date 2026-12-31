package br.com.academiadosdevs.javaquest.web;

import br.com.academiadosdevs.javaquest.servico.ExercicioService;
import br.com.academiadosdevs.javaquest.servico.RespostaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Dicas e respostas de um exercício (doc 05, seção 4).
 */
@RestController
@RequestMapping("/api/exercicios")
public class ExercicioController {

    private final ExercicioService exercicioService;
    private final RespostaService respostaService;

    public ExercicioController(ExercicioService exercicioService, RespostaService respostaService) {
        this.exercicioService = exercicioService;
        this.respostaService = respostaService;
    }

    /** O exercício pelo código (deep link do desafio do dia; só público — E3-7). */
    @GetMapping("/{codigo}")
    public ExercicioDto porCodigo(@PathVariable String codigo) {
        return exercicioService.porCodigo(codigo);
    }

    /** Dica revelada uma a uma (1 a 3). */
    @GetMapping("/{codigo}/dicas/{numero}")
    public DicaDto dica(@PathVariable String codigo, @PathVariable int numero) {
        return exercicioService.dica(codigo, numero);
    }

    /** Corrige a resposta e devolve XP, revisão, progresso e conquistas novas. */
    @PostMapping("/{codigo}/respostas")
    public ResultadoDto responder(@PathVariable String codigo, @RequestBody RespostaRequest request) {
        return respostaService.responder(codigo, request);
    }

    /** Roda o código nos casos visíveis (botão Executar). Não é resposta: sem XP, sem revisão. */
    @PostMapping("/{codigo}/execucoes")
    public ExecucaoResultadoDto executar(@PathVariable String codigo,
                                         @RequestBody(required = false) ExecucaoRequest request) {
        return exercicioService.executar(codigo, request);
    }

    /** Autoexplicação após erro: registra a reflexão na última tentativa errada (E3-3, doc 05 §4.2). */
    @PostMapping("/{codigo}/autoexplicacao")
    public ResponseEntity<Void> autoexplicar(@PathVariable String codigo,
                                             @RequestBody AutoexplicacaoRequest request) {
        respostaService.registrarAutoexplicacao(codigo, request);
        return ResponseEntity.noContent().build();
    }
}
