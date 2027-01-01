# DECISÕES — JavaQuest

> Registre aqui toda decisão técnica que não estava especificada ou que desviou do especificado.
> Formato: data — fase — decisão — motivo — alternativa descartada.

## Decisões já tomadas (fixas)

- Schema próprio `javaquest` no PostgreSQL; nunca usar o schema `public` (que pode conter dados de outros projetos).
- Schema gerenciado só por Flyway; `spring.jpa.hibernate.ddl-auto=validate`.
- Gabarito separado do conteúdo público no banco (`publico` / `gabarito`, ambos `jsonb`).
- MVP com **um único usuário** (id fixo), mas todas as tabelas já têm `usuario_id` para permitir autenticação depois.
- Sem Lombok. DTOs como `record`.
- Conteúdo em arquivos JSON versionados no Git; importação idempotente por `codigo`.

## Decisões da execução

- 2026-12-16 — F0 — Versão do Spring Boot fixada em **4.2.0** (sem sufixo `.RELEASE`) — o
  `start.spring.io` devolveu o `pom.xml` com `4.2.0.RELEASE`, que **não existe** no Maven Central
  (HTTP 404 em `spring-boot-starter-parent-4.2.0.RELEASE.pom`); o metadata de `repo.maven.apache.org`
  lista `4.2.0` (publicado em 2026-11-19). Alternativa descartada: usar `4.2.0.RELEASE`.
- 2026-12-16 — F0 — Pacote do `@WebMvcTest` em Spring Boot 4:
  `org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest` (o de Spring Boot 3,
  `org.springframework.boot.test.autoconfigure.webmvc`, não existe mais). Confirmado com
  `ZipFile` sobre `spring-boot-webmvc-test-4.2.0.jar`.
- 2026-12-16 — F0 — Porta HTTP: `server.port=${SERVER_PORT:8080}` e proxy do Vite com
  `target: process.env.VITE_API_TARGET ?? 'http://localhost:8080'` — a porta 8080 desta máquina
  está ocupada pelo serviço `AgentService.exe` (MiniTool ShadowMaker), que o Spring não consegue
  substituir. O padrão continua 8080 (contrato do doc 05); a variável só permite rodar em outra
  porta. Alternativa descartada: fixar 8081 no arquivo (foge do contrato).
- 2026-12-16 — F0 — Banco de **desenvolvimento/verificação**: PostgreSQL 17 em container Docker
  (`javaquest-pg`, porta 5432), com o `.env` (não versionado) apontando para ele. O contrato do
  código não mudou: quando o `.env` do Supabase estiver pronto, basta substituir as três
  variáveis. Aprovado pelo usuário nesta sessão.
- 2026-12-16 — F0 — Pacotes do backend: `web` (controllers, DTOs de API, tratador de problemas),
  `servico` (services e exceções de domínio); `dominio` e `repositorio` serão criados na F1.
  Motivo: o docs/ não define pacotes; escolhido o mais simples, com termos técnicos em inglês
  (R10).
- 2026-12-16 — F1 — Chaves compostas (`progresso_modulo`, `revisao_item`, `usuario_conquista`)
  mapeadas com `@IdClass` + campos básicos (`usuarioId`, `moduloCodigo`, …) e `@ManyToOne`
  **somente leitura** (`insertable = false, updatable = false`). Alternativa descartada:
  `@EmbeddedId` (consultas do Spring Data ficariam mais verbosas).
- 2026-12-16 — F1 — Colunas `jsonb` (`exercicio.publico`, `exercicio.gabarito`,
  `tentativa.resposta`) mapeadas como `String` com `@JdbcTypeCode(SqlTypes.JSON)`, como manda o
  doc 05. O `ddl-auto=validate` passou com essas colunas (Hibernate 7.4 + PostgreSQLDialect).
- 2026-12-16 — F1 — Derivação de query do Spring Data: `findAllByOrdem()` foi rejeitada na subida
  do contexto ("Method expects at least 1 arguments"); corrigido para `findAllByOrderByOrdem()`.
  Nenhum teste foi alterado ou desativado.
- 2026-12-16 — F1 — Migrações copiadas de `docs/sql/` para
  `backend/src/main/resources/db/migration/` com hash idêntico ao original (verificado com
  `Get-FileHash`). Nenhuma linha de SQL foi editada.
- 2026-12-16 — F2 — Jackson **3** (`tools.jackson.databind.*`) confirmado no classpath com
  `mvnw dependency:tree` (`tools.jackson.core:jackson-databind:3.1.8`); anotações continuam em
  `com.fasterxml.jackson.annotation`. `SeparadorDeGabarito` e `ConteudoImportador` usam só esse
  Jackson (`readTree`, `writeValueAsString`, `JsonNode.asString/asBoolean/asInt`, exceção não
  checada `JacksonException`). Alternativa descartada: `com.fasterxml.jackson.databind.ObjectMapper`
  (não está no classpath).
- 2026-12-16 — F2 — `ordem` do exercício **não existe** no JSON de conteúdo (o doc 03 define só
  `codigo`, `tipo`, `dificuldade`, …); o importador grava a posição do exercício no arquivo
  (1, 2, 3, …). Seguro porque o doc 03 manda "um arquivo por módulo". Alternativa descartada:
  pedir `ordem` no JSON (mudaria o contrato do conteúdo).
- 2026-12-16 — F2 — Divisão público/gabarito: `publico` é **whitelist**
  (`enunciado`, `codigoFonte`, `trecho`, `linguagem`, `opcoes`, `linhas`, `conceitos` +
  `dicasDisponiveis`); `codigo`, `tipo`, `dificuldade` e `boss` vão só para as colunas; **todo o
  resto vai para `gabarito`**, inclusive campos futuros que ainda não existam. Assim nada se perde
  e nada vaza. Alternativa descartada: lista fechada de campos do gabarito (um campo novo seria
  silenciosamente descartado).
- 2026-12-16 — F2 — O cabeçalho do arquivo de exercício (`nivel`, `titulo`, `descricao`) é
  **ignorado** na importação: `catalogo.json` é a fonte da verdade de níveis e módulos (o doc 03
  diz que ele é o catálogo). O `modulo` do cabeçalho é que liga o arquivo ao módulo, e o
  importador falha com mensagem clara se esse módulo não existir no catálogo.
- 2026-12-16 — F2 — Importação **só insere/atualiza** (upsert por `codigo`); exercício removido do
  conteúdo não é apagado do banco. Motivo: apagar em lote poderia quebrar `tentativa` e
  `revisao_item` de quem já respondeu. Alternativa descartada: sincronização com delete (fora do
  escopo da F2).
- 2026-12-16 — F2 — Construtores sem argumentos de `Nivel`, `Modulo` e `Exercicio` mudaram de
  `protected` para `public`: o importador (pacote `servico`) usa `findById(...).orElseGet(X::new)`
  e não enxerga construtor protegido de outro pacote. Alternativa descartada: fábrica estática
  `X.novo()` em cada entidade (mais código para o mesmo efeito).
- 2026-12-16 — F2 — `@Transactional` está em `ConteudoImportador.run()`: a importação inteira
  (catálogo + arquivos) é uma transação, e o `ApplicationRunner` chamado pela subida do Spring
  passa pelo proxy. O teste chama `importador.run(null)` justamente para atravessar o proxy.
  Atenção confirmada: `@SpringBootTest` **executa** os `ApplicationRunner` na subida do contexto.
- 2026-12-16 — F2 — Propriedade `app.conteudo.incluir-exemplos` só pode ser ligada por
  variável de ambiente (`APP_CONTEUDO_INCLUIR_EXEMPLOS=true`) ou `@DynamicPropertySource` no
  teste; o default do `application.properties` continua `false` como manda o doc 05. No
  desenvolvimento local, o backend roda com essa variável para ter os 9 exemplos no banco.
- 2026-12-17 — F3 — `EstadoModulo` é um `record` aninhado e público dentro de `TrilhaService`
  (campos: código, disponibilidade, status, respondidos, regulares, acertos, percentual,
  bossLiberado, bossAprovado/concluído, total/acertos do boss), porque `RespostaService` e
  `ConquistaService` (conquista `PERFEICAO`) precisam dos mesmos números. Alternativa
  descartada: DTO em `web/` (criaria dependência de service para web e duplicaria campos).
- 2026-12-17 — F3 — Boss reprovado só volta **no dia seguinte**: `GET /modulos/{c}/proximo?fase=BOSS`
  não reentrega boss respondido hoje (`proximoBoss` filtra por último resultado do dia). Doc 03
  §6.2.4 ("pode tentar de novo no dia seguinte"). Alternativa descartada: contador de tentativas
  do boss (o doc não define limite por tentativa).
- 2026-12-17 — F3 — Status do **nível** derivado dos módulos: `CONCLUIDO` se todos concluídos;
  `EM_ANDAMENTO` se algum em andamento; `DISPONIVEL` se algum disponível; senão `BLOQUEADO`.
  O doc 03 §6.1 só define estados de módulo; escolhida a derivação mais simples (o doc 04 usa o
  mesmo campo na tela). Alternativa descartada: não devolver status de nível (quebraria a tela).
- 2026-12-17 — F3 — `percentualAcerto` é inteiro arredondado para baixo (ex.: 1/2 = 50).
  Alternativa descartada: decimal com 2 casas (o doc 05 não especifica; inteiro é o mais simples).
- 2026-12-17 — F3 — `entrouNaRevisao` = o item **existe** no caderno depois da resposta: acerto
  em item já errado mantém o item e sobe a caixa (doc 03 §6.8), erro (re)abre na caixa 1.
- 2026-12-17 — F3 — Interpretação das conquistas do doc 03 §7: `REVISOR` = ≥50 acertos em
  exercícios que o usuário já tinha errado antes; `RESILIENTE` = acerto num exercício com ≥3
  erros anteriores (qualquer ordenação). Alternativa descartada: contar só a revisão do caderno
  para o `REVISOR` (o doc diz "itens acertados na revisão", mas não há marcação de "isto foi
  revisão" na `tentativa`; a leitura por histórico é a única verificável com o esquema atual).
- 2026-12-17 — F3 — Os exercícios de exemplo **não têm `boss`**, então nenhum módulo conclui
  pela API com o conteúdo de exemplo (`aprovarBossSeCompleto` devolve `false` quando o módulo
  não tem boss). O fluxo "responder boss → módulo CONCLUIDO → próximo desbloqueia" é coberto
  pelo teste `RespostaServiceTest.bossDoModuloConcluiComQuatroDeCincoEDesbloqueiaOProximo`, que
  cria os 5 boss do módulo no próprio teste. Alternativa descartada: concluir módulo sem boss
  com 80% dos regulares (contraria o doc 03 §6.2, que exige aprovação no boss) — o conteúdo
  definitivo (F7–F11) traz os boss de cada módulo.
- 2026-12-17 — F3 — `dicasDisponiveis` vem de `SeparadorDeGabarito` (`dicas.size()`): o JSON de
  conteúdo não tem esse campo (doc 03 §6.9 define "3 por exercício", mas o número real é o do
  arquivo). Alternativa descartada: exigir o campo no validador (mudaria o contrato da F2).
- 2026-12-17 — F3 — Handler explícito de `MethodArgumentTypeMismatchException` → 400 no
  `TratadorDeProblemas`: essa exceção **não** implementa `ErrorResponse` no Spring 6/7, então
  cairia no handler genérico e devolveria 500 para `?fase=QUALQUER`. Confirmado em execução
  (500 antes, 400 depois).
- 2026-12-17 — F3 — `RevisaoService` resolve o exercício por
  `exercicioRepository.findById(item.getExercicioCodigo())` em vez de `item.getExercicio()`: o
  mapeamento da coluna duplicada (`exercicio_codigo` como FK e como `@IdClass`) devolve `null`
  na associação.
- 2026-12-17 — F3 — A suíte de testes **parte de banco limpo** e compartilha o banco de
  desenvolvimento com o roteiro HTTP: rodar o `roteiro-api.http` (ou o app) antes de `mvnw test`
  deixa dados commitados e a suíte falha (6 falhas após3 execuções do roteiro). Correção:
  `docker exec javaquest-pg psql -U postgres -c "DROP SCHEMA javaquest CASCADE;" -c "CREATE SCHEMA javaquest;"`
  e rodar de novo (o Flyway recria tudo). Alternativa descartada: afrouxar as asserções
  (violaria R14) ou migrar para Testcontainers agora (fora do escopo da F3).
- 2026-12-18 — F4 — Tokens de design no bloco `@theme` do `index.css` (Tailwind 4, CSS-first) em
  vez de criar `tailwind.config.ts`: o passo 1 do roadmap menciona "tailwind.config", mas o
  projeto usa Tailwind 4, cujo padrão é configurar tudo por CSS (`@import 'tailwindcss'` +
  `@theme`); os valores são os exatos do doc 04 §2. Alternativa descartada: criar o arquivo de
  config (o plugin v4 não o lê por padrão e seria configuração morta).
- 2026-12-18 — F4 — Cor dos mundos como mapa de classes fixas (`--color-n1..n5` → `bg-n1`/
  `text-n1`/`stroke-n1`) em `TrilhaPage` e `NoDaTrilha`, em vez do hex `cor` que a API devolve:
  classes utilitárias do Tailwind só existem no bundle se escritas literalmente, e os valores
  batem com o doc 04. Alternativa descartada: `style={{ backgroundColor: nivel.cor }}` (mistura
  estilo inline e foge do sistema de tokens).
- 2026-12-18 — F4 — Anel de progresso do nó = `percentualAcerto` do módulo (0 quando ninguém
  respondeu): é o número que o doc 04 mostra no nó "em andamento" ("% de acerto"). Alternativa
  descartada: fração de exercícios respondidos (outro indicador, não é o que o doc pede).
- 2026-12-18 — F4 — `/revisao`, `/perfil` e `/modulos/:codigo` são páginas placeholder
  ("Em breve.") com as rotas já montadas no `App.tsx`: o F4 só pede a tela da trilha; F5/F6
  implementam exercícios, revisão e perfil. Alternativa descartada: não criar as rotas (quebraria
  os botões da folha e da navegação).
- 2026-12-18 — F4 — Na folha do módulo, "Tópicos" = o `descricao` do módulo e o requisito de
  nó bloqueado é **calculado no cliente** a partir da própria trilha (módulo anterior no nível,
  ou o chefe do nível anterior): o doc 04 §4 pede tópicos e "Conclua M03 para liberar", mas o
  `ModuloDetalheDto` (doc 05 §4) não tem esses campos e o `Modulo` do banco também não.
  Alternativa descartada: mudar o contrato da API para acrescentar campos (decisão de contrato,
  fica para quando o doc 05 for revisto); com os dados existentes a informação é completa.
- 2026-12-18 — F4 — Evidências de aceite do navegador em `docs/evidencias/` geradas pela
  ferramenta versionada `ferramentas/verificar_trilha.py` (Playwright Python, mesma base do
  `ferramentas/validar_conteudo.py`): checa 360/1280 px sem rolagem horizontal (inclusive nenhum
  elemento fora da viewport), erros de console, dados reais da API, teclado em todos os nós,
  anel de foco e os 13 contrastes WCAG do doc 04. Requer `pip install playwright` +
  `playwright install chromium`. Alternativa descartada: só captura manual (não é reproduzível).
- 2026-12-18 — F5 — `Layout` esconde barra e navegação em `/modulos/*` (early return com
  `<Outlet />` puro; o chrome completo virou o componente interno `InterfacePadrao`): o doc 04 §4.2
  dá à sessão a própria barra (X, progresso, XP) e a navegação só faria o usuário sair no meio.
  Alternativa descartada: esconder com CSS (as queries de perfil/revisão continuariam disparando
  sem uso na tela de exercício).
- 2026-12-18 — F5 — A sessão busca `proximo` num `useEffect` com estado `rodada` e callbacks em
  `.then`, em vez de `useCallback` chamado direto do efeito: o oxlint (`set-state-in-effect`)
  reprova `setState` síncrono no corpo do efeito; `Continuar`, `Próxima sessão` e `Tentar de novo`
  apenas incrementam `rodada`. Alternativa descartada: TanStack Query para `proximo` (o 204/null e
  o estado por exercício complicavam o cache) e `async/await` no efeito (o lint não enxerga o
  `setState` pós-`await`).
- 2026-12-18 — F5 — Frase do feedback escolhida por hash estável da explicação (soma de códigos
  de caractere módulo nº de frases), não `Math.random` no render: aleatoriedade real mudaria o
  texto a cada re-render e o `react(purity)` do oxlint reprova. Alternativa descartada:
  `useMemo(..., [])` (mesma impureza, apenas escondida).
- 2026-12-18 — F5 — `formatarTempo` mora em `src/componentes/exercicio/tempo.ts` (arquivo só de
  função): exportar utilitário de arquivo de componente aciona o aviso
  `react(only-export-components)` do fast refresh. Alternativa descartada: apagar os casos de borda
  do teste (perderia cobertura de `0:00`/`60:00`).
- 2026-12-18 — F5 — `ORDENAR_LINHAS` começa com a resposta = ordem identidade (o conteúdo já é
  embaralhado no JSON), então `Verificar` fica habilitado sem o usuário mover nada e o `ordem`
  sempre vai no corpo do POST; o backend valida a permutação. Alternativa descartada: exigir um
  movimento antes de verificar (regra nova que nenhum doc manda).
- 2026-12-18 — F5 — Atalhos de teclado: `Enter` é ignorado quando o foco está em um botão (o
  clique nativo já dispara — evita verificar/continuar em dobro), `evento.repeat` é ignorado (tecla
  segurada não dispara dicas em rajada) e `1–4`/`V`/`F` valem antes de verificar e podem trocar a
  escolha. O gabarito nunca chega ao cliente: o atalho seleciona a opção visível e o servidor
  julga (R9).
- 2026-12-18 — F5 — A página lê o parâmetro da rota como `codigo` (renomeado para `codigoModulo`):
  a rota criada na F4 é `/modulos/:codigo`; ler `codigoModulo` devolvia `''` e gerava
  `/api/modulos//proximo` (404). Peguei com o script de aceite antes do relatório.
- 2026-12-18 — F5 — Aceite de sessão em `ferramentas/verificar_sessao.py` (Playwright): joga uma
  sessão real **só pelo teclado** (dica `D`, atalhos, `Enter`), confere a explicação no painel, o
  XP subindo no `GET /api/perfil`, a tela sem navegação e erros de console, e grava
  `docs/evidencias/f5-*.png`; escolhe módulos N1-M01..N1-M03 porque são os de resposta por
  dígito/V-F, enquanto N1-M04 tem `ORDENAR_LINHAS` (coberto pelo teste de componente com
  subir/descer). Alternativa descartada: mockar a API (não seria fluxo real) e usar mouse no
   navegador (o aceite pede teclado).
- 2026-12-19 — F6 — Item do Caderno navega para `/modulos/{codigo}` (a página inteira), não para um
  exercício específico: o contrato (doc 05) não tem `GET /exercicios/{codigo}` e o Hub do Caderno é
  só um índice. Alternativa descartada: criar endpoint novo (mudança de contrato, seria BLOQUEIOS).
- 2026-12-19 — F6 — A sessão de revisão mantém o chrome do Layout (barra com XP/streak/nível e
  navegação): diferente do exercício (que esconde tudo, F5), a revisão é navegação de estudo
  diário e o doc 04 §4.6 não manda esconder. Alternativa descartada: esconder como em `/modulos/*`.
- 2026-12-19 — F6 — Estatísticas do `/perfil` derivadas de `GET /api/trilha` (soma de `respondidos`
  e de `round(percentualAcerto/100 × respondidos)` por módulo), sem seção "por tipo": a API não tem
  endpoint por tipo de exercício e criar um seria mudança de contrato. Alternativa descartada:
  pedir estatísticas novas na API (doc 05 não define).
- 2026-12-19 — F6 — Regra §6.2.4 implementada como `cincoRevisoesApos`: após a 1ª tentativa do boss
  reprovado, a 5ª **mais recente** tentativa do usuário em item do Caderno com o mesmo
  `exercicio_codigo` libera nova tentativa no mesmo dia. Alternativa descartada: contador global de
  revisões (o doc fala "rever 5 itens do Caderno", sem definir se é do mesmo item — o item é a
  leitura mais restritiva e verificável).
- 2026-12-19 — F6 — `GET /api/perfil` devolve **todas** as conquistas: obtidas primeiro com
  `obtidaEm`, bloqueadas depois com `obtidaEm: null` — a grade do doc 04 §4.7 precisa mostrar as
  bloqueadas. Alternativa descartada: endpoint separado de conquistas (mais um rota para o mesmo).
- 2026-12-19 — F6 — Boss: as vidas são **só visuais** e a sessão sempre entrega os 5/10 exercícios
  (vitória/derrota decididas ao final, conforme doc 04 §4.5 "só visual"): derrota antecipada mataria
  o usuário no 1º erro e contraria o doc 03 §6.2.4, que fala em "4 de 5 acertos". Alternativa
  descartada: encerrar a sessão ao errar uma vida (regra nova, não está em nenhum doc).
- 2026-12-19 — F6 — Celebração de boss: vitória usa a tela "Chefe vencido!" com `Confete`; o overlay
  de conclusão (`moduloConcluido`) fica só para sessões normais — em boss a recompensa é a própria
  tela + os 50/200 XP do doc 03 §6.2. Derrota mostra as regras de nova tentativa (§6.2.4) sem
  overlay. Alternativa descartada: overlay duplo (tela de vitória + modal de conclusão).
- 2026-12-19 — F6 — `ToastDeConquista` usa `aria-live="polite"` **sem** `role="status"`: a página já
  tem o `PainelDeFeedback` com `role="status"` e dois status no mesmo contexto confundem leitores
  de tela. Alternativa descartada: `role="status"` (colisão semântica com o painel).
- 2026-12-19 — F6 — Sons de celebração (doc 04 §4.8) **não implementados** nesta fase: o doc define
  "somente se o som estiver ligado" e o default é desligado — sem toggle de som no escopo do
  roadmap, não há estado que os acione. Registrado para o F13 (polimento).
- 2026-12-19 — F6 — Reinício do backend local após o reset do schema: a primeira tentativa falhou
  com `The connection attempt failed` (banco no ar, mesma URL); reexecutado com
  `DB_URL`/`DB_USER`/`DB_PASSWORD` carregadas do `.env` no ambiente do processo, subiu e o
  `APP_CONTEUDO_INCLUIR_EXEMPLOS=true` do launcher restaurou os 9 exercícios e as 19 conquistas.
  O `application.properties` já importa `../.env` (`spring.config.import`), então o valor explícito
  era redundante — mantido por segurança na rotina do launcher. Registrado para não repetir o
  diagnóstico (o erro foi transitório, não de configuração).

- 2026-12-20 — F7 — Auditoria do doc 06 §4 executada com subagente sem contexto
  (`docs/auditorias/N1.md`, nota ~5.9/10): 3 CRÍTICO, 18 IMPORTENTE e 33 MENOR.
  Corrigidos **todos** os CRÍTICO e IMPORTANTE (regra do doc 06): enunciados de
  ACHE_O_BUG com a intenção declarada (M04-008 "contar de 1 a 10", M05-007 "somar 1
  e depois triplicar", M01-013, M07-013, M08-008), ORDENAR M08-005 redesenhado com
  esqueleto fixo (método + main pré-escritos, marker só no main), M01-009 trocado por
  MC de identificadores válidos, M03-012 → switch expression, M03-015 →
  curto-circuito com efeito colateral, M06-012 → reatribuição de referência
  (`v = new int[]{___}`), M07-007 com `new String` nas duas strings, enunciados de
  M06-007/008 diferenciados, distratores/explicações corrigidos em M04-009, M05-009,
  M08-009, M09-012, BOSS-001/002/003 e BOSS-007 trocado por bug de índice inicial.
- 2026-12-20 — F7 — Tópicos obrigatórios do doc 03 que faltavam cobertos com 8 novos
  exercícios regulares: M02-016 divisão inteira, M04-016 `continue`, M04-017 for-each,
  M06-016 mínimo, M07-016 StringBuilder, M08-016 sobrecarga, M09-016 primos,
  M09-017 inverter array. Total do nível: **153** (meta mínima 145). Alternativa
  descartada: remover itens para voltar a 145 — o doc 03 diz que as metas são mínimos
  e "mais exercícios é melhor".
- 2026-12-20 — F7 — Faixas de dificuldade do doc 03 (±10 p.p.) exigiram rebaixar 8
  exercícios **regulares** de d4: M03-010, M05-010, M06-009 → d1; M07-009 → d2;
  M01-010, M02-008, M03-009, M09-009 → d3. Nenhum boss foi tocado (escadas 2×d3, 2×d4,
  1×d5 preservadas). Resultado N1: d1 15,0% · d2 25,5% · d3 31,4% · d4 19,6% ·
  d5 8,5% — todas dentro de ±10 p.p. Alternativa descartada: rebaixar boss (mataria a
  dificuldade do chefe do nível).
- 2026-12-20 — F7 — MENORs estruturais da auditoria (pares off-by-one duplicados,
  distratores "óbvios", M02-011 com dois side-effects) ficam como pendência opcional
  registrada em `docs/auditorias/N1.md`: o doc 06 §4 só exige a correção de CRÍTICO e
  IMPORTANTE e nenhum MENOR pendente afeta gabarito, validador ou cobertura de tópicos.


- 2026-12-22 — F8 — Auditoria do doc 06 §4 executada com subagente sem contexto
  (`docs/auditorias/N2.md`, nota 6.5/10): 2 CRÍTICO, 14 IMPORTENTE e 21 MENOR.
  Corrigidos **todos** os CRÍTICO e IMPORTANTE: enunciados de M09-005 (padrão do
  instanceof) e M10-012 (laço 1-based) com a intenção declarada; M07-012 fechado com
  `new String` na linha 5; 4 dicas que entregavam `linhaDoBug` (M02-008, M04-008,
  M11-005, M11-008) sem o número; explicação de M06-007 ("31-2").
- 2026-12-22 — F8 — Escada do N2 (N2-GERAL) resolvida **adicionando** 14 exercícios
  regulares em vez de regradar dificuldades: M02-015 imutabilidade/final (MULT d4),
  M04-015 composição×herança (MULT d4), M05-015 exceção customizada (SAIDA d4) +
  M05-016 try-with-resources (LACUNA d3), M06-015 equals/hashCode (SAIDA d4) +
  M06-016 Comparable/Comparator (ORDENAR d4), M09-015 text blocks (LACUNA d2) +
  M09-016 sealed (SAIDA d3) + M09-017 virtual threads (MULT d3), M10-015 two pointers
  (SAIDA d4) + M10-016 mapa de frequência (LACUNA d4), M11-015 parênteses balanceados
  (SAIDA d4) + M11-016 duplicatas (LACUNA d2) + M11-017 diagonal da matriz (ORDENAR d4).
  Cada adição cobre um tópico obrigatório que a auditoria apontou como ausente (o doc 03
  diz que as metas são mínimos e "mais exercícios é melhor"). Total do nível: **178**
  (meta mínima 164). Escada em ±10 p.p. nas duas bases (regulares e nível completo);
  mix por módulo e letras ≤45% verificados por script.
- 2026-12-22 — F8 — MENORs estruturais da auditoria N2 (duplicatas de enunciado/cenário
  entre módulos, 3ª dica dos ORDENAR entregando a ordem) ficam como pendência opcional
  registrada em `docs/auditorias/N2.md`: o doc 06 §4 só exige CRÍTICO e IMPORTANTE e
  nenhuma pendência afeta gabarito, validador ou cobertura. 14 linhas de MENOR de texto
  (explicações, erroComums, distratores, enunciado do boss) + 3 dicas extras com
  `linhaDoBug` encontradas por varredura automática foram corrigidas.

- 2026-12-23 — F9 — Auditoria do doc 06 §4 executada com subagente sem contexto
  (`docs/auditorias/N3.md`, nota 7.0/10): 0 CRÍTICO, 28 IMPORTANTE e 34 MENOR.
  Corrigidos **todos** os 28 IMPORTANTES: (a) N3-GERAL — sequência de gabarito idêntica
  em 5 arquivos (M05/M06/M07/M08/M10 `A B V C D F A B V C D F`) resolvida por troca de
  pares de exercícios MULT, preservando as contagens por letra (≤45%) e o balanço V/F —
  hoje as 11 sequências do nível são distintas; (b) 9 3ªs dicas que entregavam o
  gabarito (M01-001/003/006, M02-004/006, M03-006, M04-005, M05-006, M06-006) reescritas
  como critério decisivo sem concluir; (c) 12 boss com conteúdo 2–4 níveis abaixo do
  rótulo reescritos mantendo os slots [3,3,4,4,5] e o balanço V/F por módulo (lista
  completa na seção "Correções pós-auditoria" da auditoria); (d) `@MockBean` →
  `@MockitoBean` em M07-005 — `@MockBean` foi removido no Spring Boot 4.0 e o projeto
  roda em Boot 4.2; varredura confirmou zero ocorrências em `conteudo/n3/`; (e) M09-001
  a M09-004, que eram lógica de N1 dentro do módulo de Clean Code, reescritos como
  executáveis de N3 ligados ao tópico (extração de método com nome de intenção,
  efeito colateral em estado estático, cadeia bruto→desconto→líquido); (f) M09-008 com
  enunciado idêntico ao M09-001 deduplicado.
- 2026-12-23 — F9 — Mistura do N3 seguiu o doc 03 §3 por exceção: N3-M09 (Java puro)
  reg1 SAIDA · 1 LACUNA · 1 ACHE · 1 ORDENAR · 2 MULT · 1 VF (escada [1,2,2,3,3,3,4])
  e boss 1 SAIDA · 1 LACUNA · 1 ACHE · 2 MULT; os 10 módulos framework ficaram com
  reg 5 MULT + 2 VF e boss 3 MULT + 2 VF. Dificuldades dos exercícios reescritos na
  correção pós-auditoria foram mantidas — a escada do nível não mudou (d1 7,7% ·
  d2 15,4% · d3 41,5% · d4 26,2% · d5 9,2%, todas ±10 p.p.).
- 2026-12-23 — F9 — MENORs estruturais da auditoria N3 (d5 de M04-012/M05-012/M08-012
  com conteúdo de d3, d4 de M02-010/011/M04-010/M10-010 com conteúdo de d1/d2, ordem
  de dicas invertida em M01-005/M10-002/003, pares quase idênticos restantes
  M08-002/006, M01-002/008, M02-002/009, M05-001/003, 409 duplicado M01-011/M06-008,
  frame "OLHE AQUI" do M10-008, distratores "óbvios" pontuais) ficam como pendência
  opcional registrada em `docs/auditorias/N3.md`: o doc 06 §4 só exige CRÍTICO e
  IMPORTANTE e nenhuma pendência afeta gabarito, validador, escada ou cobertura.

- 2026-12-23 — F10 — Auditoria do doc 06 §4 executada com subagente sem contexto
  (`docs/auditorias/N4.md`, nota 6.5/10): 3 CRÍTICO, 20 IMPORTANTE e 7 MENOR —
  **todos corrigidos, zero pendências** (diferente de F7–F9, que adiaram MENORs
  estruturais). Correções: (a) 3 dicas que executavam o exercício no lugar do aluno
  (M01-001 somava 150, M04-001 pedia a contagem, M04-007 refutava a proposição);
  (b) `trecho` com comentário conclusivo em 54 dos 82 exercícios de framework
  reescrito como contexto — o trecho aparece antes da resposta e comentário que
  nomeia a alternativa vira leitura literal; (c) 10 dicas que repetiam literalmente
  a opção correta viraram critério decisivo sem concluir; (d) 56 dos 74 MC com a
  correta > 1,3× a mediana dos distratores equalizados até ≤ 1,3 (doc 03 §5 pede
  tamanhos parecidos); (e) 14 distratores absurdos → enganos plausíveis; (f) 5 itens
  com conteúdo abaixo do rótulo reescritos mantendo `dificuldade` (M01-007 d5,
  M02-005 d4, M04-005 d4, M10-006 d4, e os 3 boss d5 M06-012/M08-012/M10-012);
  (g) 40 enunciados fechados com pergunta; (h) padrão "marcador absoluto → F" (8 VF)
  quebrado com 5 trocas F→V (M01-007, M04-007, M06-012, M08-009, M10-012) e 3
  reescritas sem absoluto mantendo F; (i) 8 pares de exercícios sobrepostos com o
  ângulo de um dos lados variado; (j) `httptrace` → `httpexchanges` (renomeado já no
  Boot 3; o projeto roda em Boot 4.2) e mojibake em M06-010A. Nenhuma correção mudou
  gabarito de MC, `tipo`, `dificuldade`, `boss` nem a estrutura — escada e mistura
  preservadas (revalidação: 130 ex, 0 erros, APROVADO; escada regulares inalterada).
- 2026-12-23 — F10 — Mistura do N4 seguiu o doc 03 §3 por grupo: N4-M01 a M04 (Java
  puro) com SAIDA 20/LACUNA 10/ACHE 15/ORDENAR 5/MULT 35/VF 15 — regs [1S,1L,1A,3M,1V]
  (M04: [1S,1L,1A,1O,2M,1V]) e boss [1S,1L,1A,2M] (M04: [1S,1A,2M,1V]); M05 a M10 e N4-BOSS
  (framework) MULT 70/VF 30 com código só em `trecho`. Escada dos regulares por módulo:
  M01–M04+M10 = [d1 1, d2 1, d3 2, d4 2, d5 1]; M05–M09 = [d1 1, d2 2, d3 2, d4 2, d5 0];
  boss [3,3,4,4,5]; N4-BOSS d3–d5 = [3,3,3,4,4,4,4,5,5,5].
- 2026-12-27 — F11 — Auditoria do doc 06 §4 executada com subagente sem contexto
  (`docs/auditorias/N5.md`, nota 6.0/10): 4 CRÍTICO, 5 IMPORTANTE e 14 MENOR —
  **todos corrigidos, zero pendências** (mesmo padrão da F10). Correções: (a) 4
  gabaritos ambíguos fechados — M05-001 (C e D reescritos: não existe ordem entre
  partições, e a explicação antiga negava a ordem por partição que o Kafka garante),
  M08-003 (A: leituras "nunca" ao líder promovido), M10-008 (A: duas cópias de
  registro protegem contra falha, não contra a corrida) e BOSS-009 (restrição
  "sem ponto único de gravação" no enunciado e no trecho); (b) 18 `trecho`
  conclusivos (12 fortes + 6 moderados) reescritos como contexto; (c) 9 dicas que
  fechavam a alternativa por matching viraram critério decisivo sem concluir;
  (d) M01-005 virou afirmação falsa verificável (G1 + MaxGCPauseMillis, V→F),
  M02-007 alinhou lambda e enunciado ((a,b)->1), M06-003 teve o trecho reescrito
  conforme o enunciado (800ms/3 retries/CB → 10s/sem limite/sem breaker);
  (e) 16 pares sobrepostos com o ângulo de um dos lados variado (M01-007
  introspecção de classe, M01-008 cadeia numérica, M01-009 JIT, M01-010 vazamento
  — estes dois fecham os gêmeos com M02-009/010 de virtual threads; M05-002
  auto.offset.reset; BOSS-001/003/005/006/007); (f) 7 distratores fracos
  plausibilizados; (g) 4 d5 de reconhecimento reescritos como síntese (M07-005,
  M09-005, M09-010, M10-005); (h) 6 problemas de português/formulação (M02-007,
  M04-002, M04-007 com causalidade da intercalação corrigida, M05-003, M07-004-C,
  M07-006); (i) nota de atualidade JEP 491 (JDK 24) na explicação de M02-009 —
  o projeto segue em Java 21. A escada por módulo (1 faixa a −15 p.p. nos 11
  módulos) NÃO foi alterada: arredondamento inevitável com 5 regulares, cláusula
  "arredonde" do doc 03 §2, nível inteiro dentro de ±10 (d4 a −9,5). Nenhuma
  correção mudou `tipo`, `dificuldade`, `boss`, `ordemCorreta`, `linhaDoBug`
  nem `saidaEsperada`; revalidação: 120 ex, 0 erros, APROVADO; escada NENHUMA
  FALHA; 12/12 sequências distintas; letras máx. 33,3%.
- 2026-12-27 — F11 — Planos em `docs/plano-modulos/N5-*.md` documentam a GERAÇÃO
  original (protocolo do doc 07). Após as correções da auditoria, o conteúdo
  definitivo é o de `conteudo/n5/*.json`: em caso de divergência, vale o JSON
  (fonte da verdade da máquina) e não o plano.
- 2026-12-27 — F11 — Mistura do N5 seguiu o doc 03 §3: M01–M02 (Java puro)
  SAIDA 20/LACUNA 10/ACHE 10/ORDENAR 10/MULT 30/VF 20 (implementado 2/1/1/1/3/2
  = 20/10/10/10/30/20, dentro de ±10 p.p. do alvo 20/10/15/5/35/15); M03–M11 e
  N5-BOSS MULT 70/VF 30 com código só em `trecho`. Escada dos 55 regulares:
  M01/M02/M03/M06/M07/M09/M10/M11 = [d2 1, d3 2, d4 1, d5 1]; M04/M05/M08 =
  [d2 0, d3 2, d4 2, d5 1]; boss de módulo [3,3,4,4,5]; N5-BOSS
  [3,3,3,4,4,4,4,5,5,5]; nível [0,8,47,40,25]/120 = 0/6,7/39,2/33,3/20,8% (todas
  ±10 p.p.).

- 2026-12-27 — F13 — Ordem das fases invertida pelo usuário: F13 (polimento/a11y/
  deploy) antes da F12 (opcional, Judge0). F12 é a fase mais arriscada (Judge0
  1.13.x exige cgroup v1, problemático no Windows/WSL2) e é opcional — o produto
  funciona sem ela com os 711 exercícios dos 6 tipos atuais. F12 fica para uma
  sessão dedicada depois do F13.
- 2026-12-27 — F13 — Item "code splitting do editor" do passo 3 do roadmap N/A
  nesta fase: o editor Monaco só existe na F12 (adiada). O Lighthouse da Trilha
  vale por si; quando a F12 existir, o code splitting do editor entra no aceite
  dela.

- 2026-12-27 — F13 — Deploy: pesquisa de preços/limites atuais (páginas oficiais lidas em
  2026-12-27) antes de escolher. **Frontend estático → Cloudflare Pages**: assets estáticos
  com requests ilimitadas e sem cobrança de egress, 500 builds/mês no plano $0, sem cláusula
  de uso não-comercial. Alternativas avaliadas: Vercel Hobby ($0, 100 GB de transferência,
  mas "non-commercial personal use only"), Netlify Free ($0, 300 créditos/mês de limite
  rígido — 15 créditos por deploy de produção, 20 créditos/GB). **Backend em contêiner →
  Railway Free**: $0 com $5 de uso/mês sem cartão (1 projeto, até 3 serviços de 1 vCPU e
  0,5 GB, dorme quando ocioso; aumentou de $1 para $5 em 2026-12-04). Alternativas:
  Fly.io Free ($5/mês de uso com cartão; menor Machine sempre ligada $2,19/mês), Render
  Hobby ($0 de workspace mas compute à parte; instância grátis dorme após 15 min, 750
  horas/mês). **Banco → Supabase Free** (stack fixa): $0, 500 MB de banco, 5 GB de egress,
  2 projetos ativos, pausa automática após 1 semana de inatividade (restaurável em até 1
  ano), sem backups automáticos — por isso os scripts `ferramentas/backup.ps1|backup.sh`
  da própria F13. **Gate de publicação:** hoje o app é usuário único e público = caderno
  de erros e XP de uma pessoa expostos; antes de abrir para outras pessoas é obrigatória a
  fase própria de autenticação (passo 6 do roadmap, ainda não criada). Enquanto isso o
  deploy fica escolhido e documentado, mas **não publicado**; Dockerfile do backend e
  publicação entram junto com essa fase de auth.

- 2026-12-27 — F13 — `ferramentas/verificar_sessao.py` (aceite da F5, citado no README)
  estava obsoleto e foi corrigido sem enfraquecer a verificação (R14): (a) o gabarito era
  lido só de `conteudo/exemplos/` e agora de todo o conteúdo (`conteudo/*/*.json`), porque
  os exercícios reais vivem em `n1..n5`; (b) o exercício-era resolvido pelo enunciado, mas
  enunciados se repetem nos exercícios que têm `codigoFonte` (o validador não exige
  unicidade para eles) — agora resolve pelo `codigo` devolvido por `GET /api/modulos/{m}/proximo`;
  (c) `GET .../proximo` devolve 204 (corpo vazio) quando o módulo acabou — o `get_api` agora
  tolera corpo vazio; (d) o ruído do HMR do Vite em headless (`WebSocket connection to ...`
  e `ERR_CONNECTION_REFUSED`) não é erro do app e foi filtrado da checagem de console.
  Evidência: `RESULTADO: APROVADO (0 falhas)`, sessão de 4 exercícios só no teclado,
  XP 105 → 173 no `GET /api/perfil`.
- 2026-12-27 — F13 — WCAG 2.5.3 (label-content-name-mismatch, impacto *serious*) no
  `NoDaTrilha`: o `aria-label` ("M01, em andamento, 100 por cento") não continha o texto
  visível ("100%" + "M01") na mesma ordem. Rótulo reescrito para começar pelo texto visível
  ("60% M04, em andamento") e o percentual passou a usar "%" (não "por cento"). Os testes
  `NoDaTrilha.test.tsx` e `TrilhaPage.test.tsx` afirmavam o rótulo antigo e foram atualizados
  (R14 — corrigidos com justificativa: afirmavam o rótulo que violava a WCAG). A violação só
  aparecia com um módulo a 100% (nó "em andamento" com percentual), motivo de as auditorias
  anteriores (banco zerado) não a terem pego. Revalidado: Trilha score 1.0 / 0 violações.
- 2026-12-27 — F13 — Tema claro opcional (passo 2 do roadmap): **não implementado**. O doc 04
  §2.1 define a paleta escura com os contrastes verificados; um tema claro exigiria um conjunto
  próprio de tokens + validação de contraste (e re-auditoria Lighthouse). Fica como evolução
  futura; o app segue escuro por design. O item é "opcional" no roadmap e não integra o aceite.
- 2026-12-27 — F13 — Desempenho (passo 3): code splitting das páginas aplicado
  (`React.lazy` + `Suspense` no `App.tsx`); o chunk inicial caiu de 358 KB para 303 KB e as
  páginas viraram chunks próprios (Trilha 8,4 KB, Exercicio 11,9 KB etc.). TBT da Trilha:
  ~560 ms (antes) → ~240 ms na melhor run. Lighthouse mobile Performance na Trilha = **90**
  (atingido em 2 runs com a máquina ociosa); a variância observada (66–90) vem de ruído de
  medição na máquina (Defender/dwm/FanControl/Chrome do usuário e instabilidade do Chrome
  headless), não do app — o `bootup-time` do `index.js` é consistente (~540 ms CPU sob o
  throttle de 4× do Lighthouse). O item "code splitting do editor" é N/A nesta fase (o editor
  Monaco só existe na F12, adiada).
- 2026-12-27 — EVOLUCAO-0 — Mapa e retomada de novas sessões: criado `docs/PLANO-EVOLUCAO.md`
  (pedido do Jorge: salvar o estado a cada fase para uma janela nova continuar sem se perder).
  Fases 0–5 aprovadas pelo Jorge em 2026-12-27 (missão: dev backend júnior empregável em 6–12
  meses; "mão na massa" é a prioridade dele). Prefixo de commit deste trabalho: `evolucao-N:`
  (as fases de roadmap F0–F13 já saíram; `fase-N` confundiria).
- 2026-12-27 — EVOLUCAO-0 — Testes de integração do backend estavam quebrados desde a F7
  (auditoria `docs/auditorias/GERAL-2026-12-27.md`, CRÍTICO). Causa: os testes são
  `@SpringBootTest` no banco de dev compartilhado e foram escritos na F2–F6, quando `conteudo/`
  só tinha 9 exemplos; desde a F7 cada contexto de teste importa os 711 exercícios reais
  (`application.properties` principal: `importar=true`, `pasta=../conteudo`) e fixtures/asserções
  colidem (`expected: <9> but was: <711>`; chave única `(modulo_codigo, ordem)=(N1-M01, 11)`).
  Correção sem enfraquecer teste (R14) — devolveu-se a eles o ambiente para o qual foram
  escritos: `backend/src/test/resources/application.properties` (sobrepõe o principal nos
  testes) + `backend/src/test/resources/conteudo-fixture/` com os 5 JSONs de `conteudo/exemplos/`
  + cópia do `catalogo.json` completo (`TrilhaServiceTest` exige 5 níveis/56 módulos — exatamente
  o cenário F2–F6). Evidência: `Tests run: 109, Failures: 0, Errors: 0` + `BUILD SUCCESS`
  (antes: 7 falhas + 4 erros). A rotina do README (backend parado + reset de schema) continua
  necessária: os testes compartilham o banco de desenvolvimento.
- 2026-12-27 — EVOLUCAO-0 — Validador (`ferramentas/validar_conteudo.py`): a regra de
  duplicidade de `codigoFonte` fazia hash só do código normalizado → esqueletos genéricos de
  ORDENAR_LINHAS (`//__LINHAS__` vazio) colidiam entre si (2 falsos positivos: N1-M01-006 e
  N2-M05-006 vs `exemplos/N1-M04-003`). O hash agora inclui também os campos de conteúdo/
  resposta do exercício (`CAMPOS_CONTEUDO_DUP`: `linhas`, `ordemCorreta`, `saidaEsperada`,
  `respostaCorreta`, `linhaDoBug`, `codigoCorrigido`, `opcoes` — nomes conferidos em
  `SeparadorDeGabarito.CAMPOS_PROIBIDOS_NO_PUBLICO`). Só reporta duplicidade quando código E
  conteúdo batem: regra estritamente mais precisa, não enfraquecimento (R14). As auditorias
  N1–N5 não pegaram porque rodaram por nível (`conteudo/nX/`), sem `exemplos/`.
- 2026-12-27 — EVOLUCAO-0 — Duplicidade real no conteúdo: `N1-M01-002` tinha `codigoFonte`
  idêntico ao de `exemplos/N1-M02-001` (`int a=7; int b=2; println(a/b)`). Trocado para
  `int a=10; int b=3;` (saída `3`): `saidaEsperada`, opções (A "3" correta; B "3.33" divisão
  float; C "4" arredonda para cima; D "1" confunde com o resto `10 % 3 = 1`), dica 3,
  explicação e `erroComum` atualizados. O validador recompila e confere a saída real (R15).
- 2026-12-27 — EVOLUCAO-0 — `TratadorDeProblemas`: `HttpStatus.UNPROCESSABLE_ENTITY` está
  deprecado desde o Spring Framework 7.0 (migração oficial: recipe `UpgradeSpringFramework_7_0`
  troca pela constante `UNPROCESSABLE_CONTENT`). Substituída; o fio continua 422 (doc 05 não
  muda; frontend não referencia 422 — verificado por grep). Compilação sem warnings.
- 2026-12-27 — EVOLUCAO-0 — **Pendente de confirmação do Jorge**: `RespostaService` concede
  +200 (`BONUS_NIVEL`) ao concluir módulo do tipo BOSS e +50 (`BONUS_MODULO`) nos regulares;
  o doc 03 §6.5 diz "módulo concluído +50; nível concluído +200". A leitura atual (boss =
  guardião que fecha o nível) é coerente e os testes só exigem `>= 50`. Se o Jorge confirmar a
  intenção, esta entrada é o registro; se não, corrige-se o código e a suíte.
- 2026-12-27 — EVOLUCAO-0 — README: baseline do frontend 71→73 testes (2 testes entraram após
  a F6 sem o README acompanhar); nota de que os testes de integração do backend rodam com
  fixtures próprias (`backend/src/test/resources/conteudo-fixture/`).
- 2026-12-27 — EVOLUCAO-1 — **Contrato da fase 1 escrito antes de codar** (doc 03 seção 9 +
  seção 5; doc 05 seções 2.1/3/4/6; `docs/sql/V4__cartoes.sql`), conforme o plano aprovado pelo
  Jorge. Decisões de design embutidas no contrato:
  1. **Cartões moram no arquivo do módulo** (chave opcional `cartoes`), não em arquivos
     próprios — mantém a regra "um arquivo por módulo" do doc 03 seção 5 e o validador já
     itera esses arquivos. Só módulos NORMAL têm cartões.
  2. **Tabelas novas `cartao` + `cartao_revisao` (V4) em vez de generalizar `revisao_item`** —
     a PK/FK de `revisao_item` é coberta por testes que passam (R14: não mexer no que está
     verde); generalizar exigiria alterar constraint + serviço + testes. Coluna nova
     `modulo.contexto_mercado` (nullable, texto livre).
  3. **Leitner reaproveitado com autoavaliação** (doc 03 9.4): cartão novo errado → caixa 1,
     certo → caixa 2; acertou na revisão → sobe caixa; caixa 5 acertou → dominado (sai).
  4. **Cartão não dá XP** (ferramenta de retenção; XP continua sendo dos exercícios — as
     fórmulas do doc 03 6.5 não mudam), mas **conta como dia de estudo para o streak** (6.7).
  5. `GET /api/cartoes/hoje`: vencidos (mais antigos primeiro) + completion com cartões novos
     de módulos que o usuário já iniciou (≥1 resposta); sem nenhum iniciado, de `N1-M01`.
     Limite 10, a mesma regra do doc 03 6.8 para exercícios.
  6. **Modo dia a dia = composição no frontend** (rota "Hoje"), sem endpoint agregador novo —
     evita acoplar serviços no backend; TanStack Query já paraleliza as chamadas.
  7. **Resumo semanal** = endpoint novo `GET /api/recap/semanal` (7 dias vs 7 anteriores;
     por módulo + destaques). Sem breakdown por conceito nesta versão (anotado como melhoria
     futura); `percentualAcerto` null quando não há respostas (sem divisão por zero).
  8. **Medidor de empregabilidade = só frontend** (mapeamento módulo→habilidade de júnior com
     base no doc 03 seção 8 + pesquisa do PLANO seção 2); nenhum endpoint novo.
  9. Códigos de cartão `NX-MYY-C##` nunca colidem com exercícios (`NX-MYY-NNN`); `resposta`
     do cartão é campo de gabarito (R9): só sai no `POST .../resposta`, depois de responder.
- 2026-12-27 — EVOLUCAO-1 — **Passo 3 implementado** (importador + validador de cartões).
  Detalhes sem-surpresa:
  1. `SeparadorDeGabarito.separarCartao` (novo): `codigo`/`pergunta`/`conceitos` → público;
     tudo que não é público (hoje: só `resposta`) → gabarito; defesa dupla se `resposta`
     aparecer no público → `IllegalStateException` na subida (mesma filosofia do
     `verificarVazamento` dos exercícios). `ConteudoImportador` faz upsert por `codigo`
     (idempotente) e o log de subida passou a reportar `cartoes: N`.
  2. `contextoMercado` do arquivo do módulo é gravado em `modulo.contexto_mercado`
     **somente quando declarado** (string não vazia): se um arquivo não trouxer o campo,
     o valor anterior é mantido — evita que a ordem de importação (`exemplos/` antes de
     `n1/`) apague contexto de outro arquivo quando `APP_CONTEUDO_INCLUIR_EXEMPLOS=true`.
  3. Validador (`validar_conteudo.py`): cartões conferem estrutura (código `NX-MYY-C##`
     com 01–99, pertencimento ao módulo, unicidade no arquivo, `pergunta`/`resposta` com
     mínimo 10 caracteres, pergunta terminando em interrogação, `conceitos` 1–4
     não vazios); módulo BOSS não pode ter cartões; **nada é compilado** (cartão não tem
     Java). Resumo passou a imprimir `Cartões: N` e, por arquivo, `+ N cartões`.
  4. Conteúdo de exemplo: `conteudo/exemplos/N1-M01-variaveis-tipos.json` ganhou
     `contextoMercado` + 2 cartões (`N1-M01-C01/C02`) e a cópia na fixture de teste é
     idêntica (hash conferido). Evidências: `mvnw test` **114/0**; scratch com cartões
     ruins disparou todas as checias; fixture e árvore inteira **APROVADO**
     (`61 arquivos | 720 exercícios | 2 cartões | 0 erros`).
- 2026-12-27 — EVOLUCAO-1 — **Passo 4 implementado** (`CartaoService` + `CartaoController`).
  Detalhes sem-surpresa:
  1. `hoje()` lê todas as `cartao_revisao` do usuário de uma vez: vencidos (≤ hoje) saem
     primeiro, em ordem; as vagas restantes são completadas com cartões **novos** (sem
     revisão) de módulos iniciados (≥1 `tentativa` — consulta nova
     `TentativaRepository.modulosComRespostaDoUsuario`), ordenados por `moduloCodigo` +
     `ordem`; sem módulo iniciado, de `N1-M01` (doc 03 9.5). Teto 10, a mesma regra dos
     exercícios (doc 03 6.8).
  2. `responder()` reaproveita `CaixasLeitner` sem alterá-la: errado → `erro(hoje)` (caixa 1);
     cartão novo certo → `acerto(hoje, 1)` (caixa 2); em revisão certo → `acerto(hoje, caixa)`;
     caixa 5 certa → linha apagada (`dominado=true`, `caixa=5`, `proximaRevisao=null` no DTO —
     o contrato doc 05 §4 não define essa combinação; leitura mais natural registrada aqui).
  3. Responder cartão **não toca `xp_total`**, mas atualiza streak/maior streak e chama
     `ConquistaService.verificarNovas` — conquistas de streak (SEQ_3/7/30) têm de disparar
     também em dia só de cartões (doc 03 9.4: "conta como dia de estudo"). O
     `CartaoResultadoDto` não tem campo de conquistas; elas aparecem no `/api/perfil`.
  4. `CartaoRespostaRequest.acertou` é `Boolean` (embrulhado) para distinguir "não informou"
     (422) de "errei" (`false`). O controller usa `@RequestBody(required = false)`: corpo
     ausente também cai em 422 (o contrato lista 200/404/422 — sem 400).
  5. R9: `GET /hoje` só carrega `pergunta`/`conceitos` do `publico`; `resposta` só sai no
     `CartaoResultadoDto`, depois de responder. Comprovado por teste (`doesNotExist` no JSON).
  Evidências: `mvnw test` **131/0** (12 `CartaoServiceTest` + 5 `CartaoControllerTest`);
  ao vivo: `GET /api/cartoes/hoje` → 200 `total=0` (o conteúdo real ganha cartões no item 6
  do PLANO), `POST /api/cartoes/N1-M01-C01/resposta` → 404 ProblemDetail; 711 exercícios, R9 ok.
- 2026-12-27 — EVOLUCAO-1 — **Passo 5 implementado** (`RecapService` + `RecapController`).
  Detalhes sem-surpresa:
  1. Período = últimos 7 dias **inclusive hoje** vs os 7 anteriores (doc 05 §4). Uma consulta
     só (`findByUsuarioIdAndCriadoEmGreaterThanEqualOrderByCriadoEmAscIdAsc`, nova em
     `TentativaRepository`) a partir do início do período antigo; os baldes são por dia local
     no fuso do projeto (`atZoneSameInstant(zona)`), igual ao resto do app.
  2. `percentualAcerto`/`percentual` seguem a convenção da trilha (`TrilhaService`:
     `(int) ((long) acertos * 100 / respondidos)`, 0..100 truncado) e são **nulos** sem
     respostas no período — sem divisão por zero (doc 05 §4).
  3. `porModulo`: só módulos com ≥1 resposta no período (módulo zerado não aparece), ordenados
     por código; `titulo` vem do catálogo (mesma fonte da trilha).
  4. `destaqueForte`/`destaqueFraco`: só entre módulos com ≥1 resposta; empate no percentual →
     mais respostas; ainda assim → código (determinístico). Com um único módulo no período ele
     é o mais forte e o mais fraco ao mesmo tempo — o contrato não define essa combinação,
     leitura mais natural registrada aqui.
  5. O doc 03 §9.5 fala em "foco da próxima semana", mas o contrato do doc 05 §4 não tem campo
     próprio para isso: o `destaqueFraco` cumpre esse papel (contrato manda).
  6. Incidente de processo (sem mudança de código): a 1ª rodada de testes falhou com
     `FATAL: sorry, too many clients already` porque o backend foi deixado rodando — a rotina
     do README manda pará-lo antes do `mvnw test`. Re-executada certo: verde.
  Evidências: `mvnw test` **138/0** (5 `RecapServiceTest` + 2 `RecapControllerTest`); ao vivo:
  `GET /api/recap/semanal` → 200 `{"inicio":"2026-12-21","fim":"2026-12-27","respondidas":0,
  "acertos":0,"percentualAcerto":null,"porModulo":[],"destaqueForte":null,"destaqueFraco":null,
  "anterior":{"respondidas":0,"percentualAcerto":null}}` (banco dev zerado pelo reset);
  711 exercícios, R9 ok.
- 2026-12-27 — EVOLUCAO-1 — **Passo 6 implementado** (frontend do modo dia a dia + lotes da
  auditoria; subpassos a–h, um commit cada). Decisões:
  1. **Fluxo de revelação do cartão (divulgação ao Jorge):** o PLANO (item 5) descrevia
     "pergunta → resposta → errei/acertei" (estilo Anki: ver a resposta antes de declarar).
     O contrato já implementado (doc 03 §9.2, R9 absoluta e `CartaoResultadoDto`) só revela a
     resposta **depois** do POST. R9 é absoluta → o fluxo implementado é
     **virar ("Virar cartão") → declarar ("Errei"/"Acertei") → POST → revela resposta +
     caixa/dominado/streak**. Mudar para o estilo Anki seria mudança de contrato (exigiria
     emendar R9/§9.2 + aprovação do Jorge) — registrada como pendência de decisão dele.
  2. **Rota `/hoje` + navegação:** o doc 04 §4.1 define "/" como a tela inicial (Trilha) —
     mudar a home seria mudança de contrato. Decisão: rota nova `/hoje` + item de navegação
     "Hoje" (ícone `Sun`) na **primeira posição**, **sem badge** (badge mudaria a lista de
     itens no meio da sessão — a `HojePage` tira um retrato da dose no montagem).
  3. **Composição da `HojePage`** (doc 03 §9.5): só chamadas existentes (`/api/cartoes/hoje`,
     `/api/revisao/hoje`, `/api/trilha` + `/api/modulos/{c}`, `/api/recap/semanal`); prática =
     módulo EM_ANDAMENTO, senão o primeiro DISPONIVEL; desafio do dia = chefe dele quando
     `bossLiberado && !bossAprovado` (`?fase=BOSS`); resumo semanal no fim da página. "3 a 5
     exercícios" do PLANO é **orientação**, não regra forçada (o limite de sessão 10 já existe).
     Responder cartão invalida `['perfil']` (streak/conquistas mudam o header — doc 03 §9.4).
  4. **Medidor de empregabilidade** (só frontend, doc 03 §9.5): 12 habilidades de vaga júnior
     (doc 03 §8 + pesquisa do PLANO §2) mapeadas nos módulos do `catalogo.json` real;
     habilidade coberta quando **todos** os módulos do mapeamento estão CONCLUÍDO; percentual =
     cobertas/12. Na `PerfilPage` (já consultava `['trilha']`).
  5. **Lote MENOR da auditoria** (`docs/auditorias/GERAL-2026-12-27.md` §3.3): código morto
     apagado após grep confirmar zero imports (`componentes/Cartao.tsx` inteiro,
     `ChipDificuldade`, `opcaoPorId`); "Streak"→"Sequência" (R10); opções travadas durante
     `verificando`; invalidação de `['perfil']`+`['trilha']` após verificar com sucesso
     (ExercicioPage + sessão de revisão); `aria-live` nas dicas via **região viva `sr-only`
     persistente** (announcer fora do fluxo visual — layout idêntico ao anterior);
     `formatarData` robusto extraído para `utils/formato.ts` (adotado também na RevisaoPage);
     copy do 404 clara + link "Ir para a Trilha" (`PaginaEmBreve` → `PaginaNaoEncontrada`).
  6. **Confirmação de saída na Revisão** (auditoria §3.3): o X (e a tecla `x`) da sessão de
     revisão saíam direto; agora abrem o mesmo `DialogoSaida` do ExercicioPage (extraído para
     `componentes/DialogoSaida.tsx`, usado pelas duas páginas). Mudança de comportamento
     esperada: o teste "sai da sessão pelo botão X" foi atualizado para o fluxo com diálogo
     (R14 — não é enfraquecimento, é o comportamento novo pedido pela auditoria; o teste
     continua cobrindo saída + hub, agora também "Continuar aqui").
  7. **Lote IMPORTANTE da auditoria** (§3.2): `cliente.test.ts` fixa o contrato com a API
     (8 testes: sucesso, 204 em `buscar`/`buscarOpcional`, ProblemDetail 404/409, rede →
     status 0, corpo quebrado); fluxos de erro em ExercicioPage (404 na carga + "Tentar de
     novo"; 409 ao verificar) e RevisaoPage (rede ao verificar); trap de foco na folha da
     TrilhaPage (Tab/Shift+Tab circulam dentro; foco entra ao abrir e **volta ao nó que
     abriu** ao fechar — antes só Escape).
  Evidências: frontend `npm test` **110/0** (22 arquivos; a baseline era 73 — +37 no passo:
  9 cartão, 10 HojePage, 6 medidor e 12 do lote IMPORTANTE: 8 cliente, 2 exercício, 1 revisão
  de rede, 1 trap; o teste de saída da revisão foi reescrito, não somado), `npm run lint` sem
  achados, `npm run build` ✓; ao vivo `GET /hoje` (Vite) →
  200; backend sem mudança desde o passo 5 (`mvnw test` 138/0 continua valendo). Conteúdo
  real ainda sem cartões (`total=0` até o item 7). Commits: `eaefd46` (a), `3b016af` (b),
  `c61b63c` (c), `3f5cbb9` (d), `76a16a4` (e), `4384efc`+`02c2b18` (f), `5b8f348` (g).
- 2026-12-27 — EVOLUCAO-1 — **Passo 7 implementado** (conteúdo: cartões + contexto de
  mercado; PLANO item 6). Decisões:
  1. **6 cartões por módulo NORMAL** (faixa do PLANO: 5–10). N1-M05 (rastreio de código)
     ficou com 5 — menos conceitos de teoria distintos. BOSS sem cartão (decisão da fase 1
     mantida).
  2. **Fidelidade do conteúdo:** antes de escrever, levantou-se os `conceitos` dos exercícios
     reais de cada módulo; cartões e `contextoMercado` (olhar de mercado/entrevista, PLANO §2)
     só tratam do que o módulo ensina — sem teoria genérica solta.
  3. **N5-M01 e N5-M02 inseridos via texto:** os dois arquivos têm formatação compacta em
     arrays de exercício (`{ "id": "A", ... }` numa linha); reescrita integral com
     `json.dumps(indent=2)` reformata conteúdo existente (86 linhas de diff fora do escopo —
     R6). Solução: inserir só linhas novas (`contextoMercado` após `descricao`; `cartoes`
     após `exercicios`), preservando o restante byte a byte. Nos outros 49 arquivos o
     round-trip JSON foi conferido como idêntico (reescrita não muda caractere algum do
     conteúdo existente). Evidência: `git diff --numstat` nos 51 arquivos com **0 deleções**.
  Evidências: validador da árvore inteira `Arquivos: 61 | Exercícios: 720 | Cartões: 307 |
  Erros: 0 | Avisos: 0 — RESULTADO: APROVADO` (307 = 305 de n1–n5 + 2 de `exemplos/`); banco
  após reinício do backend (`ApplicationRunner` reimporta): 305 cartões, 51 módulos com
  `contexto_mercado`; `GET /api/cartoes/hoje` → total 6 (`N1-M01-C01..C06` — fallback sem
  módulo em andamento); `GET /api/modulos/N1-M01` com `contextoMercado`. Pendências do passo
  6 seguem abertas para o Jorge: fluxo de revelação estilo Anki (decisão de contrato) e o
  bônus +200 em BOSS. Commits: `3b43eea` (N1/N2), `1314cf2` (N3), `b5d41e8` (N4), `f76b9a4`
  (N5) + docs.
- 2026-12-27 — EVOLUCAO-2 (Fase 2) — **Passo 1: Judge0 CE no ar** (infra; roadmap F12 passo 1).
  Contexto: o bloqueio antigo ("Judge0 1.13.x costuma exigir cgroup v1") foi retestado no
  ambiente atual (Docker Desktop 29.10 + WSL2, cgroup v2) e **resolvido sem fork**:
  1. **Judge0 CE 1.13.1** (imagem oficial `judge0/judge0:1.13.1`, do release zip oficial) em
     `C:\Users\JORCARD_DEV\judge0\judge0-v1.13.1\` — fora do repo porque o `judge0.conf`
     contém senhas (R7). Stack: server + workers + `postgres:16.2` + `redis:7.2.4`; porta
     2358 mapeada **só para `127.0.0.1`** (roadmap F12: nunca expor); `restart: always`
     (sobe junto com o Docker Desktop). Fonte oficial clonado em `...\judge0-src` (referência).
  2. **cgroup v2 via workaround da issue oficial fechada #567** (conferido no fonte,
     `app/jobs/isolate_job.rb` linha 56): `ENABLE_PER_PROCESS_AND_THREAD_TIME_LIMIT=true` +
     `ENABLE_PER_PROCESS_AND_THREAD_MEMORY_LIMIT=true` fazem o isolate 1.8.1 rodar **sem
     `--cg`** (limites por RLIMIT_AS em vez de cgroups); mais `/box` provisionado no boot
     (command wrapper no compose). A issue aberta #543 (suporte oficial a cgroup v2) segue sem
     previsão; o PR #610 (isolate 2.7) não foi mergeado.
  3. **Memória: os 128 MB do roadmap são inviáveis para Java.** Medição na própria imagem:
     OpenJDK 13 reserva ~3,3 GB de espaço de endereçamento **virtual** por padrão
     (`CompressedClassSpaceSize=1 GiB` + `ReservedCodeCacheSize=240 MB` + `MaxHeapSize≈1,94 GB`);
     `ulimit -v` 2G falha (metaspace), 4G falha (EAGAIN ao criar threads), 5G passa (javac+java).
     Decisão: `MEMORY_LIMIT`=`MAX_MEMORY_LIMIT`=`5242880` (5 GiB) — só reserva virtual
     (`vm.overcommit_memory=1` na VM); o RSS real de um programa simples medido: 38416 KB.
     Desvio do roadmap registrado; limites por exercício continuam possíveis via API
     (`memory_limit` por submission).
  4. **Endurecimento/ajustes**: `JUDGE0_TELEMETRY_ENABLE=false`; `ALLOW_ENABLE_NETWORK=false`
     (roadmap: sem rede); `COUNT=2` (o default seria 2×nproc=32 workers — inviável com a RAM
     livre da máquina); senhas aleatórias de 32 chars para postgres/redis (nunca impressas nem
     versionadas); stack inteira mede ~421 MiB de RAM (docker stats).
  5. **Armadilhas registradas** (custaram tentativas): (a) chamadas à API só via `127.0.0.1` —
     `localhost` resolve `::1` no .NET/PowerShell e a porta é mapeada só em IPv4 (falhas com o
     servidor saudável); (b) Java = `language_id` **62** (OpenJDK 13.0.1) — filtro por nome
     "-like *Java*" também casa "JavaScript" (id 63); (c) o server re-seeda as 89 linguagens
     a cada boot (~3 min na primeira subida, <1 min quando o banco está quente) — pollar
     `system_info` antes de submeter.
  Evidência: submissão `cfbd0dd1-2978-41f8-835e-4967abea878a` (Java, soma 3+5 via stdin) →
  `status id=3 Accepted`, `stdout "8"`, `time 0.077s`, RSS 38416 KB; `memory_limit` carimbado
  `5242880` na submission. Próximo passo da Fase 2: tipo `CODIGO` + `ExecutorDeCodigo`
  (mudança de contrato → docs 03/05 + este arquivo antes de codar).
- 2026-12-27 — EVOLUCAO-2 (Fase 2) — **Passo 2.1: contrato do `CODIGO`** (docs 03/05 +
  este arquivo, ANTES de codar — exigência do próprio roadmap F12). Base: roadmap F12
  itens 2–3, PLANO-EVOLUCAO Fase 2 e aceite do Jorge ("sim", 2026-12-27). Decisões:
  1. **Formato:** `esqueleto` (público) + `casos` no gabarito, cada um
     `{entrada, saidaEsperada, visivel}`. O importador deriva `casosVisiveis` para o
     público (os `visivel: true`, sem a chave). Fonte única no conteúdo: só `casos`
     (sem duplicação entre visíveis e totais).
  2. **Dois endpoints, papéis separados:** `POST /execucoes` (botão Executar; roda só os
     casos visíveis; sem correção, sem XP, sem revisão, não conta como resposta) e
     `POST /respostas` extendido (correção com todos os casos; errou → Leitner como
     qualquer tipo). `AvaliadorDeResposta` continua puro (6 tipos); a orquestração da
     execução fica no serviço de respostas.
  3. **Casos ocultos** devolvem só `numero` + `passou` (+ `mensagem` quando falham);
     nunca entrada/saída (roadmap F12 item 3). `codigoReferencia` só no `ResultadoDto`,
     depois da resposta (padrão `codigoCorrigido`; R9).
  4. **Java 13:** o Judge0 1.13.1 só oferece OpenJDK 13.0.1 (`language_id` 62 — conferido
     ao vivo em `/languages` na stack do passo 1); código de exercício (esqueleto +
     referência) precisa compilar em Java 13 — o validador garante com `javac
     --release 13`. Sem `record`, text block, switch expression ou pattern matching.
  5. **Limites por submissão:** CPU 2 s (roadmap), wall 5 s, memória 5 GiB de endereçamento
     (desvio dos 128 MB do roadmap — JVM não inicia com menos; medição do passo 1), sem
     rede, código ≤ 10000 caracteres. Judge0 indisponível → `503` (`judge0_indisponivel`),
     nunca 500 com stack trace.
  6. **Comparação de saída:** normalizar (CRLF→LF, remover espaços em branco do fim) e
     igualdade exata — mesma regra no validador e no backend (evita falso negativo por
     `\n` final; não altera a regra dos outros tipos).
  7. **Sem migração:** a V1 já aceita `'CODIGO'` no check de `exercicio.tipo` e o enum
     `TipoExercicio` já tem a constante (verificado no código e no SQL — a F12 foi
     planejada desde a F1).
  8. **Simplificação registrada (single-user):** `/execucoes` sem rate limit próprio nesta
     fase; retomar na Fase 5 (multiusuário + rate limit, doc 06 §6).
  9. **Abrangência do conteúdo:** a meta do PLANO ("≥ 1 escreva você por módulo") aplica-se
     aos módulos de **Java puro** — módulos de framework/infra (0% de código na mistura,
     doc 03 §3) não comportam execução (não se testa Dockerfile/HTTP/SQL via Judge0 Java).
     Lotes: N1 e N2 primeiro; depois N3–N5.
- 2026-12-27 — EVOLUCAO-2 (Fase 2) — **Passo 2.2: CODIGO no backend** (implementação;
  commit `05294e4`). Decisões de implementação (contrato já fixado no passo 2.1):
  1. **Validação estrutural vive no `SeparadorDeGabarito`** (classe pura, ponto único
     de passagem do conteúdo na importação): CODIGO exige `esqueleto` e
     `solucaoReferencia` preenchidos, `casos` não vazio, cada caso com `entrada` e
     `saidaEsperada` texto (vazio vale) e `visivel` booleano, e **ao menos 1 caso
     visível** (o botão Executar precisa de alvo). Validação semântica (compilar e
     rodar a referência contra os casos) continua com o validador de conteúdo (R15,
     passo 2.5).
  2. **`casosVisiveis` é derivado, nunca digitado:** o autor escreve só `casos`
     (com `visivel`); o separador filtra os visíveis, mantém só `entrada` +
     `saidaEsperada` e descarta a chave `visivel`. Campos extras dentro de um caso
     ficam só no gabarito (princípio existente: nada vaza, nada se perde).
  3. **Verificação de vazamento evoluiu de contenção de texto para estrutural:**
     percorre o `publico` checando chaves proibidas a qualquer profundidade, com
     whitelist `entrada`/`saidaEsperada` somente dentro dos itens de `casosVisiveis`.
     Garantia idêntica para os 6 tipos existentes (todos os testes antigos passaram
     inalterados). A contenção de texto também rejeitava o nome de um campo dentro
     de um valor string (ex.: linha de `linhas` contendo a palavra `"saidaEsperada"`)
     — isso não é vazamento: o que o frontend lê são chaves.
  4. **`esqueleto` entra em `CAMPOS_PUBLICOS`**; `casos` segue inteiro para o
     gabarito (com os ocultos). `ExercicioDto` ganhou `esqueleto` + `casosVisiveis`
     (record `CasoVisivelDto` aninhado); `montarDto` preenche só para CODIGO
     (null nos demais tipos → omitido pelo `@JsonInclude(NON_NULL)`).
  5. **`AvaliadorDeResposta` intacto** (segue puro, 6 tipos): a orquestração da
     execução CODIGO vem no passo 2.3 via `ExecutorDeCodigo`. Até lá, não existe
     caminho de resposta para CODIGO (nenhum conteúdo do tipo até o passo 2.6).
  6. **Sem migração e sem mudança no `ConteudoImportador`:** a divisão acontece
     inteira no separador; o importador já chama `separar()` para todo exercício.
  Evidência: `mvnw test` **145/0** (era 138; +7 testes: 5 do separador, 2 do
  serviço); stack reiniciada com o conteúdo real — 711 exercícios + 305 cartões +
  51 contextos importados com o novo separador (a varredura estrutural rodou nas
  711 sem exceção); backend 8080 e frontend 5173 no ar.
- 2026-12-27 — EVOLUCAO-2 (Fase 2) — **Passo 2.3: execução de CODIGO no backend**
  (implementação + testes; commits `3841f21` 2.3a, `4350a8d` 2.3b, `9701c9f` 2.3c).
  Decisões:
  1. **Formatos do Judge0 verificados empiricamente** (submissões reais contra o
     1.13.1 + leitura do código-fonte oficial, nada de chute): status vem como
     objeto `{id, description}`; `time` chega como **string** ("0.081") e
     `memory` como inteiro em KB; campos de texto viajam em base64 **com quebras
     de linha** (Ruby `Base64.encode64` quebra a cada 60 chars → decodificar com
     `Base64.getMimeDecoder()`); erro de compilação → status 6 com a mensagem do
     javac em `compile_output` (ecoando a linha da fonte); exceção não tratada ou
     `System.exit(n)` → status 11 (NZEC) preservando stdout parcial; TLE → status
     5 com `stdout` null; status 13 (Internal Error) → tratado como
     indisponibilidade (503), não como erro do usuário.
  2. **API sem autenticação:** o conf oficial vem com `AUTHN_TOKEN`/`AUTHZ_TOKEN`
     vazios e as rotas `create`/`show` não passam por `authorize_request` (só
     index/destroy passam) — a senha de 32 chars do passo 1 é só do banco. O
     cliente não envia header nenhum.
  3. **`wait=true` inline + poll defensivo:** com `wait=true` o resultado volta
     no próprio POST (201); se ainda vier fila/processing (status 1/2), poll de
     `GET /submissions/{token}` a cada 500 ms × 20 tentativas e depois 503.
     `enable_network` **não é enviado** (`ALLOW_ENABLE_NETWORK=false` → campo
     ausente = isolate sem `--share-net`, rede desligada).
  4. **Uma submissão por caso** (stdin = `entrada` do caso; string vazia funciona:
     `Base64Service.decode("")` → `""` no Judge0). Erro de compilação
     curto-circuita os casos restantes (mesma fonte, mesmo erro —
     `erroCompilacao` preenchido uma única vez). Status → mensagem curta em
     português **sem acento** nas string literals (convenção do projeto; o
     javadoc leva acento normally).
  5. **Nunca logar código nem stdout** (doc 05 §7): em debug só o número do caso
     e o id do status.
  6. **Dois construtores → `@Autowired` no de `@Value`:** sem a anotação o Spring
     reclama "No default constructor found" (72 erros de contexto na primeira
     rodada). O construtor `ExecutorDeCodigo(RestClient)` é package-private para
     os testes injetarem `MockRestServiceServer.bindTo(RestClient.Builder)`
     (API do Spring 7: `expect()` exige um `RequestMatcher` — não existe
     `expect()` sem argumento).
  7. **RestClient com `SimpleClientHttpRequestFactory`:** connect 2 s / read 15 s
     (read maior que o wall time de 5 s para cobrir o `wait=true` inline).
     `RestClientException` (conexão recusada, timeout, 5xx) →
     `Judge0IndisponivelException` → 503 + `codigoErro: judge0_indisponivel`
     (`TratadorDeProblemas`).
  8. **(2.3b) Rota CODIGO dentro de `RespostaService`:** não passa pelo
     `AvaliadorDeResposta` (doc 05 §6); `correto = compilou && todosPassaram`
     sobre **todos** os casos do gabarito (inclusive ocultos); a tentativa grava
     `{"codigoFonte": "..."}` em `resposta`; `respostaCerta` ganhou guarda de
     campo ausente/nulo (gabarito CODIGO não tem `respostaCorreta`);
     `codigoReferencia` = `solucaoReferencia` só no `ResultadoDto`, depois de
     responder (R9).
  9. **(2.3b) Oculto nunca vaza:** `mapearResultadosPorCaso` — caso oculto devolve
     só `numero` + `passou` (+ `mensagem` curta quando falha); visível traz
     entrada/saidaEsperada/saidaUsuario/tempoMs/memoriaKb. Travado por teste
     (`assertNull` em tudo que não pode vazar).
  10. **(2.3b) Validação duplicada de propósito:** `MAX_CODIGO_FONTE` (1 a 10000)
     existe em `ExercicioService` e em `RespostaService` — cada endpoint valida a
     própria entrada; uma classe só para uma constante não valeria a dependência.
  11. **(2.3b) `@RequestBody(required = false)` em `/execucoes`:** corpo ausente
      vira `RespostaInvalidaException` (422 "Envie o codigoFonte..."), não 400.
  12. **(2.3b) HTTP dentro de `@Transactional` tolerado:** usuário único, Judge0
      local; transação fica aberta mais tempo se o Judge0 demorar — retomar na
      Fase 5 (multiusuário), junto do rate limit (item 8 do passo 2.2).
  13. **(2.3c) Testes:** `ExercicioControllerTest` (@WebMvcTest com serviços
      mockados: 200 com/sem compilação, 404, 422, 503 + `codigoErro` no JSON) +
      CODIGO em `ExercicioServiceTest` (`@MockitoBean ExecutorDeCodigo`: só os
      casos visíveis vão ao Judge0, validações 1..10000 sem tocar o executor,
      404) e em `RespostaServiceTest` (certa → XP 11 + streak + `codigoReferencia`
      + oculto só com numero/passou; errada → caixa 1 + oculto sem vazar;
      não compila → reprova; inválida → 422 sem tocar o Judge0). R14: nenhum
      teste enfraquecido — a única correção de teste foi import estático do
      Mockito escrito sem o `static` (erro de compilação, não de asserção).
  Evidência: `mvnw test` **163/0** (era 150 após 2.3a: +5 controller, +4
  exercício, +4 resposta). **Smoke ao vivo contra o Judge0 real** (exercício
  sintético `SMOKE-COD1` inserido via psql e removido no fim): código certo
  (n×2) → `/execucoes` 200, 2/2 passaram (~85 ms, ~38 MB); código errado (n×3)
  → 200, 0/2 com mensagem de divergência; código que não compila → 200,
  `compilou=false` com a mensagem do javac; `/respostas` certa → `correto=true`,
  XP 11, streak 1, `codigoReferencia` presente, `respostaCorreta` null, caso
  oculto só com numero+passou; errada → `correto=false`, caixa 1, oculto sem
  entrada/saída; `/execucoes` em exercício não-CODIGO → 422, inexistente → 404,
  corpo vazio → 422. Banco voltado ao estado pré-smoke (711 exercícios,
  XP/streak 0).
- 2026-12-27 — EVOLUCAO-2 (Fase 2) — **Passo 2.4: frontend CODIGO** (implementação;
  commits `663b724` 2.4a, `255a0b1` 2.4b, `16181cb` 2.4c, `714e221` 2.4d). Decisões:
  1. **`monaco-editor` 0.58.0 direto** (não `@monaco-editor/react`): menos uma camada
     de dependência, tudo empacotado **local** (zero CDN — o estudo funciona offline)
     e código explícito que o Jorge consegue ler. O worker entra pelo import `?worker`
     do Vite (`monaco-editor/editor/editor.worker?worker` — o exports map do pacote
     reescreve para `esm/vs/`); `self.MonacoEnvironment` é definido antes do primeiro
     `create` (tipagem global verificada em `editor.api.d.ts`).
  2. **Chunk lazy:** `ConteudoDoExercicio` importa `DesafioDeCodigo` com `React.lazy`
     + Suspense (fallback = `Esqueleto`) — o Monaco só é baixado quando um exercício
     CODIGO aparece; os outros 6 tipos nem pagam por ele. Cumpre o "code splitting do
     editor" que a F12 tinha registrado como N/A.
  3. **Tema `javaquest`** (base vs-dark + tokens do `index.css`: fundo #0f151d, texto
     #e6edf3, cursor #f89820, números de linha #8b9bb0) via `defineTheme` dentro do
     efeito de criação — redefinir o mesmo nome é sobreescrita segura (HMR/múltiplas
     montagens). Sem tema claro (F13 já registrou que não implementou).
  4. **Editor criado uma vez:** `valor` é o valor inicial; trocar de exercício remonta
     o componente (`key={exercicio.codigo}` no pai); `readOnly` alterna via
     `updateOptions` sem recriar (perder o cursor a cada tecla seria inaceitável).
  5. **Rótulo do tipo: "Escreva o código"** (doc 03: "Escreve o Java a partir de um
     esqueleto"), substituindo "Código" em `rotulos.ts`.
  6. **Estado dono da página** (`ExercicioPage` e `RevisaoPage` com a mesma wiring):
     `codigoFonte` inicia no `esqueleto` a cada exercício novo; digitar descarta o
     resultado da execução anterior; **Executar** → `POST /execucoes` `{codigoFonte}`
     (sem XP, sem revisão); **Verificar** envia `{codigoFonte, dicasUsadas, tempoMs}`
     (sem a chave `resposta`) e só habilita com código não vazio (trim).
  7. **Guarda de atalhos de teclado:** com o foco em INPUT/TEXTAREA/contentEditable ou
     dentro de `.monaco-editor`, os atalhos da sessão (x/d/v/f/1–4/Enter) são
     ignorados — o Monaco usa um textarea escondido para digitar, e sem a guarda
     digitar "x" abriria o diálogo de saída no meio do código.
  8. **Feedback CODIGO:** "Resultado dos casos" sempre visível (oculto só com
     numero/passou/mensagem); **solução de referência apenas no erro** — o backend a
     envia sempre depois de responder (`solucaoReferencia`), mas o frontend segue o
     padrão do `codigoCorrigido`: no acerto, a solução do próprio usuário já está na
     tela e a comparação vira ruído.
  9. **(2.4d) `RevisaoPage` incluída no passo:** item CODIGO no caderno de erros seria
     inrespondível sem a mesma wiring (Verificar travado para sempre, editor sem
     dono) — estado, Executar, Verificar por tipo, guarda de atalhos e reset por
     item espelham a sessão regular.
  10. **Testes com stubs (Monaco nunca entra no jsdom):** `EditorDeCodigo.test`
      mocka `monaco-editor` (editor fake que captura `onDidChangeModelContent`);
      testes de página mockam o módulo inteiro `DesafioDeCodigo` (textarea + botão
      Executar + resumo da execução). Lição registrada: com **import estático**, os
      side effects do módulo do componente rodam antes de os mocks externalizados
      do Vitest serem aplicados — por isso `MonacoEnvironment`/`defineTheme` vivem
      dentro do efeito de criação, não no topo do módulo.
  Evidência: `npm test` **129/0** (era 110: +4 `EditorDeCodigo`, +9
  `DesafioDeCodigo`, +2 `ExercicioPage`, +2 `PainelDeFeedback`, +2 `RevisaoPage`),
  `tsc -b` limpo, oxlint limpo. Próximo: passo 2.5 (validador CODIGO + exemplo em
  `conteudo/exemplos/`).
- 2026-12-27 — EVOLUCAO-2 — **Decisões pendentes do Jorge: as duas respondidas** (fecha as
  pendências do EVOLUCAO-1 passo 6, item 1, e a nota do passo 7):
  1. **Fluxo de revelação do cartão: "virar → declarar → revelar" confirmado** (R9
     absoluta). **Sem mudança de código** — o fluxo implementado desde o passo 6 é
     exatamente esse (`CartaoDeTeoria`: frente → "Virar cartão" → "Errei"/"Acertei" →
     POST → revela resposta + caixa/streak). Estilo Anki ficou descartado pelo Jorge.
  2. **Bônus +200 XP ao concluir módulo BOSS: confirmado ("sim")** — o comportamento já
     existia (`RespostaService.BONUS_NIVEL = 200` para módulo tipo BOSS, contra
     `BONUS_MODULO = 50` do NORMAL); agora está **travado por teste**:
     `bossDeNivelConcluidoDaBonusDe200` em `RespostaServiceTest`. Cenário: N1-M01 vira
     tipo BOSS dentro do teste (é o primeiro da trilha, sempre disponível, e para módulo
     BOSS o boss liberado = módulo disponível — sem exigir os regulares); 10 boss
     sintéticos; 7 acertos (mínimo do boss de nível) + últimos 3 errados. A última
     resposta errada não dá XP, então o `xpGanho` final é o bônus puro: **200 exatos**.
     Helper `criarBossDoModulo` agora formata o código com `%02d` (B01..B05 inalterados
     para os testes existentes; B06..B10 novos).
  Evidência: `mvnw test` **164/0** (era 163; `RespostaServiceTest` 16/0). Rotina de
  backend completa (parar → reset de schema → suíte → reset → religar a stack).
- 2026-12-27 — EVOLUCAO-2 — **Passo 2.5: validador CODIGO + exemplo** (R15). Decisões:
  1. **Esquema CODIGO espelha o contrato** (doc 05 §3/§4 + `SeparadorDeGabarito.validarExercicioCodigo`):
     `esqueleto` ≤ 40 linhas e `solucaoReferencia` ≤ 60 (doc 03 §5), ambas com `class Main`
     (o Judge0 salva o arquivo como `Main.java` — conferido empiricamente no passo 2.3:
     classe com outro nome não compila) e sem recursos proibidos; `casos` com
     `entrada`/`saidaEsperada` (texto; vazio vale, igual ao separador) + `visivel`
     booleano e ≥ 1 visível (o botão Executar precisa de alvo); campos de outros tipos
     (`opcoes`, `codigoFonte`, `respostaCorreta`, `saidaEsperada` de topo, `linhas`,
     `ordemCorreta`, `codigoCorrigido`, `linhaDoBug`, `trecho`, `deveCompilar`) vetados.
  2. **`System.in` liberado só no CODIGO:** `PROIBIDOS_CODIGO` = `PROIBIDOS` menos
     `System\.in` (doc 03 §5: "a entrada do usuário é o coração do exercício"). Bateria
     negativa confirma os dois lados: solução com `Scanner(System.in)` passa; com
     `System.exit` reprova.
  3. **Java 13 garantido por compilação, não por regex:** a referência compila com
     `javac --release 13` (record Java 16 → "records are not supported in -source 13";
     `var` Java 10 passa — conferido empiricamente no JDK 21.0.12.1 local; suporte a
     `--release 13` também confirmado antes de codar).
  4. **Execução: um processo por caso.** stdin = `entrada` bruta, sem newline extra
     (espelho do backend, que manda o stdin direto ao Judge0); stdout comparado com a
     semântica do contrato (`normalizar_saida`: CRLF→LF + trim do fim, igual a
     `ExecutorDeCodigo.normalizar`) e não com o `normalizar()` dos outros tipos (que
     também remove branco do começo de cada linha). `encoding="utf-8"` na execução
     local (JDK 21 padrão UTF-8 pelo JEP 400); conteúdo CODIGO deve usar ASCII em
     entrada/saída para não depender de locale.
  5. **Exemplo `N1-M04-004`** (CODIGO — soma de 1 a n; visíveis 5→15 e 10→55, oculto
     1→1) em `conteudo/exemplos/N1-M04-lacos.json`: exercita o caminho novo do
     validador e serve de modelo para o passo 2.6. O `esqueleto` compila sozinho
     (imprime 0 — quem resolve completa o laço).
  6. **Fixtures de teste do backend NÃO sincronizam** (decisão): `ConteudoImportadorTest`
     trava "9 exercícios" e a fixture é a cópia congelada da F2–F6 (motivo já registrado
     no `application.properties` de teste, agora com nota do congelamento). Sincronizar
     obrigaria auditar todos os testes de serviço; o alvo do passo é o validador.
  7. **Duplicidade:** o hash de duplicidade por `codigoFonte` não cobre CODIGO (que não
     tem esse campo); enunciados de CODIGO continuam na checagem de repetição. Solução
     de referência repetida entre exercícios CODIGO não é detectada — aceito (conteúdo
     autoral por módulo; reforçar seria reestruturação fora do passo).
  Evidência: validador no arquivo novo (4 exercícios, APROVADO) + árvore inteira
  (**61 arquivos | 721 exercícios | 307 cartões | 0 erros | 0 avisos — APROVADO**;
  `CODIGO=1` na contagem por tipo) + bateria negativa **9/9** (saída errada pega, record
  reprova no release 13, `class Main` ausente, todos os casos ocultos, `visivel` ausente,
  campo de outro tipo, `System.exit`, `System.in` permitido, esqueleto de 41 linhas).
  Backend/frontend não tocados (nenhuma suíte Java/JS rodada; fixture congelada — só um
  comentário em `application.properties` de teste).
- 2026-12-27 — EVOLUCAO-2 (Fase 2) — **Passo 2.6: conteúdo CODIGO em lotes**
  (27 exercícios "escreva você" — 1 por módulo de Java puro). Decisões:
  1. **Inserção = append no fim do array `exercicios`** (ordem por índice →
     último da fase NORMAL; grupo boss intocado). Âncora única conferida
     arquivo a arquivo nos 27 (`    }` / `  ],` / `  "cartoes": [`); edição
     por text surgery preservando CRLF e formato do repo (arquivos N5 são
     sensíveis — nunca reescrever o arquivo inteiro via json.dump).
  2. **Código Java 100% ASCII** (strings e comentários de esqueleto/solução):
     elimina variável de encoding entre javac local e Judge0 e no decode do
     stdout. Acentos ficam só nos textos do JSON. (O Judge0 até suporta
     acento em source/stdout — bytes UTF-8 verificados em 2026-12-27 — mas
     ASCII remove a variável de vez.)
  3. **Gerador espelha o validador** (script de temp, fora do repo — R3):
     `javac -encoding UTF-8 -proc:none --release 13` + `java -Xmx128m -Xss1m`,
     um processo por caso com a entrada bruta no stdin; `saidaEsperada` =
     `normalizar_saida(stdout)` da execução REAL (R15). Porta de qualidade
     extra: o esqueleto também compila (o validador não checa isso). Dois
     fluxos: tudo em memória (compila + executa + unicidade de enunciado
     contra a árvore) e só então grava; qualquer falha → nada gravado.
  4. **N5-M01-011 sem comparações dependentes do pool** — armadilha empírica
     pega pela execução real: a versão original imprimia `doScanner ==
     internada` e deu `true` para "java"/"abacate" e `false` para "ola",
     porque `intern()` devolve o próprio receiver quando o valor ainda não
     está no pool — o resultado depende do estado interno do JVM (não
     determinístico entre palavras/JDKs; viola doc 03 §5). Reformulado para
     comparar com o `novo String` (que nunca entra no pool): `false`/`false`/
     `true` garantidos; o pool segue na explicação.
  5. **Concorrência em thread única** (doc 03 §5: CODIGO "sem threads"):
     N4-M03 pratica `AtomicInteger` e N5-M02 `LongAdder` de forma
     determinística; o cenário multithread (por que a API existe) vai na
     explicação.
  6. **Entrada só com int/String** (sem `nextDouble`): o locale do Scanner
     varia entre JVMs (local aceitou "2.5" — locale US; o do Judge0 é
     desconhecido) — ambiguidade evitada por design.
  7. **`docs/plano-modulos/` intocado**: os 58 planos já existem (F2–F6);
     este lote é rastreado pela tabela do PROGRESSO (sem arquivos novos — R3).
  Evidência: árvore **61 arquivos | 748 exercícios | 307 cartões | 0 erros |
  0 avisos — APROVADO** (`CODIGO=28`: 27 do lote + 1 exemplo); **Judge0 real
  81/81 casos** Accepted nas 27 soluções (49 s); backend religado e o upsert
  do importador trouxe o lote ao banco: **738 exercícios, 27 CODIGO**
  (exemplos não são importados — as contagens batem).
- 2026-12-27 — EVOLUCAO-2 (Fase 2) — **Passo 2.7: docs finais + relatório da
  fase** (fechamento da EVOLUCAO-2). Decisões:
  1. **F12 marcada [x] no PROGRESSO:** o escopo do roadmap antigo ("editor de
     código com execução via Judge0") é exatamente o que a EVOLUCAO-2
     entregou (Monaco + sandbox + tipo CODIGO + conteúdo) — marcada como
     entregue, não apagada (histórico preservado).
  2. **Tabela de status do PLANO-EVOLUCAO:** Fase 1 passou a CONCLUÍDA (estava
     "EM ANDAMENTO" desde o fechamento da EVOLUCAO-1 — a tabela não tinha sido
     atualizada; a seção dela já estava encerrada) e a Fase 2 como CONCLUÍDA
     (2026-12-27).
  3. **Tabela de contagem de conteúdo atualizada** (PROGRESSO): 162/189/131/
     134/122 por nível (total **738** no banco), incluindo os 27 CODIGO do
     passo 2.6; nota de que a árvore validada soma 748 (os 10 de
     `conteudo/exemplos/` não são importados).
  4. **README:** nota do fluxo CODIGO no site na seção Judge0 (editor Monaco
     → `POST /api/execucoes` → sandbox via `app.judge0`; Judge0 fora do ar →
     503 `judge0_indisponivel`; correção com casos ocultos só via
     `POST /api/respostas` — R9).
  Sem mudança de código neste passo (suítes não rerodadas). Evidência:
  validador na árvore rerodado como evidência final da fase (**748
  exercícios APROVADO**) + commit do passo + árvore git limpa.
- 2026-12-31 — AUDITORIA (qualidade, fora do PLANO-EVOLUCAO) — **Rotina de teste que não
  apaga o progresso do usuário.** A rotina do README (reset de schema) apagaria tentativas/
  XP reais — risco demonstrado nesta sessão (o Jorge tinha 31 tentativas/800 XP; às 12:52
  ocorreu uma 32ª resposta real no site no ar — `N1-M02-011`, +41 XP — já incluída no
  backup das 12:53:07, antes de parar o backend e antes da suíte). Novo procedimento
  verificado: (1) `ferramentas/backup.ps1` antes de tudo (proteção); (2) `CREATE DATABASE
  javaquest_test` no container; (3) `mvnw test` com `DB_URL` do ambiente apontando para lá —
  **variável de ambiente vence o `.env` importado** (ordem do Spring Boot: OS env acima de
  config data), então `${DB_URL}` resolve para o banco de teste; (4) conferir o banco dev
  intocado e dropar o de teste. Evidência: `Tests run: 164, Failures: 0` com Flyway do zero
  + 9 fixtures no `javaquest_test`; banco dev manteve 738/305/2 (única mudança: a tentativa
  #32, prévia à suíte). Alternativa considerada: reset + restore do dump (mais pesada e com
  risco de restore). Documentado no README (seção da rotina de testes). Detalhes:
  `docs/auditorias/GERAL-2026-12-31.md`.
- 2026-12-31 — AUDITORIA — **Prefixo de commit `auditoria:`** — a sessão não é fase do
  roadmap nem do PLANO-EVOLUCAO (precedente: a EVOLUCAO-0 usou `evolucao-0:` + `docs:`).
- 2026-12-31 — AUDITORIA — **Drift de documentação corrigido (8 itens MINOR)**: baselines do
  README (138→164 backend; 22/110→24/129 frontend), contagens (validador 720→748; importação
  711/720→738/748 — `exemplos/` hoje tem 10 exercícios), endpoints (`POST /api/execucoes` →
  `POST /api/exercicios/{codigo}/execucoes`; `POST /api/respostas` →
  `POST /api/exercicios/{codigo}/respostas` — conferido no `ExercicioController` + frontend;
  causa raiz: a entrada 2.7 deste arquivo usou as formas abreviadas), tabela da API +4
  endpoints (execucoes, cartoes/hoje, cartoes/resposta, recap/semanal), porta 8081→8080
  (README 3 linhas + `roteiro-api.http` 18 requisições — armadilha já registrada no PLANO §4;
  o 8081 das notas de porta ocupada é proposital), `.serena/` no `.gitignore`. Causa raiz das
  baselines/contagens: EVOLUCAO-1/2 crescaram suítes e conteúdo mas o README só acompanhou a
  nota do Judge0 (passo 2.7) — lição: atualizar baselines do README a cada fase que muda
  suítes/conteúdo. Nenhum código alterado.
- 2026-12-31 — AUDITORIA — **Aviso de chunk do Vite é esperado, não regressão:** o chunk
  `DesafioDeCodigo` tem 4.083 kB porque o Monaco é empacotado **local** (decisão EVOLUCAO-2
  2.4 — zero CDN/offline) e é **lazy** (só baixa em exercício CODIGO); o bundle inicial é
  304,70 kB (gzip 96,40 kB). Nenhuma ação — as alternativas (CDN ou split maior do Monaco)
  contrariam a decisão "local" registrada.
- 2026-12-31 — BUG — **Botão "morto" após concluir os regulares corrigido: `verificar()` do
  `ExercicioPage` passa a invalidar `['modulo']` também.** Relato do Jorge: ao terminar
  12/12 regulares do N1-M02, "Próxima sessão" em "Sessão concluída" não fazia nada, enquanto
  "Voltar à trilha" funcionava. Causa raiz: o desbloqueio do chefe (`bossLiberado`) acontece
  exatamente na última resposta regular, mas o cache `['modulo']` da página não era
  invalidado (`chefePendente` ficava com `bossLiberado: false` velho) → o banner "Chefe do
  módulo liberado" nunca aparecia e "Próxima sessão" remontava o mesmo resumo 0/0 (a folha da
  trilha recarrega ao abrir — por isso o Jorge encontrou o chefe voltando para a trilha).
  Fix: uma linha em `verificar()` + teste de regressão (RED → GREEN); suíte 130/0, lint e
  build ok; backend intocado; commit `8407967` (prefixo `bug:`). Conferência ao vivo
  (Playwright, só navegação — nenhuma tentativa gravada, progresso do Jorge intocado): todos
  os botões obedecem aos endereços designados (trilha → folha → cartão → questão `012`;
  diálogo "Sair da sessão"; CTAs de Hoje; 0 erros de console). Achados reportados mas NÃO
  corrigidos (esperam decisão do Jorge): (a) módulo CONCLUÍDO mostra "Sessão concluída 0/0"
  e "Próxima sessão" remonta a mesma tela; (b) "Tentar de novo" do chefe no mesmo dia remonta
  a mesma derrota (doc 03 §6.2.4: o chefe só volta no dia seguinte ou após 5 revisões);
  (c) chefe dividido em sessões do mesmo dia pode exibir "derrota" na sessão ainda quando o
  backend concluiu o módulo (frontend conta só a sessão atual; backend conta os acertos do dia
  entre sessões — `RespostaService` linha 175); não perde progresso, só confunde.
- 2026-12-31 — EVOLUCAO-3 — **Jorge aprovou o plano "Destravar a lógica" inteiro + tutor
  de IA** (pedido de pesquisa na internet com firecrawl: 13 buscas + 2 aprofundamentos;
  fontes no plano). Prefixo de commit `evolucao-3:`. Documento: `docs/PLANO-EVOLUCAO-3.md`
  (complementa o PLANO-EVOLUCAO — mapeia as Fases 1–3 — e não o substitui). Ordem de
  execução: a confirmar com o Jorge (mensagem dele sugere antecipar o tutor; recomendação
  do §8: E3-1 → E3-2/E3-3 → … → E3-8).
- 2026-12-31 — EVOLUCAO-3 — **Infra do tutor: os endpoints locais de IA exigem chave.**
  Verificado ao vivo (2026-12-31): litellm `localhost:4000/v1/models` → 401 "No api key
  passed in"; freellmapi `127.0.0.1:3001/v1/models` → "Invalid API key" (a 3001 também
  serve a UI da stack de IA). Nenhuma chave procurada ou guardada (R7). Decisão de
  design: o backend consome endpoint compatível com OpenAI (`chat/completions`) com a
  chave no `.env` (gitignored), endpoint/modelo configuráveis por variável de ambiente;
  IA fora do ar → fallback offline com dicas socráticas curadas. Chamada direta do
  frontend rejeitada (exporia a chave e furaria o Controller→Service, R11). Endpoint,
  modelo e chave: confirmar com o Jorge no primeiro passo do E3-8.
- 2026-12-31 — EVOLUCAO-3 — **E3-1 redimensionado: os 27 CODIGO já existem na trilha**
  (EVOLUCAO-2 passo 2.6: validador 748 APROVADO, Judge0 81/81, banco 738/27). A pausa
  registrada em 2026-12-27 deixa apenas: E2E do Monaco no navegador (automatizado no
  `javaquest_test` — não responde exercício na conta do Jorge) e o teste ao vivo dele
  (que já rendeu: o bug do botão morto de 2026-12-31 foi achado por ele e corrigido no
  commit `8407967`).
- 2026-12-31 — EVOLUCAO-3 — **Decisões do Jorge: ordem de execução + tutor.** (1)
  "faça na ordem que é mais coerente" → vale a ordem recomendada do §8 do
  PLANO-EVOLUCAO-3: E3-0 → E3-1 → E3-2+E3-3 → E3-4 → E3-5 → E3-6 → E3-7 → E3-8 →
  E3-9 (se E3-1 se mostrar pesado na prática, reordenar e registrar aqui). (2)
  Tutor de IA: **fallback offline primeiro** — dicas socráticas curadas por
  tipo/módulo; a IA de verdade (endpoint local compatível com OpenAI, chave no
  `.env`) entra quando a chave existir; nenhuma chave nova agora (R7).
- 2026-12-31 — EVOLUCAO-3 — **E3-1 harness: ambiente isolado, o real nunca é tocado.**
  `ferramentas/e2e_codigo.ps1` recria `javaquest_test` no container `javaquest-pg`
  (o banco real — schema `javaquest` dentro do `postgres` — nunca entra), backend em
  8081 com `DB_URL` para o banco de teste, frontend em 5174 com `VITE_API_TARGET`,
  seed de 15 acertos N1-M01-001–015 (o seletor então serve o único candidato
  restante — o CODIGO N1-M01-016), descarte do banco + kill dos processos ao final;
  `-Manter mantém o ambiente para depurar. Run verde verificado: Judge0 2/2,
  feedback de acerto, XP 0→66 no banco de teste, 0 erros de console (commit
  `616ea53`).
- 2026-12-31 — EVOLUCAO-3 — **Vite `--bypass-lock` no frontend de teste.** O plugin
  `vite:command-lock` recusa subir um segundo dev server do mesmo projeto enquanto
  o do Jorge (5173) está de pé — e ele não pode ser parado. A flag só afeta o
  processo de teste (porta 5174 com `--strictPort`).
- 2026-12-31 — EVOLUCAO-3 — **PowerShell 5.1: stderr de comando nativo +
  `EAP=Stop` = erro terminal.** NOTICE do psql (ex.: `DROP DATABASE IF EXISTS` de
  banco inexistente) derruba o harness mesmo com `2>$null`; todas as chamadas
  nativas do harness passam por `Exec-Native` (EAP `Continue` temporário, captura
  stdout+stderr). O `.ps1` precisa ser salvo em UTF-8 **com BOM**, senão o PS 5.1
  lê os acentos como ANSI.
- 2026-12-31 — EVOLUCAO-3 — **Digitação no Monaco no E2E: colar primeiro,
  `insertText` de reserva.** Digitar dispara o auto-close de chaves do Monaco; o
  paste pelo clipboard funcionou em headless (permissão `clipboard-write`
  concedida); `keyboard.insert_text` fica como alternativa (evento de input sem
  keydown — também sem auto-close). A solução lida vem do `conteudo/` versionado —
  a API nunca entrega `solucaoReferencia` antes da resposta (R9).
- 2026-12-31 — EVOLUCAO-3 — **Contrato de E3-2/E3-3, registrado antes de codar
  (plano §7).** (1) E3-2 POE só no frontend: `DesafioDeCodigo` pergunta, por caso
  visível, "o que o seu código imprime?" antes do primeiro `Executar` e esconde a
  `saidaEsperada` até chegar o resultado da execução — `ExercicioDto` não muda, a
  exposição só diminui (R9). Depois do `Executar`, a UI compara previsão ×
  `saidaUsuario` (já no contrato desde a EVOLUCAO-2). O campo JSON opcional
  previsto no plano ficou desnecessário: a previsão deriva de `casosVisiveis`
  (R5: alternativa mais simples). (2) Calibração: `RespostaRequest.confianca`
  (int 1..3, nulável — pedidos antigos sem o campo seguem válidos) persistida em
  `tentativa.confianca` (migração V5). A UI exige a escolha antes do `Verificar`
  nas duas sessões (exercício e revisão); `PainelDeFeedback` mostra a linha de
  calibração (confiança × resultado), o que cobre a "calibração na revisão".
  (3) E3-3 autoexplicação: após erro, `PainelDeFeedback` pergunta "qual
  raciocínio explica seu engano?", com opções geradas dos distratores reais do
  exercício (texto da opção errada escolhida + razões genéricas) + texto livre
  opcional; enviado em `POST /api/exercicios/{codigo}/autoexplicacao`
  (`{opcao?, texto?}`, pelo menos um presente; atualiza as colunas da última
  `tentativa` errada do usuário — migração V6). JSON de exercício inalterado:
  conteúdo e validador (R15) não são afetados.
- 2026-12-31 — EVOLUCAO-3 — **E3-2 backend: `confianca` em request e `tentativa`
  (V5).** `RespostaRequest` ganhou `confianca` opcional (1..3; construtor
  secundário de 4 argumentos mantém pedidos antigos válidos); `RespostaService`
  valida a faixa (422 fora dela) e persiste em `tentativa.confianca` (migração
  V5 + check constraint). Testes: `confiancaDeclaradaEhPersistidaNaTentativa` e
  `confiancaForaDaFaixaEhRejeitada`; suíte **166/0** no `javaquest_test`.
- 2026-12-31 — EVOLUCAO-3 — **Suíte de testes: pool Hikari pequeno.** O container
  Postgres tem teto de conexões; a rotina antiga parava o backend antes do
  `mvnw test`, mas o backend do Jorge não pode ser parado, e cada contexto
  `@SpringBootTest` com o pool padrão (10) estourava o teto ("too many clients
  already", SQLState 53300). `maximum-pool-size=4`/`minimum-idle=1` na config de
  teste preserva o budget; semântica de teste inalterada.
- 2026-12-31 — EVOLUCAO-3 — **E3-2 frontend (1/2): portão de confiança e linha
  de calibração.** `SeletorDeConfianca` ("Que confiante você está?", 3 níveis:
  Não sei/Mais ou menos/Sei) portoa o `Verificar` nas duas sessões (botão
  desabilitado e atalho Enter até declarar); atalhos de teclado N/M/S
  (primeiras letras dos rótulos) mantêm o fluxo só de teclado vivo (o E2E da
  Fase 5 e os testes dependem dele). `PainelDeFeedback` recebeu `confianca` e
  desenha a linha de calibração (declarada × resultado) — compartilhado com
  `RevisaoPage`, o que cobre a "calibração na revisão" do plano.
  `RespostaRequest` (frontend) ganhou `confianca?: number`. Testes ajustados
  com justificativa (R14): os fluxos declaram confiança antes do `Verificar`
  (helper `declararConfianca`/tecla `s`) e os corpos das requisições incluem
  `confianca` — nenhum teste foi enfraquecido; o fluxo novo é o que o plano
  E3-2 exige ("que confiante você está?" antes do `Verificar`). Suíte frontend:
  **135/0** (baseline 130 + 5 novos).
- 2026-12-31 — EVOLUCAO-3 — **E3-2 frontend (2/2): POE no `DesafioDeCodigo`.**
  Antes do primeiro `Executar`, previsão por caso ("o que o seu código
  imprime?") e ocultação da `saidaEsperada` (a exposição só diminui — espírito
  do R9; o `ExercicioDto` não muda); depois do `Executar`, o painel dos casos
  compara previsão × `saidaUsuario` com a mesma normalização da resposta
  (CRLF→LF, sem espaços do fim, doc 05 §4.1), e as previsões são descartadas
  quando o código ou o exercício mudam (mesmo espírito de descartar o
  resultado da execução). O teste unitário que assertava `saidaEsperada`
  visível antes de executar foi invertido pela ordem do próprio plano (E3-2:
  "preveja a saída dos casos visíveis" **antes** do `Executar`); testes novos
  cobrem o ciclo previr → comparar → descartar (R14 com justificativa, nada
  enfraquecido). Suíte frontend: **137/137** + `tsc --noEmit` limpo.
- 2026-12-31 — EVOLUCAO-3 — **E3-3 backend: autoexplicação (V6).** `POST
  /api/exercicios/{codigo}/autoexplicacao` (`AutoexplicacaoRequest
  {opcao?, texto?}`, pelo menos um presente; opção ≤ 64, texto ≤ 2000 —
  violação 422) responde **204**; `RespostaService.registrarAutoexplicacao`
  atualiza as colunas de opção/texto da `tentativa` **errada mais recente** do
  usuário no exercício (migração V6, colunas nuláveis); exercício inexistente
  ou sem tentativa errada → 404. A lógica ficou no `RespostaService` (dono
  atual de `tentativa`), sem serviço novo. Testes: 6 de serviço + 3 de
  controller; suíte **175/0** no `javaquest_test` (V6 aplicada pelo Flyway).
- 2026-12-31 — EVOLUCAO-3 — **E3-3 frontend: autoexplicação na UI.**
  `PainelDeFeedback` (só no erro) pergunta "Qual raciocínio explica seu
  engano?": opções geradas do **distrator real escolhido** (código
  `OPCAO_ESCOLHIDA`) + 3 razões metacognitivas genéricas
  (`LEI_COM_PRESSA`/`CONCEITO_ERRADO`/`NAO_REVISEI`) + texto livre opcional
  (≤ 2000); tipos sem `opcoes` (CODIGO, ORDENAR_LINHAS) ficam só com o texto
  — nada de conteúdo novo no JSON (R9 intocado). O envio é **opcional e
  fire-and-forget** no "Continuar" (falha não incomoda nem bloqueia). Como
  `buscar` rejeita 204 por contrato (teste fixa isso), o cliente ganhou
  `enviar()` — 204 é sucesso, não-2xx vira `ErroDeApi`; as duas páginas
  usam `respostaEscolhida={resposta}` + `autoexplicar` (POST
  `/api/exercicios/{codigo}/autoexplicacao`). Testes: 5 de painel + 2 de
  cliente + 1 de wiring por página; nenhum teste enfraquecido (R14) — no
  teste da revisão a confiança é declarada pela tecla `s` porque o clique no
  botão deixaria o foco em botão e o Enter seguinte seria clique nele.
  Suíte frontend: **146/146** + `tsc --noEmit` limpo.
- 2026-12-31 — EVOLUCAO-3 — **Harness E2E acompanha o E3-2/E3-3.**
  `verificar_codigo.py` passa a: preencher a previsão do caso 1 **antes** do
  `Executar` (o valor vem do conteúdo versionado — `saidaEsperada` do caso
  visível, sem hardcode), asserir o veredito "Sua previsão bateu com a sua
  saída." depois da execução, declarar a confiança no botão "Sei"
  (`exact=True` — "Não sei" não casa) antes do `Verificar` e conferir a
  linha de calibração no feedback; docstring renumerada (8 checagens).
  `verificar_sessao.py` (teclado da Fase 5) prime `s` após a escolha da
  resposta, antes de esperar o `Verificar` habilitar (o portão do E3-2
  travaria o script), e a docstring de atalhos foi atualizada (N/M/S).
  Evidência: `e2e_codigo.ps1` (ambiente isolado 8081/5174, `javaquest_test`)
  → **HARNESS: APROVADO** — POE (`20` previsto, veredito presente), portão
  ("Sei"), calibração, Judge0 2/2, XP 0→66, 0 erros de console; banco
  descartado ao final. O script de sessão **não** foi rodado contra o banco
  real do Jorge (responderia questões por ele): o fluxo de teclado que ele
  cobre está nos testes de página ("responde uma questão só com o teclado").
- 2026-12-31 — EVOLUCAO-3 — **E3-4 contrato (pré-código): esqueleto opcional
  + `etapas`.** Registro feito **antes** de qualquer código (AGENTS §7; o
  plano E3-4 — "problemas reais sem esqueleto" — foi aprovado pelo Jorge):
  (1) No CODIGO, `esqueleto` passa de obrigatório a **opcional** (fading: o
  apoio diminui conforme dificuldade/progresso — guia registrado no doc 03
  §5; os CODIGO existentes mantêm o esqueleto, o lote novo nasce sem). Quem
  declara o campo continua sujeito às mesmas regras (≤ 40 linhas,
  `class Main`, proibidos). Consequência de teste (R14, justificado): o caso
  `X-C1` de `codigoMalFormadoERejeitado` (CODIGO sem `esqueleto` rejeitado)
  deixa de valer para o contrato novo — sai da lista de inválidas e entra um
  teste afirmativo (sem esqueleto é aceito); nenhum outro teste enfraquecido.
  (2) Campo público opcional novo **`etapas`**: lista de 2 a 8 textos não
  vazios (etapas do algoritmo), **só no CODIGO** (outros tipos vetam). É
  scaffold de planejamento (decompor antes de codar — lacuna 1 do plano),
  **sem correção**: o plano do aluno não é certo/errado (todo algoritmo
  válido pode ter outra ordem de etapas), não entra em `RespostaRequest`,
  não vai a endpoint nenhum e não tem campo de gabarito (R9 intocado —
  etapas não são resposta). O frontend exibe embaralhadas (a ordem do
  conteúdo é a ordem natural de redação do autor, não um segredo).
  (3) O painel de planejamento reaproveita a **interação** do
  `ORDENAR_LINHAS` (arrastar + subir/descer) num componente novo
  `PlanejamentoDeEtapas` — `OrdenarLinhas` não é tocado (R6; já testado e
  com contrato próprio de ordem correta). (4) **Sem migração de banco**
  (`esqueleto`/`etapas` vivem no JSON `publico`) e **sem mudança de
  endpoint**. (5) Lote de conteúdo: 5 problemas reais sem esqueleto e com
  `etapas` — N1-M03-017 (condicionais, d2), N1-M04-019 (laços, d2),
  N1-M07-018 (strings, d2), N2-M06-018 (Collections, d3), N2-M10-018
  (algoritmos, d3); casos conferidos por máquina (R15).
- 2026-12-31 — EVOLUCAO-3 — **E3-4 entregue: esqueleto opcional + etapas
  (planejamento sem correção) + 5 problemas reais.** Implementação fiel ao
  contrato pré-código desta data. **Backend** (`926ce57`):
  `SeparadorDeGabarito` valida o `esqueleto` só quando presente e as
  `etapas` (lista de 2 a 8 textos não vazios — `IllegalArgumentException`
  na importação); `etapas` entra em `CAMPOS_PUBLICOS` (só o público —
  planejamento não é gabarito) e `ExercicioDto` ganhou o componente.
  Testes: X-C1 de `codigoMalFormadoERejeitado` (CODIGO sem esqueleto)
  deixou de valer para o contrato novo e virou "esqueleto presente, mas
  vazio" (R14 com justificativa aqui); +3 testes do separador (sem
  esqueleto aceito sem a chave no público; etapas só no público; etapas
  malformadas rejeitadas) e +1 de serviço (DTO sem esqueleto carrega
  etapas); suíte **179/0** no `javaquest_test`. **Frontend** (`f7b1b40`):
  `PlanejamentoDeEtapas` — mesma interação do `OrdenarLinhas` (arrastar +
  subir/descer), mas embaralha as etapas na exibição (garante ordem
  diferente da redação quando há 2+), **sem correção** (nenhum feedback de
  certo/errado; nada vai a endpoint nem a gabarito) e remontado por key de
  exercício; `DesafioDeCodigo` o monta acima do editor quando `etapas`
  tiver 2+ itens; sem esqueleto o Monaco abre vazio (o valor já vinha de
  `?? ''`). Drive-by (R6 — dentro do arquivo tocado da fase): o warning
  pré-existente `react(set-state-in-effect)` do effect do E3-2 que
  descartava as previsões virou ajuste-durante-render (padrão oficial do
  React; comportamento idêntico, coberto pelo teste "mudar o código
  descarta as previsões") — oxlint agora limpo de fato (a baseline do
  README dizia "lint sem achados" desde antes; o warning era do E3-2 e as
  sessões anteriores não tinham rodado oxlint). **Conteúdo** (`aaec070`):
  os 5 problemas do contrato (N1-M03-017 desconto da lojinha, N1-M04-019
  eleição/nulos, N1-M07-018 palíndromo, N2-M06-018 frequência de palavras
  com LinkedHashMap, N2-M10-018 dois produtos que somam o cupom), sem
  esqueleto, com etapas, enunciado em linguagem natural + contexto real;
  saídas esperadas pré-computadas por script espelhando o validador (R15 —
  nada de cabeça) e conferidas de novo por ele: **753 exercícios /
  CODIGO=33, 0 erros, 0 avisos**. **Regressão** (`a02e573`):
  `e2e_codigo.ps1` **HARNESS: APROVADO** — o importador do ambiente
  isolado logou 743 exercícios (o lote entrou sem erro) e o fluxo M01
  (POE/portão/calibração/Judge0 2/2/XP 0→66) segue verde. Nota de
  cobertura: o E2E não navega até um exercício sem esqueleto (o seed do
  harness é do M01); o fluxo novo está coberto por testes de
  componente/serviço/separador e pelo validador — um E2E do fluxo sem
  esqueleto fica como passo futuro do harness.
- 2026-12-31 — EVOLUCAO-3 — **Contrato E3-5 (pré-código): depuração com erro
  real** — dois tipos novos de exercício (doc 03 §3/§5, doc 05 §3/§4/§6;
  Flyway **V7** alarga o CHECK de `exercicio.tipo` — aditivo, não toca dados).
  **DIAGNOSTICO** (pilha de execução → causa): `pilha` é campo público novo
  (a pilha real do código com bug); `codigoFonte` (com bug, público, sem
  `System.in` — mesmas regras dos outros tipos) aparece ao lado da pilha;
  opções A–D são causas; a correção é a da múltipla escolha
  (`resposta.id == gabarito.respostaCorreta` — `AvaliadorDeResposta` não
  muda). Validador (R15): roda o código com bug e exige exceção real
  (`ERRO_EXECUCAO`); a `pilha` deve conter a linha real da exceção e todos
  os frames `at Main...` (frames de `java.base` são opcionais do autor).
  **CORRIJA** (código com defeito + testes falhando → consertar): o editor
  abre preenchido com o `codigoFonte` com bug (público; `System.in`
  permitido — os casos têm stdin; até 40 linhas; Java 13); `casos` com o
  mesmo contrato do CODIGO (≥1 visível); `solucaoReferencia` obrigatória
  (só do validador — nunca vai a público); **não** usa `esqueleto`/`etapas`
  (o ponto de partida é o código com defeito; planejamento é do CODIGO).
  A correção reaproveita todo o pipeline do CODIGO: `/execucoes` (casos
  visíveis, Judge0) e `/respostas` (todos os casos; correto só se todos
  passarem). Validador: o código com bug compila com --release 13, termina
  e falha em ≥1 caso visível; a referência passa em todos.
  Os dois tipos são **adicionais à mistura alvo** (fora dos percentuais,
  como o CODIGO). Frontend: rótulos "Diagnóstico do erro" e "Corrija o
  código"; componente novo `DiagnosticoDePilha`; CORRIJA usa o
  `DesafioDeCodigo` (guardas "codificado" de `ExercicioPage`/`RevisaoPage`
  passam a incluir CORRIJA; valor inicial do editor: CORRIJA → `codigoFonte`,
  CODIGO → `esqueleto ?? ''`); `ExercicioDto` ganha `pilha`; a revisão
  serve os dois tipos com a mesma UI.
  Lote (6): DIAGNOSTICO em N1-M06-018 (arrays, d3), N1-M07-019 (strings,
  d2), N2-M01-016 (NullPointerException, d3); CORRIJA em N1-M04-020 (laços,
  d2), N1-M09-019 (padrões clássicos, d3), N2-M06-019 (collections, d3).
  Evitando N1-M01 (CONCLUÍDO) e N1-M02 (chefe em andamento) para não
  mexer no estado do Jorge; pilhas e saídas pré-computadas por script
  (R15 — nada de cabeça).
- 2026-12-31 — EVOLUCAO-3 — **E3-5 fechado** (depuração com erro real):
  os 6 passos verdes — contrato `affadbe`, validador `850503f`+`76465c0`
  (sanidade 12/12 e 5/5; as opções A–D do DIAGNOSTICO caem no bloco
  genérico de `opcoes` — o ramo próprio voltava antes de alcançá-lo),
  backend `e010d6f` (**186/0** no `javaquest_test`; a V7 foi conferida no
  banco do Jorge dentro de transação com ROLLBACK — nada mudou), frontend
  `1200576` (**157/157** + `tsc` + oxlint limpos), lote `c0a654e`
  (6 exercícios; validador **759/CORRIJA=3/DIAGNOSTICO=3 APROVADO**),
  `e2e_codigo.ps1` **HARNESS: APROVADO** (Flyway V1→V7 do zero;
  importador logou 749; fluxo M01 verde). A pilha real gerada por script
  corrigiu o texto de N1-M07-019 ("JavaQuest" tem 9 caracteres, não 10) —
  R15 em ação. Decisão operacional: a reinicialização do backend do Jorge
  acontece **uma única vez**, no fechamento final da sessão (E3-5…E3-9
  entram juntos no importador; menos janela fora do ar e o progresso dele
  intocado até lá). A seguir: E3-6 (rastreio passo a passo).
- 2026-12-31 — EVOLUCAO-3 — **E3-6 contrato** (rastreio passo a passo
  interativo): novo campo público `rastreio` (opcional) de exercícios
  `SAIDA_DO_CODIGO` — lista de 2 a 40 passos em ordem **cronológica** (laço
  pode revisitar a mesma linha), cada um `{linha, explicacao, estado,
  saidaAcumulada}`: `linha` é a linha (1-based) do `codigoFonte` executada no
  passo; `estado` os valores das variáveis em escopo **depois** de executar
  aquela linha (em linha de cabeçalho `for`: os valores na checagem daquela
  volta; variável que saiu do bloco não aparece); `saidaAcumulada` tudo que
  foi impresso até ali (string vazia vale). **Sem correção** (igual `etapas`
  do E3-4): o stepper é apoio de aprendizado; nada de `rastreio` entra em
  resposta ou gabarito (R9 intocado). Frontend: componente
  `RastreioPassoAPasso` (destaque da linha no código, tabela de variáveis,
  saída até agora, explicação do passo, "Passo anterior/Próximo passo")
  dentro de `SaidaDoCodigo` — `RevisaoPage` usa o mesmo componente de graça.
  Backend: **sem migração** (a coluna `publico` é JSON); `rastreio` entra em
  `CAMPOS_PUBLICOS`, com validação **estrutural** no `SeparadorDeGabarito` e
  DTOs `PassoRastreioDto`/`EstadoVariavelDto`. Validador (R15): `rastreio`
  só é permitido em `SAIDA_DO_CODIGO`; estrutura + semântica — `linha` dentro
  do arquivo, variáveis de `estado` existem no código, `saidaAcumulada`
  cresce monotonicamente (cada uma é prefixo da seguinte) e **a última bate
  com a execução real** (normalizada). Conteúdo: `rastreio` nos 6
  `SAIDA_DO_CODIGO` de N1-M05 (001, 002, 003, 006, 011, 015), gerado por
  script de simulação do subconjunto de Java com conferência cruzada
  (saída final da simulação == execução real == `saidaEsperada`) — nada de
  cabeça. Campo opcional: os outros 137 `SAIDA_DO_CODIGO` da trilha seguem
  funcionando sem stepper; módulos futuros podem adotar o campo.
- 2026-12-31 — EVOLUCAO-3 — **E3-6 refino de implementação** (descoberto nos
  testes do backend): o `explicacao` do passo colidia com o guard de vazamento
  (`verificarVazamento` varre chaves proibidas **a qualquer profundidade** —
  `explicacao` é campo de gabarito). Decisão: o guard passa a **pular a
  recursão dentro de `rastreio`**, compensado com validação estrita de chaves
  nas duas portas — `validarRastreio` (backend, na importação) e o validador
  de conteúdo: o passo tem exatamente `{linha, explicacao, estado,
  saidaAcumulada}` e o item de estado exatamente `{variavel, valor}` (campo
  inesperado = rejeitado nas duas). O `explicacao` do passo é narração
  pública por contrato, não o gabarito do exercício — R9 intocado (o
  `explicacao` do exercício continua indo para `gabarito`, nunca para o
  público). Precedente: a exceção dos itens de `casosVisiveis` (E2 passo 2.2).
- 2026-12-31 — EVOLUCAO-3 — **E3-6 fechado** (rastreio passo a passo
  interativo): os 6 passos verdes — contrato `618581a`, validador
  `2298d81` (sanidade 14/14 + refino 4/4), backend `33b402d` (**189/0**
  no `javaquest_test`; sem migração — a coluna `publico` é JSON),
  frontend `f15b15b` (**28 arquivos/161 testes** + `tsc` + oxlint
  limpos), lote `a2b4cde` (rastreio nos 6 `SAIDA_DO_CODIGO` de N1-M05 —
  53 passos no total — gerado por **execução instrumentada**: println de
  estado nas linhas rastreadas com escopo calculado por chaves/laços,
  valores reais e conferência cruzada contra a execução real; validador
  **759 APROVADO**, diff aditivo 955+/0−) e `e2e_codigo.ps1`
  **HARNESS: APROVADO** (importador passou os 6 rastreios pelo
  `validarRastreio`). Duas correções de rota registradas no caminho: o
  guard de vazamento × `explicacao` do passo (refino acima, com chaves
  exatas como compensação) e o gerador do lote (o escopo do `i` do laço
  vazava para depois do laço na primeira versão — a compilação do
  instrumentado pegou; e o separador `|` dos registros colava valores —
  `soma=0i=1` — detectado pela narração). Restart do backend do Jorge
  segue uma só vez, no fechamento final da sessão. A seguir: E3-7
  (desafio do dia).
- 2026-12-31 — EVOLUCAO-3 — **E3-7 contrato** (desafio do dia — problema de
  síntese diário + sequência + perfil "resolvedor de problemas"):
  **`GET /api/desafio-do-dia`** devolve `DesafioDoDiaDto { exercicio:
  ExercicioDto, moduloCodigo, respondidoHoje, acertouHoje,
  sequenciaDesafios }` — só conteúdo público (R9: o gabarito continua saindo
  apenas pelo `POST .../respostas` depois de responder). **Pool do dia**:
  exercícios `ativo` e não boss dos módulos **disponíveis** na ordem da
  trilha (disponibilidade reconstruída de `progresso_modulo.concluido_em`:
  o módulo `i` está disponível no dia D ⟺ todos os anteriores concluíram até
  D), misturando tipos/módulos; dificuldade **d5 primeiro, fallback
  d4→d3→d2→d1** quando o pool daquela dificuldade está vazio (o endpoint
  nunca quebra num install fresco — N1-M01 não tem d5 nem d4 regular, só
  boss: no primeiro dia o fallback já cai em d3, com 3 regulares); escolha
  **determinística pela data** (pool ordenado por `codigo`, índice
  `floorMod(dia.toEpochDay(), tamanho)` — o mesmo dia devolve sempre o mesmo
  exercício e o dia seguinte rotaciona). **Sequência de desafios**: dias
  consecutivos com acerto no desafio do dia; hoje em andamento não quebra a
  sequência (conta até ontem, mesma semântica do `RegrasDeStreak`); teto de
  **365 dias** de caminhada (proteção de custo) — registrado aqui porque é
  limite de produto, não do dado. **Sem migração e sem tabela nova**:
  respondido/acertado/sequência derivam de `tentativa` (agregado por dia no
  fuso do projeto) + `progresso_modulo`; a resposta do desafio passa pelo
  endpoint existente (`POST /api/exercicios/{codigo}/respostas`), então XP,
  streak de estudo, revisão Leitner, conquistas e meta diária valem sem
  código novo. **`GET /api/exercicios/{codigo}`** (deep link do desafio):
  devolve o mesmo `ExercicioDto` público do `/proximo` — **sem** gate de
  desbloqueio, coerente com o endpoint de resposta (que também não confere
  disponibilidade; módulo bloqueado continua BLOQUEADO por mais tentativa que
  receba — `RegrasDeDesbloqueio.status`). **`PerfilDto` +=
  `sequenciaDesafios`** (perfil "resolvedor de problemas": a sequência do
  desafio vive ao lado da sequência de estudo). Arestas aceitas e
  registradas: (1) se um módulo concluir **durante** o dia, o pool muda no
  meio do dia e a reconstrução usa o estado do fim do dia — caso raro,
  aceitável; (2) dia sem pool em nenhuma dificuldade → `404` com mensagem
  clara; (3) `GET /api/exercicios/{codigo}` de exercício inexistente → `404`.
  Docs: 05 §4 (tabela + DTOs + nova §4.3) e 03 §9.5 (o "desafio do dia"
  deixa de ser o chefe liberado — que continua na seção "Prática de hoje" —
  e passa a ser o problema de síntese diário).
- 2026-12-31 — EVOLUCAO-3 — **E3-7 fechamento** (desafio do dia):
  verificação isolada com harness descartável (`javaquest_test` + backend
  na porta 8081; 8080/5173, containers e o conteúdo real intocados; banco
  de teste descartado no fim) — **27 conferências [OK], 0 falhas,
  `VERIFICACAO E3-7: APROVADO`**. Convergência tripla da escolha do dia
  (conteúdo × banco de teste × API): usuário novo → pool d3 de N1-M01,
  índice 1/3 (epochDay 20818) → N1-M01-007; resposta pelo endpoint
  existente → `correto=true`, XP 27, streak de estudo 1,
  `sequenciaDesafios` 0→1 (desafio e perfil); R9 limpo no desafio e no
  deep link; mesma escolha em chamada repetida; 404 no inexistente.
  **Correção factual no registro do contrato acima (corrigida no lugar):**
  N1-M01 **não tem d5 nem d4 regular — só boss** (regulares: 001–010 +
  016; boss: 011–015) — o fallback d4→d3 é exercitado já no install
  fresco (3 regulares d3). No estado do Jorge (M01 concluído, M02 em
  andamento) o pool do dia é o d5 regular de N1-M02 (1 exercício — a
  escolha determinística só rotaciona quando o pool cresce). Baselines
  após o passo: backend **210/0**, frontend **28 arquivos/167 testes** +
  `tsc -b` + oxlint, validador **759 APROVADO** (conteúdo intocado desde
  `a2b4cde`). A seguir: E3-8 (tutor de IA — fallback offline primeiro).
- 2026-12-31 — EVOLUCAO-3 — **E3-8 contrato** (tutor de IA — fallback
  offline primeiro, decisão do Jorge): `POST /api/tutor/travei`
  (`TraveiRequest { codigoExercicio, mensagem?: ≤ 500 }`) e
  `POST /api/tutor/explicar-erro` (`ExplicarErroRequest { codigoExercicio,
  respostaEnviada?: ≤ 2000 }`) devolvem `TutorDto { modo: "OFFLINE" | "IA",
  mensagens: [1 a 3 strings] }` — travei = perguntas socráticas (nunca a
  resposta), explicar-erro = explicação do engano. Erros: `404` exercício
  inexistente; `409` `tutor_responda_primeiro` no explicar-erro sem
  tentativa (`erroComum`/`explicacao` estão em `gabarito` — R9: só depois
  de responder); `422` corpo inválido; `429` `tutor_rate_limit`.
  **Fallback offline primeiro**: sem `TUTOR_API_URL`/`TUTOR_API_KEY` no
  `.env`, ou com a IA falhando (inacessível/timeout/não-2xx/JSON inválido/
  resposta vazia), `modo: "OFFLINE"` com banco curado de perguntas
  socráticas por tipo (jamais traz campo de gabarito) e, na explicação, o
  `erroComum` com introdução fixa — o site funciona sempre. **IA** (quando
  existir chave): `chat/completions` compatível com OpenAI (`TUTOR_API_URL`,
  `TUTOR_MODELO`, `TUTOR_API_KEY`; `TUTOR_TIMEOUT_MS` padrão 8 s) com
  prompt de sistema vetando `respostaCorreta`/`codigoCorrigido`/
  `saidaEsperada`/casos ocultos e mandando forma de pergunta se a resposta
  fosse sair. **Guarda anti-spoiler de saída**: resposta da IA contendo
  literal de gabarito (`codigoCorrigido`/`solucaoReferencia`,
  `saidaEsperada`/`respostaCorreta` de tamanho ≥ 3) é substituída pela
  versão OFFLINE; respostas curtas ("A"/"B") ficam a cargo do prompt
  (contains de letra solta daria falso positivo — aresta registrada).
  **Rate limit**: 10 requisições/min por usuário (janela deslizante, em
  memória — instância única; rever se escalar). **Privacidade (R11)**: o
  teor da conversa nunca vai para log (só modo/tempo/motivo do fallback/
  limite). **Boss**: sem tutor (mesmo espírito das dicas). Endpoint/chave
  confirmados pelo Jorge (entrada "Decisões do Jorge" acima): offline
  agora; `TUTOR_*` quando a chave local existir (R7: nomes em
  `.env.example`, valores só no `.env` gitignored). **Sem migração** (a
  guarda 409 reaproveita `tentativa`). Docs: 05 §4 (linhas + DTOs + nova
  §4.4 + §7) e 03 §10.
- 2026-12-31 — EVOLUCAO-3 — **E3-8 fechamento** — decisões de implementação
  (todas dentro do contrato acima, nada de contrato mudou):
  (1) `TutorIaFalhouException` é exceção **interna** do cliente → serviço:
  o `TutorService` captura qualquer `RuntimeException` do cliente e cai no
  offline; ela nunca chega ao `TratadorDeProblemas` (o site não devolve 500
  por IA fora do ar). (2) **Ordem no serviço**: validação do corpo (422)
  antes do rate limit (429) — corpo inválido não consome cota; 404/409
  consomem (a chamada chegou de fato). (3) **Contexto da IA**: só dados
  públicos (enunciado, `codigoFonte`/`trecho`, `casosVisiveis`, conceitos)
  + a nota/resposta do aluno; `erroComum` vai ao prompt **apenas** no
  explicar-erro (âncora do engano, já exige tentativa); `respostaCorreta`,
  `explicacao`, `codigoCorrigido` e casos ocultos **jamais** entram no
  prompt. (4) **Guarda anti-spoiler**: literais ≥ 3 chars (trim) de
  `codigoCorrigido`/`solucaoReferencia`/`saidaEsperada`/`respostaCorreta` e
  `casos[].saidaEsperada`; vazão → versão OFFLINE + warn **sem teor**
  (resposta curta "A"/"B" fica a cargo do prompt — aresta do contrato).
  (5) **Boss sem tutor**: botão escondido no frontend (mesmo espírito das
  dicas, que também só se escondem no frontend); o backend responde
  normalmente a boss (precedente: endpoint de dicas). (6) Offline do
  explicar-erro: introdução fixa "Vamos entender o engano. " + `erroComum`
  (fallback: `explicacao`; sem nenhum dos dois, mensagem neutra convida a
  reler o enunciado). (7) `@RequestBody(required=false)` no controller:
  corpo ausente chega ao serviço e vira 422 (padrão do projeto) em vez de
  400 do Spring. (8) `LimitadorDeChamadas`: `synchronized` em memória com
  `Clock` injetável (teste com relógio falso); o modo offline passa pelo
  mesmo limite (contrato uniforme dos dois endpoints). (9)
  `ClienteTutorDeIA`: `SimpleClientHttpRequestFactory` (connect 2 s, read
  `TUTOR_TIMEOUT_MS` padrão 8 s), Jackson 3 (`tools.jackson`), teste com
  `MockRestServiceServer` (padrão de `ExecutorDeCodigoTest`). (10)
  Frontend: `RespostaDoTutor` compartilhado (badge "Curado"|"IA");
  `respostaEnviada` = id da alternativa ou código-fonte cortado em 2000;
  estado do "Travei" reinicia ao trocar de exercício (junto com as dicas);
  falha (429/409) vira alerta sem travar o estudo. **Evidências**: suíte
  backend **238/0** (`javaquest_test`), frontend **29 arquivos/179 testes**
  + `tsc -b` + oxlint, harness isolado **22 [OK], 0 falhas**
  (`VERIFICACAO E3-8: APROVADO`); README com baselines atualizadas. O
  smoke com IA real acontece quando o Jorge tiver chave local (o formato
  OpenAI — `model`/`messages` → `choices[0].message.content` — é padrão
  estável; R7: nomes em `.env.example`, valor só no `.env`).
- 2026-12-31 — EVOLUCAO-3 — **E3-9 contrato: mini-projetos guiados (início
  da Fase 3 Portfólio)**. Escopo: PLANO-EVOLUCAO-3 §5/§7 ("modelo de
  projeto/capstone") + PLANO-EVOLUCAO Fase 3 ("5 projetos capstone, um por
  nível" + seção "Meus projetos" no perfil com checklist para recrutador).
  Jorge: "siga até acabar todas etapas" → E3-9 fecha a EVOLUCAO-3. Design:
  (1) **Um projeto guiado por mundo** (5 no total): N1 app console de
  tarefas; N2 sistema de biblioteca (POO + collections + exceções +
  persistência em arquivo); N3 VagaTrack — API REST de acompanhamento de
  vagas (Spring Boot + JPA + PostgreSQL + Flyway + testes + Docker +
  README); N4 a mesma API evoluindo (SOLID + padrões + CI + cache); N5
  versão distribuída/resiliente/observável — exatamente os 5 da Fase 3. O
  artefato é construído pelo aluno **na máquina dele** (portfólio: código
  que roda + teste + README explicando decisões); o site **guida com
  passos, registra progresso e avalia com checklist** — sem execução de
  código do aluno no servidor (R8; Judge0 é por exercício, não por
  projeto).
  (2) **Conteúdo**: pasta nova `conteudo/projetos/`, um arquivo por
  projeto (`PRJ-N{1..5}-01.json`), formato chapado como os arquivos de
  módulo: `nivel`, `codigo` (`PRJ-N\d-\d{2}`), `titulo` (≤ 120), `resumo`
  (≤ 400) e `passos` (3 a 12, `ordem` consecutiva a partir de 1; cada passo
  com `titulo` ≤ 120, `instrucao` ≤ 1200 e `criterio` ≤ 400 — como o aluno
  sabe que o passo ficou pronto). O importador **exclui** essa pasta da
  varredura de exercícios (mesmo tratamento de `exemplos/`). Sem divisão
  público/gabarito: projeto não tem gabarito — tudo é orientação (R9 não se
  aplica).
  (3) **Banco V8**: `projeto` (codigo PK, nivel_codigo FK nivel, ordem
  única por mundo, titulo, resumo, `passos` jsonb, ativo) +
  `projeto_progresso` (PK usuário+projeto: `passos` jsonb com as ordens
  concluídas, `roda`/`tem_testes`/`readme_explica` boolean, atualizado_em).
  O checklist do recrutador fica **embutido na linha de progresso** (1:1
  com usuário+projeto — evita terceira tabela/entidade; mais simples sob
  R3).
  (4) **API** (doc 05 §4.5): `GET /api/projetos` (lista chapa com status e
  progresso); `GET /api/projetos/{codigo}` (detalhe com passos e checklist;
  404 inexistente); `POST /api/projetos/{codigo}/passos/{ordem}` (marca
  passo, **idempotente** — repetir = 200 sem duplicar; 404 projeto/passo;
  409 `projeto_mundo_bloqueado`; 409 `projeto_passo_fora_de_ordem` se o
  passo anterior não está concluído — ordem guiada);
  `POST /api/projetos/{codigo}/checklist` (`{roda, temTestes, readmeExplica}`
  todos obrigatórios; corpo ausente/inválido → **422 pelo serviço** —
  padrão do projeto com `required=false`). Resposta das mutações:
  `ProjetoProgressoDto` com status derivado (BLOQUEADO/DISPONIVEL/
  EM_ANDAMENTO/CONCLUIDO) e `prontoParaPortfolio` (todos os passos + três
  "sim" no checklist — o checklist do recrutador da Fase 3: "roda? tem
  teste? README explica?").
  (5) **Desbloqueio**: mundo N disponível ⇔ N1 ou o BOSS do mundo N-1 está
  CONCLUÍDO (mesma regra do primeiro módulo de nível — doc 03 §6.1/
  `RegrasDeDesbloqueio`). Mundo bloqueado: GET devolve 200 com status
  BLOQUEADO (não há gabarito a esconder); POST devolve 409.
  (6) **Sem XP e sem streak** por projeto (precedente cartões: estudo de
  teoria não dá XP; aqui o progresso é a recompensa em si).
  (7) **Validador (R15)**: `conteudo/projetos/*.json` passa por um
  `checar_projeto` dedicado (esquema, limites, unicidade global de código,
  mundo do catálogo). O validador não "executa" o projeto de portfólio (o
  artefato fica na máquina do aluno) — a verificação de máquina é esquema +
  testes de importador/serviço.
  (8) **Frontend**: rotas `/projetos` (lista agrupada por mundo) e
  `/projetos/:codigo` (passos + checklist do recrutador); seção "Meus
  projetos" no perfil mostra os projetos **não bloqueados** (compõe
  `GET /api/projetos` — **sem mudança no `PerfilDto`**; vazio → estado
  cheio convidando a destravar o mundo); item de navegação "Projetos"
  (ícone `Briefcase`, conferido no lucide instalado).
  (9) **Verificação**: harness isolado (`javaquest_test` + porta 8081,
  conteúdo real): usuário novo → N1 DISPONIVEL, N2–N5 BLOQUEADO; guarda de
  ordem dos passos; idempotência; 404/409/422; todos os passos + checklist
  → CONCLUIDO + `prontoParaPortfolio`; SQL marcando N1-BOSS concluído → N2
  disponivel; banco descartado. Restart do backend do Jorge uma só vez, no
  fechamento da sessão (importa E3-5…E3-9 + V8).
- 2026-12-31 — EVOLUCAO-3 — **E3-9 decisões de implementação** (mini-projetos
  guiados; o contrato acima não mudou). (1) **Serviço devolve DTOs web** (nunca
  entidade JPA — R11); validação é 422 via `RespostaInvalidaException` (padrão
  do projeto); o usuário atual vem da injeção `UsuarioAtual` (ainda sem
  autenticação — usuário único). (2) **`ordem` derivada do sufixo do `codigo`**
  (`PRJ-N1-01` → passos 1..N — sem coluna própria); marcar passo é
  **idempotente** (repetir = 200 sem duplicar) e tem guarda de ordem (409
  `projeto_passo_fora_de_ordem` se o passo anterior não está concluído).
  (3) **Checklist**: os 3 booleans juntos; corpo parcial ou ausente → **422
  pelo serviço** (controller com `@RequestBody(required=false)` — padrão
  firmado no E3-8; corpo ausente com `Content-Type: application/json` chega
  `null` ao serviço — o harness comprovou os 422). (4) **Frontend**: o
  checklist é **rascunho local** + POST único dos 3 booleans (corpo parcial
  seria 422); o componente interno do detalhe usa `key` pelo `codigo` (o
  rascunho nunca vaza entre projetos); mutações invalidam `['projeto', codigo]`
  + `['projetos']`; as páginas ramificam só pelo status, mas `ErroDeApi.message`
  já carrega o `detail` PT-BR do backend → as telas exibem `erro.message`
  direto (sem duplicar mensagens). (5) **"Meus projetos" no perfil** compõe
  `GET /api/projetos` (**sem mudança no `PerfilDto`**); o teste dessa seção
  passou a montar com `MemoryRouter` (adaptação ao novo `Link`, **não
  enfraquecimento** — R14). (6) **Validador**: arquivos de projeto são
  detectados pelo **nome** (`^PRJ-N\d-\d{2}\.json$`) e têm ramo de **esquema
  puro** no `main()` (sem Java — o artefato fica na máquina do aluno; a
  verificação de máquina do R15 aqui é esquema + limites + ordem consecutiva);
  `carregar_catalogo` foi refatorado em `_dados_do_catalogo` + `carregar_niveis`
  (o `nivel` do projeto precisa existir no `catalogo.json`). (7) **JSON de
  projeto tem de ser sem BOM**: `Set-Content -Encoding UTF8` do PS 5.1 grava
  `EF BB BF` e o validador rejeita ("Unexpected UTF-8 BOM"); os arquivos foram
  gravados com escrita limpa em UTF-8 (bytes conferidos). (8) **Harness
  descartável** (precedente E3-8): `verificar_projetos_e39.ps1` na Temp (fora
  do repo) — `javaquest_test` + porta 8081; 49 linhas [OK], `VERIFICACAO E3-9:
  APROVADO`. O **restart único** do Jorge aconteceu no fechamento: V7+V8
  aplicadas no banco dele (histórico em 8) e o progresso intocado (última
  `tentativa` anterior ao restart; zero tentativas na janela da sessão; sem
  linha N1-BOSS em `progresso_modulo`; Flyway parado em V6 até o restart —
  evidências no Log de sessões do PROGRESSO).
- 2026-12-31 — Tutor com chave aberta — **pedido do Jorge (fora do
  PLANO-EVOLUCAO; prefixo de commit `tutor-aberto:`): "podemos colocar chave
  aberta pra a pessoa usar a ia que quiser?"** Escolha dele (perguntada):
  "chave aberta + receitas". Decisões: (1) `TUTOR_API_KEY` passa a ser
  **opcional** — `ClienteTutorDeIA.estaConfigurado()` exige só `TUTOR_API_URL`
  + `TUTOR_MODELO` não vazios; o header `Authorization: Bearer` é **mandado
  só quando a chave não é vazia** (IA local sem autenticação — Ollama, LM
  Studio — ignora o header; até aqui o truque era chave placeholder).
  Motivo: qualquer pessoa que clonar o site liga a IA que quiser (OpenAI,
  OpenRouter, Ollama, LM Studio, litellm, vLLM…) — receitas no README.
  (2) **Escopo**: configuração **por pessoa** (tela "Minha IA" no perfil +
  tabela + endpoint write-only) NÃO entra agora — é mudança de contrato
  maior e o natural é nascer com a **Fase 5 (autenticação/multiusuário)**;
  hoje o site tem um usuário só, então a chave aberta é global (`.env`,
  gitignored — R7; a chave nunca vai para o frontend nem para log — R11).
  (3) **R14**: o teste "chave em branco não configura" é invertido por este
  contrato — a cobertura é AMPLIADA (configura sem chave + pedido sem header
  `Authorization`), não enfraquecida. (4) Guardas inalteradas para qualquer
  provedor: prompt só com dado público, anti-spoiler ≥ 3 chars, fallback
  OFFLINE em qualquer falha, rate limit 10/min, teor da conversa nunca vai
  para log. "Qualquer outra" = qualquer coisa que fale o formato OpenAI
  (`model` + `messages` → `choices[0].message.content`); se a IA nativa fala
  outra língua, o litellm do Jorge (:4000) traduz no meio.
- 2026-12-31 — Aba Tutor (configuração de IA por pessoa) — **pedido do Jorge
  (fora do PLANO-EVOLUCAO; prefixo de commit `tutor-aba:`): "se tivesse uma
  aba adicione sua ia de preferencia tutor ou professor e ai a pessoa coloca
  o endpoint a url e a chave"**. Escolha dele (perguntada): **"Agora: salvar
  + status"** (sem "Testar conexão"). Decisões: (1) **Nome da aba: "Tutor"**
  (Jorge abriu "tutor ou professor"; "Tutor" mantém consistência com o
  produto — os botões já são "Travei"/tutor de IA). (2) **Tabela `config_ia`
  (V9)**: 1 linha por usuário (`usuario_id` PK/FK), `api_url`/`modelo`
  obrigatórios, `api_key` opcional, `atualizado_em`. (3) **Chave write-only**:
  `GET /api/tutor/configuracao` devolve `apiUrl`/`modelo` +
  `chaveConfigurada` (boolean) + `globalConfigurada` (o `.env` do site tem
  IA?) — a chave **nunca volta ao frontend nem vai para log** (R11); no
  `PUT`, chave vazia/nula **mantém a atual** (o formulário não vê a chave
  para reapresentá-la); **remover a chave** fica para um `DELETE` futuro
  (registrado aqui). (4) **Chave em texto puro no banco local** do MVP é
  aceito por ora (banco do Jorge; R7 só veta arquivo versionado); **cifragem
  em repouso entra com o deploy público (Fase 5)** — registrado para não
  esquecer. (5) **Prioridade no TutorService**: IA da pessoa (URL + modelo
  preenchidos) > `.env` global > OFFLINE; linha pessoal incompleta (não
  criável pelo PUT validado, mas possível à mão) cai no global. Guardas
  idênticas para qualquer fonte: prompt só com dado público, anti-spoiler
  ≥ 3 chars, fallback OFFLINE em qualquer falha, rate limit 10/min, teor da
  conversa nunca vai log. (6) **Validação do PUT** (422 via
  `RespostaInvalidaException`): `apiUrl` não vazia, ≤ 500, começa com
  `http://`/`https://` (barras no fim removidas — `baseUrl` +
  `/chat/completions` não pode duplicar barra); `modelo` não vazio, ≤ 200;
  `apiKey` ≤ 500. Corpo ausente → 422 (padrão `@RequestBody(required=false)`
  do projeto). (7) **`ClienteTutorDeIA.para(url, chave, modelo)`**
  reaproveita a regra de chave aberta (header `Authorization` só com chave) e
  o timeout do `.env` — a IA da pessoa passa pelas mesmas guardas. (8) **R14**:
  nenhum teste enfraquecido — cobertura ampliada (prioridade da pessoa,
  upsert, chave mantida, validações, DTO sem chave).
- 2026-12-31 — Aba Tutor — **decisões de implementação** (o contrato acima
  não mudou). (1) `ConfiguracaoIaService` cuida do GET/PUT (upsert de 1
  linha por usuário); o `TutorService` só lê `config_ia` para escolher o
  cliente (`clienteDoUsuario()`: pessoa > `.env` > offline). (2) URL
  validada no save: `http://`/`https://` + **barras do fim removidas**
  (`baseUrl` + `/chat/completions` não duplica barra; `"http://"` vira
  `"http:"` e cai no 422). (3) `ClienteTutorDeIA.para(url, chave, modelo)`
  cria cliente sob demanda com o mesmo timeout do `.env` — a IA da pessoa
  passa pelas mesmas guardas; o bean global continua sendo o fallback.
  (4) **Erros no caminho** (transparência): o construtor sem argumento de
  `ConfigIa` é `protected` — outro pacote não referencia (uso do
  construtor completo no `orElseGet`); e o stub do controller test usava
  `apiKey=""` mas corpo JSON sem o campo desserializa `null` (record
  compara por valor) — 1 teste falhou na 1ª run, corrigido e rerodado.
  (5) Frontend: rascunho local + PUT único (mesmo padrão do checklist do
  E3-9); após salvar, invalida `['tutor', 'configuracao']` e o status
  reflete a nova IA; o campo de chave começa vazio (write-only). (6)
  **Restart do Jorge fora do formato anterior**: o cmd oculto com redirect
  (formato da sessão anterior) morreu em silêncio no boot desta (sem
  hs_err/erro/log); usei o formato do launcher oficial (`powershell -NoExit`
  + `mvnw.cmd spring-boot:run` — o padrão do Vite, que sobrevive).
  Registrado para as próximas. (7) **Evidências**: backend **272/0**
  (`ConfiguracaoIaServiceTest` 5/0, `TutorServiceTest` 12/0,
  `TutorControllerTest` 10/0), frontend **32 arquivos/194 testes** + tsc +
  oxlint; ao vivo: `GET /api/tutor/configuracao` 200, V9 no banco dele,
  `/tutor` 200 no Vite, progresso intocado.
- 2027-01-01 — Jorcard-AI (pedido do Jorge, fora do PLANO-EVOLUCAO) —
  **contrato**. Decisões do Jorge (confirmadas por pergunta): (1) botão
  flutuante fixo no canto da tela; (2) a IA passa a ver a lição do módulo.
  Contrato:
  (a) **Prompt do tutor + lição**: `TutorService.cabecalho()` (comum ao
  "Travei" e ao "Explique este erro") inclui o `titulo`, a `descricao`
  (truncada em 600) e o `contextoMercado` (truncado em 400) do módulo —
  conteúdo público do módulo (gabarito fora; R9 e a guarda anti-spoiler
  permanecem). O prompt de sistema orienta usar a lição para exemplos e
  analogias sem revelar o gabarito.
  (b) **Botão flutuante "Jorcard-AI"** (componente `BotaoJorcardAI`): ícone
  Sparkles do lucide + rótulo, fixo no canto (acima da navegação inferior
  mobile). Na tela de exercício (não-boss) o clique abre painel com campo de
  pergunta → `POST /api/tutor/travei` com `{codigoExercicio, mensagem}` (sem
  endpoint novo — a mensagem já é opcional e validada em 500); a resposta
  sai pelo `RespostaDoTutor`, com as guardas de sempre (10/min, anti-spoiler,
  fallback offline). No boss e nas demais páginas o clique → `/tutor`; na
  própria página `/tutor` o botão some.
  (c) **Privacidade**: o teor da pergunta nunca vai para log (regra de
  sempre); a pergunta vai para a IA configurada (pessoa > `.env` > offline).
  (d) Boss não tem tutor (contrato anterior): na página de boss o botão não
  abre o painel de pergunta, navega para `/tutor`.
- 2027-01-01 — Jorcard-AI — **decisões de implementação** (o contrato acima
  não mudou). (1) A lição entra no `TutorService.cabecalho()` — comum a
  "Travei" e "Explique este erro" (uma mudança cobre os dois);
  `exercicio.getModulo()` é seguro porque `travei`/`explicarErro` rodam em
  `@Transactional`. (2) `BotaoJorcardAI` não usa `useLocation`: a política
  "some em /tutor" fica no Layout (que já lê o `pathname`) — o componente
  continua puro e o mock de `react-router-dom` do `ExercicioPage.test.tsx`
  nem foi tocado (R14). Na 1ª run dos testes 21 do ExercicioPage falharam
  com a versão do effect; corrigido sem mexer em teste existente. (3) Reset
  do estado ao trocar de exercício via `key={codigoExercicio}` no
  ExercicioPage (remontagem) — o oxlint acusou `set-state-in-effect` no
  reset por effect; a key é o jeito idiomático do React e não deixa effect.
  (4) Botão na página de boss: sem painel de pergunta (boss não tem tutor) —
  o clique leva a `/tutor`. (5) **Evidências**: backend **274/0**, frontend
  **33 arquivos/199 testes** + tsc + oxlint 0; ao vivo: saude ok/ok, travei
  OFFLINE com 3 mensagens, Vite 200 em `/`, `/tutor` e `/modulos/N1-M01`.
- 2027-01-01 — Jorcard-AI **chat com histórico** (ampliação pedida pelo
  Jorge: clicou no botão fora de exercício, caiu na config e não achou o
  chat; ele confirmou "Sim, e com histórico da conversa") — **contrato**:
  (a) **Endpoint novo `POST /api/tutor/perguntar`**: corpo
  `{mensagem, codigoExercicio?, historico?}` — `mensagem` obrigatória ≤500
  (422); `codigoExercicio` opcional (se vier, tem que existir — 404);
  `historico` opcional, ≤4 pares `{pergunta, resposta}` com cada campo
  ≤500 (422). Rate limit de sempre (10/min → 429); corpo ausente/ilegível
  chega ao serviço e vira 422 (padrão do projeto). Resposta: `TutorDto`
  reutilizado (`modo` + `mensagens`).
  (b) **Contexto do prompt**: com exercício — `cabecalho()` (exercício +
  lição do módulo) + histórico + pergunta atual; sem exercício — pergunta
  geral. Prompt de sistema ganha orientação de chat (continuidade pelo
  histórico; exemplos simples em pergunta livre). Guarda anti-spoiler vale
  quando há exercício (sem exercício não há gabarito a vazar).
  (c) **Offline honesto**: sem IA ligada, pergunta livre não tem resposta
  curada — o serviço devolve orientação ("na aba Tutor você liga a sua IA;
  dentro de exercícios, Travei/Explique este erro funcionam sem IA"). Nada
  de fingir resposta.
  (d) **Histórico no frontend** (`ChatTutorProvider` em nível de App):
  bolhas aluno/tutor compartilhadas entre telas — a conversa continua ao
  navegar; cada pedido leva os últimos 4 pares (truncados em 500) no corpo.
  Histórico é da **sessão do app** (recarregou a página, recomeça —
  persistência em banco seria migration futura, se o Jorge pedir). Em falha,
  a pergunta sai da lista (retry limpo).
  (e) **Botão em qualquer tela**: `BotaoJorcardAI` deixa de navegar para
  `/tutor` — em qualquer página ele abre o painel de chat; em exercício
  manda o `codigoExercicio` (contexto + lição), fora dele é geral. O painel
  traz link "Configurar minha IA" → `/tutor`. Esconder em `/tutor` continua
  política do Layout. Boss na tela de exercício: sem chat com contexto
  (boss não tem tutor) — o painel abre geral.
  (f) **Testes existentes tocados (R14 — adaptação, não enfraquecimento)**:
  `Layout.test` e `ExercicioPage.test` passam a montar com
  `ChatTutorProvider` (o botão agora depende do provider — sem ele, o
  componente não tem contexto).
- 2027-01-01 — Jorcard-AI chat — **decisões de implementação** (o contrato
  acima não mudou). (1) `perguntar` reusa `responder()` — com exercício a
  guarda anti-spoiler vale; na pergunta geral (`exercicio == null`) não há
  gabarito a vazar, e a guarda não se aplica (checagem de nulidade explícita
  em `responder`). (2) Offline é **honesto**: pergunta livre sem IA não tem
  resposta curada — `chatOffline` orienta para a aba Tutor (e para os botões
  que funcionam sem IA dentro dos exercícios). (3) O histórico vive no
  frontend (`ChatTutorProvider` em nível de App): a conversa continua entre
  telas; cada pedido leva os últimos 4 pares (truncados em 500). Não é
  persistido — é da sessão do app (persistência em banco seria migration
  futura, se o Jorge pedir). (4) Fast-refresh: `useChatTutor`/contexto foram
  para `chatTutorContexto.ts` (.ts puro) — o oxlint acusou
  `only-export-components` com provider+hook no mesmo arquivo. (5) R14 —
  adaptações (não enfraquecimento): o mock de `react-router-dom` do
  `ExercicioPage.test` passou a preservar o módulo real via `importActual`
  (o Jorcard-AI usa `<Link>`); `Layout.test`/`ExercicioPage.test` embrulham
  com `ChatTutorProvider`. (6) Rolagem do chat usa `scrollTop` (jsdom não
  implementa `scrollIntoView` — sem infra nova no test-setup). (7)
  **Evidências**: backend **284/0**, frontend **33 arquivos/201 testes** +
  tsc + oxlint 0; ao vivo: `perguntar` OFFLINE com orientação, saude ok/ok,
  Vite 200 em `/`, `/tutor` e `/modulos/N1-M01`.
- 2027-01-01 — Jorcard-AI chat — **correção de bug** (Jorge ligou a IA local
  `http://127.0.0.1:8084` com `qwen4-local` e o chat respondeu "Sem IA
  ligada eu nao respondo perguntas livres"; causa raiz verificada com
  evidência). (1) A URL salva foi **sem `/v1`**: o cliente pede
  `{base}/chat/completions` e o servidor dele (Basalt) só responde
  `/v1/chat/completions` — prova: `/chat/completions` → 404;
  `/v1/chat/completions` → 200 em 1,3 s com `content` preenchido (o
  reasoning vai em campo separado — o cliente lê `content` ✓). Decisão:
  `ConfiguracaoIaService.validarUrl` **completa a base com `/v1` quando o
  caminho está vazio** (convenção OpenAI-compatível — Ollama/LM Studio/
  LiteLLM; o hint da aba Tutor já sugere `/v1`); caminho existente não é
  tocado; URL-parseável inválido vira 422. (2) O fallback **mentia**: com a
  IA ligada mas falhando, o chat caía no `chatOffline` ("Sem IA ligada").
  `TutorService.responder` agora distingue (flag `chat` em `ContextoTutor`):
  IA ligada que falha → "Sua IA esta ligada, mas ela nao respondeu agora…"
  + dica do `/v1`; IA respondeu mas a guarda bloqueou (gabarito) → explica o
  bloqueio. `chatOffline` fica só para quem realmente não tem IA. (3) R14 —
  `perguntarComFalhaDaIaCaiNoOffline` renomeada/fortalecida
  (`perguntarComIaLigadaQueFalhaNaoDizSemIa`: exige "nao respondeu" e
  veta "Sem IA ligada") — adaptação a behavior mais honesto, não
  enfraquecimento. (4) A linha do Jorge já tinha sido corrigida por ele
  (re-save com `/v1` às 15:49 — evidência: `atualizado_em`; UPDATE
  replantio casou 0 linhas). (5) **Evidências**: backend **286/0**
  (javaquest_test); ao vivo após restart: saude ok/ok,
  `GET /api/tutor/configuracao` → `http://127.0.0.1:8084/v1` +
  `qwen4-local`, `POST /api/tutor/perguntar` → **modo IA** com resposta
  real do Basalt; Vite 200.
- 2027-01-01 — Jorcard-AI chat — **contexto na Revisão** (o Jorge estava
  dentro de um exercício — de revisão — perguntou "vc consegue ver o desafio
  que estou?" e ouviu que não via; auditoria: só `/modulos/...` e `/revisao`
  renderizam exercício inline, e o botão da Layout em `/revisao` ia **sem
  código** — a página nem tem botão "Travei"). Reprodução com evidência: com
  o código a IA vê o desafio exato (N1-M03-010, com e sem histórico); sem
  código, ela diz que não vê. Decisões: (1) `SessaoDeRevisao` monta o
  `BotaoJorcardAI` com o código do exercício em revisão (mesmo padrão da
  ExercicioPage — key por código; `boss` segue sem contexto) e a Layout
  exclui `/revisao` do botão genérico (senão haveriam dois botões, um sem
  contexto). (2) Resposta geral honesta: sem exercício no contexto, quando o
  aluno pergunta qual desafio está fazendo, a IA diz que não vê e orienta
  abrir o chat de dentro do desafio (só prompt — sem mudança de contrato).
  (3) R14 — RevisaoPage.test: o mock de react-router-dom passou a preservar
  o módulo via `importActual` (o painel usa `<Link>`) e o montar() embrulha
  com `ChatTutorProvider` + `MemoryRouter` (Link precisa de contexto de
  rota — sem ele, o teste novo quebrou com `useContext` nulo); asserções
  antigas intactas (useNavigate segue trocado). (4) **Evidências**: backend
  **286/0**, frontend **33 arquivos/203 testes** + tsc + oxlint 0; ao vivo:
  geral → orientação "abra o chat de dentro do desafio"; com código → a IA
  descreveu o N1-M03-010 exato (Condicionais, if/else if sem else).
- 2027-01-01 — Jorcard-AI chat — **contrato: consciência de tela +
  pedagogia** (pedido do Jorge — a mensagem dele é a aprovação):
  (a) `POST /api/tutor/perguntar` ganha campos opcionais `tela` (rótulo da
  tela, ≤50 → 422) e `codigoModulo` (≤16 → 422; se vier e não existir →
  404). O frontend manda em todo pedido: o provider (nível de App, dentro
  do BrowserRouter) rastreia a rota — Trilha, Hoje, Revisão, Exercício
  (+ módulo da URL), Projetos, Projeto, Perfil, Tutor, não encontrada.
  "As páginas se ligam à IA assim que abertas": o contexto sai da rota na
  hora da página abrir, sem fiação por página (o código do exercício já
  vem do botão da página).
  (b) Prompt: "O aluno está na tela: X" + a lição do módulo em tela
  (título/descrição/mercado — públicos) mesmo sem exercício aberto. O
  gabarito nunca entra (R9) — "saber tudo sobre todos os exercícios" =
  tudo que é público/pedagógico (enunciado, código, lição, conceitos).
  (c) `PROMPT_SISTEMA` (pedagogia do Jorge): sempre tentar ajudar; não dar
  a resposta de bandeja — explicar, perguntar ao aluno, deixar ele chegar
  ao resultado; mostrar exemplos diferentes (variar cenários) e cenários
  do dia a dia (playlist, jogos, receitas…) que façam o aluno pensar;
  meios lúdicos (analogias, "e se…?"); resposta curta com um exemplo/
  cenário quando ajudar.
  (d) Escopo v1: a IA vê o exercício em que o aluno está + a lição do
  módulo em tela; não consulta códigos arbitrários sozinha (arquitetura
  sem tool calls — pedido de exercício específico em outra tela é fase
  futura). Dados mais profundos por tela (progresso da sessão, contagem
  de revisão) - iteração futura se o Jorge pedir.
- 2027-01-01 — Jorcard-AI chat — **consciência de tela + pedagogia —
  implementação**: (a) os campos `tela`/`codigoModulo` do contrato são
  opcionais — clientes antigos seguem funcionando (construtor legado de 3
  args); `tela` é rótulo livre (≤50) derivado da rota no frontend
  (`derivarTela` dentro do provider — sem fiação por página: "as páginas se
  ligam à IA assim que abertas"); `codigoModulo` só sai de `/modulos/:codigo`
  (404 se não existir — falha cedo). (b) O prompt do backend ganha "O aluno
  está na tela: X" + a lição do módulo em tela mesmo sem exercício aberto
  (conteúdo público — gabarito nunca entra, R9); o ramo geral mantém a
  orientação "abra o chat de dentro do desafio". (c) `PROMPT_SISTEMA` codifica
  a pedagogia do Jorge em bullets: sempre tentar ajudar; não dar a resposta
  de bandeja — explicar + perguntar ao aluno; exemplos diferentes variando
  cenários + cenários do dia a dia; meios lúdicos (analogias, "e se…?");
  resposta curta com UM exemplo/cenário quando ajudar. (d) R14 —
  `BotaoJorcardAI.test` assertava o corpo exato do pedido: corpos esperados
  passaram a levar `tela` (o contrato mudou — mensagem do Jorge é a
  aprovação) e o teste de exercício usa a rota real `/modulos/N1-M01`
  (asserção mais forte: tela + codigoModulo); `ExercicioPage.test`
  embrulhado com `MemoryRouter` (o provider usa `useLocation`). (e)
  **Evidências**: backend **290/0**, frontend **33 arquivos/204 testes** +
  build + oxlint 0; ao vivo: a IA nomeou a tela de Revisão, explicou o
  módulo sem exercício (cenário de delivery + pergunta ao aluno), descreveu
  o N1-M03-010 sem dar de bandeja; 422/404 nas validações novas.
- 2027-01-01 — VITRINE NO GITHUB — decisões: (a) as capturas do README são
  do **site real rodando** (Playwright, viewport 1440×900), não mockups —
  evidência de produto vivo; salvas em `docs/img/` com `<img width="560">`
  em tabela markdown (lado a lado no GitHub). (b) A descrição do repo e os
  18 tópicos foram configurados via **REST API do GitHub** com a credencial
  já armazenada do Git Credential Manager (`git credential fill`), sem
  imprimir o token em lugar nenhum (R7). (c) **Pin no perfil não deu para
  fazer por API**: a introspecção do schema GraphQL atual não expõe mutação
  de pin de repositório (só `pinIssue`/`pinEnvironment`); a via antiga
  (`setPinnedItems`) não existe mais. Instrução manual de 2 cliques dada ao
  Jorge (perfil → Customize your pins → javaquest). (d) Deploy público e
  login **não** entraram nesta sessão: são a Fase 5 do PLANO-EVOLUCAO
  ("Compartilhar: autenticação, rate limit, deploy, licença — a fazer só
  quando amadurecer"), decisão futura do Jorge.
- 2027-01-01 — REPO PUBLICADO — descoberto na verificação final: o repo era
  **privado** (acesso anônimo 404 — vitrine invisível para recrutador). Jorge
  deu OK explícito para publicar (pergunta com checagem prévia: `git ls-files`
  só tem `.env.example`; `backups/` no `.gitignore` e fora do Git; nenhuma
  chave em código/docs). `PATCH /repos` → visibility public; propagação
  ~20 s; verificado anônimo: repo HTTP 200, `raw.githubusercontent` das
  capturas HTTP 200, página do repo HTTP 200. Pin no perfil continua manual
  (2 cliques: perfil → Customize your pins → javaquest).
- 2027-01-01 — AUDITORIA DO PERFIL — decisões e limites do token: o token
  do Git Credential Manager tem escopos `gist, repo, workflow` (header
  `X-OAuth-Scopes`) — **sem `user`**: (a) campos do perfil (nome/bio/
  localização) e pin não dão via API → instrução manual dada ao Jorge
  (textos prontos). (b) Archive: `PATCH is_archived:true` foi aceito (200)
  mas o estado `archived` continuou false em 3 tentativas (lote, body
  explícito, verificação GET) — R13: parar e documentar; archive dos 3
  repos duplicados/vazios vira passo manual (Settings → Danger Zone).
  (c) O que o escopo `repo` permitiu e foi feito: renomes (com redirect
  automático verificado), limpar homepage quebrada (Vercel 402),
  descrição do legado, README do perfil reescrito (contents API).
  (d) Renomes escolhidos em minúsculas com hífen (`estoque-rest`,
  `ponto-das-ofertas`, `bylet-personalizados`); os repos com deploy
  Vercel (bylet, global-pet) mantêm o domínio do deploy — bylet pode
  exigir um passo no painel da Vercel se o rename desconfigurar o git
  remote do projeto (verificado só o HTTP da demo, não o redeploy).
- 2027-01-01 — DEMO PÚBLICA VIA TUNNEL (escolha do Jorge após explicação
  de segurança: tunnel não abre porta no PC — conexão outbound só Cloudflare
  → edge; só a porta da demo exposta; banco real intacto). Decisões:
  (a) stack demo isolada: banco `javaquest_demo` = cópia via
  `pg_dump | psql` do banco real (749 exercícios + usuário) — o progresso
  real do Jorge não é tocado; backend demo na 8081
  (`SERVER_PORT`/`DB_URL` por env, que vencem o `.env` via
  `spring.config.import`); Vite demo na 5174 com `VITE_API_TARGET` e
  `--bypass-lock` (o Vite 8 tem lock de um dev server por projeto).
  (b) `vite.config.ts` ganha `allowedHosts: ['.trycloudflare.com']` — sem
  isso o Vite devolve 403 para o Host do tunnel (proteção de DNS rebinding
  por padrão). Nada além do host do tunnel é aceito.
  (c) cloudflared (53 MB) fica FORA do repo em `C:\Users\JORCARD_DEV\tools`;
  script auxiliar `C:\Users\JORCARD_DEV\demo-javaquest.ps1` (fora do repo,
  padrão do launcher oficial) com `-Parar`.
  (d) Limites honestos: URL trycloudflare é temporária (morre ao fechar o
  tunnel); o PC precisa estar ligado; visitantes consomem CPU/RAM locais
  (Judge0 + Basalt) — rate limit de 10/min já existe. Deploy permanente
  (Railway/Supabase/Vercel, com cadastros do Jorge) segue como fase futura.
- 2027-01-01 — SAÍDA NO CHEFE (pedido do Jorge): o cartão de entrada do
  chefe (`CartaoEntradaBoss`) só oferecia "Enfrentar o chefe" — beco sem
  saída para quem não se sente seguro. Decisões: (a) botão secundário
  **"Voltar à trilha"** (`navigate('/')`) em vez de `navigate(-1)`:
  previsível mesmo com deep link aberto direto (o -1 tiraria o aluno do
  app), e a trilha é o lugar de escolher outro módulo ou ir à Revisão.
  (b) Mesma linguagem já existente no chefe bloqueado, que tem exatamente
  esse botão. (c) Aplicado nos dois pontos que montam o cartão (deep link
  `?fase=BOSS` e pós-conclusão do módulo com chefe pendente) via prop
  `aoVoltar`. (d) Teste novo na ExercicioPage.test prova a saída; suíte
  frontend 205/205.
