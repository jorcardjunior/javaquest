package br.com.academiadosdevs.javaquest.servico;

import br.com.academiadosdevs.javaquest.dominio.Modulo;
import br.com.academiadosdevs.javaquest.dominio.Nivel;
import br.com.academiadosdevs.javaquest.dominio.Projeto;
import br.com.academiadosdevs.javaquest.dominio.ProjetoProgresso;
import br.com.academiadosdevs.javaquest.dominio.ProgressoModulo;
import br.com.academiadosdevs.javaquest.dominio.StatusProjeto;
import br.com.academiadosdevs.javaquest.dominio.TipoModulo;
import br.com.academiadosdevs.javaquest.regras.RespostaInvalidaException;
import br.com.academiadosdevs.javaquest.repositorio.ModuloRepository;
import br.com.academiadosdevs.javaquest.repositorio.NivelRepository;
import br.com.academiadosdevs.javaquest.repositorio.ProgressoModuloRepository;
import br.com.academiadosdevs.javaquest.repositorio.ProjetoProgressoRepository;
import br.com.academiadosdevs.javaquest.repositorio.ProjetoRepository;
import br.com.academiadosdevs.javaquest.web.ChecklistProjetoRequest;
import br.com.academiadosdevs.javaquest.web.ProjetoDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.StringJoiner;

/**
 * Mini-projetos guiados (doc 03, seção 11; API no doc 05, seção 4.5 —
 * EVOLUCAO-3 E3-9). O projeto é construído pelo aluno na máquina dele: o
 * serviço guia com passos, registra o progresso e avalia com o checklist do
 * recrutador. Sem XP e sem streak (decisão em DECISOES).
 *
 * <p>Ordem das guardas (mesmo espírito do tutor): no {@code marcarPasso} —
 * 404 projeto, 404 passo, 409 mundo bloqueado, 409 fora de ordem; no
 * {@code responderChecklist} — 422 validação do corpo, 404 projeto, 409
 * mundo bloqueado.</p>
 */
@Service
public class ProjetoService {

    private final ProjetoRepository projetoRepository;
    private final ProjetoProgressoRepository projetoProgressoRepository;
    private final ModuloRepository moduloRepository;
    private final ProgressoModuloRepository progressoModuloRepository;
    private final NivelRepository nivelRepository;
    private final UsuarioAtual usuarioAtual;
    private final ObjectMapper mapper = new ObjectMapper();

    public ProjetoService(ProjetoRepository projetoRepository,
                          ProjetoProgressoRepository projetoProgressoRepository,
                          ModuloRepository moduloRepository,
                          ProgressoModuloRepository progressoModuloRepository,
                          NivelRepository nivelRepository,
                          UsuarioAtual usuarioAtual) {
        this.projetoRepository = projetoRepository;
        this.projetoProgressoRepository = projetoProgressoRepository;
        this.moduloRepository = moduloRepository;
        this.progressoModuloRepository = progressoModuloRepository;
        this.nivelRepository = nivelRepository;
        this.usuarioAtual = usuarioAtual;
    }

    /** Lista chapa ordenada por mundo e código (o frontend agrupa por mundo). */
    @Transactional(readOnly = true)
    public ProjetoDto listar() {
        Set<String> mundosLivres = mundosLivres();
        List<ProjetoDto.Item> itens = new ArrayList<>();
        for (Projeto projeto : ativosOrdenados()) {
            Contexto contexto = contextoDe(projeto);
            itens.add(new ProjetoDto.Item(
                    projeto.getCodigo(),
                    projeto.getNivel().getCodigo(),
                    projeto.getNivel().getTitulo(),
                    projeto.getTitulo(),
                    projeto.getResumo(),
                    contexto.status(mundosLivres),
                    contexto.total,
                    contexto.concluidas.size(),
                    contexto.pronto()));
        }
        return new ProjetoDto(itens);
    }

    /** Detalhe com passos e checklist; 404 se não existe. */
    @Transactional(readOnly = true)
    public ProjetoDto.Detalhe detalhar(String codigoProjeto) {
        Projeto projeto = exigirProjeto(codigoProjeto);
        Contexto contexto = contextoDe(projeto);

        List<ProjetoDto.Passo> passos = new ArrayList<>();
        for (JsonNode passo : passosDe(projeto)) {
            int ordem = passo.path("ordem").asInt();
            passos.add(new ProjetoDto.Passo(
                    ordem,
                    texto(passo, "titulo"),
                    texto(passo, "instrucao"),
                    texto(passo, "criterio"),
                    contexto.concluidas.contains(ordem)));
        }
        return new ProjetoDto.Detalhe(
                projeto.getCodigo(),
                projeto.getNivel().getCodigo(),
                projeto.getNivel().getTitulo(),
                projeto.getTitulo(),
                projeto.getResumo(),
                contexto.status(mundosLivres()),
                passos,
                contexto.checklist(),
                contexto.pronto());
    }

    /**
     * Marca um passo como concluído — ordem guiada e idempotente (doc 05,
     * seção 4.5): repetir o passo já concluído responde 200 sem duplicar.
     */
    @Transactional
    public ProjetoDto.Progresso marcarPasso(String codigoProjeto, int ordem) {
        Projeto projeto = exigirProjeto(codigoProjeto);
        if (!temPassoDeOrdem(projeto, ordem)) {
            throw new ProjetoNaoEncontradoException(
                    "O passo " + ordem + " do projeto " + codigoProjeto + " nao existe.");
        }
        exigirMundoLiberado(projeto);

        Contexto contexto = contextoDe(projeto);
        if (!contexto.concluidas.contains(ordem)) {
            if (ordem > 1 && !contexto.concluidas.contains(ordem - 1)) {
                throw new ProjetoPassoForaDeOrdemException(
                        "Conclua o passo " + (ordem - 1) + " antes do passo " + ordem + ".");
            }
            salvarOrdem(projeto, ordem);
        }
        return progressoDe(contextoDe(projeto));
    }

    /**
     * Responde o checklist do recrutador ("roda? tem teste? README
     * explica?"). Corpo inválido é 422 pelo serviço (padrão do tutor);
     * mundo bloqueado é 409.
     */
    @Transactional
    public ProjetoDto.Progresso responderChecklist(String codigoProjeto, ChecklistProjetoRequest request) {
        if (request == null || request.roda() == null || request.temTestes() == null
                || request.readmeExplica() == null) {
            throw new RespostaInvalidaException(
                    "O checklist precisa das tres perguntas: roda, temTestes e readmeExplica.");
        }
        Projeto projeto = exigirProjeto(codigoProjeto);
        exigirMundoLiberado(projeto);

        ProjetoProgresso linha = garantirProgresso(projeto);
        linha.setRoda(request.roda());
        linha.setTemTestes(request.temTestes());
        linha.setReadmeExplica(request.readmeExplica());
        linha.setAtualizadoEm(OffsetDateTime.now());
        projetoProgressoRepository.save(linha);
        return progressoDe(contextoDe(projeto));
    }

    /** Tudo o que o serviço precisa de um projeto + o progresso do usuário. */
    private record Contexto(Projeto projeto, Set<Integer> concluidas, int total,
                            boolean roda, boolean temTestes, boolean readmeExplica) {

        boolean concluido() {
            return total > 0 && concluidas.size() >= total;
        }

        boolean pronto() {
            return concluido() && roda && temTestes && readmeExplica;
        }

        StatusProjeto status(Set<String> mundosLivres) {
            if (!mundosLivres.contains(projeto.getNivel().getCodigo())) {
                return StatusProjeto.BLOQUEADO;
            }
            if (concluido()) {
                return StatusProjeto.CONCLUIDO;
            }
            return concluidas.isEmpty() ? StatusProjeto.DISPONIVEL : StatusProjeto.EM_ANDAMENTO;
        }

        ProjetoDto.Checklist checklist() {
            return new ProjetoDto.Checklist(roda, temTestes, readmeExplica);
        }
    }

    private Contexto contextoDe(Projeto projeto) {
        Optional<ProjetoProgresso> progresso = projetoProgressoRepository
                .findByUsuarioIdAndProjetoCodigo(usuarioAtual.id(), projeto.getCodigo());
        return new Contexto(
                projeto,
                progresso.map(p -> ordensDaJson(p.getPassos())).orElseGet(Set::of),
                passosDe(projeto).size(),
                progresso.map(ProjetoProgresso::isRoda).orElse(false),
                progresso.map(ProjetoProgresso::isTemTestes).orElse(false),
                progresso.map(ProjetoProgresso::isReadmeExplica).orElse(false));
    }

    private ProjetoDto.Progresso progressoDe(Contexto contexto) {
        return new ProjetoDto.Progresso(
                contexto.projeto().getCodigo(),
                contexto.status(mundosLivres()),
                contexto.total,
                contexto.concluidas.size(),
                contexto.concluido(),
                contexto.checklist(),
                contexto.pronto());
    }

    /**
     * Mundos disponíveis: o primeiro sempre; os demais exigem o BOSS do
     * mundo anterior CONCLUÍDO (mesma regra do primeiro módulo de nível —
     * doc 03, seção 6.1).
     */
    private Set<String> mundosLivres() {
        List<Nivel> niveis = new ArrayList<>(nivelRepository.findAll());
        niveis.sort(Comparator.comparingInt(Nivel::getOrdem));

        Map<String, String> bossPorMundo = new HashMap<>();
        for (Modulo modulo : moduloRepository.findAll()) {
            if (modulo.getTipo() == TipoModulo.BOSS) {
                bossPorMundo.put(modulo.getNivel().getCodigo(), modulo.getCodigo());
            }
        }

        Set<String> modulosConcluidos = new HashSet<>();
        for (ProgressoModulo progresso
                : progressoModuloRepository.findByUsuarioId(usuarioAtual.id())) {
            if (progresso.getConcluidoEm() != null) {
                modulosConcluidos.add(progresso.getModuloCodigo());
            }
        }

        Set<String> livres = new HashSet<>();
        String anterior = null;
        for (Nivel nivel : niveis) {
            if (anterior == null || modulosConcluidos.contains(bossPorMundo.get(anterior))) {
                livres.add(nivel.getCodigo());
            }
            anterior = nivel.getCodigo();
        }
        return livres;
    }

    private List<Projeto> ativosOrdenados() {
        List<Projeto> projetos = new ArrayList<>(projetoRepository.findAll());
        projetos.removeIf(projeto -> !projeto.isAtivo());
        projetos.sort(Comparator.comparingInt((Projeto p) -> p.getNivel().getOrdem())
                .thenComparingInt(Projeto::getOrdem));
        return projetos;
    }

    private Projeto exigirProjeto(String codigoProjeto) {
        return projetoRepository.findById(codigoProjeto == null ? "" : codigoProjeto.trim())
                .filter(Projeto::isAtivo)
                .orElseThrow(() -> new ProjetoNaoEncontradoException(
                        "Projeto '" + codigoProjeto + "' nao encontrado."));
    }

    private void exigirMundoLiberado(Projeto projeto) {
        if (!mundosLivres().contains(projeto.getNivel().getCodigo())) {
            throw new ProjetoMundoBloqueadoException(
                    "O mundo " + projeto.getNivel().getCodigo() + " ainda nao esta liberado na trilha. "
                            + "Conclua o mundo anterior para comecar o projeto.");
        }
    }

    private boolean temPassoDeOrdem(Projeto projeto, int ordem) {
        for (JsonNode passo : passosDe(projeto)) {
            if (passo.path("ordem").asInt() == ordem) {
                return true;
            }
        }
        return false;
    }

    private void salvarOrdem(Projeto projeto, int ordem) {
        ProjetoProgresso linha = garantirProgresso(projeto);
        Set<Integer> ordens = ordensDaJson(linha.getPassos());
        ordens.add(ordem);
        linha.setPassos(jsonDeOrdens(ordens));
        linha.setAtualizadoEm(OffsetDateTime.now());
        projetoProgressoRepository.save(linha);
    }

    private ProjetoProgresso garantirProgresso(Projeto projeto) {
        return projetoProgressoRepository
                .findByUsuarioIdAndProjetoCodigo(usuarioAtual.id(), projeto.getCodigo())
                .orElseGet(() -> {
                    ProjetoProgresso novo = new ProjetoProgresso();
                    novo.setUsuarioId(usuarioAtual.id());
                    novo.setProjetoCodigo(projeto.getCodigo());
                    novo.setPassos("[]");
                    novo.setRoda(false);
                    novo.setTemTestes(false);
                    novo.setReadmeExplica(false);
                    novo.setAtualizadoEm(OffsetDateTime.now());
                    return novo;
                });
    }

    private JsonNode passosDe(Projeto projeto) {
        JsonNode array = lerJson(projeto.getPassos(), "passos do projeto " + projeto.getCodigo());
        if (!array.isArray()) {
            throw new IllegalStateException(
                    "Passos do projeto " + projeto.getCodigo() + " nao sao uma lista");
        }
        return array;
    }

    private JsonNode lerJson(String json, String rotulo) {
        try {
            return mapper.readTree(json);
        } catch (tools.jackson.core.JacksonException e) {
            throw new IllegalStateException("JSON invalido: " + rotulo, e);
        }
    }

    private Set<Integer> ordensDaJson(String json) {
        Set<Integer> ordens = new HashSet<>();
        for (JsonNode no : lerJson(json, "progresso de projeto")) {
            ordens.add(no.asInt());
        }
        return ordens;
    }

    private static String jsonDeOrdens(Set<Integer> ordens) {
        List<Integer> ordenadas = new ArrayList<>(ordens);
        ordenadas.sort(Comparator.naturalOrder());
        StringJoiner partes = new StringJoiner(",", "[", "]");
        for (Integer ordem : ordenadas) {
            partes.add(String.valueOf(ordem));
        }
        return partes.toString();
    }

    private static String texto(JsonNode no, String campo) {
        JsonNode valor = no.path(campo);
        return valor.isMissingNode() || valor.isNull() ? null : valor.asString(null);
    }
}
