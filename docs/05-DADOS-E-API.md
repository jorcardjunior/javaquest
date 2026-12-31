# 05 — DADOS E API (contrato único; não improvise)

## 1. Configuração

`.env` (na raiz do repositório; **nunca versionado**):

```
DB_URL=jdbc:postgresql://<HOST_DO_SESSION_POOLER>:5432/postgres?sslmode=require
DB_USER=postgres.<REFERENCIA_DO_PROJETO>
DB_PASSWORD=<senha>
```

`backend/src/main/resources/application.properties` (trecho essencial):

```properties
spring.application.name=javaquest
spring.config.import=optional:file:../.env[.properties]

spring.datasource.url=${DB_URL}
spring.datasource.username=${DB_USER}
spring.datasource.password=${DB_PASSWORD}

spring.jpa.hibernate.ddl-auto=validate
spring.jpa.properties.hibernate.default_schema=javaquest
spring.flyway.schemas=javaquest
spring.flyway.default-schema=javaquest

app.conteudo.importar=true
app.conteudo.pasta=../conteudo
app.conteudo.incluir-exemplos=false
app.fuso=America/Sao_Paulo
```

Use o **Session pooler** do Supabase (porta 5432); o Flyway precisa de sessões completas. Se o host direto (`db.<ref>.supabase.co`) falhar por falta de IPv6, use o pooler.
O caminho `../.env` assume que o app é iniciado a partir da pasta `backend/`; confira e ajuste se for iniciado de outro lugar.

## 2. Esquema SQL (Flyway `V1__esquema_inicial.sql`) — copie, não reescreva

Os arquivos prontos estão em `docs/sql/` (`V1__esquema_inicial.sql`, `V2__usuario_padrao.sql`, `V3__conquistas.sql`, `V4__cartoes.sql`) e **são idênticos** ao SQL abaixo. Copie os arquivos. A `V4` é da `evolucao-1` (doc 03, seção 9) — ver seção 2.1.

```sql
create table nivel (
  codigo      varchar(4)   primary key,
  ordem       int          not null unique,
  titulo      varchar(80)  not null,
  subtitulo   varchar(160),
  cor         varchar(9)   not null,
  faixa       varchar(40)
);

create table modulo (
  codigo        varchar(12)  primary key,
  nivel_codigo  varchar(4)   not null references nivel(codigo),
  ordem         int          not null,
  tipo          varchar(8)   not null check (tipo in ('NORMAL','BOSS')),
  titulo        varchar(120) not null,
  descricao     text,
  unique (nivel_codigo, ordem)
);

create table exercicio (
  codigo         varchar(16) primary key,
  modulo_codigo  varchar(12) not null references modulo(codigo),
  ordem          int         not null,
  tipo           varchar(24) not null check (tipo in
                   ('MULTIPLA_ESCOLHA','VERDADEIRO_FALSO','SAIDA_DO_CODIGO','LACUNA','ACHE_O_BUG','ORDENAR_LINHAS','CODIGO','DIAGNOSTICO','CORRIJA')),
                   -- DIAGNOSTICO e CORRIJA entraram na V7 (EVOLUCAO-3 E3-5)
  dificuldade    smallint    not null check (dificuldade between 1 and 5),
  boss           boolean     not null default false,
  publico        jsonb       not null,
  gabarito       jsonb       not null,
  ativo          boolean     not null default true,
  unique (modulo_codigo, ordem)
);
create index idx_exercicio_modulo on exercicio(modulo_codigo, boss, dificuldade);

create table usuario (
  id                   bigint generated always as identity primary key,
  nome                 varchar(80) not null,
  xp_total             int         not null default 0,
  streak_atual         int         not null default 0,
  maior_streak         int         not null default 0,
  ultimo_dia_estudo    date,
  meta_diaria          int         not null default 10
);

create table tentativa (
  id                  bigint generated always as identity primary key,
  usuario_id          bigint      not null references usuario(id),
  exercicio_codigo    varchar(16) not null references exercicio(codigo),
  correto             boolean     not null,
  resposta            jsonb       not null,
  dicas_usadas        smallint    not null default 0,
  tempo_ms            int,
  primeira_tentativa  boolean     not null,
  xp_ganho            int         not null default 0,
  criado_em           timestamptz not null default now(),
  confianca           smallint,                 -- E3-2 (V5): confiança declarada 1..3 ou null
  autoexplicacao_opcao varchar(64),             -- E3-3 (V6: raciocínio escolhido
  autoexplicacao_texto text                     -- E3-3 (V6: texto livre opcional)
);
create index idx_tentativa_usuario_ex on tentativa(usuario_id, exercicio_codigo, criado_em desc);

create table progresso_modulo (
  usuario_id     bigint      not null references usuario(id),
  modulo_codigo  varchar(12) not null references modulo(codigo),
  boss_aprovado  boolean     not null default false,
  concluido_em   timestamptz,
  primary key (usuario_id, modulo_codigo)
);

create table revisao_item (
  usuario_id        bigint      not null references usuario(id),
  exercicio_codigo  varchar(16) not null references exercicio(codigo),
  caixa             smallint    not null check (caixa between 1 and 5),
  proxima_revisao   date        not null,
  primary key (usuario_id, exercicio_codigo)
);
create index idx_revisao_proxima on revisao_item(usuario_id, proxima_revisao);

create table conquista (
  codigo     varchar(24) primary key,
  titulo     varchar(80) not null,
  descricao  varchar(200) not null,
  icone      varchar(40) not null
);

create table usuario_conquista (
  usuario_id       bigint      not null references usuario(id),
  conquista_codigo varchar(24) not null references conquista(codigo),
  obtida_em        timestamptz not null default now(),
  primary key (usuario_id, conquista_codigo)
);
```

Decisões embutidas: o **status do módulo é calculado** (regras do doc 03, seção 6.1), não armazenado; o progresso é derivado de `tentativa` (último resultado por exercício) e de `progresso_modulo`.
As conquistas são inseridas pela migração `V3__conquistas.sql` (uma linha por conquista da tabela do doc 03, seção 7).

### 2.1 Migração `V4__cartoes.sql` (evolucao-1; doc 03, seção 9)

Arquivo pronto em `docs/sql/V4__cartoes.sql`, **idêntico** ao SQL abaixo; a cópia para
`backend/src/main/resources/db/migration/` é o passo de implementação da fase:

```sql
-- JavaQuest: cartoes de teoria (doc 03, secao 9 — evolucao-1).
-- Conteudo (cartao) + revisao Leitner por usuario (cartao_revisao) + contexto de mercado (modulo.contexto_mercado).
-- A tabela de revisao de exercicios (revisao_item) fica intencionalmente intocada: PK/FK cobertos por testes.
create table cartao (
  codigo         varchar(16) primary key,
  modulo_codigo  varchar(12) not null references modulo(codigo),
  ordem          int         not null,
  publico        jsonb       not null,
  gabarito       jsonb       not null,
  ativo          boolean     not null default true,
  unique (modulo_codigo, ordem)
);

create table cartao_revisao (
  usuario_id       bigint      not null references usuario(id),
  cartao_codigo    varchar(16) not null references cartao(codigo),
  caixa            smallint    not null check (caixa between 1 and 5),
  proxima_revisao  date        not null,
  primary key (usuario_id, cartao_codigo)
);
create index idx_cartao_revisao_proxima on cartao_revisao(usuario_id, proxima_revisao);

alter table modulo add column contexto_mercado text;
```

### 2.2 Migração `V8__projetos.sql` (EVOLUCAO-3 E3-9; doc 03, seção 11)

Mini-projetos guiados (início da Fase 3 Portfólio). O conteúdo mora em
`conteudo/projetos/` (o importador não o varre como exercícios); o progresso e
o checklist do recrutador ficam numa linha só por usuário+projeto:

```sql
-- JavaQuest: mini-projetos guiados (doc 03, secao 11 — EVOLUCAO-3 E3-9).
-- Conteudo (projeto) + progresso e checklist do recrutador por usuario (projeto_progresso).
create table projeto (
  codigo        varchar(16) primary key,
  nivel_codigo  varchar(4)   not null references nivel(codigo),
  ordem         int          not null,
  titulo        varchar(120) not null,
  resumo        text         not null,
  passos        jsonb        not null,
  ativo         boolean     not null default true,
  unique (nivel_codigo, ordem)
);

create table projeto_progresso (
  usuario_id      bigint      not null references usuario(id),
  projeto_codigo  varchar(16) not null references projeto(codigo),
  passos          jsonb       not null default '[]'::jsonb,
  roda            boolean     not null default false,
  tem_testes      boolean     not null default false,
  readme_explica  boolean     not null default false,
  atualizado_em   timestamptz not null default now(),
  primary key (usuario_id, projeto_codigo)
);
```

### 2.3 Migração `V9__config_ia.sql` (aba Tutor — pedido do Jorge, 2026-12-31)

Configuração de IA **por pessoa** para o tutor (doc 03 §10; contrato em §4.4):
uma linha por usuário com a IA que ele escolheu (URL/chave/modelo). A chave
fica em texto puro no banco local do MVP — a cifragem em repouso entra com o
deploy público (Fase 5, DECISOES); pela API a chave é **write-only** (nunca
volta ao frontend nem vai para log — R11):

```sql
-- JavaQuest: configuracao de IA por usuario para o tutor (aba Tutor -
-- pedido do Jorge, 2026-12-31; doc 05 secao 4.4).
-- A chave fica em texto puro no banco local do MVP; cifragem em repouso
-- entra com o deploy publico (Fase 5 - DECISOES). A chave nunca sai pela
-- API (write-only) nem vai para log (R11).
create table config_ia (
  usuario_id      bigint       primary key references usuario(id),
  api_url         varchar(500) not null,
  api_key         varchar(500),
  modelo          varchar(200) not null,
  atualizado_em   timestamptz  not null default now()
);
```

## 3. Divisão público x gabarito (importador)

| Campo do JSON de conteúdo | Vai para |
|---|---|
| `codigo`, `tipo`, `dificuldade`, `boss` | colunas |
| `enunciado`, `codigoFonte`, `trecho`, `linguagem`, `opcoes`, `linhas`, `conceitos`, `pilha` | `publico` |
| `dicas` | `gabarito` (servidas uma a uma por endpoint, nunca em lote) |
| `respostaCorreta`, `ordemCorreta`, `saidaEsperada`, `explicacao`, `codigoCorrigido`, `linhaDoBug`, `deveCompilar`, `erroComum`, `origem` | `gabarito` |

Exceção: em `ACHE_O_BUG`, `codigoFonte` (com bug) **é público**; `codigoCorrigido` **não**.
`publico` ainda carrega `dicasDisponiveis` (0 a 3) para o frontend desenhar o botão Dica.

Exceção `CODIGO` (Fase 2 — roadmap F12; EVOLUCAO-3 E3-4): o arquivo traz `esqueleto`
(**opcional** — fading: ausente, o editor abre vazio), `etapas` (**opcional**, 2 a 8
textos não vazios — planejamento do algoritmo, sem correção; só no CODIGO), `casos`
(cada um com `entrada`, `saidaEsperada` e `visivel`) e `solucaoReferencia`. De `publico`
saem `esqueleto` (quando houver), `etapas` (quando houver) e `casosVisiveis` — derivado
pelo importador dos casos com `visivel: true`, na mesma ordem, **sem** a chave `visivel`.
Para `gabarito` vão `casos` inteiros e `solucaoReferencia` (revelada só depois da
resposta, no padrão de `codigoCorrigido` do ACHE_O_BUG; R9).

Exceções `DIAGNOSTICO` e `CORRIJA` (EVOLUCAO-3 E3-5): no `DIAGNOSTICO`, `pilha`
(a pilha de execução real) e `codigoFonte` (com bug) são públicos; `respostaCorreta`
e `explicacao` vão para `gabarito`. No `CORRIJA`, `codigoFonte` (com bug — ponto de
partida do editor), `casosVisiveis` (derivado como no CODIGO) são públicos; `casos`
inteiros e `solucaoReferencia` vão para `gabarito` (R9). A correção do `CORRIJA`
reaproveita o pipeline do CODIGO (§4.1).

Exceção `rastreio` (EVOLUCAO-3 E3-6): campo público opcional de
`SAIDA_DO_CODIGO` — traço passo a passo (2 a 40 passos de
`{linha, explicacao, estado: [{variavel, valor}], saidaAcumulada}`, **sem
correção**). Vai para `publico` inteiro; a semântica (a última
`saidaAcumulada` bate com a execução real) é garantida pelo validador de
conteúdo (R15) e a estrutura pelo importador.

**Cartão de teoria** (doc 03, seção 9.2): em `cartao`, `codigo`, `pergunta` e `conceitos` vão
para `publico`; `resposta` vai para `gabarito` — nunca exposto antes de o usuário responder (R9).
`contextoMercado` do módulo vai para a coluna `modulo.contexto_mercado` (pública).

## 4. API REST

Prefixo `/api`. JSON em UTF-8. Erros: `ProblemDetail` (RFC 9457) com `type`, `title`, `status`, `detail` e, quando útil, `codigoErro`.
O usuário vem de `UsuarioAtual` (hoje: id 1). **Nenhum endpoint aceita `usuarioId` do cliente.**

| Método e rota | Descrição | Resposta |
|---|---|---|
| `GET /api/saude` | saúde da API e do banco | `200 {"status":"ok","banco":"ok"}` / `503` |
| `GET /api/trilha` | níveis, módulos e status | `200 TrilhaDto` |
| `GET /api/modulos/{codigo}` | detalhe do módulo e progresso | `200 ModuloDetalheDto` / `404` |
| `GET /api/modulos/{codigo}/proximo` | próximo exercício (regular, ou boss se liberado e solicitado com `?fase=BOSS`) | `200 ExercicioDto` / `204` / `409` se módulo bloqueado |
| `GET /api/exercicios/{codigo}/dicas/{n}` | texto da dica `n` (1 a 3) | `200 {"numero":n,"texto":"..."}` / `404` |
| `POST /api/exercicios/{codigo}/respostas` | corrige e atualiza tudo (CODIGO/CORRIJA: roda todos os casos; ver §4.1) | `200 ResultadoDto` / `404` / `422` |
| `POST /api/exercicios/{codigo}/execucoes` | roda o `codigoFonte` do usuário nos casos **visíveis** (botão Executar; não corrige, não dá XP, não conta como resposta) | `200 ExecucaoResultadoDto` / `404` / `422` / `503` |
| `POST /api/exercicios/{codigo}/autoexplicacao` | autoexplicação após erro (opção e/ou texto livre; §4.2); atualiza a última `tentativa` errada do usuário | `204` / `404` / `422` |
| `GET /api/exercicios/{codigo}` | o exercício pelo código (deep link do desafio do dia; só conteúdo público) — E3-7 | `200 ExercicioDto` / `404` |
| `GET /api/desafio-do-dia` | problema de síntese do dia + status de hoje + sequência de desafios (§4.3) — E3-7 | `200 DesafioDoDiaDto` / `404` |
| `POST /api/tutor/travei` | perguntas socráticas sobre o exercício atual (nunca a resposta; §4.4) — E3-8 | `200 TutorDto` / `404` / `422` / `429` |
| `POST /api/tutor/explicar-erro` | explicação do engano após errar (exige tentativa — R9; §4.4) — E3-8 | `200 TutorDto` / `404` / `409` / `422` / `429` |
| `GET /api/tutor/configuracao` | "Minha IA": URL/modelo salvos pela pessoa + se a chave existe (write-only — a chave nunca volta) + se o `.env` do site tem IA (§4.4) — aba Tutor | `200 ConfiguracaoIaDto` |
| `PUT /api/tutor/configuracao` | salva a IA desta pessoa (URL/modelo obrigatórios; chave opcional — vazia mantém a atual; §4.4) — aba Tutor | `200 ConfiguracaoIaDto` / `422` |
| `GET /api/revisao/hoje` | até 10 itens vencidos | `200 {"total":n,"itens":[ExercicioDto]}` |
| `GET /api/revisao/caderno` | todos os itens em revisão | `200 [CadernoItemDto]` |
| `GET /api/cartoes/hoje` | cartões de hoje: vencidos (mais antigos primeiro) + novos de módulos iniciados, até 10 (doc 03 §9.5) | `200 {"total":n,"itens":[CartaoHojeDto]}` |
| `POST /api/cartoes/{codigo}/resposta` | autoavaliação do cartão (Leitner doc 03 §9.4) + streak; não dá XP | `200 CartaoResultadoDto` / `404` / `422` |
| `GET /api/recap/semanal` | resumo dos últimos 7 dias vs os 7 anteriores (doc 03 §9.5) | `200 RecapSemanalDto` |
| `GET /api/perfil` | XP, nível, streak, meta, conquistas | `200 PerfilDto` |
| `POST /api/modulos/{codigo}/nivelamento` | (opcional, F6) teste de nivelamento | `200` / `409` |

### DTOs (todos `record`)

```text
TrilhaDto        { niveis: [NivelDto] }
NivelDto         { codigo, ordem, titulo, subtitulo, cor, faixa, status, modulosConcluidos, totalModulos, modulos: [ModuloResumoDto] }
ModuloResumoDto  { codigo, ordem, tipo, titulo, status, respondidos, totalRegulares, percentualAcerto, bossLiberado }
ModuloDetalheDto { codigo, titulo, descricao, contextoMercado?, status, respondidos, totalRegulares, percentualAcerto, bossLiberado, bossAprovado }
ExercicioDto     { codigo, tipo, dificuldade, boss, enunciado, codigoFonte?, trecho?, linguagem?, opcoes?: [{id, texto}],
                   linhas?: [string], dicasDisponiveis, conceitos,
                   esqueleto?, etapas?: [string] (2 a 8 — CODIGO, planejamento sem correção — E3-4),
                   pilha?: string (DIAGNOSTICO — stack trace real — E3-5),
                   rastreio?: [{linha, explicacao, estado: [{variavel, valor}], saidaAcumulada}]
                          (SAIDA_DO_CODIGO — traço passo a passo, sem correção — E3-6),
                   casosVisiveis?: [{entrada, saidaEsperada}] (CODIGO/CORRIJA) }
RespostaRequest  { resposta: { id?: "A".."D"|"V"|"F", ordem?: [int] }, dicasUsadas: 0..3, tempoMs: int,
                   confianca?: 1..3 }
                   (CODIGO/CORRIJA: { codigoFonte: string, dicasUsadas: 0..3, tempoMs: int, confianca?: 1..3 } — sem id/ordem)
AutoexplicacaoRequest { opcao?: string (≤ 64), texto?: string (≤ 2000) }  (pelo menos um presente — E3-3)
ResultadoDto     { correto, respostaCorreta?: {id?, ordem?}, explicacao, saidaEsperada?, codigoCorrigido?, linhaDoBug?,
                   xpGanho, xpTotal, nivelJogador, subiuDeNivel, streakAtual,
                   conquistasNovas: [ConquistaDto], moduloConcluido, bossLiberado, entrouNaRevisao,
                   resultadosPorCaso?: [ResultadoCasoDto], codigoReferencia? (CODIGO — só depois de responder) }
ExecucaoRequest     { codigoFonte: string (1 a 10000 caracteres) }
ExecucaoResultadoDto { compilou: boolean, erroCompilacao?: string, resultados: [ResultadoCasoDto] }
ResultadoCasoDto    { numero: int (1-based), passou: boolean, entrada?: string, saidaEsperada?: string,
                      saidaUsuario?: string, tempoMs?: number, memoriaKb?: number, mensagem?: string }
PerfilDto        { nome, xpTotal, nivelJogador, xpNivelAtual, xpProximoNivel, streakAtual, maiorStreak, metaDiaria, respondidasHoje,
                   sequenciaDesafios: int (dias seguidos com acerto no desafio do dia — E3-7, §4.3),
                   conquistas: [{codigo, titulo, descricao, icone, obtidaEm?}] }
DesafioDoDiaDto  { exercicio: ExercicioDto, moduloCodigo, respondidoHoje: boolean, acertouHoje: boolean,
                   sequenciaDesafios: int }  (E3-7, §4.3)
TraveiRequest      { codigoExercicio: string, mensagem?: string (≤ 500 — onde travou; opcional) }
ExplicarErroRequest { codigoExercicio: string, respostaEnviada?: string (≤ 2000 — a resposta errada dada) }
TutorDto           { modo: "OFFLINE" | "IA", mensagens: [string] (1 a 3 — travei: perguntas
                     socráticas; explicar-erro: a explicação) }  (E3-8, §4.4)
CadernoItemDto   { exercicioCodigo, moduloCodigo, enunciado, conceitos, caixa, proximaRevisao }
CartaoHojeDto    { codigo, moduloCodigo, pergunta, conceitos, novo, caixa?, proximaRevisao? }
CartaoRespostaRequest { acertou: boolean }
CartaoResultadoDto { codigo, correto, resposta, caixa, dominado, proximaRevisao?, streakAtual }
RecapSemanalDto   { inicio, fim, respondidas, acertos, percentualAcerto?,
                    porModulo: [{codigo, titulo, respondidas, acertos, percentual}],
                    destaqueForte?: {codigo, titulo, percentual},
                    destaqueFraco?: {codigo, titulo, percentual},
                    anterior: {respondidas, percentualAcerto?} }
```

Regras do resumo semanal: período = últimos 7 dias (inclusive hoje) vs os 7 anteriores; sem
respostas no período, `percentualAcerto` é `null` (não divide por zero); `destaqueForte`/
`destaqueFraco` só entre módulos com ≥ 1 resposta no período (empate: mais respostas).
`CartaoHojeDto.novo = true` quando o cartão ainda não tem `cartao_revisao` (nesse caso
`caixa`/`proximaRevisao` ausentes).

Regras de validação da resposta: o campo certo para o tipo (`id` para MC/VF/SAIDA/LACUNA/ACHE_O_BUG/DIAGNOSTICO; `ordem` para ORDENAR_LINHAS; `codigoFonte` para CODIGO/CORRIJA — 1 a 10000 caracteres); `ordem` deve ser permutação de `0..n-1`; `dicasUsadas` de 0 a 3 (0 em boss); `confianca`, quando presente, de 1 a 3. Em `AutoexplicacaoRequest`, pelo menos um entre `opcao`/`texto` presente. Violação: `422`.

### 4.1 Execução de código (`CODIGO` e `CORRIJA`) — roadmap F12 / PLANO-EVOLUCAO Fase 2

- `POST /api/exercicios/{codigo}/respostas` com `tipo=CODIGO` ou `tipo=CORRIJA`:
  correto quando **todos** os `casos` passam. Errou → revisão (Leitner) como
  qualquer erro (doc 03 §6.8).
- `POST /api/exercicios/{codigo}/execucoes`: roda o código nos `casosVisiveis` apenas
  (nos dois tipos). **Não** é resposta: sem XP, sem streak, sem revisão, sem desbloqueio.
- No `CORRIJA` o editor abre preenchido com o `codigoFonte` com bug (público) — os
  testes visíveis falham de propósito até o aluno consertar (E3-5).
- `ExecutorDeCodigo` é o único componente que fala com o Judge0 (`app.judge0.url`, default
  `http://127.0.0.1:2358` — sempre `127.0.0.1`, nunca `localhost`: resolve IPv6 e a porta é
  mapeada só em IPv4). O backend **não** executa código do usuário localmente (R8; aceite:
  `git grep -n "ProcessBuilder\|Runtime.getRuntime"` sem resultados).
- Por submissão: `language_id=62` (OpenJDK 13.0.1), `cpu_time_limit=2.0` s,
  `wall_time_limit=5.0` s, `memory_limit=5242880` KB (5 GiB de endereçamento — desvio do
  roadmap de 128 MB: a JVM não inicia com menos; medição em DECISOES EVOLUCAO-2 passo 1),
  sem rede, `base64_encoded=true`, sincronismo com poll (`wait=true`).
- Timeouts: conexão 2 s, leitura 15 s. Judge0 indisponível ou lento → `503` ProblemDetail
  (`codigoErro: "judge0_indisponivel"`), nunca 500 com stack trace. O código do usuário
  **não** vai para log (§7).
- Comparação de saída (mesma regra no validador e no backend): normalizar (CRLF→LF, remover
  espaços em branco do fim) e exigir igualdade exata.
- Casos ocultos no `ResultadoCasoDto`: só `numero`, `passou` e — quando falham — `mensagem`
  (ex.: "tempo limite estourado"); nunca entrada/saída (roadmap F12 item 3). Com
  `compilou=false`, todos os casos ficam `passou=false` e `erroCompilacao` é preenchido.

### 4.2 Previsão (POE), calibração e autoexplicação (EVOLUCAO-3 E3-2/E3-3)

- **POE só no frontend**: `DesafioDeCodigo` pergunta, por caso visível, "o que o seu
  código imprime?" antes do primeiro `Executar` e esconde a `saidaEsperada` até
  chegar o resultado da execução (`ExercicioDto` não muda — a exposição só diminui);
  depois do `Executar`, a UI compara previsão × `saidaUsuario` por caso.
- **Calibração**: `confianca` (1..3) obrigatória na UI antes do `Verificar` (nulável
  na API para pedidos antigos); persistida em `tentativa.confianca` (V5).
  `PainelDeFeedback` mostra confiança declarada × resultado nas duas sessões
  (exercício e revisão).
- **Autoexplicação (E3-3)**: após erro, opção opcional (gerada dos distratores reais
  do exercício) + texto livre, enviados em `POST .../autoexplicacao`; persistidos em
  `tentativa.autoexplicacao_opcao`/`tentativa.autoexplicacao_texto` (V6). O JSON de
  exercício não muda: validador (R15) não é afetado.

### 4.3 Desafio do dia (EVOLUCAO-3 E3-7)

- **`GET /api/desafio-do-dia`**: o problema de síntese do dia (PLANO-EVOLUCAO-3 §4
  lacuna 8 — "problema síntese diário (d5, misto) com sequência").
  - **Pool**: exercícios `ativo` e **não boss** dos módulos **disponíveis** na
    ordem da trilha (módulo `i` disponível no dia D ⟺ todos os anteriores
    concluíram até D — reconstruído de `progresso_modulo.concluido_em`);
    misturam tipos e módulos.
  - **Dificuldade**: d5 primeiro; pool vazio → fallback d4→d3→d2→d1 (o
    endpoint não quebra em install fresco). Sem pool em nenhuma
    dificuldade → `404`.
  - **Escolha determinística pela data**: pool ordenado por `codigo`;
    índice `floorMod(dia.toEpochDay(), tamanho)`. Mesmo dia = mesmo
    exercício; o dia seguinte rotaciona. (Se um módulo concluir durante o
    dia, o pool muda no meio do dia — aresta aceita e registrada em
    DECISOES.)
  - **Sequência de desafios** (`sequenciaDesafios`): dias consecutivos com
    acerto no desafio; hoje em andamento não quebra (conta até ontem —
    mesma semântica do streak de estudo); teto de 365 dias de caminhada.
  - **Resposta**: o desafio é respondido pelo endpoint existente
    (`POST /api/exercicios/{codigo}/respostas`) — XP, streak de estudo,
    revisão, conquistas e meta diária valem sem código novo. `GET
    /api/exercicios/{codigo}` (deep link do cartão "Desafio do dia" da
    HojePage) devolve o mesmo `ExercicioDto` público, sem gate de
    desbloqueio (coerente com o endpoint de resposta).
  - **Sem migração**: status e sequência derivam de `tentativa` (agregado
    por dia no fuso do projeto) + `progresso_modulo`.
- **Perfil "resolvedor de problemas"**: `GET /api/perfil` ganha
  `sequenciaDesafios` ao lado de `streakAtual`/`maiorStreak`.

### 4.4 Tutor de IA (EVOLUCAO-3 E3-8)

- **"Travei" (`POST /api/tutor/travei`)**: perguntas **socráticas** sobre o
  exercício atual — nunca a resposta (PLANO-EVOLUCAO-3 §6: tutor, não oráculo).
  `mensagem` (opcional, ≤ 500) é a nota do aluno sobre onde travou.
- **"Explique este erro" (`POST /api/tutor/explicar-erro`)**: explicação do
  engano em linguagem simples, ancorada no `erroComum`/`explicacao` do
  exercício. **Sem tentativa, `409`** (`codigoErro: "tutor_responda_primeiro"`):
  `erroComum`/`explicacao` estão em `gabarito` (§3) — R9 proíbe exibi-los
  antes de o usuário responder.
- **Fallback offline primeiro (decisão do Jorge)**: sem `TUTOR_API_URL`/
  `TUTOR_MODELO` no `.env` (a chave é opcional — **chave aberta**, decisão
  de 2026-12-31 em DECISOES), ou com a IA falhando (inacessível, timeout,
  não-2xx, JSON inválido, resposta vazia), a resposta é `modo: "OFFLINE"` —
  banco curado de perguntas socráticas por tipo (jamais traz campo de
  gabarito) e, na explicação, o `erroComum` com introdução fixa. O site
  funciona sem IA.
- **IA (qualquer provedor compatível com OpenAI)**: endpoint
  `chat/completions` (`TUTOR_API_URL` + `TUTOR_MODELO` obrigatórios;
  `TUTOR_API_KEY` **opcional** — o header `Authorization: Bearer` só é
  mandado quando não vazia, então IA local sem autenticação como Ollama/LM
  Studio funciona; timeout `TUTOR_TIMEOUT_MS`, padrão 8 s). Receitas por
  provedor: README "Ligando a sua IA". Prompt de sistema veta revelar
  `respostaCorreta`/`codigoCorrigido`/`saidaEsperada`/casos ocultos e manda
  responder em forma de pergunta se a resposta fosse sair.
- **"Minha IA" (aba Tutor — configuração por pessoa, pedido do Jorge
  2026-12-31)**: cada pessoa guarda a própria IA em `config_ia` (V9; §2.3) —
  `GET/PUT /api/tutor/configuracao`. O `PUT` exige `apiUrl` (começa com
  `http://`/`https://`, ≤ 500; barras no fim são removidas) e `modelo`
  (≤ 200); `apiKey` é opcional (≤ 500) e **vazia mantém a chave atual** — a
  chave é *write-only*: o `GET` devolve `apiUrl`/`modelo` +
  `chaveConfigurada` (só se existe) + `globalConfigurada` (o `.env` do site
  tem IA?), nunca a chave. **Prioridade no tutor**: IA da pessoa (URL +
  modelo) > `.env` global > OFFLINE; linha pessoal incompleta cai no
  global. Guardas iguais para qualquer uma (anti-spoiler, fallback, rate
  limit 10/min, teor nunca vai log). Cifragem em repouso: Fase 5 (DECISOES).
- **Guarda anti-spoiler de saída**: resposta da IA contendo literal de
  gabarito (`codigoCorrigido`/`solucaoReferencia`, `saidaEsperada` ou
  `respostaCorreta` de tamanho ≥ 3) é substituída pela versão OFFLINE — o
  vazo nunca chega ao frontend. Respostas curtas ("A"/"B") ficam a cargo do
  prompt (checar `contains` de letra solta daria falso positivo — aresta
  registrada em DECISOES).
- **Rate limit**: 10 requisições/min por usuário (janela deslizante, em
  memória — instância única; rever se escalar). Estourou → `429`
  ProblemDetail (`codigoErro: "tutor_rate_limit"`).
- **Privacidade (R11 + §7)**: o teor da conversa (mensagens, exercício,
  resposta da IA) **nunca** vai para log — só modo, tempo, motivo do
  fallback e estouro de limite.

### 4.5 Mini-projetos guiados (EVOLUCAO-3 E3-9)

Início da Fase 3 Portfólio (doc 03 §11): um projeto guiado por mundo,
construído pelo aluno na máquina dele; o site guia, registra e avalia.
Migração V8 (`projeto` + `projeto_progresso`; doc 05 §2.2).

- **`GET /api/projetos`**: lista chapa ordenada por mundo e código — cada
  item traz `codigo`, `nivelCodigo`, `nivelTitulo`, `titulo`, `resumo`,
  `status` (BLOQUEADO/DISPONIVEL/EM_ANDAMENTO/CONCLUIDO), `totalPassos`,
  `passosConcluidos` (contagem) e `prontoParaPortfolio`.
- **`GET /api/projetos/{codigo}`**: detalhe — o mesmo + `passos` (cada um
  com `ordem`, `titulo`, `instrucao`, `criterio` e `concluido`) e
  `checklist` (`roda`/`temTestes`/`readmeExplica`). Inexistente → **404**
  (`codigoErro: "projeto_nao_encontrado"`). Mundo bloqueado devolve 200 com
  status BLOQUEADO (não há gabarito a esconder).
- **`POST /api/projetos/{codigo}/passos/{ordem}`**: marca o passo como
  concluído, **idempotente** (repetir = 200 sem duplicar). Erros: **404**
  projeto ou passo; **409** `codigoErro: "projeto_mundo_bloqueado"` (mundo
  não liberado — doc 03 §11.3); **409** `codigoErro: "projeto_passo_fora_de_ordem"`
  (o passo anterior não está concluído — ordem guiada).
- **`POST /api/projetos/{codigo}/checklist`**: corpo
  `{roda, temTestes, readmeExplica}` — as 3 perguntas booleanas do
  checklist do recrutador ("roda? tem teste? README explica?"). Todas
  obrigatórias; corpo ausente/inválido → **422 pelo serviço** (padrão do
  projeto com `required=false`). Mundo bloqueado → **409**
  `projeto_mundo_bloqueado`.
- **Resposta das mutações** (`ProjetoProgressoDto`): `codigo`, `status`,
  `totalPassos`, `passosConcluidos` (contagem), `concluido`, `checklist` e
  `prontoParaPortfolio` (todos os passos + três "sim" no checklist).
- **Desbloqueio**: mundo N disponível ⇔ N1 ou o BOSS do mundo N-1 está
  CONCLUÍDO (mesma regra do primeiro módulo de nível). **Sem XP e sem
  streak** por projeto (DECISOES).

## 5. Fórmulas

As fórmulas de XP, nível do jogador, streak, Leitner, seleção adaptativa e desbloqueio estão em **`docs/03-CURRICULO-DESAFIOS.md`, seção 6**. São a única fonte da verdade: implemente como classes puras e teste cada uma.

## 6. Avaliação por tipo (`AvaliadorDeResposta`)

| Tipo | Correto quando |
|---|---|
| MULTIPLA_ESCOLHA, VERDADEIRO_FALSO, SAIDA_DO_CODIGO, LACUNA | `resposta.id == gabarito.respostaCorreta` |
| ACHE_O_BUG | `resposta.id == gabarito.respostaCorreta` (a opção "Linha N" correta) |
| DIAGNOSTICO | `resposta.id == gabarito.respostaCorreta` (a causa correta — E3-5) |
| ORDENAR_LINHAS | `resposta.ordem == gabarito.ordemCorreta` (igualdade exata da lista) |
| `CODIGO` e `CORRIJA` | todos os `casos` passam via `ExecutorDeCodigo` (§4.1): compilou + saída normalizada igual à esperada; falha de compilação ou estouro de tempo/memória reprova o caso. **Não passam pelo `AvaliadorDeResposta`** — quem orquestra é o serviço de respostas |

A autoavaliação do cartão (doc 03, seção 9.4) **não** passa pelo `AvaliadorDeResposta`:
`correto` é o próprio `acertou` declarado pelo usuário em `CartaoRespostaRequest`.

Submissão `CODIGO` errada entra na revisão (caixa 1) como qualquer erro (doc 03 §6.8);
`POST /execucoes` **não** é resposta (não afeta XP, streak, revisão nem desbloqueio).

## 7. Segurança básica do backend

- CORS: em dev, o proxy do Vite evita CORS; para produção, `app.cors.origens` configurável, sem `*`.
- Nunca registrar (log) o corpo das respostas nem o gabarito.
- Logs sem dados pessoais. Sem stack trace para o cliente (`ProblemDetail` genérico em 500).
- Limite de tamanho do corpo da requisição (ex.: 16 KB).
- Tutor de IA (E3-8): o teor da conversa nunca vai para log (só modo/tempo/motivo do
  fallback/limite); rate limit de 10 requisições/min por usuário (§4.4).
