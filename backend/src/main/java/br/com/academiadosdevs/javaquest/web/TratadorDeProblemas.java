package br.com.academiadosdevs.javaquest.web;

import br.com.academiadosdevs.javaquest.regras.RespostaInvalidaException;
import br.com.academiadosdevs.javaquest.servico.BancoIndisponivelException;
import br.com.academiadosdevs.javaquest.servico.Judge0IndisponivelException;
import br.com.academiadosdevs.javaquest.servico.ModuloBloqueadoException;
import br.com.academiadosdevs.javaquest.servico.NaoEncontradoException;
import br.com.academiadosdevs.javaquest.servico.ProjetoMundoBloqueadoException;
import br.com.academiadosdevs.javaquest.servico.ProjetoNaoEncontradoException;
import br.com.academiadosdevs.javaquest.servico.ProjetoPassoForaDeOrdemException;
import br.com.academiadosdevs.javaquest.servico.TutorRateLimitException;
import br.com.academiadosdevs.javaquest.servico.TutorRespondaPrimeiroException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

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

    @ExceptionHandler(Judge0IndisponivelException.class)
    public ProblemDetail judge0Indisponivel(Judge0IndisponivelException e) {
        log.warn("Respondendo 503: {}", e.getMessage());
        ProblemDetail problema = problema(HttpStatus.SERVICE_UNAVAILABLE,
                "Servico de execucao indisponivel",
                "urn:javaquest:problema:judge0-indisponivel",
                "O servidor de execucao de codigo esta indisponivel no momento. "
                        + "Tente novamente em instantes.");
        problema.setProperty("codigoErro", "judge0_indisponivel");
        return problema;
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

    @ExceptionHandler(TutorRespondaPrimeiroException.class)
    public ProblemDetail tutorRespondaPrimeiro(TutorRespondaPrimeiroException e) {
        log.warn("Respondendo 409: {}", e.getMessage());
        ProblemDetail problema = problema(HttpStatus.CONFLICT, "Responda o exercicio primeiro",
                "urn:javaquest:problema:tutor-responda-primeiro", e.getMessage());
        problema.setProperty("codigoErro", "tutor_responda_primeiro");
        return problema;
    }

    @ExceptionHandler(TutorRateLimitException.class)
    public ProblemDetail tutorRateLimit(TutorRateLimitException e) {
        log.warn("Respondendo 429: {}", e.getMessage());
        ProblemDetail problema = problema(HttpStatus.TOO_MANY_REQUESTS, "Muitas chamadas ao tutor",
                "urn:javaquest:problema:tutor-rate-limit",
                "Voce fez muitas perguntas ao tutor em pouco tempo. Aguarde um instante.");
        problema.setProperty("codigoErro", "tutor_rate_limit");
        return problema;
    }

    @ExceptionHandler(ProjetoNaoEncontradoException.class)
    public ProblemDetail projetoNaoEncontrado(ProjetoNaoEncontradoException e) {
        log.warn("Respondendo 404: {}", e.getMessage());
        ProblemDetail problema = problema(HttpStatus.NOT_FOUND, "Projeto nao encontrado",
                "urn:javaquest:problema:projeto-nao-encontrado", e.getMessage());
        problema.setProperty("codigoErro", "projeto_nao_encontrado");
        return problema;
    }

    @ExceptionHandler(ProjetoMundoBloqueadoException.class)
    public ProblemDetail projetoMundoBloqueado(ProjetoMundoBloqueadoException e) {
        log.warn("Respondendo 409: {}", e.getMessage());
        ProblemDetail problema = problema(HttpStatus.CONFLICT, "Mundo do projeto bloqueado",
                "urn:javaquest:problema:projeto-mundo-bloqueado", e.getMessage());
        problema.setProperty("codigoErro", "projeto_mundo_bloqueado");
        return problema;
    }

    @ExceptionHandler(ProjetoPassoForaDeOrdemException.class)
    public ProblemDetail projetoPassoForaDeOrdem(ProjetoPassoForaDeOrdemException e) {
        log.warn("Respondendo 409: {}", e.getMessage());
        ProblemDetail problema = problema(HttpStatus.CONFLICT, "Passo fora de ordem",
                "urn:javaquest:problema:projeto-passo-fora-de-ordem", e.getMessage());
        problema.setProperty("codigoErro", "projeto_passo_fora_de_ordem");
        return problema;
    }

    @ExceptionHandler(RespostaInvalidaException.class)
    public ProblemDetail respostaInvalida(RespostaInvalidaException e) {
        log.warn("Respondendo 422: {}", e.getMessage());
        return problema(HttpStatus.UNPROCESSABLE_CONTENT, "Resposta invalida",
                "urn:javaquest:problema:resposta-invalida", e.getMessage());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail corpoIlegivel(HttpMessageNotReadableException e) {
        log.warn("Respondendo 400: corpo da requisicao ilegivel");
        return problema(HttpStatus.BAD_REQUEST, "Requisicao invalida",
                "urn:javaquest:problema:requisicao-invalida",
                "Corpo da requisicao invalido.");
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail parametroInvalido(MethodArgumentTypeMismatchException e) {
        log.warn("Respondendo 400: parametro invalido '{}'", e.getName());
        return problema(HttpStatus.BAD_REQUEST, "Requisicao invalida",
                "urn:javaquest:problema:requisicao-invalida",
                "Valor invalido para o parametro '" + e.getName() + "'.");
    }

    /**
     * Qualquer outra exceção vira ProblemDetail. Se a exceção (ou alguma das
     * suas causas) já tem status HTTP (404, 405, 415, parâmetro inválido…),
     * o status é preservado.
     */
    @ExceptionHandler(Exception.class)
    public ProblemDetail erroInesperado(Exception e) {
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
        Throwable causa = e;
        while (causa != null && causa.getCause() != causa) {
            if (causa instanceof ErrorResponse resposta
                    && resposta.getStatusCode().value() >= 400
                    && resposta.getStatusCode().value() < 600) {
                status = HttpStatus.valueOf(resposta.getStatusCode().value());
                break;
            }
            causa = causa.getCause();
        }
        log.error("Erro nao tratado ({}): {}", status.value(), e.getMessage(), e);
        boolean interno = status == HttpStatus.INTERNAL_SERVER_ERROR;
        String detalhe = interno ? "Erro interno. Tente novamente." : "Requisicao invalida.";
        return problema(status, interno ? "Erro interno" : "Requisicao invalida",
                "urn:javaquest:problema:" + (interno ? "erro-interno" : "requisicao-invalida"),
                detalhe);
    }

    private ProblemDetail problema(HttpStatus status, String titulo, String tipo, String detalhe) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(status, detalhe);
        problema.setTitle(titulo);
        problema.setType(URI.create(tipo));
        return problema;
    }
}
