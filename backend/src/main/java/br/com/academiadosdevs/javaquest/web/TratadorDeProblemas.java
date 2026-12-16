package br.com.academiadosdevs.javaquest.web;

import br.com.academiadosdevs.javaquest.servico.BancoIndisponivelException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;

/**
 * Converte exceções do domínio em respostas no formato ProblemDetail (RFC 9457).
 */
@RestControllerAdvice
public class TratadorDeProblemas {

    private static final Logger log = LoggerFactory.getLogger(TratadorDeProblemas.class);

    @ExceptionHandler(BancoIndisponivelException.class)
    public ProblemDetail bancoIndisponivel(BancoIndisponivelException e) {
        log.warn("Respondendo 503: {}", e.getMessage());
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
                HttpStatus.SERVICE_UNAVAILABLE, "Banco de dados indisponivel no momento.");
        problema.setTitle("Servico indisponivel");
        problema.setType(URI.create("urn:javaquest:problema:banco-indisponivel"));
        return problema;
    }
}
