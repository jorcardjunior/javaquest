package br.com.academiadosdevs.javaquest.servico;

import br.com.academiadosdevs.javaquest.dominio.Exercicio;
import br.com.academiadosdevs.javaquest.dominio.Modulo;
import br.com.academiadosdevs.javaquest.dominio.Nivel;
import br.com.academiadosdevs.javaquest.dominio.ProgressoModulo;
import br.com.academiadosdevs.javaquest.dominio.StatusModulo;
import br.com.academiadosdevs.javaquest.dominio.Tentativa;
import br.com.academiadosdevs.javaquest.dominio.TipoModulo;
import br.com.academiadosdevs.javaquest.regras.RegrasDeDesbloqueio;
import br.com.academiadosdevs.javaquest.repositorio.ExercicioRepository;
import br.com.academiadosdevs.javaquest.repositorio.ModuloRepository;
import br.com.academiadosdevs.javaquest.repositorio.NivelRepository;
import br.com.academiadosdevs.javaquest.repositorio.ProgressoModuloRepository;
import br.com.academiadosdevs.javaquest.repositorio.TentativaRepository;
import br.com.academiadosdevs.javaquest.web.ModuloDetalheDto;
import br.com.academiadosdevs.javaquest.web.TrilhaDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Monta a trilha e o detalhe dos módulos (doc 05, seção 4).
 *
 * <p>Nada é armazenado: status, acertos e percentuais são derivados de
 * {@code tentativa} (último resultado por exercício) e de
 * {@code progresso_modulo} (boss aprovado). O desbloqueio segue a ordem
 * global da trilha (doc 03, seção 6.1).</p>
 */
@Service
public class TrilhaService {

    private static final Logger log = LoggerFactory.getLogger(TrilhaService.class);

    private final NivelRepository nivelRepository;
    private final ModuloRepository moduloRepository;
    private final ExercicioRepository exercicioRepository;
    private final ProgressoModuloRepository progressoModuloRepository;
    private final TentativaRepository tentativaRepository;
    private final UsuarioAtual usuarioAtual;

    public TrilhaService(NivelRepository nivelRepository,
                         ModuloRepository moduloRepository,
                         ExercicioRepository exercicioRepository,
                         ProgressoModuloRepository progressoModuloRepository,
                         TentativaRepository tentativaRepository,
                         UsuarioAtual usuarioAtual) {
        this.nivelRepository = nivelRepository;
        this.moduloRepository = moduloRepository;
        this.exercicioRepository = exercicioRepository;
        this.progressoModuloRepository = progressoModuloRepository;
        this.tentativaRepository = tentativaRepository;
        this.usuarioAtual = usuarioAtual;
    }

    /**
     * Estado de todos os módulos para o usuário atual (usado por outros serviços).
     */
    @Transactional(readOnly = true)
    public Map<String, EstadoModulo> estadosDoUsuario() {
        return estadosPorModulo(usuarioAtual.id());
    }

    /**
     * Estado de um módulo para o usuário atual.
     *
     * @throws NaoEncontradoException se o módulo não existe
     */
    @Transactional(readOnly = true)
    public EstadoModulo estadoDoModulo(String codigoModulo) {
        if (!moduloRepository.existsById(codigoModulo)) {
            throw new NaoEncontradoException("Modulo nao encontrado.");
        }
        EstadoModulo estado = estadosPorModulo(usuarioAtual.id()).get(codigoModulo);
        if (estado == null) {
            throw new NaoEncontradoException("Modulo nao encontrado.");
        }
        return estado;
    }

    @Transactional(readOnly = true)
    public TrilhaDto trilha() {
        Long usuarioId = usuarioAtual.id();
        Map<String, EstadoModulo> estados = estadosPorModulo(usuarioId);
        List<Nivel> niveis = nivelRepository.findAll(Sort.by("ordem"));
        List<Modulo> modulos = moduloRepository.findAllNaOrdemDaTrilha();

        List<TrilhaDto.NivelDto> saida = new ArrayList<>();
        for (Nivel nivel : niveis) {
            List<Modulo> doNivel = new ArrayList<>();
            for (Modulo modulo : modulos) {
                if (modulo.getNivel().getCodigo().equals(nivel.getCodigo())) {
                    doNivel.add(modulo);
                }
            }
            List<TrilhaDto.ModuloResumoDto> resumos = new ArrayList<>();
            List<StatusModulo> statusDosModulos = new ArrayList<>();
            int concluidos = 0;
            for (Modulo modulo : doNivel) {
                EstadoModulo estado = estados.get(modulo.getCodigo());
                resumos.add(new TrilhaDto.ModuloResumoDto(
                        modulo.getCodigo(),
                        modulo.getOrdem(),
                        modulo.getTipo(),
                        modulo.getTitulo(),
                        estado.status(),
                        estado.respondidos(),
                        estado.totalRegulares(),
                        estado.percentualAcerto(),
                        estado.bossLiberado()));
                statusDosModulos.add(estado.status());
                if (estado.status() == StatusModulo.CONCLUIDO) {
                    concluidos++;
                }
            }
            saida.add(new TrilhaDto.NivelDto(
                    nivel.getCodigo(),
                    nivel.getOrdem(),
                    nivel.getTitulo(),
                    nivel.getSubtitulo(),
                    nivel.getCor(),
                    nivel.getFaixa(),
                    statusDoNivel(statusDosModulos),
                    concluidos,
                    doNivel.size(),
                    resumos));
        }
        log.debug("Trilha montada para o usuario {}: {} niveis", usuarioId, saida.size());
        return new TrilhaDto(saida);
    }

    @Transactional(readOnly = true)
    public ModuloDetalheDto detalheModulo(String codigoModulo) {
        Modulo modulo = moduloRepository.findById(codigoModulo)
                .orElseThrow(() -> new NaoEncontradoException("Modulo nao encontrado."));
        EstadoModulo estado = estadoDoModulo(codigoModulo);
        return new ModuloDetalheDto(
                modulo.getCodigo(),
                modulo.getTitulo(),
                modulo.getDescricao(),
                modulo.getContextoMercado(),
                estado.status(),
                estado.respondidos(),
                estado.totalRegulares(),
                estado.percentualAcerto(),
                estado.bossLiberado(),
                estado.concluido());
    }

    /**
     * Estado de todos os módulos, na ordem global da trilha.
     */
    private Map<String, EstadoModulo> estadosPorModulo(Long usuarioId) {
        List<Modulo> modulos = moduloRepository.findAllNaOrdemDaTrilha();

        Map<String, Boolean> ultimoResultado = new HashMap<>();
        Map<String, Integer> respostasPorModulo = new HashMap<>();
        for (Tentativa tentativa : tentativaRepository.findByUsuarioIdOrderByCriadoEmAscIdAsc(usuarioId)) {
            Exercicio exercicio = tentativa.getExercicio();
            ultimoResultado.put(exercicio.getCodigo(), tentativa.isCorreto());
            respostasPorModulo.merge(exercicio.getModulo().getCodigo(), 1, Integer::sum);
        }

        Map<String, List<Exercicio>> exerciciosPorModulo = new HashMap<>();
        for (Exercicio exercicio : exercicioRepository.findAll()) {
            if (exercicio.isAtivo()) {
                exerciciosPorModulo.computeIfAbsent(exercicio.getModulo().getCodigo(),
                        chave -> new ArrayList<>()).add(exercicio);
            }
        }

        Map<String, ProgressoModulo> progresso = new HashMap<>();
        for (ProgressoModulo linha : progressoModuloRepository.findByUsuarioId(usuarioId)) {
            progresso.put(linha.getModuloCodigo(), linha);
        }

        Map<String, EstadoModulo> estados = new LinkedHashMap<>();
        boolean anteriorConcluido = true;
        int indiceGlobal = 0;
        for (Modulo modulo : modulos) {
            String codigo = modulo.getCodigo();
            int totalRegulares = 0;
            int respondidosRegulares = 0;
            int acertosRegulares = 0;
            int totalBoss = 0;
            int acertosBoss = 0;
            for (Exercicio exercicio : exerciciosPorModulo.getOrDefault(codigo, List.of())) {
                Boolean ultimo = ultimoResultado.get(exercicio.getCodigo());
                if (exercicio.isBoss()) {
                    totalBoss++;
                    if (Boolean.TRUE.equals(ultimo)) {
                        acertosBoss++;
                    }
                } else {
                    totalRegulares++;
                    if (ultimo != null) {
                        respondidosRegulares++;
                        if (ultimo) {
                            acertosRegulares++;
                        }
                    }
                }
            }

            boolean disponivel = RegrasDeDesbloqueio.disponivel(indiceGlobal, anteriorConcluido);
            ProgressoModulo linha = progresso.get(codigo);
            boolean concluido = linha != null && linha.isBossAprovado();
            boolean bossLiberado = modulo.getTipo() == TipoModulo.BOSS
                    ? disponivel
                    : RegrasDeDesbloqueio.bossLiberado(respondidosRegulares, totalRegulares, acertosRegulares);
            int respostasNoModulo = respostasPorModulo.getOrDefault(codigo, 0);
            StatusModulo status = RegrasDeDesbloqueio.status(disponivel, concluido, respostasNoModulo);
            int percentual = respondidosRegulares == 0
                    ? 0
                    : (int) ((long) acertosRegulares * 100 / respondidosRegulares);

            estados.put(codigo, new EstadoModulo(codigo, disponivel, status, respondidosRegulares,
                    totalRegulares, acertosRegulares, percentual, bossLiberado, concluido,
                    totalBoss, acertosBoss));

            anteriorConcluido = concluido;
            indiceGlobal++;
        }
        return estados;
    }

    /** Status do nível a partir dos status dos módulos dele. */
    private static StatusModulo statusDoNivel(List<StatusModulo> dosModulos) {
        if (dosModulos.isEmpty()) {
            return StatusModulo.BLOQUEADO;
        }
        if (dosModulos.stream().allMatch(status -> status == StatusModulo.CONCLUIDO)) {
            return StatusModulo.CONCLUIDO;
        }
        if (dosModulos.contains(StatusModulo.EM_ANDAMENTO)) {
            return StatusModulo.EM_ANDAMENTO;
        }
        if (dosModulos.contains(StatusModulo.DISPONIVEL)) {
            return StatusModulo.DISPONIVEL;
        }
        return StatusModulo.BLOQUEADO;
    }

    /**
     * Estado derivado de um módulo (doc 03, seções 6.1 e 6.2).
     *
     * @param codigo            módulo
     * @param disponivel        liberado pela ordem global da trilha
     * @param status            status calculado
     * @param respondidos       regulares com ao menos 1 resposta
     * @param totalRegulares    regulares ativos do módulo
     * @param acertosRegulares  regulares cujo último resultado foi acerto
     * @param percentualAcerto  acertos / respondidos, em 0..100
     * @param bossLiberado      o boss pode ser jogado agora
     * @param concluido         progresso_modulo.bossAprovado
     * @param totalBoss         exercícios boss do módulo
     * @param acertosBoss       boss com último resultado correto
     */
    public record EstadoModulo(String codigo,
                               boolean disponivel,
                               StatusModulo status,
                               int respondidos,
                               int totalRegulares,
                               int acertosRegulares,
                               int percentualAcerto,
                               boolean bossLiberado,
                               boolean concluido,
                               int totalBoss,
                               int acertosBoss) {
    }
}
