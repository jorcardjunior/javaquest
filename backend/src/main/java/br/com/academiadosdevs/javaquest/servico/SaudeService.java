package br.com.academiadosdevs.javaquest.servico;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

/**
 * Verifica se a API e o banco de dados estão respondendo.
 */
@Service
public class SaudeService {

    private static final Logger log = LoggerFactory.getLogger(SaudeService.class);

    private final JdbcTemplate jdbc;

    public SaudeService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /**
     * Executa SELECT 1 no banco.
     *
     * @return "ok" quando o banco responde
     * @throws BancoIndisponivelException quando o banco falha
     */
    public String verificarBanco() {
        try {
            Integer resultado = jdbc.queryForObject("SELECT 1", Integer.class);
            if (resultado == null) {
                throw new IllegalStateException("SELECT 1 devolveu nulo");
            }
            return "ok";
        } catch (RuntimeException e) {
            log.error("Banco de dados indisponivel na consulta de saude", e);
            throw new BancoIndisponivelException("Falha ao consultar o banco de dados", e);
        }
    }
}
