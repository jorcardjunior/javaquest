package br.com.academiadosdevs.javaquest.servico;

import br.com.academiadosdevs.javaquest.dominio.Exercicio;
import br.com.academiadosdevs.javaquest.repositorio.ExercicioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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
}
