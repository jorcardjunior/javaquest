package br.com.academiadosdevs.javaquest.servico;

import br.com.academiadosdevs.javaquest.dominio.Exercicio;
import br.com.academiadosdevs.javaquest.dominio.Modulo;
import br.com.academiadosdevs.javaquest.dominio.ProgressoModulo;
import br.com.academiadosdevs.javaquest.dominio.Tentativa;
import br.com.academiadosdevs.javaquest.regras.RegrasDoDesafioDoDia;
import br.com.academiadosdevs.javaquest.repositorio.ExercicioRepository;
import br.com.academiadosdevs.javaquest.repositorio.ModuloRepository;
import br.com.academiadosdevs.javaquest.repositorio.ProgressoModuloRepository;
import br.com.academiadosdevs.javaquest.repositorio.TentativaRepository;
import br.com.academiadosdevs.javaquest.web.DesafioDoDiaDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Desafio do dia (doc 05, seção 4.3 — EVOLUCAO-3 E3-7): problema de síntese
 * diário + sequência de desafios. Sem tabela nova: respondido, acertado e
 * sequência derivam de {@code tentativa} (agregado por dia no fuso do
 * projeto) + {@code progresso_modulo} (decisão registrada em DECISOES).
 *
 * <p>O pool do dia mistura tipos e módulos dos módulos <b>disponíveis</b>
 * (disponibilidade reconstruída de {@code concluido_em}), síntese (d5)
 * primeiro com fallback d4→d1; a escolha é determinística pela data
 * ({@link RegrasDoDesafioDoDia}). A resposta do desafio passa pelo endpoint
 * existente — XP, streak de estudo, revisão e conquistas valem sem código
 * novo aqui.</p>
 */
@Service
public class DesafioDoDiaService {

    /** Teto de dias caminhados para trás na sequência (proteção de custo). */
    public static final int LIMITE_DE_DIAS_DA_SEQUENCIA = 365;

    private static final Logger log = LoggerFactory.getLogger(DesafioDoDiaService.class);

    private final ExercicioRepository exercicioRepository;
    private final ModuloRepository moduloRepository;
    private final ProgressoModuloRepository progressoModuloRepository;
    private final TentativaRepository tentativaRepository;
    private final ExercicioService exercicioService;
    private final UsuarioAtual usuarioAtual;
    private final ZoneId zona;

    public DesafioDoDiaService(ExercicioRepository exercicioRepository,
                               ModuloRepository moduloRepository,
                               ProgressoModuloRepository progressoModuloRepository,
                               TentativaRepository tentativaRepository,
                               ExercicioService exercicioService,
                               UsuarioAtual usuarioAtual,
                               @Value("${app.fuso:America/Sao_Paulo}") String fuso) {
        this.exercicioRepository = exercicioRepository;
        this.moduloRepository = moduloRepository;
        this.progressoModuloRepository = progressoModuloRepository;
        this.tentativaRepository = tentativaRepository;
        this.exercicioService = exercicioService;
        this.usuarioAtual = usuarioAtual;
        this.zona = ZoneId.of(fuso);
    }

    /**
     * O desafio de hoje + status de hoje + sequência de desafios.
     *
     * @throws NaoEncontradoException sem pool em nenhuma dificuldade (404)
     */
    @Transactional(readOnly = true)
    public DesafioDoDiaDto hoje() {
        LocalDate hoje = LocalDate.now(zona);
        Long usuarioId = usuarioAtual.id();
        ContextoDoDesafio contexto = carregarContexto(usuarioId);
        Exercicio exercicio = escolher(contexto, hoje);

        TentativasPorDia tentativas = agruparTentativas(usuarioId, hoje);
        boolean acertouHoje = tentativas.acertos().getOrDefault(hoje, Set.of())
                .contains(exercicio.getCodigo());
        boolean respondidoHoje = tentativas.respondidas().getOrDefault(hoje, Set.of())
                .contains(exercicio.getCodigo());

        int sequencia = contarSequencia(contexto, tentativas, hoje, acertouHoje);
        log.debug("Desafio do dia {} para o usuario {} | sequencia {}",
                exercicio.getCodigo(), usuarioId, sequencia);
        return new DesafioDoDiaDto(
                exercicioService.montarDto(exercicio),
                exercicio.getModulo().getCodigo(),
                respondidoHoje,
                acertouHoje,
                sequencia);
    }

    /**
     * Sequência de desafios (perfil "resolvedor de problemas", doc 05 §4.3):
     * dias consecutivos com acerto no desafio. Sem desafio disponível, 0 —
     * o perfil nunca quebra por causa do desafio.
     */
    @Transactional(readOnly = true)
    public int sequenciaDeDesafios() {
        LocalDate hoje = LocalDate.now(zona);
        ContextoDoDesafio contexto = carregarContexto(usuarioAtual.id());
        TentativasPorDia tentativas = agruparTentativas(usuarioAtual.id(), hoje);

        String codigoDeHoje;
        try {
            codigoDeHoje = escolher(contexto, hoje).getCodigo();
        } catch (NaoEncontradoException e) {
            return 0;
        }
        boolean acertouHoje = tentativas.acertos().getOrDefault(hoje, Set.of())
                .contains(codigoDeHoje);
        return contarSequencia(contexto, tentativas, hoje, acertouHoje);
    }

    // ---------------------------------------------------------------- pool

    /**
     * O exercício do dia: pool dos módulos disponíveis no dia (d5 primeiro,
     * fallback d4→d1), ordenado por código, índice determinístico pela data.
     */
    private Exercicio escolher(ContextoDoDesafio contexto, LocalDate dia) {
        Map<Integer, List<Exercicio>> porDificuldade = new HashMap<>();
        for (Map.Entry<String, Map<Integer, List<Exercicio>>> entry
                : contexto.exerciciosPorModulo().entrySet()) {
            LocalDate desbloqueio = contexto.desbloqueioEm()
                    .getOrDefault(entry.getKey(), LocalDate.MAX);
            if (desbloqueio.isAfter(dia)) {
                continue; // módulo ainda bloqueado neste dia
            }
            for (Map.Entry<Integer, List<Exercicio>> nivel : entry.getValue().entrySet()) {
                porDificuldade.computeIfAbsent(nivel.getKey(), chave -> new ArrayList<>())
                        .addAll(nivel.getValue());
            }
        }
        porDificuldade.values()
                .forEach(pool -> pool.sort(Comparator.comparing(Exercicio::getCodigo)));

        List<Exercicio> pool = RegrasDoDesafioDoDia.poolDoDia(porDificuldade);
        if (pool.isEmpty()) {
            throw new NaoEncontradoException(
                    "Desafio do dia indisponivel: nenhum exercicio liberado ainda.");
        }
        return pool.get(RegrasDoDesafioDoDia.indiceDoDia(dia, pool.size()));
    }

    /**
     * Contexto do desafio para o usuário: dia de desbloqueio de cada módulo
     * (reconstrução da ordem da trilha por {@code concluido_em}) e exercícios
     * ativos não boss por módulo/dificuldade, ordenados por código.
     */
    private ContextoDoDesafio carregarContexto(Long usuarioId) {
        Map<String, LocalDate> conclusoes = new HashMap<>();
        for (ProgressoModulo linha : progressoModuloRepository.findByUsuarioId(usuarioId)) {
            if (linha.isBossAprovado() && linha.getConcluidoEm() != null) {
                conclusoes.put(linha.getModuloCodigo(),
                        linha.getConcluidoEm().atZoneSameInstant(zona).toLocalDate());
            }
        }

        // O módulo i fica disponível quando todos os anteriores concluíram
        // (doc 03 §6.1 — a mesma regra do TrilhaService, reconstruída por
        // data para a sequência de desafios).
        Map<String, LocalDate> desbloqueioEm = new LinkedHashMap<>();
        LocalDate maximaConclusaoPrevia = LocalDate.MIN;
        boolean todosAnterioresConcluidos = true;
        for (Modulo modulo : moduloRepository.findAllNaOrdemDaTrilha()) {
            desbloqueioEm.put(modulo.getCodigo(), todosAnterioresConcluidos
                    ? maximaConclusaoPrevia : LocalDate.MAX);
            LocalDate conclusao = conclusoes.get(modulo.getCodigo());
            if (conclusao == null) {
                todosAnterioresConcluidos = false;
            } else {
                maximaConclusaoPrevia = maximaConclusaoPrevia.isAfter(conclusao)
                        ? maximaConclusaoPrevia : conclusao;
            }
        }

        Map<String, Map<Integer, List<Exercicio>>> exerciciosPorModulo = new HashMap<>();
        for (Exercicio exercicio : exercicioRepository.findAll()) {
            if (!exercicio.isAtivo() || exercicio.isBoss()) {
                continue;
            }
            exerciciosPorModulo
                    .computeIfAbsent(exercicio.getModulo().getCodigo(), chave -> new HashMap<>())
                    .computeIfAbsent((int) exercicio.getDificuldade(), chave -> new ArrayList<>())
                    .add(exercicio);
        }
        for (Map<Integer, List<Exercicio>> porDificuldade : exerciciosPorModulo.values()) {
            for (List<Exercicio> pool : porDificuldade.values()) {
                pool.sort(Comparator.comparing(Exercicio::getCodigo));
            }
        }
        return new ContextoDoDesafio(desbloqueioEm, exerciciosPorModulo);
    }

    // ---------------------------------------------------------- sequência

    private int contarSequencia(ContextoDoDesafio contexto, TentativasPorDia tentativas,
                                LocalDate hoje, boolean acertouHoje) {
        return RegrasDoDesafioDoDia.contarSequencia(hoje, acertouHoje, dia -> {
            try {
                return tentativas.acertos().getOrDefault(dia, Set.of())
                        .contains(escolher(contexto, dia).getCodigo());
            } catch (NaoEncontradoException e) {
                return false; // dia sem pool: a sequência termina aqui
            }
        }, LIMITE_DE_DIAS_DA_SEQUENCIA);
    }

    /**
     * Tentativas do usuário na janela da sequência (hoje − 364 dias até
     * hoje), agregadas por dia no fuso do projeto: respondidas e acertadas.
     */
    private TentativasPorDia agruparTentativas(Long usuarioId, LocalDate hoje) {
        OffsetDateTime inicio = hoje.minusDays(LIMITE_DE_DIAS_DA_SEQUENCIA - 1L)
                .atStartOfDay(zona).toOffsetDateTime();
        Map<LocalDate, Set<String>> respondidas = new HashMap<>();
        Map<LocalDate, Set<String>> acertos = new HashMap<>();
        for (Tentativa tentativa : tentativaRepository
                .findByUsuarioIdAndCriadoEmGreaterThanEqualOrderByCriadoEmAscIdAsc(usuarioId, inicio)) {
            LocalDate dia = tentativa.getCriadoEm().atZoneSameInstant(zona).toLocalDate();
            respondidas.computeIfAbsent(dia, chave -> new HashSet<>())
                    .add(tentativa.getExercicio().getCodigo());
            if (tentativa.isCorreto()) {
                acertos.computeIfAbsent(dia, chave -> new HashSet<>())
                        .add(tentativa.getExercicio().getCodigo());
            }
        }
        return new TentativasPorDia(respondidas, acertos);
    }

    private record ContextoDoDesafio(Map<String, LocalDate> desbloqueioEm,
                                     Map<String, Map<Integer, List<Exercicio>>> exerciciosPorModulo) {
    }

    private record TentativasPorDia(Map<LocalDate, Set<String>> respondidas,
                                    Map<LocalDate, Set<String>> acertos) {
    }
}