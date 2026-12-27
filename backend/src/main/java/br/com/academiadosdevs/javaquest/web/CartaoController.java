package br.com.academiadosdevs.javaquest.web;

import br.com.academiadosdevs.javaquest.servico.CartaoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Cartões de teoria: dose diária e autoavaliação (doc 05, seção 4).
 * Regra de negócio fica no {@link CartaoService}; aqui só mapeia HTTP.
 */
@RestController
@RequestMapping("/api/cartoes")
public class CartaoController {

    private final CartaoService cartaoService;

    public CartaoController(CartaoService cartaoService) {
        this.cartaoService = cartaoService;
    }

    /** Até 10 cartões: vencidos mais antigos primeiro + novos de módulos iniciados. */
    @GetMapping("/hoje")
    public CartoesHojeDto hoje() {
        return cartaoService.hoje();
    }

    /**
     * Autoavaliação do cartão (doc 03, seção 9.4). Sem corpo ou sem
     * {@code acertou} o serviço responde 422; cartão inexistente, 404.
     */
    @PostMapping("/{codigo}/resposta")
    public CartaoResultadoDto resposta(@PathVariable String codigo,
                                       @RequestBody(required = false) CartaoRespostaRequest request) {
        return cartaoService.responder(codigo, request);
    }
}
