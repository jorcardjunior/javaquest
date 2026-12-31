package br.com.academiadosdevs.javaquest.servico;

import br.com.academiadosdevs.javaquest.dominio.Exercicio;
import br.com.academiadosdevs.javaquest.dominio.Modulo;
import br.com.academiadosdevs.javaquest.dominio.ProgressoModulo;
import br.com.academiadosdevs.javaquest.dominio.RevisaoItem;
import br.com.academiadosdevs.javaquest.dominio.Tentativa;
import br.com.academiadosdevs.javaquest.dominio.TipoExercicio;
import br.com.academiadosdevs.javaquest.dominio.TipoModulo;
import br.com.academiadosdevs.javaquest.dominio.Usuario;
import br.com.academiadosdevs.javaquest.regras.AvaliadorDeResposta;
import br.com.academiadosdevs.javaquest.regras.CalculadoraXp;
import br.com.academiadosdevs.javaquest.regras.CaixasLeitner;
import br.com.academiadosdevs.javaquest.regras.NivelDoJogador;
import br.com.academiadosdevs.javaquest.regras.RegrasDeDesbloqueio;
import br.com.academiadosdevs.javaquest.regras.RegrasDeStreak;
import br.com.academiadosdevs.javaquest.regras.RespostaInvalidaException;
import br.com.academiadosdevs.javaquest.repositorio.ExercicioRepository;
import br.com.academiadosdevs.javaquest.repositorio.ProgressoModuloRepository;
import br.com.academiadosdevs.javaquest.repositorio.RevisaoItemRepository;
import br.com.academiadosdevs.javaquest.repositorio.TentativaRepository;
import br.com.academiadosdevs.javaquest.repositorio.UsuarioRepository;
import br.com.academiadosdevs.javaquest.servico.TrilhaService.EstadoModulo;
import br.com.academiadosdevs.javaquest.web.AutoexplicacaoRequest;
import br.com.academiadosdevs.javaquest.web.ConquistaDto;
import br.com.academiadosdevs.javaquest.web.RespostaRequest;
import br.com.academiadosdevs.javaquest.web.ResultadoCasoDto;
import br.com.academiadosdevs.javaquest.web.ResultadoDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Recebe uma resposta, corrige, atualiza XP, sequência, revisão, progresso do
 * módulo e conquistas (doc 03, seção 6; doc 05, seções 4 e 6).
 */
@Service
public class RespostaService {

    private static final Logger log = LoggerFactory.getLogger(RespostaService.class);

    /** Bônus por módulo concluído (doc 03, seção 6.5). */
    public static final int BONUS_MODULO = 50;

    /** Bônus por boss de nível concluído. */
    public static final int BONUS_NIVEL = 200;

    /** Máximo de caracteres do código do usuário (doc 05, seção 4: 1 a 10000). */
    private static final int MAX_CODIGO_FONTE = 10000;

    /** Máximo de caracteres do código da opção de autoexplicação (doc 05 §4.2). */
    private static final int MAX_AUTOEXPLICACAO_OPCAO = 64;

    /** Máximo de caracteres do texto livre da autoexplicação (doc 05 §4.2). */
    private static final int MAX_AUTOEXPLICACAO_TEXTO = 2000;

    private final ExercicioRepository exercicioRepository;
    private final TentativaRepository tentativaRepository;
    private final UsuarioRepository usuarioRepository;
    private final RevisaoItemRepository revisaoItemRepository;
    private final ProgressoModuloRepository progressoModuloRepository;
    private final TrilhaService trilhaService;
    private final ConquistaService conquistaService;
    private final UsuarioAtual usuarioAtual;
    private final ExecutorDeCodigo executorDeCodigo;
    private final ObjectMapper mapper = new ObjectMapper();
    private final ZoneId zona;

    public RespostaService(ExercicioRepository exercicioRepository,
                           TentativaRepository tentativaRepository,
                           UsuarioRepository usuarioRepository,
                           RevisaoItemRepository revisaoItemRepository,
                           ProgressoModuloRepository progressoModuloRepository,
                           TrilhaService trilhaService,
                           ConquistaService conquistaService,
                           UsuarioAtual usuarioAtual,
                           ExecutorDeCodigo executorDeCodigo,
                           @Value("${app.fuso:America/Sao_Paulo}") String fuso) {
        this.exercicioRepository = exercicioRepository;
        this.tentativaRepository = tentativaRepository;
        this.usuarioRepository = usuarioRepository;
        this.revisaoItemRepository = revisaoItemRepository;
        this.progressoModuloRepository = progressoModuloRepository;
        this.trilhaService = trilhaService;
        this.conquistaService = conquistaService;
        this.usuarioAtual = usuarioAtual;
        this.executorDeCodigo = executorDeCodigo;
        this.zona = ZoneId.of(fuso);
    }

    /**
     * Corrige e registra uma resposta.
     *
     * @throws NaoEncontradoException    exercício inexistente (404)
     * @throws RespostaInvalidaException formato inválido (422)
     */
    @Transactional
    public ResultadoDto responder(String codigoExercicio, RespostaRequest request) {
        Exercicio exercicio = exercicioRepository.findById(codigoExercicio)
                .orElseThrow(() -> new NaoEncontradoException("Exercicio nao encontrado."));
        if (request == null) {
            throw new RespostaInvalidaException("Informe a resposta do exercicio.");
        }
        if (request.confianca() != null
                && (request.confianca() < 1 || request.confianca() > 3)) {
            throw new RespostaInvalidaException("A confianca declarada deve ser de 1 a 3 (ou ausente).");
        }

        Long usuarioId = usuarioAtual.id();
        JsonNode gabarito = ler(exercicio.getGabarito(), codigoExercicio);

        boolean codificado = exercicio.getTipo() == TipoExercicio.CODIGO
                || exercicio.getTipo() == TipoExercicio.CORRIJA;
        JsonNode resposta;
        boolean correto;
        List<ResultadoCasoDto> resultadosPorCaso = null;
        if (codificado) {
            // CODIGO e CORRIJA não passam pelo AvaliadorDeResposta (doc 05,
            // seção 6): quem orquestra é o serviço — roda todos os casos no
            // Judge0 (no CORRIJA o código chega consertado pelo aluno).
            String codigoFonte = validarCodigoFonte(request.codigoFonte());
            ExecutorDeCodigo.Execucao execucao =
                    executorDeCodigo.executar(codigoFonte, casosDoGabarito(gabarito));
            correto = execucao.compilou() && todosPassaram(execucao);
            resposta = mapper.createObjectNode().put("codigoFonte", codigoFonte);
            resultadosPorCaso = mapearResultadosPorCaso(execucao, gabarito);
        } else {
            if (request.resposta() == null) {
                throw new RespostaInvalidaException("Informe a resposta do exercicio.");
            }
            resposta = noDaResposta(request.resposta());
            correto = AvaliadorDeResposta.corrigir(exercicio.getTipo(), resposta,
                    request.dicasUsadas(), exercicio.isBoss(), gabarito);
        }

        int numeroTentativa = tentativaRepository
                .findByUsuarioIdAndExercicioCodigoOrderByCriadoEmDesc(usuarioId, codigoExercicio).size() + 1;

        LocalDate hoje = LocalDate.now(zona);
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new NaoEncontradoException("Usuario nao encontrado."));
        int streakNovo = RegrasDeStreak.calcularStreak(
                usuario.getUltimoDiaEstudo(), usuario.getStreakAtual(), hoje);
        int xpResposta = CalculadoraXp.calcular(exercicio.getDificuldade(), numeroTentativa, correto,
                request.dicasUsadas(), exercicio.isBoss(), streakNovo);

        Tentativa tentativa = new Tentativa();
        tentativa.setUsuario(usuario);
        tentativa.setExercicio(exercicio);
        tentativa.setCorreto(correto);
        tentativa.setResposta(mapper.writeValueAsString(resposta));
        tentativa.setDicasUsadas((short) request.dicasUsadas());
        tentativa.setTempoMs(request.tempoMs());
        tentativa.setPrimeiraTentativa(numeroTentativa == 1);
        tentativa.setXpGanho(xpResposta);
        tentativa.setConfianca(request.confianca() == null ? null : request.confianca().shortValue());
        tentativa.setCriadoEm(OffsetDateTime.now(zona));
        tentativaRepository.save(tentativa);

        int xpAntes = usuario.getXpTotal();
        int nivelAntes = NivelDoJogador.nivelDoJogador(xpAntes);
        usuario.setXpTotal(xpAntes + xpResposta);
        usuario.setStreakAtual(streakNovo);
        usuario.setUltimoDiaEstudo(hoje);
        usuario.setMaiorStreak(RegrasDeStreak.atualizarMaiorStreak(usuario.getMaiorStreak(), streakNovo));

        boolean entrouNaRevisao = atualizarRevisao(usuarioId, exercicio, correto, hoje);

        Modulo modulo = exercicio.getModulo();
        EstadoModulo estado = trilhaService.estadoDoModulo(modulo.getCodigo());
        boolean moduloConcluido = false;
        int bonus = 0;
        if (!estado.concluido() && aprovarBossSeCompleto(usuarioId, modulo, hoje)) {
            moduloConcluido = true;
            bonus = modulo.getTipo() == TipoModulo.BOSS ? BONUS_NIVEL : BONUS_MODULO;
            usuario.setXpTotal(usuario.getXpTotal() + bonus);
        }
        int xpGanho = xpResposta + bonus;

        List<ConquistaDto> conquistasNovas = conquistaService.verificarNovas(usuarioId, streakNovo);
        usuarioRepository.save(usuario);

        int nivelDepois = NivelDoJogador.nivelDoJogador(usuario.getXpTotal());
        log.info("Resposta {} em {} do usuario {} | xp +{} | streak {}",
                correto ? "correta" : "incorreta", codigoExercicio, usuarioId, xpGanho, streakNovo);

        return new ResultadoDto(
                correto,
                respostaCerta(gabarito, exercicio.getTipo()),
                texto(gabarito, "explicacao"),
                texto(gabarito, "saidaEsperada"),
                texto(gabarito, "codigoCorrigido"),
                texto(gabarito, "linhaDoBug"),
                xpGanho,
                usuario.getXpTotal(),
                nivelDepois,
                nivelDepois > nivelAntes,
                streakNovo,
                conquistasNovas,
                moduloConcluido,
                estado.bossLiberado(),
                entrouNaRevisao,
                resultadosPorCaso,
                codificado ? texto(gabarito, "solucaoReferencia") : null);
    }

    /**
     * Registra a autoexplicação pós-erro (EVOLUCAO-3 E3-3, doc 05 §4.2):
     * atualiza as colunas de opção/texto da tentativa ERRADA mais recente do
     * usuário no exercício. O JSON de exercício não muda — é reflexão do
     * usuário, não conteúdo.
     *
     * @throws NaoEncontradoException    exercício inexistente ou sem tentativa errada (404)
     * @throws RespostaInvalidaException corpo inválido (422)
     */
    @Transactional
    public void registrarAutoexplicacao(String codigoExercicio, AutoexplicacaoRequest request) {
        exercicioRepository.findById(codigoExercicio)
                .orElseThrow(() -> new NaoEncontradoException("Exercicio nao encontrado."));
        if (request == null) {
            throw new RespostaInvalidaException("Informe a autoexplicacao do seu engano.");
        }
        String opcao = aparar(request.opcao());
        String texto = aparar(request.texto());
        if (opcao == null && texto == null) {
            throw new RespostaInvalidaException(
                    "Envie ao menos uma opcao ou um texto para a autoexplicacao.");
        }
        if (opcao != null && opcao.length() > MAX_AUTOEXPLICACAO_OPCAO) {
            throw new RespostaInvalidaException(
                    "A opcao da autoexplicacao tem no maximo " + MAX_AUTOEXPLICACAO_OPCAO
                            + " caracteres.");
        }
        if (texto != null && texto.length() > MAX_AUTOEXPLICACAO_TEXTO) {
            throw new RespostaInvalidaException(
                    "O texto da autoexplicacao tem no maximo " + MAX_AUTOEXPLICACAO_TEXTO
                            + " caracteres.");
        }

        Tentativa ultimaErrada = tentativaRepository
                .findByUsuarioIdAndExercicioCodigoOrderByCriadoEmDesc(usuarioAtual.id(), codigoExercicio)
                .stream()
                .filter(tentativa -> !tentativa.isCorreto())
                .findFirst()
                .orElseThrow(() -> new NaoEncontradoException(
                        "Nenhuma tentativa errada para autoexplicar."));
        ultimaErrada.setAutoexplicacaoOpcao(opcao);
        ultimaErrada.setAutoexplicacaoTexto(texto);
        tentativaRepository.save(ultimaErrada);
        log.info("Autoexplicacao registrada em {} do usuario {}", codigoExercicio, usuarioAtual.id());
    }

    /** Aparado até null: branco (vazio ou só espaços) conta como "não existe". */
    private static String aparar(String valor) {
        if (valor == null) {
            return null;
        }
        String aparado = valor.trim();
        return aparado.isEmpty() ? null : aparado;
    }

    /**
     * Revisão espaçada (doc 03, seção 6.8): errou vai para a caixa 1;
     * acertando, o item sobe de caixa ou sai da revisão (caixa 5).
     *
     * @return true se o exercício continua na revisão depois desta resposta
     */
    private boolean atualizarRevisao(Long usuarioId, Exercicio exercicio, boolean correto, LocalDate hoje) {
        Optional<RevisaoItem> existente =
                revisaoItemRepository.findByUsuarioIdAndExercicioCodigo(usuarioId, exercicio.getCodigo());
        if (!correto) {
            CaixasLeitner.ItemRevisao item = CaixasLeitner.erro(hoje);
            RevisaoItem linha = existente.orElseGet(RevisaoItem::new);
            linha.setUsuarioId(usuarioId);
            linha.setExercicioCodigo(exercicio.getCodigo());
            linha.setCaixa((short) item.caixa());
            linha.setProximaRevisao(item.proximaRevisao());
            revisaoItemRepository.save(linha);
            return true;
        }
        if (existente.isEmpty()) {
            return false;
        }
        CaixasLeitner.ItemRevisao proximo = CaixasLeitner.acerto(hoje, existente.get().getCaixa());
        if (proximo == null) {
            revisaoItemRepository.delete(existente.get());
            return false;
        }
        existente.get().setCaixa((short) proximo.caixa());
        existente.get().setProximaRevisao(proximo.proximaRevisao());
        revisaoItemRepository.save(existente.get());
        return true;
    }

    /**
     * Boss completo de hoje, aprovado? Então grava o progresso do módulo.
     * Reprovou: o boss só volta no dia seguinte (o endpoint de próximo não
     * reentrega exercício respondido hoje).
     */
    private boolean aprovarBossSeCompleto(Long usuarioId, Modulo modulo, LocalDate hoje) {
        EstadoModulo estado = trilhaService.estadoDoModulo(modulo.getCodigo());
        if (!estado.bossLiberado()) {
            return false;
        }
        List<Exercicio> boss = exercicioRepository
                .findByModuloCodigoAndBossTrueAndAtivoTrueOrderByOrdem(modulo.getCodigo());
        if (boss.isEmpty()) {
            return false;
        }

        Map<String, Tentativa> ultimas = ultimasPorExercicio(usuarioId, modulo.getCodigo());
        int respondidosHoje = 0;
        int acertosHoje = 0;
        for (Exercicio exercicio : boss) {
            Tentativa ultima = ultimas.get(exercicio.getCodigo());
            if (ultima == null
                    || !ultima.getCriadoEm().atZoneSameInstant(zona).toLocalDate().equals(hoje)) {
                continue;
            }
            respondidosHoje++;
            if (ultima.isCorreto()) {
                acertosHoje++;
            }
        }
        if (respondidosHoje < boss.size()) {
            return false;
        }
        if (!RegrasDeDesbloqueio.bossAprovado(modulo.getTipo(), acertosHoje)) {
            log.info("Boss {} reprovado: {} de {}", modulo.getCodigo(), acertosHoje, boss.size());
            return false;
        }

        ProgressoModulo progresso = progressoModuloRepository
                .findByUsuarioIdAndModuloCodigo(usuarioId, modulo.getCodigo())
                .orElseGet(ProgressoModulo::new);
        progresso.setUsuarioId(usuarioId);
        progresso.setModuloCodigo(modulo.getCodigo());
        progresso.setBossAprovado(true);
        progresso.setConcluidoEm(OffsetDateTime.now(zona));
        progressoModuloRepository.save(progresso);
        log.info("Modulo {} concluido pelo usuario {}", modulo.getCodigo(), usuarioId);
        return true;
    }

    private Map<String, Tentativa> ultimasPorExercicio(Long usuarioId, String codigoModulo) {
        Map<String, Tentativa> ultimas = new HashMap<>();
        for (Tentativa tentativa : tentativaRepository.findByUsuarioIdOrderByCriadoEmAscIdAsc(usuarioId)) {
            Exercicio exercicio = tentativa.getExercicio();
            if (exercicio.getModulo().getCodigo().equals(codigoModulo)) {
                ultimas.put(exercicio.getCodigo(), tentativa);
            }
        }
        return ultimas;
    }

    private JsonNode noDaResposta(RespostaRequest.RespostaCampo campo) {
        ObjectNode no = mapper.createObjectNode();
        if (campo.id() != null) {
            no.put("id", campo.id());
        }
        if (campo.ordem() != null) {
            ArrayNode ordem = no.putArray("ordem");
            for (Integer posicao : campo.ordem()) {
                if (posicao == null) {
                    throw new RespostaInvalidaException("A ordem deve conter numeros inteiros.");
                }
                ordem.add(posicao);
            }
        }
        return no;
    }

    private ResultadoDto.RespostaCorretaDto respostaCerta(JsonNode gabarito, TipoExercicio tipo) {
        if (tipo == TipoExercicio.ORDENAR_LINHAS) {
            JsonNode ordem = gabarito.path("ordemCorreta");
            if (!ordem.isArray()) {
                return null;
            }
            List<Integer> posicoes = new ArrayList<>();
            for (JsonNode item : ordem) {
                posicoes.add(item.asInt());
            }
            return new ResultadoDto.RespostaCorretaDto(null, posicoes);
        }
        JsonNode noResposta = gabarito.path("respostaCorreta");
        if (noResposta.isMissingNode() || noResposta.isNull()) {
            return null;
        }
        String id = noResposta.asString();
        return id == null ? null : new ResultadoDto.RespostaCorretaDto(id, null);
    }

    private JsonNode ler(String json, String codigoExercicio) {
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

    private static String textoOuVazio(JsonNode no, String campo) {
        JsonNode valor = no.path(campo);
        return valor.isMissingNode() || valor.isNull() ? "" : valor.asString();
    }

    /** Código do usuário: 1 a 10000 caracteres (doc 05, seção 4); violação é 422. */
    private static String validarCodigoFonte(String codigoFonte) {
        if (codigoFonte == null || codigoFonte.isEmpty()) {
            throw new RespostaInvalidaException("Envie o codigoFonte do seu programa.");
        }
        if (codigoFonte.length() > MAX_CODIGO_FONTE) {
            throw new RespostaInvalidaException(
                    "O codigoFonte deve ter no maximo " + MAX_CODIGO_FONTE + " caracteres.");
        }
        return codigoFonte;
    }

    /** Casos do gabarito (incluindo os ocultos), na ordem de execução. */
    private static List<ExecutorDeCodigo.Caso> casosDoGabarito(JsonNode gabarito) {
        JsonNode casos = gabarito.path("casos");
        List<ExecutorDeCodigo.Caso> saida = new ArrayList<>();
        if (!casos.isArray()) {
            return saida;
        }
        for (JsonNode caso : casos) {
            saida.add(new ExecutorDeCodigo.Caso(textoOuVazio(caso, "entrada"),
                    textoOuVazio(caso, "saidaEsperada")));
        }
        return saida;
    }

    private static boolean todosPassaram(ExecutorDeCodigo.Execucao execucao) {
        for (ExecutorDeCodigo.Resultado resultado : execucao.resultados()) {
            if (!resultado.passou()) {
                return false;
            }
        }
        return true;
    }

    /**
     * Resultado por caso para o DTO. Casos visíveis levam entrada/saidaEsperada/
     * saidaUsuario/tempo/memória; ocultos levam só numero, passou e mensagem
     * quando falham (doc 05, seção 4.1 — oculto nunca vaza).
     */
    private static List<ResultadoCasoDto> mapearResultadosPorCaso(ExecutorDeCodigo.Execucao execucao,
                                                                  JsonNode gabarito) {
        JsonNode casos = gabarito.path("casos");
        List<ExecutorDeCodigo.Resultado> resultados = execucao.resultados();
        List<ResultadoCasoDto> saida = new ArrayList<>();
        for (int i = 0; i < resultados.size(); i++) {
            ExecutorDeCodigo.Resultado resultado = resultados.get(i);
            JsonNode caso = casos.isArray() && i < casos.size() ? casos.get(i) : null;
            boolean visivel = caso != null && caso.path("visivel").asBoolean(false);
            if (!visivel) {
                saida.add(new ResultadoCasoDto(resultado.numero(), resultado.passou(),
                        null, null, null, null, null, resultado.mensagem()));
                continue;
            }
            saida.add(new ResultadoCasoDto(resultado.numero(), resultado.passou(),
                    textoOuVazio(caso, "entrada"), textoOuVazio(caso, "saidaEsperada"),
                    resultado.saidaUsuario(), resultado.tempoMs(), resultado.memoriaKb(),
                    resultado.mensagem()));
        }
        return saida;
    }
}
