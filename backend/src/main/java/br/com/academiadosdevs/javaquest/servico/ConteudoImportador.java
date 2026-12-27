package br.com.academiadosdevs.javaquest.servico;

import br.com.academiadosdevs.javaquest.dominio.Cartao;
import br.com.academiadosdevs.javaquest.dominio.Exercicio;
import br.com.academiadosdevs.javaquest.dominio.Modulo;
import br.com.academiadosdevs.javaquest.dominio.Nivel;
import br.com.academiadosdevs.javaquest.dominio.TipoExercicio;
import br.com.academiadosdevs.javaquest.dominio.TipoModulo;
import br.com.academiadosdevs.javaquest.repositorio.CartaoRepository;
import br.com.academiadosdevs.javaquest.repositorio.ExercicioRepository;
import br.com.academiadosdevs.javaquest.repositorio.ModuloRepository;
import br.com.academiadosdevs.javaquest.repositorio.NivelRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * Importa o conteúdo de {@code conteudo/} para o banco na subida do app
 * (quando {@code app.conteudo.importar=true}).
 *
 * <p>Lê {@code catalogo.json} (níveis e módulos) e todos os arquivos JSON
 * de exercícios, em pastas. Faz upsert por {@code codigo}. O conteúdo
 * é dividido em {@code publico} e {@code gabarito} pelo
 * {@link SeparadorDeGabarito}. Arquivos de módulo podem trazer também
 * {@code cartoes} (flashcards de teoria, doc 03 seção 9) e
 * {@code contextoMercado} (doc 03 seção 9.3).</p>
 *
 * <p>Executar de novo não duplica nada: é idempotente.</p>
 */
@Component
@ConditionalOnProperty(prefix = "app.conteudo", name = "importar", havingValue = "true")
public class ConteudoImportador implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(ConteudoImportador.class);
    private static final String ARQUIVO_CATALOGO = "catalogo.json";
    private static final String PASTA_EXEMPLOS = "exemplos";

    private final NivelRepository nivelRepository;
    private final ModuloRepository moduloRepository;
    private final ExercicioRepository exercicioRepository;
    private final CartaoRepository cartaoRepository;
    private final ObjectMapper mapper = new ObjectMapper();

    private final Path raiz;
    private final boolean incluirExemplos;

    public ConteudoImportador(NivelRepository nivelRepository,
                              ModuloRepository moduloRepository,
                              ExercicioRepository exercicioRepository,
                              CartaoRepository cartaoRepository,
                              @Value("${app.conteudo.pasta:../conteudo}") String pasta,
                              @Value("${app.conteudo.incluir-exemplos:false}") boolean incluirExemplos) {
        this.nivelRepository = nivelRepository;
        this.moduloRepository = moduloRepository;
        this.exercicioRepository = exercicioRepository;
        this.cartaoRepository = cartaoRepository;
        this.raiz = Path.of(pasta).toAbsolutePath().normalize();
        this.incluirExemplos = incluirExemplos;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!Files.isDirectory(raiz)) {
            throw new IllegalStateException(
                    "Pasta de conteudo nao encontrada: " + raiz.toAbsolutePath()
                            + " (configure app.conteudo.pasta)");
        }

        int niveis = importarCatalogo();
        List<String> arquivos = localizarArquivosDeExercicios();
        int exercicios = 0;
        int cartoes = 0;
        for (String arquivo : arquivos) {
            Importacao imp = importarArquivo(Path.of(arquivo));
            exercicios += imp.exercicios();
            cartoes += imp.cartoes();
        }

        log.info("Conteudo importado de {} | niveis: {} | arquivos: {} | exercicios: {} | cartoes: {}",
                raiz, niveis, arquivos.size(), exercicios, cartoes);
    }

    private int importarCatalogo() {
        Path arquivo = raiz.resolve(ARQUIVO_CATALOGO);
        if (!Files.isRegularFile(arquivo)) {
            throw new IllegalStateException("Catalogo nao encontrado: " + arquivo);
        }

        JsonNode doc = ler(arquivo);
        int niveis = 0;
        for (JsonNode nivelJson : doc.path("niveis")) {
            String codigoNivel = obrigatorio(nivelJson, "codigo", arquivo);
            Nivel nivel = nivelRepository.findById(codigoNivel).orElseGet(Nivel::new);
            nivel.setCodigo(codigoNivel);
            nivel.setOrdem(nivelJson.path("ordem").asInt());
            nivel.setTitulo(obrigatorio(nivelJson, "titulo", arquivo));
            nivel.setSubtitulo(nivelJson.path("subtitulo").asString(null));
            nivel.setCor(obrigatorio(nivelJson, "cor", arquivo));
            nivel.setFaixa(nivelJson.path("faixa").asString(null));
            nivelRepository.save(nivel);
            niveis++;

            for (JsonNode moduloJson : nivelJson.path("modulos")) {
                String codigoModulo = obrigatorio(moduloJson, "codigo", arquivo);
                Modulo modulo = moduloRepository.findById(codigoModulo).orElseGet(Modulo::new);
                modulo.setCodigo(codigoModulo);
                modulo.setNivel(nivel);
                modulo.setOrdem(moduloJson.path("ordem").asInt());
                modulo.setTipo(TipoModulo.valueOf(obrigatorio(moduloJson, "tipo", arquivo)));
                modulo.setTitulo(obrigatorio(moduloJson, "titulo", arquivo));
                modulo.setDescricao(moduloJson.path("descricao").asString(null));
                moduloRepository.save(modulo);
            }
        }
        return niveis;
    }

    private List<String> localizarArquivosDeExercicios() {
        List<String> encontrados = new ArrayList<>();
        try (Stream<Path> fluxo = Files.walk(raiz)) {
            fluxo.filter(Files::isRegularFile)
                    .filter(caminho -> caminho.getFileName().toString().endsWith(".json"))
                    .filter(caminho -> !caminho.getFileName().toString().equals(ARQUIVO_CATALOGO))
                    .filter(caminho -> incluirExemplos || !contemPastaDeExemplos(caminho))
                    .map(Path::toString)
                    .sorted()
                    .forEach(encontrados::add);
        } catch (IOException e) {
            throw new UncheckedIOException("Falha ao listar os arquivos de conteudo em " + raiz, e);
        }
        return encontrados;
    }

    private boolean contemPastaDeExemplos(Path caminho) {
        for (Path parte : raiz.relativize(caminho)) {
            if (PASTA_EXEMPLOS.equals(parte.toString())) {
                return true;
            }
        }
        return false;
    }

    /** Contagem do que um arquivo de módulo trouxe na importação. */
    private record Importacao(int exercicios, int cartoes) {
    }

    private Importacao importarArquivo(Path arquivo) {
        JsonNode doc = ler(arquivo);
        String codigoModulo = obrigatorio(doc, "modulo", arquivo);
        Modulo modulo = moduloRepository.findById(codigoModulo)
                .orElseThrow(() -> new IllegalStateException(
                        "Modulo '" + codigoModulo + "' nao existe no catalogo (arquivo " + arquivo + ")"));

        String contextoMercado = doc.path("contextoMercado").asString(null);
        if (contextoMercado != null && !contextoMercado.isBlank()) {
            modulo.setContextoMercado(contextoMercado);
            moduloRepository.save(modulo);
        }

        int ordem = 0;
        int importados = 0;
        for (JsonNode exercicioJson : doc.path("exercicios")) {
            ordem++;
            String codigo = obrigatorio(exercicioJson, "codigo", arquivo);
            Exercicio exercicio = exercicioRepository.findById(codigo).orElseGet(Exercicio::new);
            SeparadorDeGabarito.Separacao separacao = SeparadorDeGabarito.separar(exercicioJson);

            exercicio.setCodigo(codigo);
            exercicio.setModulo(modulo);
            exercicio.setOrdem(ordem);
            exercicio.setTipo(TipoExercicio.valueOf(obrigatorio(exercicioJson, "tipo", arquivo)));
            exercicio.setDificuldade((short) exercicioJson.path("dificuldade").asInt());
            exercicio.setBoss(exercicioJson.path("boss").asBoolean(false));
            exercicio.setPublico(separacao.publico());
            exercicio.setGabarito(separacao.gabarito());
            exercicio.setAtivo(true);
            exercicioRepository.save(exercicio);
            importados++;
        }

        int cartoes = importarCartoes(doc.path("cartoes"), modulo, arquivo);
        return new Importacao(importados, cartoes);
    }

    private int importarCartoes(JsonNode cartoesJson, Modulo modulo, Path arquivo) {
        if (!cartoesJson.isArray()) {
            return 0;
        }
        int ordem = 0;
        int cartoes = 0;
        for (JsonNode cartaoJson : cartoesJson) {
            ordem++;
            String codigo = obrigatorio(cartaoJson, "codigo", arquivo);
            Cartao cartao = cartaoRepository.findById(codigo).orElseGet(Cartao::new);
            SeparadorDeGabarito.Separacao separacao = SeparadorDeGabarito.separarCartao(cartaoJson);

            cartao.setCodigo(codigo);
            cartao.setModulo(modulo);
            cartao.setOrdem(ordem);
            cartao.setPublico(separacao.publico());
            cartao.setGabarito(separacao.gabarito());
            cartao.setAtivo(true);
            cartaoRepository.save(cartao);
            cartoes++;
        }
        return cartoes;
    }

    private JsonNode ler(Path arquivo) {
        try {
            return mapper.readTree(Files.readString(arquivo, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new UncheckedIOException("Falha ao ler " + arquivo, e);
        }
    }

    private String obrigatorio(JsonNode no, String campo, Path arquivo) {
        String valor = no.path(campo).asString(null);
        if (valor == null || valor.isBlank()) {
            throw new IllegalStateException(
                    "Campo obrigatorio '" + campo + "' ausente em " + arquivo);
        }
        return valor;
    }
}
