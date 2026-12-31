package br.com.academiadosdevs.javaquest.servico;

import br.com.academiadosdevs.javaquest.dominio.Exercicio;
import br.com.academiadosdevs.javaquest.dominio.RevisaoItem;
import br.com.academiadosdevs.javaquest.dominio.Tentativa;
import br.com.academiadosdevs.javaquest.dominio.TipoExercicio;
import br.com.academiadosdevs.javaquest.regras.RespostaInvalidaException;
import br.com.academiadosdevs.javaquest.regras.SeletorDeProximoExercicio;
import br.com.academiadosdevs.javaquest.regras.SeletorDeProximoExercicio.Alvo;
import br.com.academiadosdevs.javaquest.regras.SeletorDeProximoExercicio.Candidato;
import br.com.academiadosdevs.javaquest.repositorio.ExercicioRepository;
import br.com.academiadosdevs.javaquest.repositorio.RevisaoItemRepository;
import br.com.academiadosdevs.javaquest.repositorio.TentativaRepository;
import br.com.academiadosdevs.javaquest.servico.TrilhaService.EstadoModulo;
import br.com.academiadosdevs.javaquest.web.DicaDto;
import br.com.academiadosdevs.javaquest.web.ExecucaoRequest;
import br.com.academiadosdevs.javaquest.web.ExecucaoResultadoDto;
import br.com.academiadosdevs.javaquest.web.ExercicioDto;
import br.com.academiadosdevs.javaquest.web.ResultadoCasoDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Serve o próximo exercício, as dicas e o DTO público de um exercício
 * (doc 05, seção 4). O gabarito só sai por aqui depois da resposta.
 */
@Service
public class ExercicioService {

    private static final Logger log = LoggerFactory.getLogger(ExercicioService.class);

    /** Fase pedida em {@code GET /api/modulos/{codigo}/proximo?fase=}. */
    public enum Fase {
        NORMAL, BOSS
    }

    /** Máximo de caracteres do código do usuário (doc 05, seção 4: 1 a 10000). */
    private static final int MAX_CODIGO_FONTE = 10000;

    private final ExercicioRepository exercicioRepository;
    private final TentativaRepository tentativaRepository;
    private final RevisaoItemRepository revisaoItemRepository;
    private final TrilhaService trilhaService;
    private final UsuarioAtual usuarioAtual;
    private final ExecutorDeCodigo executorDeCodigo;
    private final ObjectMapper mapper = new ObjectMapper();
    private final ZoneId zona;

    public ExercicioService(ExercicioRepository exercicioRepository,
                           TentativaRepository tentativaRepository,
                           RevisaoItemRepository revisaoItemRepository,
                           TrilhaService trilhaService,
                           UsuarioAtual usuarioAtual,
                           ExecutorDeCodigo executorDeCodigo,
                           @Value("${app.fuso:America/Sao_Paulo}") String fuso) {
        this.exercicioRepository = exercicioRepository;
        this.tentativaRepository = tentativaRepository;
        this.revisaoItemRepository = revisaoItemRepository;
        this.trilhaService = trilhaService;
        this.usuarioAtual = usuarioAtual;
        this.executorDeCodigo = executorDeCodigo;
        this.zona = ZoneId.of(fuso);
    }

    /**
     * Próximo exercício do módulo.
     *
     * <p>Modulo bloqueado: exceção (409). Boss não liberado, boss já respondido
     * ou nenhum candidato regular: vazio (204).</p>
     */
    @Transactional(readOnly = true)
    public Optional<ExercicioDto> proximo(String codigoModulo, Fase fase) {
        EstadoModulo estado = trilhaService.estadoDoModulo(codigoModulo);
        if (!estado.disponivel()) {
            log.info("Proximo recusado: modulo {} esta {}", codigoModulo, estado.status());
            throw new ModuloBloqueadoException("Modulo bloqueado. Conclua o modulo anterior.");
        }
        if (fase == Fase.BOSS) {
            return proximoBoss(codigoModulo, estado);
        }
        return proximoRegular(codigoModulo);
    }

    private Optional<ExercicioDto> proximoBoss(String codigoModulo, EstadoModulo estado) {
        if (!estado.bossLiberado()) {
            return Optional.empty();
        }
        // Boss respondido hoje não é servido de novo: quem reprovou tenta no
        // dia seguinte ou depois de rever 5 itens do Caderno (doc 03, 6.2.4).
        LocalDate hoje = LocalDate.now(zona);
        List<Exercicio> boss =
                exercicioRepository.findByModuloCodigoAndBossTrueAndAtivoTrueOrderByOrdem(codigoModulo);
        Map<String, Tentativa> ultimas = ultimasPorExercicio(codigoModulo);
        Tentativa primeiraDeBoss = null;
        for (Exercicio exercicio : boss) {
            Tentativa ultima = ultimas.get(exercicio.getCodigo());
            if (ultima == null
                    || ultima.getCriadoEm().atZoneSameInstant(zona).toLocalDate().isBefore(hoje)) {
                return Optional.of(montarDto(exercicio));
            }
            if (primeiraDeBoss == null || ultima.getCriadoEm().isBefore(primeiraDeBoss.getCriadoEm())) {
                primeiraDeBoss = ultima;
            }
        }

        if (estado.concluido() || primeiraDeBoss == null) {
            return Optional.empty();
        }
        Optional<OffsetDateTime> novaTentativa = cincoRevisoesApos(primeiraDeBoss.getCriadoEm());
        if (novaTentativa.isEmpty()) {
            return Optional.empty();
        }
        for (Exercicio exercicio : boss) {
            Tentativa ultima = ultimas.get(exercicio.getCodigo());
            if (ultima == null || ultima.getCriadoEm().isBefore(novaTentativa.get())) {
                return Optional.of(montarDto(exercicio));
            }
        }
        return Optional.empty();
    }

    /**
     * Quando o usuário completou 5 revisões (tentativas em itens do Caderno)
     * depois de {@code depoisDe}: o começo da nova tentativa de boss. Só a
     * quinta revisão mais recente conta, para cada leva de 5 liberar uma
     * tentativa.
     */
    private Optional<OffsetDateTime> cincoRevisoesApos(OffsetDateTime depoisDe) {
        Set<String> noCaderno = new HashSet<>();
        for (RevisaoItem item : revisaoItemRepository.findByUsuarioIdOrderByProximaRevisao(usuarioAtual.id())) {
            noCaderno.add(item.getExercicioCodigo());
        }
        if (noCaderno.isEmpty()) {
            return Optional.empty();
        }
        List<OffsetDateTime> revisoes = new ArrayList<>();
        for (Tentativa tentativa : tentativaRepository.findByUsuarioIdOrderByCriadoEmAscIdAsc(usuarioAtual.id())) {
            if (tentativa.getCriadoEm().isAfter(depoisDe)
                    && noCaderno.contains(tentativa.getExercicio().getCodigo())) {
                revisoes.add(tentativa.getCriadoEm());
            }
        }
        if (revisoes.size() < 5) {
            return Optional.empty();
        }
        return Optional.of(revisoes.get(revisoes.size() - 5));
    }

    private Optional<ExercicioDto> proximoRegular(String codigoModulo) {
        List<Exercicio> regulares =
                exercicioRepository.findByModuloCodigoAndBossFalseAndAtivoTrueOrderByOrdem(codigoModulo);
        if (regulares.isEmpty()) {
            return Optional.empty();
        }

        Set<String> codigosDoModulo = new HashSet<>();
        for (Exercicio exercicio : regulares) {
            codigosDoModulo.add(exercicio.getCodigo());
        }

        List<Tentativa> tentativas = new ArrayList<>();
        for (Tentativa tentativa : tentativaRepository.findByUsuarioIdOrderByCriadoEmAscIdAsc(usuarioAtual.id())) {
            if (codigosDoModulo.contains(tentativa.getExercicio().getCodigo())) {
                tentativas.add(tentativa);
            }
        }

        Map<String, Boolean> ultimoResultado = new HashMap<>();
        Map<String, Integer> ultimaPosicao = new HashMap<>();
        Alvo alvo = Alvo.inicial();
        for (int i = 0; i < tentativas.size(); i++) {
            Tentativa tentativa = tentativas.get(i);
            String codigo = tentativa.getExercicio().getCodigo();
            ultimoResultado.put(codigo, tentativa.isCorreto());
            ultimaPosicao.put(codigo, i);
            alvo = alvo.avancar(tentativa.isCorreto());
        }

        List<Candidato> candidatos = new ArrayList<>();
        for (Exercicio exercicio : regulares) {
            String codigo = exercicio.getCodigo();
            Candidato candidato = new Candidato(codigo, exercicio.getDificuldade(), exercicio.getOrdem());
            Boolean ultimo = ultimoResultado.get(codigo);
            if (ultimo == null) {
                candidatos.add(candidato);
            } else if (!ultimo && outrosExerciciosRespondidosDesde(tentativas, ultimaPosicao.get(codigo)) >= 2) {
                candidatos.add(candidato);
            }
        }

        Optional<Candidato> escolhido = SeletorDeProximoExercicio.escolher(candidatos, alvo.valor());
        if (escolhido.isEmpty()) {
            log.debug("Sem proximo regular no modulo {} (alvo {})", codigoModulo, alvo.valor());
            return Optional.empty();
        }
        Exercicio exercicio = exercicioRepository.findById(escolhido.get().codigo())
                .orElseThrow(() -> new NaoEncontradoException("Exercicio nao encontrado."));
        return Optional.of(montarDto(exercicio));
    }

    /** Exercícios diferentes (≠ do candidato) respondidos depois da última resposta dele. */
    private int outrosExerciciosRespondidosDesde(List<Tentativa> tentativas, int posicao) {
        Set<String> outros = new HashSet<>();
        for (int i = posicao + 1; i < tentativas.size(); i++) {
            outros.add(tentativas.get(i).getExercicio().getCodigo());
        }
        return outros.size();
    }

    /** Última tentativa de cada exercício do módulo (a mais recente vence). */
    private Map<String, Tentativa> ultimasPorExercicio(String codigoModulo) {
        Map<String, Tentativa> ultimas = new HashMap<>();
        for (Tentativa tentativa : tentativaRepository.findByUsuarioIdOrderByCriadoEmAscIdAsc(usuarioAtual.id())) {
            Exercicio exercicio = tentativa.getExercicio();
            if (exercicio.getModulo().getCodigo().equals(codigoModulo)) {
                ultimas.put(exercicio.getCodigo(), tentativa);
            }
        }
        return ultimas;
    }

    /**
     * Exercício pelo código (deep link do desafio do dia — doc 05 §4.3,
     * E3-7): o mesmo DTO público do /proximo, sem gate de desbloqueio
     * (coerente com o endpoint de resposta — módulo bloqueado continua
     * bloqueado por mais tentativa que receba).
     *
     * @throws NaoEncontradoException se o exercício não existe (404)
     */
    @Transactional(readOnly = true)
    public ExercicioDto porCodigo(String codigoExercicio) {
        Exercicio exercicio = exercicioRepository.findById(codigoExercicio)
                .orElseThrow(() -> new NaoEncontradoException("Exercicio nao encontrado."));
        return montarDto(exercicio);
    }

    /**
     * Texto da dica {@code numero} (1 a 3), uma por vez.
     *
     * @throws NaoEncontradoException se o exercício ou a dica não existem
     */
    @Transactional(readOnly = true)
    public DicaDto dica(String codigoExercicio, int numero) {
        Exercicio exercicio = exercicioRepository.findById(codigoExercicio)
                .orElseThrow(() -> new NaoEncontradoException("Exercicio nao encontrado."));
        int disponiveis = lerPublico(exercicio).path("dicasDisponiveis").asInt(0);
        if (numero < 1 || numero > disponiveis) {
            throw new NaoEncontradoException("Dica nao encontrada.");
        }
        JsonNode gabarito = lerJson(exercicio.getGabarito(), exercicio.getCodigo());
        JsonNode dicas = gabarito.path("dicas");
        if (!dicas.isArray() || dicas.size() < numero) {
            throw new NaoEncontradoException("Dica nao encontrada.");
        }
        return new DicaDto(numero, dicas.get(numero - 1).asString());
    }

    /**
     * Roda o código do usuário nos casos visíveis (botão Executar; doc 05,
     * seção 4). Não é resposta: sem XP, sem streak, sem revisão, sem desbloqueio.
     *
     * @throws NaoEncontradoException      exercício inexistente (404)
     * @throws RespostaInvalidaException   não é CODIGO/CORRIJA ou código inválido (422)
     * @throws Judge0IndisponivelException Judge0 fora do ar (503)
     */
    public ExecucaoResultadoDto executar(String codigoExercicio, ExecucaoRequest request) {
        Exercicio exercicio = exercicioRepository.findById(codigoExercicio)
                .orElseThrow(() -> new NaoEncontradoException("Exercicio nao encontrado."));
        if (exercicio.getTipo() != TipoExercicio.CODIGO
                && exercicio.getTipo() != TipoExercicio.CORRIJA) {
            throw new RespostaInvalidaException("Este exercicio nao aceita execucao de codigo.");
        }
        String codigoFonte = request == null ? null : request.codigoFonte();
        if (codigoFonte == null || codigoFonte.isEmpty()) {
            throw new RespostaInvalidaException("Envie o codigoFonte do seu programa.");
        }
        if (codigoFonte.length() > MAX_CODIGO_FONTE) {
            throw new RespostaInvalidaException(
                    "O codigoFonte deve ter no maximo " + MAX_CODIGO_FONTE + " caracteres.");
        }
        List<ExecutorDeCodigo.Caso> casos = casosParaExecutar(exercicio);
        ExecutorDeCodigo.Execucao execucao = executorDeCodigo.executar(codigoFonte, casos);
        return montarExecucaoDto(execucao, casos);
    }

    /** Casos visíveis do público (o separador garante ao menos um). */
    private List<ExecutorDeCodigo.Caso> casosParaExecutar(Exercicio exercicio) {
        List<ExercicioDto.CasoVisivelDto> visiveis = casosVisiveis(lerPublico(exercicio));
        List<ExecutorDeCodigo.Caso> saida = new ArrayList<>();
        if (visiveis == null) {
            return saida;
        }
        for (ExercicioDto.CasoVisivelDto visivel : visiveis) {
            saida.add(new ExecutorDeCodigo.Caso(visivel.entrada(), visivel.saidaEsperada()));
        }
        return saida;
    }

    /** Todo caso de /execucoes é visível: entrada/saidaEsperada sempre valem. */
    private static ExecucaoResultadoDto montarExecucaoDto(ExecutorDeCodigo.Execucao execucao,
                                                          List<ExecutorDeCodigo.Caso> casos) {
        List<ResultadoCasoDto> resultados = new ArrayList<>();
        List<ExecutorDeCodigo.Resultado> brutos = execucao.resultados();
        for (int i = 0; i < brutos.size(); i++) {
            ExecutorDeCodigo.Resultado bruto = brutos.get(i);
            ExecutorDeCodigo.Caso caso = casos.get(i);
            resultados.add(new ResultadoCasoDto(bruto.numero(), bruto.passou(),
                    caso.entrada(), caso.saidaEsperada(), bruto.saidaUsuario(),
                    bruto.tempoMs(), bruto.memoriaKb(), bruto.mensagem()));
        }
        return new ExecucaoResultadoDto(execucao.compilou(), execucao.erroCompilacao(), resultados);
    }

    /**
     * DTO público do exercício: só o que está em {@code publico}.
     * O gabarito (resposta, explicação, dicas) não entra aqui.
     */
    public ExercicioDto montarDto(Exercicio exercicio) {
        JsonNode publico = lerPublico(exercicio);
        return new ExercicioDto(
                exercicio.getCodigo(),
                exercicio.getTipo(),
                exercicio.getDificuldade(),
                exercicio.isBoss(),
                texto(publico, "enunciado"),
                texto(publico, "codigoFonte"),
                texto(publico, "trecho"),
                texto(publico, "linguagem"),
                opcoes(publico),
                textos(publico, "linhas"),
                publico.path("dicasDisponiveis").asInt(0),
                textos(publico, "conceitos"),
                texto(publico, "esqueleto"),
                textos(publico, "etapas"),
                texto(publico, "pilha"),
                passosRastreio(publico),
                casosVisiveis(publico));
    }

    private JsonNode lerPublico(Exercicio exercicio) {
        return lerJson(exercicio.getPublico(), exercicio.getCodigo());
    }

    private JsonNode lerJson(String json, String codigoExercicio) {
        try {
            return mapper.readTree(json);
        } catch (JacksonException e) {
            throw new IllegalStateException("JSON invalido no exercicio " + codigoExercicio, e);
        }
    }

    private static String texto(JsonNode no, String campo) {
        JsonNode valor = no.path(campo);
        return valor.isMissingNode() || valor.isNull() ? null : valor.asString(null);
    }

    private static List<String> textos(JsonNode no, String campo) {
        JsonNode valor = no.path(campo);
        if (!valor.isArray()) {
            return null;
        }
        List<String> saida = new ArrayList<>();
        for (JsonNode item : valor) {
            saida.add(item.asString());
        }
        return saida;
    }

    private static List<ExercicioDto.OpcaoDto> opcoes(JsonNode no) {
        JsonNode valor = no.path("opcoes");
        if (!valor.isArray()) {
            return null;
        }
        List<ExercicioDto.OpcaoDto> saida = new ArrayList<>();
        for (JsonNode item : valor) {
            saida.add(new ExercicioDto.OpcaoDto(item.path("id").asString(),
                    item.path("texto").asString()));
        }
        return saida;
    }

    /** Casos visíveis de exercício CODIGO (doc 05, seção 4); null nos demais tipos. */
    private static List<ExercicioDto.CasoVisivelDto> casosVisiveis(JsonNode no) {
        JsonNode valor = no.path("casosVisiveis");
        if (!valor.isArray()) {
            return null;
        }
        List<ExercicioDto.CasoVisivelDto> saida = new ArrayList<>();
        for (JsonNode item : valor) {
            saida.add(new ExercicioDto.CasoVisivelDto(item.path("entrada").asString(),
                    item.path("saidaEsperada").asString()));
        }
        return saida;
    }

    /**
     * Passos do traço de exercício SAIDA_DO_CODIGO (doc 05, seção 4 — EVOLUCAO-3
     * E3-6, sem correção); null nos demais tipos. A estrutura já foi validada
     * na importação ({@code SeparadorDeGabarito}); aqui é só mapear.
     */
    private static List<ExercicioDto.PassoRastreioDto> passosRastreio(JsonNode no) {
        JsonNode valor = no.path("rastreio");
        if (!valor.isArray()) {
            return null;
        }
        List<ExercicioDto.PassoRastreioDto> saida = new ArrayList<>();
        for (JsonNode passo : valor) {
            List<ExercicioDto.EstadoVariavelDto> estado = new ArrayList<>();
            for (JsonNode item : passo.path("estado")) {
                estado.add(new ExercicioDto.EstadoVariavelDto(
                        item.path("variavel").asString(),
                        item.path("valor").asString()));
            }
            saida.add(new ExercicioDto.PassoRastreioDto(passo.path("linha").asInt(),
                    passo.path("explicacao").asString(),
                    estado,
                    passo.path("saidaAcumulada").asString()));
        }
        return saida;
    }
}
