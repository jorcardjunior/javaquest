package br.com.academiadosdevs.javaquest.regras;

import br.com.academiadosdevs.javaquest.dominio.TipoExercicio;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Banco curado de perguntas socráticas por tipo de exercício (doc 03 §10 —
 * EVOLUCAO-3 E3-8): é o "Travei" do modo offline. As perguntas nunca trazem
 * campo de gabarito — só convidam o aluno a pensar (espírito do R9). A escolha
 * é determinística pelo código do exercício: mesmo exercício, mesmas perguntas.
 */
public final class PerguntasSocraticas {

    private static final Map<TipoExercicio, List<String>> BANCO =
            new EnumMap<>(TipoExercicio.class);

    static {
        BANCO.put(TipoExercicio.MULTIPLA_ESCOLHA, List.of(
                "O que o enunciado pede exatamente?",
                "O que cada alternativa afirma?",
                "Consegue explicar por que as outras alternativas nao servem?",
                "Que parte do enunciado sustenta a sua escolha?"));
        BANCO.put(TipoExercicio.VERDADEIRO_FALSO, List.of(
                "A afirmacao diz exatamente o que o codigo faz?",
                "Voce consegue um contraexemplo para essa afirmacao?",
                "Que palavra da afirmacao muda tudo (sempre, apenas, nunca...)?"));
        BANCO.put(TipoExercicio.SAIDA_DO_CODIGO, List.of(
                "Antes de executar: o que a primeira linha imprime?",
                "Qual e o valor de cada variavel depois de cada passo?",
                "Qual e a saida completa do programa, passo a passo?"));
        BANCO.put(TipoExercicio.LACUNA, List.of(
                "Que tipo de coisa falta na lacuna: um valor, uma palavra-chave ou um trecho?",
                "O que o codigo em volta diz sobre o que caberia la?"));
        BANCO.put(TipoExercicio.ACHE_O_BUG, List.of(
                "Qual e o comportamento esperado? E o que o codigo faz de fato?",
                "Qual linha quebra o contrato do enunciado?"));
        BANCO.put(TipoExercicio.ORDENAR_LINHAS, List.of(
                "Qual e o primeiro passo do algoritmo? E o que vem depois?",
                "O que marca o inicio e o fim da ordem correta?"));
        BANCO.put(TipoExercicio.CODIGO, List.of(
                "Como voce decomporia o problema em etapas?",
                "O que cada caso visivel pede de entrada e de saida?",
                "Qual teste voce faria primeiro?"));
        BANCO.put(TipoExercicio.DIAGNOSTICO, List.of(
                "Qual linha da pilha de execucao e do seu codigo?",
                "Que tipo de excecao e e o que ela costuma significar?"));
        BANCO.put(TipoExercicio.CORRIJA, List.of(
                "Quais testes visiveis falham e por que?",
                "Que mudanca pequena faria o primeiro teste passar?"));
    }

    private PerguntasSocraticas() {
    }

    /**
     * Até 3 perguntas para o exercício: uma âncora nos conceitos públicos do
     * módulo (quando houver) + duas do banco do tipo, escolhidas de forma
     * determinística pelo código do exercício ({@code floorMod} do hash).
     */
    public static List<String> para(TipoExercicio tipo, List<String> conceitos,
                                    String codigoExercicio) {
        List<String> perguntas = new ArrayList<>();
        perguntas.add(ancoraDosConceitos(conceitos));
        List<String> doTipo = BANCO.get(tipo);
        if (doTipo == null) {
            doTipo = List.of("O que voce ja sabe sobre esse problema?",
                    "Qual e o primeiro passo que voce daria?");
        }
        int semente = Math.floorMod(
                codigoExercicio == null ? 0 : codigoExercicio.hashCode(), doTipo.size());
        perguntas.add(doTipo.get(semente));
        perguntas.add(doTipo.get((semente + 1) % doTipo.size()));
        return perguntas;
    }

    private static String ancoraDosConceitos(List<String> conceitos) {
        if (conceitos == null || conceitos.isEmpty()) {
            return "O que voce ja sabe sobre esse problema?";
        }
        List<String> ateTres = conceitos.size() > 3 ? conceitos.subList(0, 3) : conceitos;
        return "Qual conceito deste modulo pode ajudar aqui: "
                + String.join(", ", ateTres) + "?";
    }
}
