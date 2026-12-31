package br.com.academiadosdevs.javaquest.servico;

import br.com.academiadosdevs.javaquest.dominio.Cartao;
import br.com.academiadosdevs.javaquest.dominio.Exercicio;
import br.com.academiadosdevs.javaquest.dominio.Modulo;
import br.com.academiadosdevs.javaquest.dominio.Projeto;
import br.com.academiadosdevs.javaquest.repositorio.CartaoRepository;
import br.com.academiadosdevs.javaquest.repositorio.ExercicioRepository;
import br.com.academiadosdevs.javaquest.repositorio.ModuloRepository;
import br.com.academiadosdevs.javaquest.repositorio.ProjetoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Testa o importador contra o banco de verdade, com os exemplos ligados.
 * O app roda o importador na subida; aqui a gente chama de novo para provar
 * que é idempotente.
 */
@SpringBootTest
class ConteudoImportadorTest {

    @DynamicPropertySource
    static void ligarExemplos(DynamicPropertyRegistry registro) {
        registro.add("app.conteudo.incluir-exemplos", () -> "true");
    }

    @Autowired
    private ConteudoImportador importador;

    @Autowired
    private ExercicioRepository exercicioRepository;

    @Autowired
    private CartaoRepository cartaoRepository;

    @Autowired
    private ModuloRepository moduloRepository;

    @Autowired
    private ProjetoRepository projetoRepository;

    @Test
    void importarDuasVezesSeguidasNaoDuplicaNada() {
        importador.run(null);
        long primeiraVez = exercicioRepository.count();

        importador.run(null);
        long segundaVez = exercicioRepository.count();

        assertEquals(9, primeiraVez, "os exemplos devem gerar 9 exercicios");
        assertEquals(primeiraVez, segundaVez, "reimportar nao pode duplicar");
    }

    @Test
    void todoPublicoEstaLivreDosCamposDeGabarito() {
        var exercicios = exercicioRepository.findAll();
        assertEquals(9, exercicios.size());

        for (Exercicio exercicio : exercicios) {
            String publico = exercicio.getPublico();
            String gabarito = exercicio.getGabarito();

            for (String proibido : SeparadorDeGabarito.CAMPOS_PROIBIDOS_NO_PUBLICO) {
                assertFalse(publico.contains("\"" + proibido + "\""),
                        exercicio.getCodigo() + " vazou '" + proibido + "' no publico");
            }
            assertTrue(gabarito.contains("\"explicacao\""),
                    exercicio.getCodigo() + " sem explicacao no gabarito");
            assertTrue(gabarito.contains("\"dicas\""),
                    exercicio.getCodigo() + " sem dicas no gabarito");
        }
    }

    @Test
    void todoExercicioTemTipoDificuldadeEPublicoValido() {
        for (Exercicio exercicio : exercicioRepository.findAll()) {
            assertTrue(exercicio.getTipo() != null, exercicio.getCodigo() + " sem tipo");
            assertTrue(exercicio.getDificuldade() >= 1 && exercicio.getDificuldade() <= 5,
                    exercicio.getCodigo() + " com dificuldade fora de 1..5");
            assertTrue(exercicio.getPublico().contains("\"enunciado\""),
                    exercicio.getCodigo() + " sem enunciado no publico");
            assertTrue(exercicio.isAtivo(), exercicio.getCodigo() + " inativo");
        }
    }

    @Test
    void cartoesVemDoExemploComPublicoEGabaritoDivididos() {
        importador.run(null);
        assertEquals(2, cartaoRepository.count(), "o exemplo N1-M01 da fixture deve trazer 2 cartoes");

        Cartao cartao = cartaoRepository.findById("N1-M01-C01").orElseThrow();
        assertEquals(1, cartao.getOrdem(), "ordem deve seguir a posição no arquivo");
        assertTrue(cartao.isAtivo());
        assertTrue(cartao.getPublico().contains("\"pergunta\""), "sem pergunta no publico");
        assertTrue(cartao.getPublico().contains("\"conceitos\""), "sem conceitos no publico");
        assertFalse(cartao.getPublico().contains("\"resposta\""), "resposta vazou para o publico");
        assertTrue(cartao.getGabarito().contains("\"resposta\""), "sem resposta no gabarito");

        importador.run(null);
        assertEquals(2, cartaoRepository.count(), "reimportar nao pode duplicar cartoes");
    }

    @Test
    void contextoMercadoVemDoArquivoDoModulo() {
        importador.run(null);
        Modulo modulo = moduloRepository.findById("N1-M01").orElseThrow();
        assertNotNull(modulo.getContextoMercado(), "N1-M01 da fixture deve ter contextoMercado");
        assertTrue(modulo.getContextoMercado().contains("entrevista"),
                "contextoMercado inesperado: " + modulo.getContextoMercado());
    }

    @Test
    @Transactional
    void projetosVemDaPastaDeProjetos() {
        importador.run(null);
        assertEquals(1, projetoRepository.count(), "a fixture deve trazer 1 projeto");

        Projeto projeto = projetoRepository.findById("PRJ-N1-01").orElseThrow();
        assertEquals("N1", projeto.getNivel().getCodigo(), "projeto deve cair no mundo do JSON");
        assertEquals(1, projeto.getOrdem(), "ordem deriva do sufixo do codigo");
        assertTrue(projeto.getPassos().contains("\"criterio\""), "sem criterio nos passos");
        assertTrue(projeto.isAtivo());

        importador.run(null);
        assertEquals(1, projetoRepository.count(), "reimportar nao pode duplicar projetos");
    }
}
