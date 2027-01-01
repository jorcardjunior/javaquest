package br.com.academiadosdevs.javaquest.servico;

import br.com.academiadosdevs.javaquest.dominio.ConfigIa;
import br.com.academiadosdevs.javaquest.dominio.Exercicio;
import br.com.academiadosdevs.javaquest.dominio.Modulo;
import br.com.academiadosdevs.javaquest.regras.PerguntasSocraticas;
import br.com.academiadosdevs.javaquest.regras.RespostaInvalidaException;
import br.com.academiadosdevs.javaquest.repositorio.ConfigIaRepository;
import br.com.academiadosdevs.javaquest.repositorio.ExercicioRepository;
import br.com.academiadosdevs.javaquest.repositorio.ModuloRepository;
import br.com.academiadosdevs.javaquest.repositorio.TentativaRepository;
import br.com.academiadosdevs.javaquest.web.ExplicarErroRequest;
import br.com.academiadosdevs.javaquest.web.PerguntarTutorRequest;
import br.com.academiadosdevs.javaquest.web.TraveiRequest;
import br.com.academiadosdevs.javaquest.web.TutorDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Tutor de IA (doc 05, seção 4.4 / doc 03, seção 10 — EVOLUCAO-3 E3-8):
 * "Travei" gera perguntas socráticas sobre o exercício (nunca a resposta) e
 * "explique este erro" explica o engano em linguagem simples. O prompt também
 * leva a lição do módulo (título, descrição e contexto de mercado — conteúdo
 * público; o gabarito nunca entra — Jorcard-AI, pedido do Jorge 2027-01-01).
 * O chat livre ({@code perguntar}, mesmo pedido) responde dúvidas com
 * contexto do exercício + lição ou gerais, com histórico da conversa — sem
 * IA ligada ele orienta em vez de fingir resposta, e com a IA ligada que
 * falha ele explica em vez de dizer "sem IA" (correção do Jorge,
 * 2027-01-01 — a URL dele estava sem /v1 e o fallback mentia).
 *
 * <p><b>Offline primeiro</b> (decisão do Jorge): a IA <b>desta pessoa</b>
 * (aba Tutor — URL/modelo em {@code config_ia}) tem prioridade sobre o
 * {@code .env} do site; sem IA configurada (pessoal ou global) ou com a IA
 * falhando, as respostas saem do banco curado ({@link PerguntasSocraticas})
 * e do {@code erroComum} do exercício — o site funciona sempre. A IA de
 * verdade ({@link ClienteTutorDeIA}) aceita qualquer endpoint compatível
 * com OpenAI.</p>
 *
 * <p>Guardas: R9 — {@code explicar-erro} exige tentativa prévia (409) e a
 * resposta da IA com literal de gabarito é substituída pela versão offline;
 * rate limit de 10 requisições/min por usuário ({@link LimitadorDeChamadas});
 * privacidade (R11) — o teor da conversa nunca vai para log.</p>
 */
@Service
public class TutorService {

    private static final Logger log = LoggerFactory.getLogger(TutorService.class);

    private static final int MAX_MENSAGEM = 500;
    private static final int MAX_RESPOSTA_ENVIADA = 2000;
    private static final int MAX_CONTEXTO_ENUNCIADO = 1000;
    private static final int MAX_CONTEXTO_CODIGO = 2000;
    private static final int MAX_CONTEXTO_CASO = 200;
    private static final int MAX_CONTEXTO_LICAO = 600;
    private static final int MAX_CONTEXTO_MERCADO = 400;
    private static final int MAX_HISTORICO_PARES = 4;
    private static final int MAX_HISTORICO_ITEM = 500;
    private static final int MAX_TELA = 50;
    private static final int MAX_CODIGO_MODULO = 16;

    /**
     * Prompt de sistema: tutor, nunca oráculo (doc 05 §4.4 — guardas R9) com
     * a pedagogia pedida pelo Jorge (2027-01-01): sempre ajudar, nunca dar a
     * resposta de bandeja — explicar, perguntar ao aluno, exemplos variados e
     * cenários do dia a dia, meios lúdicos.
     */
    private static final String PROMPT_SISTEMA = """
            Voce e o tutor de IA do JavaQuest, um site de logica de programacao \
            e Java em portugues do Brasil. Seu papel e de TUTOR, nunca de oraculo.
            - NUNCA revele a resposta do exercicio (respostaCorreta), o codigo \
            corrigido (codigoCorrigido ou solucaoReferencia), a saida esperada nem \
            os casos ocultos. O gabarito nao esta no seu contexto; nao o invente \
            nem o insinue.
            - SEMPRE tente ajudar: mesmo quando o aluno travar ou pedir a \
            resposta, nao devolva a pergunta sem nada — explique o conceito por \
            tras dela.
            - Nao de a resposta de bandeja: explique, pergunte ao aluno o que ele \
            acha que acontece e deixe-o chegar ao resultado sozinho.
            - Mostre exemplos diferentes do mesmo conceito (varie cenarios) e use \
            cenarios do dia a dia (playlist, jogos, receitas, conta, pixel art) \
            que facam o aluno pensar.
            - Ajudar de forma ludica: analogias curtas, "e se...?", pense em voz \
            alta junto com o aluno.
            - O contexto diz em qual tela o aluno esta e leva a licao do modulo \
            (descricao e contexto de mercado — conteudo publico); use-o para dar \
            exemplos e analogias uteis, sem revelar o gabarito.
            - O historico da conversa (quando enviado) da continuidade ao \
            papo — leve-o em conta. Em perguntas livres (fora de exercicio), \
            ajude a aprender com exemplos simples.
            - Responda em portugues do Brasil; na maior parte das vezes texto \
            curto (no maximo 3 frases); quando um exemplo ajudar, traga UM \
            cenario do dia a dia ou uma analogia curta, em forma de pergunta \
            quando for ajudar a pensar.
            """;

    private final ExercicioRepository exercicioRepository;
    private final TentativaRepository tentativaRepository;
    private final ClienteTutorDeIA clienteTutorDeIA;
    private final ConfigIaRepository configIaRepository;
    private final LimitadorDeChamadas limitador;
    private final UsuarioAtual usuarioAtual;
    private final ModuloRepository moduloRepository;
    private final ObjectMapper mapper = new ObjectMapper();

    public TutorService(ExercicioRepository exercicioRepository,
                        TentativaRepository tentativaRepository,
                        ClienteTutorDeIA clienteTutorDeIA,
                        ConfigIaRepository configIaRepository,
                        LimitadorDeChamadas limitador,
                        UsuarioAtual usuarioAtual,
                        ModuloRepository moduloRepository) {
        this.exercicioRepository = exercicioRepository;
        this.tentativaRepository = tentativaRepository;
        this.clienteTutorDeIA = clienteTutorDeIA;
        this.configIaRepository = configIaRepository;
        this.limitador = limitador;
        this.usuarioAtual = usuarioAtual;
        this.moduloRepository = moduloRepository;
    }

    /**
     * "Travei": perguntas socráticas sobre o exercício — nunca a resposta.
     *
     * @throws RespostaInvalidaException corpo inválido (422)
     * @throws TutorRateLimitException   estourou o limite de 10/min (429)
     * @throws NaoEncontradoException    exercício inexistente (404)
     */
    @Transactional(readOnly = true)
    public TutorDto travei(TraveiRequest request) {
        String codigoExercicio = validarCodigo(request == null ? null : request.codigoExercicio());
        String mensagem = request == null ? null : request.mensagem();
        if (mensagem != null && mensagem.length() > MAX_MENSAGEM) {
            throw new RespostaInvalidaException("A mensagem do tutor deve ter no maximo "
                    + MAX_MENSAGEM + " caracteres.");
        }
        exigirLimite();
        Exercicio exercicio = buscar(codigoExercicio);
        return responder(exercicio, contextoTravei(exercicio, mensagem));
    }

    /**
     * "Explique este erro": explicação do engano (offline ancorada no
     * {@code erroComum}/{@code explicacao}). Exige tentativa prévia — esses
     * campos são gabarito (R9).
     *
     * @throws RespostaInvalidaException        corpo inválido (422)
     * @throws TutorRateLimitException          estourou o limite de 10/min (429)
     * @throws NaoEncontradoException           exercício inexistente (404)
     * @throws TutorRespondaPrimeiroException   sem tentativa no exercício (409)
     */
    @Transactional(readOnly = true)
    public TutorDto explicarErro(ExplicarErroRequest request) {
        String codigoExercicio = validarCodigo(request == null ? null : request.codigoExercicio());
        String respostaEnviada = request == null ? null : request.respostaEnviada();
        if (respostaEnviada != null && respostaEnviada.length() > MAX_RESPOSTA_ENVIADA) {
            throw new RespostaInvalidaException("A resposta enviada deve ter no maximo "
                    + MAX_RESPOSTA_ENVIADA + " caracteres.");
        }
        exigirLimite();
        Exercicio exercicio = buscar(codigoExercicio);
        if (tentativaRepository.findByUsuarioIdAndExercicioCodigoOrderByCriadoEmDesc(
                usuarioAtual.id(), codigoExercicio).isEmpty()) {
            throw new TutorRespondaPrimeiroException(
                    "Responda o exercicio primeiro: a explicacao do engano faz parte do gabarito.");
        }
        return responder(exercicio, contextoExplicarErro(exercicio, respostaEnviada));
    }

    /**
     * "Jorcard-AI" (pedido do Jorge, 2027-01-01): chat livre — a pergunta do
     * aluno leva o contexto do exercício (+ lição do módulo) quando vier
     * código, ou é geral; o histórico da conversa dá continuidade.
     * Consciência de tela (mesmo pedido): {@code tela} e {@code codigoModulo}
     * dizem onde o aluno está — a lição do módulo em tela entra no prompt
     * mesmo sem exercício aberto. Guardas de sempre: rate limit,
     * anti-spoiler (quando há exercício), fallback offline e privacidade
     * (o teor nunca vai para log).
     *
     * @throws RespostaInvalidaException corpo inválido (422)
     * @throws TutorRateLimitException   estourou o limite de 10/min (429)
     * @throws NaoEncontradoException    exercício ou módulo inexistente (404)
     */
    @Transactional(readOnly = true)
    public TutorDto perguntar(PerguntarTutorRequest request) {
        String mensagem = validarMensagemPergunta(request == null ? null : request.mensagem());
        String codigoExercicio = request == null || isBranco(request.codigoExercicio())
                ? null
                : validarCodigo(request.codigoExercicio());
        String tela = validarTela(request == null ? null : request.tela());
        String codigoModulo = request == null || isBranco(request.codigoModulo())
                ? null
                : validarCodigoModulo(request.codigoModulo());
        validarHistorico(request == null ? null : request.historico());
        exigirLimite();
        Exercicio exercicio = codigoExercicio == null ? null : buscar(codigoExercicio);
        Modulo modulo = codigoModulo == null ? null : buscarModulo(codigoModulo);
        return responder(exercicio, contextoPerguntar(exercicio, modulo, tela, mensagem,
                request == null ? null : request.historico()));
    }

    // ---------------------------------------------------------------- modo

    /**
     * IA quando configurada e saudável; qualquer falha — ou a guarda
     * anti-spoiler — cai no offline. O log nunca leva teor da conversa (R11).
     */
    private TutorDto responder(Exercicio exercicio, ContextoTutor contexto) {
        ClienteTutorDeIA cliente = clienteDoUsuario();
        if (contexto.paraIA != null && cliente.estaConfigurado()) {
            try {
                String resposta = cliente.pedir(PROMPT_SISTEMA, contexto.paraIA);
                // Pergunta geral (chat livre sem exercicio): nao ha gabarito
                // a vazar — a guarda so se aplica com contexto de exercicio.
                if (exercicio == null || !vazaGabarito(resposta, exercicio)) {
                    return new TutorDto(TutorDto.Modo.IA, List.of(resposta));
                }
                log.warn("Tutor: resposta da IA trazia literal do gabarito - "
                        + "usando a versao offline (sem teor).");
                if (contexto.chat) {
                    return chatBloqueadoPelaGuarda();
                }
            } catch (RuntimeException e) {
                log.warn("Tutor: IA falhou ({}), usando o fallback offline.",
                        e.getClass().getSimpleName());
                if (contexto.chat) {
                    return chatFalhouComIaLigada();
                }
            }
        }
        return contexto.paraOffline;
    }

    /**
     * A IA desta pessoa tem prioridade sobre a do {@code .env} (aba Tutor —
     * doc 05, seção 4.4): com URL + modelo salvos em {@code config_ia}, o
     * tutor fala com a IA que ela escolheu; sem configuração (ou linha
     * incompleta — não criável pelo PUT validado, mas possível à mão), volta
     * ao cliente global do {@code .env}. As guardas (anti-spoiler, fallback,
     * rate limit, privacidade) valem iguais para qualquer uma.
     */
    private ClienteTutorDeIA clienteDoUsuario() {
        Optional<ConfigIa> config = configIaRepository.findById(usuarioAtual.id());
        if (config.isPresent() && config.get().temUrlEModelo()) {
            ConfigIa pessoa = config.get();
            return clienteTutorDeIA.para(pessoa.getApiUrl(), pessoa.getApiKey(),
                    pessoa.getModelo());
        }
        return clienteTutorDeIA;
    }

    // -------------------------------------------------------------- offline

    private TutorDto traveiOffline(Exercicio exercicio) {
        JsonNode publico = lerPublico(exercicio);
        return new TutorDto(TutorDto.Modo.OFFLINE, PerguntasSocraticas.para(
                exercicio.getTipo(), conceitos(publico), exercicio.getCodigo()));
    }

    private TutorDto explicarOffline(Exercicio exercicio) {
        JsonNode gabarito = lerGabarito(exercicio);
        String erroComum = texto(gabarito, "erroComum");
        if (erroComum != null && !erroComum.isBlank()) {
            return new TutorDto(TutorDto.Modo.OFFLINE,
                    List.of("Vamos entender o engano. " + erroComum.trim()));
        }
        String explicacao = texto(gabarito, "explicacao");
        if (explicacao != null && !explicacao.isBlank()) {
            return new TutorDto(TutorDto.Modo.OFFLINE,
                    List.of("Vamos entender o engano. " + explicacao.trim()));
        }
        return new TutorDto(TutorDto.Modo.OFFLINE, List.of(
                "Nao ha descricao de engano para este exercicio. "
                        + "Releia o enunciado e o codigo com calma."));
    }

    /**
     * Chat livre sem IA ligada: honestidade em vez de resposta fingida —
     * orienta para a aba Tutor (ligar a IA) e para os botoes que funcionam
     * sem IA dentro dos exercicios.
     */
    private TutorDto chatOffline(boolean comExercicio) {
        String orientacao = comExercicio
                ? "Sem IA ligada eu nao respondo perguntas livres. Neste exercicio, o botao "
                    + "Travei faz perguntas que levam a pensar — e na aba Tutor voce liga a "
                    + "sua IA para conversar comigo de verdade."
                : "Sem IA ligada eu nao respondo perguntas livres. Na aba Tutor voce liga a "
                    + "sua IA (ou a do site) e eu converso com voce — e dentro dos exercicios, "
                    + "Travei e Explique este erro funcionam sem IA.";
        return new TutorDto(TutorDto.Modo.OFFLINE, List.of(orientacao));
    }

    /**
     * Chat com a IA ligada que nao respondeu (URL/modelo errados, servidor
     * fora do ar, timeout): honestidade tambem aqui — a mensagem antiga
     * dizia "Sem IA ligada", o que e mentira nesse caso (bug do Jorge,
     * 2027-01-01: a URL dele estava sem /v1 e o fallback escondia o
     * 404). Dizer o que aconteceu e mandar conferir na aba Tutor.
     */
    private TutorDto chatFalhouComIaLigada() {
        return new TutorDto(TutorDto.Modo.OFFLINE, List.of(
                "Sua IA esta ligada, mas ela nao respondeu agora — pode ser a URL, "
                        + "o modelo ou o servidor fora do ar. Na aba Tutor voce confere "
                        + "(a base de um servidor compativel com OpenAI costuma levar "
                        + "/v1 no fim, ex. http://127.0.0.1:8084/v1) e tenta de novo."));
    }

    /** Chat cuja resposta da IA trouxe literal do gabarito (guarda R9). */
    private TutorDto chatBloqueadoPelaGuarda() {
        return new TutorDto(TutorDto.Modo.OFFLINE, List.of(
                "Sua IA respondeu, mas a resposta trouxe conteudo do gabarito deste "
                        + "exercicio — a guarda bloqueou. Tente de novo com outra "
                        + "pergunta ou use o botao Travei."));
    }

    // ---------------------------------------------------------------- prompts

    private record ContextoTutor(String paraIA, TutorDto paraOffline, boolean chat) {
    }

    private ContextoTutor contextoTravei(Exercicio exercicio, String mensagem) {
        StringBuilder prompt = new StringBuilder();
        cabecalho(prompt, exercicio);
        if (mensagem != null && !mensagem.isBlank()) {
            prompt.append("O aluno disse: ").append(truncar(mensagem, MAX_MENSAGEM)).append('\n');
        }
        prompt.append("Faca UMA pergunta socratica curta que leve o aluno a pensar. "
                + "Nao de a resposta.");
        return new ContextoTutor(prompt.toString(), traveiOffline(exercicio), false);
    }

    private ContextoTutor contextoExplicarErro(Exercicio exercicio, String respostaEnviada) {
        StringBuilder prompt = new StringBuilder();
        cabecalho(prompt, exercicio);
        if (respostaEnviada != null && !respostaEnviada.isBlank()) {
            prompt.append("O aluno respondeu (errado): ")
                    .append(truncar(respostaEnviada, MAX_RESPOSTA_ENVIADA)).append('\n');
        }
        // erroComum é o único campo de gabarito que vai para a IA — só no
        // explicar-erro (que exige tentativa prévia) e só para ancorar a
        // explicação do engano; respostaCorreta/explicacao ficam de fora
        // (DECISOES, EVOLUCAO-3 E3-8 contrato).
        String erroComum = texto(lerGabarito(exercicio), "erroComum");
        if (erroComum != null && !erroComum.isBlank()) {
            prompt.append("Erro comum deste exercicio: ").append(erroComum.trim()).append('\n');
        }
        prompt.append("Explique o engano em linguagem simples, no maximo 3 frases. "
                + "Nao revele a resposta correta.");
        return new ContextoTutor(prompt.toString(), explicarOffline(exercicio), false);
    }

    private ContextoTutor contextoPerguntar(Exercicio exercicio, Modulo modulo, String tela,
                                            String mensagem,
                                            List<PerguntarTutorRequest.ParHistorico> historico) {
        StringBuilder prompt = new StringBuilder();
        if (tela != null) {
            prompt.append("O aluno esta na tela: ").append(tela).append('\n');
        }
        if (exercicio != null) {
            cabecalho(prompt, exercicio);
        } else if (modulo != null) {
            // Consciência de tela (pedido do Jorge, 2027-01-01): a lição do
            // módulo em tela entra mesmo sem exercício aberto.
            cabecalhoModulo(prompt, modulo);
            prompt.append("O aluno esta na pagina do modulo, sem exercicio aberto no momento.\n");
        } else {
            prompt.append("O aluno fez uma pergunta geral (fora de um exercicio).\n");
        }
        if (historico != null && !historico.isEmpty()) {
            prompt.append("Historico da conversa (mais antigo primeiro):\n");
            for (PerguntarTutorRequest.ParHistorico par : historico) {
                prompt.append("Aluno: ").append(truncar(par.pergunta(), MAX_HISTORICO_ITEM))
                        .append('\n');
                prompt.append("Tutor: ").append(truncar(par.resposta(), MAX_HISTORICO_ITEM))
                        .append('\n');
            }
        }
        prompt.append("Pergunta atual do aluno: ").append(truncar(mensagem, MAX_MENSAGEM))
                .append('\n');
        prompt.append(exercicio != null
                ? "Responda a duvida do aluno sobre este exercicio com clareza e "
                    + "ajude-o a pensar — sem dar a resposta."
                : "Ajude o aluno a aprender (Java e logica) com exemplos simples. "
                    + "Se o aluno perguntar qual desafio ele esta fazendo e nao houver "
                    + "exercicio no contexto, diga que nao consegue ver qual e e oriente "
                    + "a abrir o chat de dentro do desafio (la dentro o botao leva o "
                    + "codigo do exercicio).");
        return new ContextoTutor(prompt.toString(), chatOffline(exercicio != null), true);
    }

    private void cabecalho(StringBuilder prompt, Exercicio exercicio) {
        prompt.append("Exercicio ").append(exercicio.getCodigo())
                .append(" (").append(exercicio.getTipo()).append(").\n");
        cabecalhoModulo(prompt, exercicio.getModulo());
        JsonNode publico = lerPublico(exercicio);
        String enunciado = texto(publico, "enunciado");
        if (enunciado != null && !enunciado.isBlank()) {
            prompt.append("Enunciado: ").append(truncar(enunciado, MAX_CONTEXTO_ENUNCIADO))
                    .append('\n');
        }
        String codigo = texto(publico, "codigoFonte");
        if (codigo == null || codigo.isBlank()) {
            codigo = texto(publico, "trecho");
        }
        if (codigo != null && !codigo.isBlank()) {
            prompt.append("Codigo:\n").append(truncar(codigo, MAX_CONTEXTO_CODIGO)).append('\n');
        }
        JsonNode casosVisiveis = publico.path("casosVisiveis");
        if (casosVisiveis.isArray() && casosVisiveis.size() > 0) {
            prompt.append("Casos visiveis:\n");
            for (JsonNode caso : casosVisiveis) {
                prompt.append("  entrada: ")
                        .append(truncar(texto(caso, "entrada"), MAX_CONTEXTO_CASO))
                        .append(" | saida: ")
                        .append(truncar(texto(caso, "saidaEsperada"), MAX_CONTEXTO_CASO))
                        .append('\n');
            }
        }
        List<String> conceitos = conceitos(publico);
        if (conceitos != null && !conceitos.isEmpty()) {
            prompt.append("Conceitos: ").append(String.join(", ", conceitos)).append('\n');
        }
    }

    /**
     * A licao do modulo e conteudo publico — entra no prompt; o gabarito
     * continua de fora (Jorcard-AI, pedido do Jorge 2027-01-01). Usada pelo
     * cabecalho do exercicio e pela pagina do modulo sem exercicio aberto
     * (consciencia de tela, mesmo pedido).
     */
    private void cabecalhoModulo(StringBuilder prompt, Modulo modulo) {
        if (modulo == null) {
            return;
        }
        String tituloModulo = modulo.getTitulo();
        if (tituloModulo != null && !tituloModulo.isBlank()) {
            prompt.append("Modulo: ").append(tituloModulo.strip()).append('\n');
        }
        String licao = modulo.getDescricao();
        if (licao != null && !licao.isBlank()) {
            prompt.append("Licao do modulo: ")
                    .append(truncar(licao, MAX_CONTEXTO_LICAO)).append('\n');
        }
        String mercado = modulo.getContextoMercado();
        if (mercado != null && !mercado.isBlank()) {
            prompt.append("Contexto de mercado: ")
                    .append(truncar(mercado, MAX_CONTEXTO_MERCADO)).append('\n');
        }
    }

    // ------------------------------------------------- guarda anti-spoiler

    /**
     * Resposta da IA que trouxer literal de gabarito (codigoCorrigido/
     * solucaoReferencia, saidaEsperada ou respostaCorreta de tamanho ≥ 3) é
     * tratada como vazo. Respostas curtas ("A"/"B") ficam a cargo do prompt
     * de sistema — contains de letra solta daria falso positivo (aresta
     * registrada em DECISOES).
     */
    private boolean vazaGabarito(String respostaDaIA, Exercicio exercicio) {
        for (String literal : literaisDoGabarito(lerGabarito(exercicio))) {
            if (respostaDaIA.contains(literal)) {
                return true;
            }
        }
        return false;
    }

    private List<String> literaisDoGabarito(JsonNode gabarito) {
        List<String> literais = new ArrayList<>();
        adicionarLiteralSeDistinto(literais, gabarito, "codigoCorrigido");
        adicionarLiteralSeDistinto(literais, gabarito, "solucaoReferencia");
        adicionarLiteralSeDistinto(literais, gabarito, "saidaEsperada");
        adicionarLiteralSeDistinto(literais, gabarito, "respostaCorreta");
        JsonNode casos = gabarito.path("casos");
        if (casos.isArray()) {
            for (JsonNode caso : casos) {
                String saida = texto(caso, "saidaEsperada");
                if (saida != null && saida.trim().length() >= 3) {
                    literais.add(saida.trim());
                }
            }
        }
        return literais;
    }

    private static void adicionarLiteralSeDistinto(List<String> literais,
                                                   JsonNode gabarito, String campo) {
        String valor = texto(gabarito, campo);
        if (valor != null && valor.trim().length() >= 3) {
            literais.add(valor.trim());
        }
    }

    // ------------------------------------------------------------- utilidades

    private void exigirLimite() {
        if (!limitador.permitir(usuarioAtual.id())) {
            throw new TutorRateLimitException(
                    "Limite de chamadas ao tutor estourado (10 por minuto).");
        }
    }

    private Exercicio buscar(String codigoExercicio) {
        return exercicioRepository.findById(codigoExercicio)
                .orElseThrow(() -> new NaoEncontradoException("Exercicio nao encontrado."));
    }

    private Modulo buscarModulo(String codigoModulo) {
        return moduloRepository.findById(codigoModulo)
                .orElseThrow(() -> new NaoEncontradoException("Modulo nao encontrado."));
    }

    private static String validarCodigo(String codigoExercicio) {
        if (codigoExercicio == null || codigoExercicio.isBlank()) {
            throw new RespostaInvalidaException("Informe o codigo do exercicio.");
        }
        return codigoExercicio.trim();
    }

    private static String validarMensagemPergunta(String mensagem) {
        if (mensagem == null || mensagem.isBlank()) {
            throw new RespostaInvalidaException("Informe a mensagem para o tutor.");
        }
        if (mensagem.length() > MAX_MENSAGEM) {
            throw new RespostaInvalidaException("A mensagem do tutor deve ter no maximo "
                    + MAX_MENSAGEM + " caracteres.");
        }
        return mensagem.trim();
    }

    /** Rótulo da tela em que o aluno está (consciência de tela — opcional). */
    private static String validarTela(String tela) {
        if (tela == null || tela.isBlank()) {
            return null;
        }
        String limpo = tela.trim();
        if (limpo.length() > MAX_TELA) {
            throw new RespostaInvalidaException("A tela do tutor deve ter no maximo "
                    + MAX_TELA + " caracteres.");
        }
        return limpo;
    }

    private static String validarCodigoModulo(String codigoModulo) {
        String limpo = codigoModulo.trim();
        if (limpo.length() > MAX_CODIGO_MODULO) {
            throw new RespostaInvalidaException("O codigo do modulo deve ter no maximo "
                    + MAX_CODIGO_MODULO + " caracteres.");
        }
        return limpo;
    }

    private static void validarHistorico(List<PerguntarTutorRequest.ParHistorico> historico) {
        if (historico == null) {
            return;
        }
        if (historico.size() > MAX_HISTORICO_PARES) {
            throw new RespostaInvalidaException("O historico da conversa deve ter no maximo "
                    + MAX_HISTORICO_PARES + " pares de pergunta e resposta.");
        }
        for (PerguntarTutorRequest.ParHistorico par : historico) {
            if (par == null || par.pergunta() == null || par.resposta() == null
                    || par.pergunta().length() > MAX_HISTORICO_ITEM
                    || par.resposta().length() > MAX_HISTORICO_ITEM) {
                throw new RespostaInvalidaException("Cada par do historico precisa de pergunta "
                        + "e resposta com no maximo " + MAX_HISTORICO_ITEM + " caracteres.");
            }
        }
    }

    private static boolean isBranco(String texto) {
        return texto == null || texto.isBlank();
    }

    private JsonNode lerPublico(Exercicio exercicio) {
        return lerJson(exercicio.getPublico(), exercicio.getCodigo());
    }

    private JsonNode lerGabarito(Exercicio exercicio) {
        return lerJson(exercicio.getGabarito(), exercicio.getCodigo());
    }

    private JsonNode lerJson(String json, String codigoExercicio) {
        try {
            return mapper.readTree(json);
        } catch (tools.jackson.core.JacksonException e) {
            throw new IllegalStateException("JSON invalido no exercicio " + codigoExercicio, e);
        }
    }

    private static String texto(JsonNode no, String campo) {
        JsonNode valor = no.path(campo);
        return valor.isMissingNode() || valor.isNull() ? null : valor.asString(null);
    }

    private static List<String> conceitos(JsonNode publico) {
        JsonNode valor = publico.path("conceitos");
        if (!valor.isArray()) {
            return null;
        }
        List<String> saida = new ArrayList<>();
        for (JsonNode item : valor) {
            saida.add(item.asString());
        }
        return saida;
    }

    private static String truncar(String texto, int maximo) {
        if (texto == null) {
            return "";
        }
        String limpo = texto.strip();
        return limpo.length() <= maximo ? limpo : limpo.substring(0, maximo) + "...";
    }
}
