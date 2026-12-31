package br.com.academiadosdevs.javaquest.servico;

import br.com.academiadosdevs.javaquest.dominio.Conquista;
import br.com.academiadosdevs.javaquest.dominio.Usuario;
import br.com.academiadosdevs.javaquest.dominio.UsuarioConquista;
import br.com.academiadosdevs.javaquest.regras.NivelDoJogador;
import br.com.academiadosdevs.javaquest.repositorio.ConquistaRepository;
import br.com.academiadosdevs.javaquest.repositorio.TentativaRepository;
import br.com.academiadosdevs.javaquest.repositorio.UsuarioConquistaRepository;
import br.com.academiadosdevs.javaquest.repositorio.UsuarioRepository;
import br.com.academiadosdevs.javaquest.web.ConquistaDto;
import br.com.academiadosdevs.javaquest.web.PerfilDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Perfil do usuário (doc 05, seção 4): XP, nível, sequência de estudo,
 * sequência de desafios (E3-7, doc 05 §4.3) e conquistas.
 */
@Service
public class PerfilService {

    private static final Logger log = LoggerFactory.getLogger(PerfilService.class);

    private final UsuarioRepository usuarioRepository;
    private final TentativaRepository tentativaRepository;
    private final ConquistaRepository conquistaRepository;
    private final UsuarioConquistaRepository usuarioConquistaRepository;
    private final DesafioDoDiaService desafioDoDiaService;
    private final UsuarioAtual usuarioAtual;
    private final ZoneId zona;

    public PerfilService(UsuarioRepository usuarioRepository,
                         TentativaRepository tentativaRepository,
                         ConquistaRepository conquistaRepository,
                         UsuarioConquistaRepository usuarioConquistaRepository,
                         DesafioDoDiaService desafioDoDiaService,
                         UsuarioAtual usuarioAtual,
                         @Value("${app.fuso:America/Sao_Paulo}") String fuso) {
        this.usuarioRepository = usuarioRepository;
        this.tentativaRepository = tentativaRepository;
        this.conquistaRepository = conquistaRepository;
        this.usuarioConquistaRepository = usuarioConquistaRepository;
        this.desafioDoDiaService = desafioDoDiaService;
        this.usuarioAtual = usuarioAtual;
        this.zona = ZoneId.of(fuso);
    }

    @Transactional(readOnly = true)
    public PerfilDto perfil() {
        Usuario usuario = usuarioRepository.findById(usuarioAtual.id())
                .orElseThrow(() -> new NaoEncontradoException("Usuario nao encontrado."));

        LocalDate hoje = LocalDate.now(zona);
        OffsetDateTime inicioDoDia = hoje.atStartOfDay(zona).minusNanos(1).toOffsetDateTime();
        long respondidasHoje = tentativaRepository.countByUsuarioIdAndCriadoEmAfter(
                usuario.getId(), inicioDoDia);

        // Sequência de desafios (E3-7, doc 05 §4.3): o perfil nunca quebra
        // por causa do desafio — sem pool em nenhuma dificuldade, vem 0.
        int sequenciaDesafios = desafioDoDiaService.sequenciaDeDesafios();

        List<ConquistaDto> conquistas = new ArrayList<>();
        Map<String, Conquista> catalogo = new LinkedHashMap<>();
        for (Conquista conquista : conquistaRepository.findAll()) {
            catalogo.put(conquista.getCodigo(), conquista);
        }
        // Obtidas primeiro (mais recentes), depois as bloqueadas na ordem do
        // catálogo: a grade do doc 04 §4.7 mostra todas com a condição.
        Set<String> jaTem = new HashSet<>();
        for (UsuarioConquista obtida : usuarioConquistaRepository
                .findByUsuarioIdOrderByObtidaEmDesc(usuario.getId())) {
            Conquista conquista = catalogo.get(obtida.getConquistaCodigo());
            if (conquista == null) {
                continue;
            }
            jaTem.add(conquista.getCodigo());
            conquistas.add(new ConquistaDto(conquista.getCodigo(), conquista.getTitulo(),
                    conquista.getDescricao(), conquista.getIcone(), obtida.getObtidaEm()));
        }
        for (Conquista conquista : catalogo.values()) {
            if (!jaTem.contains(conquista.getCodigo())) {
                conquistas.add(new ConquistaDto(conquista.getCodigo(), conquista.getTitulo(),
                        conquista.getDescricao(), conquista.getIcone(), null));
            }
        }

        int xp = usuario.getXpTotal();
        log.debug("Perfil do usuario {}: xp {} nivel {}", usuario.getId(), xp,
                NivelDoJogador.nivelDoJogador(xp));
        return new PerfilDto(
                usuario.getNome(),
                xp,
                NivelDoJogador.nivelDoJogador(xp),
                NivelDoJogador.xpMinimoDoNivelAtual(xp),
                NivelDoJogador.xpMinimoDoProximoNivel(xp),
                usuario.getStreakAtual(),
                usuario.getMaiorStreak(),
                usuario.getMetaDiaria(),
                (int) respondidasHoje,
                sequenciaDesafios,
                conquistas);
    }
}
