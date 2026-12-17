package br.com.academiadosdevs.javaquest.servico;

import br.com.academiadosdevs.javaquest.dominio.Exercicio;
import br.com.academiadosdevs.javaquest.dominio.RevisaoItem;
import br.com.academiadosdevs.javaquest.repositorio.ExercicioRepository;
import br.com.academiadosdevs.javaquest.repositorio.RevisaoItemRepository;
import br.com.academiadosdevs.javaquest.web.CadernoItemDto;
import br.com.academiadosdevs.javaquest.web.ExercicioDto;
import br.com.academiadosdevs.javaquest.web.RevisaoHojeDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

/**
 * Revisão diária e Caderno de erros (doc 03, seção 6.8; doc 05, seção 4).
 */
@Service
public class RevisaoService {

    /** A revisão de hoje entrega no máximo 10 itens. */
    public static final int LIMITE_DE_HOJE = 10;

    private static final Logger log = LoggerFactory.getLogger(RevisaoService.class);

    private final RevisaoItemRepository revisaoItemRepository;
    private final ExercicioRepository exercicioRepository;
    private final ExercicioService exercicioService;
    private final UsuarioAtual usuarioAtual;
    private final ZoneId zona;

    public RevisaoService(RevisaoItemRepository revisaoItemRepository,
                          ExercicioRepository exercicioRepository,
                          ExercicioService exercicioService,
                          UsuarioAtual usuarioAtual,
                          @Value("${app.fuso:America/Sao_Paulo}") String fuso) {
        this.revisaoItemRepository = revisaoItemRepository;
        this.exercicioRepository = exercicioRepository;
        this.exercicioService = exercicioService;
        this.usuarioAtual = usuarioAtual;
        this.zona = ZoneId.of(fuso);
    }

    /** Itens vencidos (proxima_revisao <= hoje), mais antigos primeiro, até 10. */
    @Transactional(readOnly = true)
    public RevisaoHojeDto hoje() {
        LocalDate hoje = LocalDate.now(zona);
        List<RevisaoItem> vencidos = revisaoItemRepository
                .findByUsuarioIdAndProximaRevisaoLessThanEqualOrderByProximaRevisao(
                        usuarioAtual.id(), hoje);

        List<ExercicioDto> itens = new ArrayList<>();
        for (RevisaoItem item : vencidos) {
            if (itens.size() >= LIMITE_DE_HOJE) {
                break;
            }
            itens.add(exercicioService.montarDto(buscarExercicio(item)));
        }
        log.debug("Revisao de hoje: {} de {} itens vencidos", itens.size(), vencidos.size());
        return new RevisaoHojeDto(itens.size(), itens);
    }

    /** Todos os itens em revisão, mais antigos primeiro. */
    @Transactional(readOnly = true)
    public List<CadernoItemDto> caderno() {
        List<CadernoItemDto> saida = new ArrayList<>();
        for (RevisaoItem item : revisaoItemRepository.findByUsuarioIdOrderByProximaRevisao(usuarioAtual.id())) {
            Exercicio exercicio = buscarExercicio(item);
            ExercicioDto dto = exercicioService.montarDto(exercicio);
            saida.add(new CadernoItemDto(
                    dto.codigo(),
                    exercicio.getModulo().getCodigo(),
                    dto.enunciado(),
                    dto.conceitos(),
                    item.getCaixa(),
                    item.getProximaRevisao()));
        }
        return saida;
    }

    private Exercicio buscarExercicio(RevisaoItem item) {
        return exercicioRepository.findById(item.getExercicioCodigo())
                .orElseThrow(() -> new NaoEncontradoException("Exercicio nao encontrado."));
    }
}
