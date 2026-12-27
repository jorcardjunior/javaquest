package br.com.academiadosdevs.javaquest.servico;

import br.com.academiadosdevs.javaquest.dominio.Tentativa;
import br.com.academiadosdevs.javaquest.repositorio.TentativaRepository;
import br.com.academiadosdevs.javaquest.web.RecapSemanalDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Resumo semanal (doc 03, seção 9.5; doc 05, seção 4): os últimos 7 dias
 * (inclusive hoje) comparados aos 7 anteriores — respostas, acertos, por
 * módulo e destaques. O percentual segue a convenção da trilha (0..100,
 * truncado); sem respostas no período é nulo (sem divisão por zero).
 */
@Service
public class RecapService {

    /** Dias em cada período da comparação (doc 05, seção 4). */
    static final int DIAS_DO_PERIOD = 7;

    private static final Logger log = LoggerFactory.getLogger(RecapService.class);

    private final TentativaRepository tentativaRepository;
    private final UsuarioAtual usuarioAtual;
    private final ZoneId zona;

    public RecapService(TentativaRepository tentativaRepository,
                        UsuarioAtual usuarioAtual,
                        @Value("${app.fuso:America/Sao_Paulo}") String fuso) {
        this.tentativaRepository = tentativaRepository;
        this.usuarioAtual = usuarioAtual;
        this.zona = ZoneId.of(fuso);
    }

    /** Os últimos 7 dias (inclusive hoje) versus os 7 anteriores. */
    @Transactional(readOnly = true)
    public RecapSemanalDto semanal() {
        LocalDate hoje = LocalDate.now(zona);
        LocalDate inicio = hoje.minusDays(DIAS_DO_PERIOD - 1L);
        LocalDate inicioAnterior = inicio.minusDays(DIAS_DO_PERIOD);

        List<Tentativa> tentativas = tentativaRepository
                .findByUsuarioIdAndCriadoEmGreaterThanEqualOrderByCriadoEmAscIdAsc(
                        usuarioAtual.id(), inicioAnterior.atStartOfDay(zona).toOffsetDateTime());

        List<Tentativa> atuais = new ArrayList<>();
        List<Tentativa> anteriores = new ArrayList<>();
        for (Tentativa tentativa : tentativas) {
            LocalDate dia = tentativa.getCriadoEm().atZoneSameInstant(zona).toLocalDate();
            if (dia.isBefore(inicio)) {
                anteriores.add(tentativa);
            } else {
                atuais.add(tentativa);
            }
        }

        int respondidas = atuais.size();
        int acertos = contarAcertos(atuais);
        List<RecapSemanalDto.PorModulo> porModulo = porModulo(atuais);
        int respondidasAnt = anteriores.size();

        log.debug("Resumo semanal: {} respostas ({} acertos) vs {} no periodo anterior",
                respondidas, acertos, respondidasAnt);
        return new RecapSemanalDto(inicio, hoje, respondidas, acertos,
                percentual(acertos, respondidas), porModulo,
                destaque(porModulo, true), destaque(porModulo, false),
                new RecapSemanalDto.Anterior(respondidasAnt, percentual(contarAcertos(anteriores), respondidasAnt)));
    }

    private static int contarAcertos(List<Tentativa> tentativas) {
        int acertos = 0;
        for (Tentativa tentativa : tentativas) {
            if (tentativa.isCorreto()) {
                acertos++;
            }
        }
        return acertos;
    }

    /** Mesma convenção da trilha (doc 03, seção 6): 0..100 truncado; nulo sem respostas. */
    private static Integer percentual(int acertos, int respondidas) {
        return respondidas == 0 ? null : (int) ((long) acertos * 100 / respondidas);
    }

    /** Uma entrada por módulo com ao menos 1 resposta no período, em ordem de código. */
    private static List<RecapSemanalDto.PorModulo> porModulo(List<Tentativa> atuais) {
        Map<String, int[]> contagem = new HashMap<>();
        Map<String, String> titulos = new HashMap<>();
        for (Tentativa tentativa : atuais) {
            String codigo = tentativa.getExercicio().getModulo().getCodigo();
            int[] par = contagem.computeIfAbsent(codigo, k -> new int[2]);
            par[0]++;
            if (tentativa.isCorreto()) {
                par[1]++;
            }
            titulos.putIfAbsent(codigo, tentativa.getExercicio().getModulo().getTitulo());
        }
        List<String> codigos = new ArrayList<>(contagem.keySet());
        Collections.sort(codigos);
        List<RecapSemanalDto.PorModulo> saida = new ArrayList<>();
        for (String codigo : codigos) {
            int[] par = contagem.get(codigo);
            saida.add(new RecapSemanalDto.PorModulo(codigo, titulos.get(codigo),
                    par[0], par[1], percentual(par[1], par[0])));
        }
        return saida;
    }

    /**
     * Destaque só entre módulos com ao menos 1 resposta no período (doc 05,
     * seção 4); empate no percentual: mais respostas; ainda assim: código
     * (determinístico). Com um único módulo no período, ele é o mais forte e
     * o mais fraco ao mesmo tempo.
     */
    private static RecapSemanalDto.Destaque destaque(List<RecapSemanalDto.PorModulo> porModulo,
                                                     boolean forte) {
        if (porModulo.isEmpty()) {
            return null;
        }
        RecapSemanalDto.PorModulo escolhido = porModulo.get(0);
        for (RecapSemanalDto.PorModulo candidato : porModulo) {
            if (melhorComoDestaque(candidato, escolhido, forte)) {
                escolhido = candidato;
            }
        }
        return new RecapSemanalDto.Destaque(escolhido.codigo(), escolhido.titulo(), escolhido.percentual());
    }

    private static boolean melhorComoDestaque(RecapSemanalDto.PorModulo candidato,
                                              RecapSemanalDto.PorModulo atual, boolean forte) {
        int diffPercentual = Integer.compare(candidato.percentual(), atual.percentual());
        if (diffPercentual != 0) {
            return forte ? diffPercentual > 0 : diffPercentual < 0;
        }
        int diffRespostas = Integer.compare(candidato.respondidas(), atual.respondidas());
        if (diffRespostas != 0) {
            return diffRespostas > 0;
        }
        return candidato.codigo().compareTo(atual.codigo()) < 0;
    }
}
