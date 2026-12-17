package br.com.academiadosdevs.javaquest.web;

import br.com.academiadosdevs.javaquest.regras.RespostaInvalidaException;
import br.com.academiadosdevs.javaquest.servico.BancoIndisponivelException;
import br.com.academiadosdevs.javaquest.servico.ModuloBloqueadoException;
import br.com.academiadosdevs.javaquest.servico.NaoEncontradoException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;

/**
 * Converte exceções do domínio em respostas no formato ProblemDetail (RFC 9457).
 * Nunca manda stack trace para o cliente.
 */
@RestControllerAdvice
public class TratadorDeProblemas {

    private static final Logger log = LoggerFactory.getLogger(TratadorDeProblemas.class);

    @ExceptionHandler(BancoIndisponivelException.class)
    public ProblemDetail bancoIndisponivel(BancoIndisponivelException e) {
        log.warn("Respondendo 503: {}", e.getMessage());
        return problema(HttpStatus.SERVICE_UNAVAILABLE, "Servico indisponivel",
                "urn:javaquest:problema:banco-indisponivel",
                "Banco de dados indisponivel no momento.");
    }

    @ExceptionHandler(NaoEncontradoException.class)
    public ProblemDetail naoEncontrado(NaoEncontradoException e) {
        log.warn("Respondendo 404: {}", e.getMessage());
        return problema(HttpStatus.NOT_FOUND, "Recurso nao encontrado",
                "urn:javaquest:problema:nao-encontrado", e.getMessage());
    }

    @ExceptionHandler(ModuloBloqueadoException.class)
    public ProblemDetail moduloBloqueado(ModuloBloqueadoException e) {
        log.warn("Respondendo 409: {}", e.getMessage());
        return problema(HttpStatus.CONFLICT, "Modulo bloqueado",
                "urn:javaquest:problema:modulo-bloqueado", e.getMessage());
    }

    @ExceptionHandler(RespostaInvalidaException.class)
    public ProblemDetail respostaInvalida(RespostaInvalidaException e) {
        log.warn("Respondendo 422: {}", e.getMessage());
        return problema(HttpStatus.UNPROCESSABLE_ENTITY, "Resposta invalida",
                "urn:javaquest:problema:resposta-invalida", e.getMessage());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail corpoIlegivel(HttpMessageNotReadableException e) {
        log.warn("Respondendo 400: corpo da requisicao ilegivel");
        return problema(HttpStatus.BAD_REQUEST, "Requisicao invalida",
                "urn:javaquest:problema:requisicao-invalida",
                "Corpo da requisicao invalido.");
    }

    /**
     * Qualquer outra exceção vira ProblemDetail. Se a exceção já tem status
     * HTTP (404 de recurso inexistente, 405, 415…), o status é preservado.
     */
    @ExceptionHandler(Exception.class)
    public ProblemDetail erroInesperado(Exception e) {
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
        if (e instanceof ErrorResponse resposta
                && resposta.getStatusCode().value() >= 400
                && resposta.getStatusCode().value() < 600) {
            status = HttpStatus.valueOf(resposta.getStatusCode().value());
        }
        log.error("Erro nao tratado ({}): {}", status.value(), e.getMessage(), e);
        String detalhe = status == HttpStatus.INTERNAL_SERVER_ERROR
                ? "Erro interno. Tente novamente."
                : "Requisicao invalida.";
        return problema(status, status == HttpStatus.INTERNAL_SERVER_ERROR
                        ? "Erro interno" : "Requisicao invalida",
                "urn:javaquest:problema:" + (status == HttpStatus.INTERNAL_SERVER_ERROR
                        ? "erro-interno" : "requisicao-invalida"), detalhe);
    }

    private ProblemDetail problema(HttpStatus status, String titulo, String tipo, String detalhe) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(status, detalhe);
        problema.setTitle(titulo);
        problema.setType(URI.create(tipo));
        return problema;
    }
}
