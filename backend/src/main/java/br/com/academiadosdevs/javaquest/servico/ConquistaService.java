package br.com.academiadosdevs.javaquest.servico;

import br.com.academiadosdevs.javaquest.dominio.Conquista;
import br.com.academiadosdevs.javaquest.dominio.ProgressoModulo;
import br.com.academiadosdevs.javaquest.dominio.Tentativa;
import br.com.academiadosdevs.javaquest.dominio.UsuarioConquista;
import br.com.academiadosdevs.javaquest.repositorio.ConquistaRepository;
import br.com.academiadosdevs.javaquest.repositorio.ProgressoModuloRepository;
import br.com.academiadosdevs.javaquest.repositorio.TentativaRepository;
import br.com.academiadosdevs.javaquest.repositorio.UsuarioConquistaRepository;
import br.com.academiadosdevs.javaquest.servico.TrilhaService.EstadoModulo;
import br.com.academiadosdevs.javaquest.web.ConquistaDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Avalia as conquistas do doc 03, seção 7, depois de cada resposta.
 *
 * <p>Todas as condições são derivadas do banco: nada de contador solto. Uma
 * conquista já obtida nunca é concedida de novo.</p>
 */
@Service
public class ConquistaService {

    private static final Logger log = LoggerFactory.getLogger(ConquistaService.class);

    private final ConquistaRepository conquistaRepository;
    private final UsuarioConquistaRepository usuarioConquistaRepository;
    private final TentativaRepository tentativaRepository;
    private final ProgressoModuloRepository progressoModuloRepository;
    private final TrilhaService trilhaService;

    public ConquistaService(ConquistaRepository conquistaRepository,
                            UsuarioConquistaRepository usuarioConquistaRepository,
                            TentativaRepository tentativaRepository,
                            ProgressoModuloRepository progressoModuloRepository,
                            TrilhaService trilhaService) {
        this.conquistaRepository = conquistaRepository;
        this.usuarioConquistaRepository = usuarioConquistaRepository;
        this.tentativaRepository = tentativaRepository;
        this.progressoModuloRepository = progressoModuloRepository;
        this.trilhaService = trilhaService;
    }

    /**
     * Verifica todas as condições, grava as conquistas novas e devolve só
     * as que acabaram de ser obtidas.
     *
     * @param usuarioId  usuário (hoje sempre 1)
     * @param streakAtual sequência diária já atualizada nesta resposta
     */
    @Transactional
    public List<ConquistaDto> verificarNovas(Long usuarioId, int streakAtual) {
        Set<String> satisfeitas = condicoesSatisfeitas(usuarioId, streakAtual);
        Set<String> jaObtidas = new HashSet<>();
        for (UsuarioConquista jaTem : usuarioConquistaRepository.findByUsuarioIdOrderByObtidaEmDesc(usuarioId)) {
            jaObtidas.add(jaTem.getConquistaCodigo());
        }

        List<ConquistaDto> novas = new ArrayList<>();
        OffsetDateTime agora = OffsetDateTime.now();
        for (Conquista conquista : conquistaRepository.findAll()) {
            String codigo = conquista.getCodigo();
            if (!satisfeitas.contains(codigo) || jaObtidas.contains(codigo)) {
                continue;
            }
            UsuarioConquista registro = new UsuarioConquista();
            registro.setUsuarioId(usuarioId);
            registro.setConquistaCodigo(codigo);
            registro.setObtidaEm(agora);
            usuarioConquistaRepository.save(registro);
            novas.add(new ConquistaDto(codigo, conquista.getTitulo(), conquista.getDescricao(),
                    conquista.getIcone(), agora));
            log.info("Conquista {} obtida pelo usuario {}", codigo, usuarioId);
        }
        return novas;
    }

    private Set<String> condicoesSatisfeitas(Long usuarioId, int streakAtual) {
        Set<String> saida = new HashSet<>();
        List<Tentativa> tentativas = tentativaRepository.findByUsuarioIdOrderByCriadoEmAscIdAsc(usuarioId);

        if (!tentativas.isEmpty()) {
            saida.add("PRIMEIRO_PASSO");
        }

        Set<String> exerciciosRespondidos = new HashSet<>();
        Map<String, Integer> errosDoExercicio = new HashMap<>();
        Map<String, Integer> acertosPorTipo = new HashMap<>();
        int acertosSeguidos = 0;
        int melhorSequencia = 0;
        int revisores = 0;
        int resilientes = 0;
        Set<String> modulosComDica = new HashSet<>();
        for (Tentativa tentativa : tentativas) {
            String codigo = tentativa.getExercicio().getCodigo();
            int errosAntes = errosDoExercicio.getOrDefault(codigo, 0);
            exerciciosRespondidos.add(codigo);
            if (tentativa.getDicasUsadas() > 0) {
                modulosComDica.add(tentativa.getExercicio().getModulo().getCodigo());
            }
            if (tentativa.isCorreto()) {
                acertosSeguidos++;
                melhorSequencia = Math.max(melhorSequencia, acertosSeguidos);
                acertosPorTipo.merge(tentativa.getExercicio().getTipo().name(), 1, Integer::sum);
                if (errosAntes >= 1) {
                    revisores++;
                }
                if (errosAntes >= 3) {
                    resilientes++;
                }
            } else {
                acertosSeguidos = 0;
                errosDoExercicio.merge(codigo, 1, Integer::sum);
            }
        }

        if (exerciciosRespondidos.size() >= 100) {
            saida.add("CEM_EXERCICIOS");
        }
        if (exerciciosRespondidos.size() >= 500) {
            saida.add("QUINHENTOS");
        }
        if (melhorSequencia >= 10) {
            saida.add("DEZ_SEGUIDOS");
        }
        if (acertosPorTipo.getOrDefault("SAIDA_DO_CODIGO", 0) >= 20) {
            saida.add("RASTREADOR");
        }
        if (acertosPorTipo.getOrDefault("ACHE_O_BUG", 0) >= 20) {
            saida.add("CACADOR_DE_BUGS");
        }
        if (resilientes > 0) {
            saida.add("RESILIENTE");
        }
        if (revisores >= 50) {
            saida.add("REVISOR");
        }
        if (streakAtual >= 3) {
            saida.add("SEQ_3");
        }
        if (streakAtual >= 7) {
            saida.add("SEQ_7");
        }
        if (streakAtual >= 30) {
            saida.add("SEQ_30");
        }

        boolean algumModuloConcluidoSemDica = false;
        Set<String> niveisConcluidos = new HashSet<>();
        for (ProgressoModulo progresso : progressoModuloRepository.findByUsuarioId(usuarioId)) {
            if (!progresso.isBossAprovado()) {
                continue;
            }
            saida.add("MODULO_1");
            if (!modulosComDica.contains(progresso.getModuloCodigo())) {
                algumModuloConcluidoSemDica = true;
            }
            if (progresso.getModuloCodigo().endsWith("-BOSS")) {
                niveisConcluidos.add(progresso.getModuloCodigo().substring(0, 2));
            }
        }
        if (algumModuloConcluidoSemDica) {
            saida.add("SEM_DICAS");
        }
        for (int nivel = 1; nivel <= 5; nivel++) {
            if (niveisConcluidos.contains("N" + nivel)) {
                saida.add("NIVEL_" + nivel);
            }
        }

        for (EstadoModulo estado : trilhaService.estadosDoUsuario().values()) {
            if (estado.totalBoss() == 5 && estado.acertosBoss() == 5) {
                saida.add("PERFEICAO");
                break;
            }
        }
        return saida;
    }
}
