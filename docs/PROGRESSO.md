# PROGRESSO — JavaQuest

> Memória do projeto. Toda IA lê este arquivo ao começar e atualiza ao terminar.
> Marque `[x]` somente quando a checklist de aceite da fase passou DE VERDADE (com evidência no relatório).

## Fases

- [x] **F0** Fundação do repositório (backend + frontend + conexão com o banco)
- [x] **F1** Banco de dados (Flyway) e entidades
- [x] **F2** Contrato de conteúdo, validador e importador
- [x] **F3** Motor do jogo (API: trilha, exercício, resposta, XP, desbloqueio)
- [x] **F4** Frontend: base, design system e trilha
- [x] **F5** Frontend: telas de exercício (6 tipos) e feedback
- [x] **F6** Gamificação e retenção (revisão, streak, conquistas, perfil, boss)
- [x] **F7** Conteúdo Nível 1 — Fundamentos de Lógica
- [x] **F8** Conteúdo Nível 2 — Core Java
- [x] **F9** Conteúdo Nível 3 — Backend Júnior
- [x] **F10** Conteúdo Nível 4 — Pleno
- [x] **F11** Conteúdo Nível 5 — Sênior
- [x] **F12** (opcional) Editor de código com execução via Judge0 — **entregue
  na EVOLUCAO-2** (passos 1–2.6: Monaco + sandbox Judge0 + tipo CODIGO + 27
  exercícios "escreva você"; ver Log de sessões)
- [x] **F13** Polimento, acessibilidade e deploy

> As fases F7–F11 só dependem da F2. Podem ser feitas **em paralelo** com F3–F6 por outra sessão de IA.

## Contagem de conteúdo (atualizada na EVOLUCAO-3)

| Nível | Meta mínima | Feitos | Validador |
|---|---|---|---|
| N1 | 135 + boss 10 | 169 | APROVADO |
| N2 | 154 + boss 10 | 193 | APROVADO |
| N3 | 120 + boss 10 | 131 | APROVADO |
| N4 | 120 + boss 10 | 134 | APROVADO |
| N5 | 110 + boss 10 | 122 | APROVADO |

Feitos = exercícios em `conteudo/nX/` (incluindo BOSS, os 32 CODIGO — 27 do
passo 2.6 da EVOLUCAO-2 + 5 problemas reais do E3-4 — e os 6 DIAGNOSTICO/
CORRIJA do E3-5); total **749** no banco (importador após o restart da
EVOLUCAO-3) — a árvore validada soma 759 (os 10 de `conteudo/exemplos/` não
são importados) + **5 mini-projetos** em `conteudo/projetos/` (E3-9).

## Plano da sessão atual

1. ~~F0~~–~~F11~~ e ~~F13~~ concluídas. ~~EVOLUCAO-1 (estudo que cola)~~ concluída
   (2026-12-27) — ver Log de sessões.
2. Fase 2 do `PLANO-EVOLUCAO.md` (Mão na massa) — **passo 1 (infra Judge0) CONCLUÍDO em
   2026-12-27**: Judge0 CE 1.13.1 oficial rodando em Docker Desktop/WSL2 (cgroup v2) com o
   workaround da issue #567; Java executa sandboxed (`Accepted`, stdout conferido). Stack em
   `C:\Users\JORCARD_DEV\judge0\` (fora do repo, R7); API só via `127.0.0.1:2358`. Detalhes:
   DECISOES (EVOLUCAO-2 passo 1). Passo 2 em subpassos (commit por passo): **2.1 contrato**
   (docs 03/05 + DECISOES — feito, commit `9d6b0e2`); **2.2 backend feito**
   (separador + DTO + serviço + 7 testes, commit `05294e4`, suíte 145/0);
   **2.3 backend feito** (commits `3841f21`/`4350a8d`/`9701c9f`): `ExecutorDeCodigo`
   (Judge0 verificado empiricamente) + `POST /execucoes` + rota CODIGO em
   `/respostas` + config `app.judge0` + 13 testes (suíte **163/0**) + smoke ao
   vivo contra o Judge0 real; **2.4 frontend feito**
   (commits `663b724`/`255a0b1`/`16181cb`/`714e221`: Monaco 0.58 local + `DesafioDeCodigo`
   + wiring em sessão e revisão + feedback CODIGO; suíte **129/0**); **2.5 feito**
   (validador CODIGO: esquema + `--release 13` + casos com stdin; exemplo
   `N1-M04-004`; árvore **721 exercícios APROVADO** + bateria negativa 9/9);
   **2.6 feito** (27 exercícios CODIGO — 1 por módulo de Java puro; árvore
   **748 exercícios APROVADO**; Judge0 real **81/81 casos**; banco **738 /
   27 CODIGO** após reimport); **2.7 feito** (docs finais: F12 marcada [x],
   PLANO/README/contagem atualizados + relatório da fase).
   **FASE 2 (MÃO NA MASSA) CONCLUÍDA em 2026-12-27** — a F12 do roadmap
   antigo ficou absorvida por esta fase (marcada [x] na lista de Fases).

## Plano da sessão (EVOLUCAO-2 passo 2.4 — frontend CODIGO) — CONCLUÍDO

1. ~~2.4a tipos + wrapper Monaco~~ **FEITO** (commit `663b724`): `tipos.ts`
   (`CasoVisivel`/`ResultadoCaso`/`ExecucaoResultado` + `esqueleto`/`casosVisiveis`
   no `ExercicioDto`, `codigoFonte` no `RespostaRequest`, `resultadosPorCaso`/
   `codigoReferencia` no `Resultado`), rótulo "Escreva o código", `EditorDeCodigo`
   (monaco-editor **0.58.0 local**, sem CDN, worker via Vite, tema com a paleta do
   app) + 4 testes.
2. ~~2.4b `DesafioDeCodigo`~~ **FEITO** (commit `255a0b1`): editor + casos visíveis
   + botão Executar + painel por caso (oculto só com numero/passou/mensagem; erro de
   compilação em destaque) + rota lazy no `ConteudoDoExercicio` + 9 testes.
3. ~~2.4c `ExercicioPage` + `PainelDeFeedback`~~ **FEITO** (commit `16181cb`):
   `codigoFonte` do `esqueleto`, ação Executar → `/execucoes`, corpo CODIGO no
   Verificar (sem chave `resposta`), guarda de atalhos de teclado; feedback com
   "Resultado dos casos" sempre + solução de referência só no erro. +4 testes.
4. ~~2.4d `RevisaoPage`~~ **FEITO** (commit `714e221`): mesma wiring da sessão
   regular — CODIGO no caderno de erros seria inrespondível sem isso — + 2 testes.
5. ~~Docs: doc 04 + DECISOES + PROGRESSO~~ **FEITO** (neste commit). Evidência:
   `npm test` **129/0** (era 110), `tsc -b` limpo, oxlint limpo.

## Plano da sessão (pendências do Jorge — cartão + bônus BOSS) — CONCLUÍDO

Jorge respondeu as duas decisões pendentes (EVOLUCAO-1 passo 6, item 1 + nota do
passo 7):

1. ~~Fluxo de revelação do cartão~~ **FEITO sem mudança de código**: a resposta foi
   "virar → declarar → revelar" (R9 absoluta) — exatamente o fluxo já implementado
   (`CartaoDeTeoria`: frente → "Virar cartão" → "Errei"/"Acertei" → POST → revela
   resposta + caixa/streak). Estilo Anki descartado pelo Jorge. Registro em DECISOES.
2. ~~Bônus +200 XP ao concluir módulo BOSS~~ **FEITO**: o código já concede
   `BONUS_NIVEL` (200) a módulo tipo BOSS concluído (NORMAL ganha `BONUS_MODULO`
   50); Jorge confirmou com "sim". Faltava travar o comportamento com teste: novo
   `bossDeNivelConcluidoDaBonusDe200` em `RespostaServiceTest` (N1-M01 vira tipo
   BOSS dentro do teste, 10 boss sintéticos, 7 acertos = mínimo + últimos errados;
   resposta errada não dá XP, então o `xpGanho` final é o bônus puro: 200 exatos).
   Helper `criarBossDoModulo` agora formata com `%02d` (B01..B05 inalterados para
   os testes existentes; B06..B10 novos).
3. Rotina backend completa (parar backend → reset schema → `mvnw test` → reset →
   religar) + docs (DECISOES/PROGRESSO) + commit.

## Plano da sessão (EVOLUCAO-2 passo 2.5 — validador CODIGO + exemplo) — CONCLUÍDO

1. ~~Validador~~ **FEITO** (`ferramentas/validar_conteudo.py`): tipo `CODIGO` no
   esquema (espelhando doc 05 §3/§4 e o `SeparadorDeGabarito`: esqueleto ≤ 40
   linhas, solução ≤ 60, `class Main`, `System.in` liberado só aqui via
   `PROIBIDOS_CODIGO`, casos com `entrada`/`saidaEsperada`/`visivel` + ≥ 1
   visível, campos de outros tipos vetados) e na execução (R15): referência
   compilada com `javac --release 13` (suporte conferido empiricamente no JDK
   21.0.12.1 local: record reprova, `var` passa) + **um processo por caso** com
   a entrada no stdin bruto, comparação com a semântica do contrato
   (`normalizar_saida`: CRLF→LF + trim do fim — espelho de
   `ExecutorDeCodigo.normalizar`).
2. ~~Exemplo~~ **FEITO**: `N1-M04-004` (CODIGO — soma de 1 a n; visíveis 5→15
   e 10→55, oculto 1→1) em `conteudo/exemplos/N1-M04-lacos.json`. Fixtures de
   teste do backend **congelados** (9 exercícios — `ConteudoImportadorTest`
   depende; decisão + nota no `application.properties` de teste).
3. ~~Evidência~~ **FEITO**: arquivo novo APROVADO (4 exercícios) + árvore inteira
   **61 arquivos | 721 exercícios | 307 cartões | 0 erros | 0 avisos — APROVADO**
   (`CODIGO=1` por tipo) + bateria negativa **9/9** (saída errada, record no
   release 13, `class Main` ausente, todos ocultos, `visivel` ausente, campo de
   outro tipo, `System.exit`, `System.in` permitido, esqueleto 41 linhas).
   Backend/frontend não tocados (nenhuma suíte Java/JS rodada; só comentário em
   `application.properties` de teste). Docs + commit.

## Plano da sessão (EVOLUCAO-2 passo 2.6 — conteúdo CODIGO em lotes N1→N5) — CONCLUÍDO

Meta (doc 03 §3 + DECISOES 2.1 decisão 9): ≥ 1 exercício CODIGO por módulo de
**Java puro** — 27 módulos (N1-M01..M09, N2-M01..M11, N3-M09, N4-M01..M04,
N5-M01/M02). BOSS de nível fora da meta (revisão do nível, não módulo de
conteúdo). Inserção: **append no fim do array `exercicios`** (ordem máxima →
último da fase NORMAL; o grupo boss intocado). Lotes com commit próprio: N1,
N2, N3–N5; cada lote passa no validador (R15) antes do commit.

Design (código | dif | conceito-chave):

| código | dif | tarefa |
|---|---|---|
| N1-M01-016 | 2 | soma de três notas (variável/Scanner) |
| N1-M02-017 | 2 | soma dos dígitos (divisão inteira/resto) |
| N1-M03-016 | 2 | PAR ou IMPAR (condicional/resto) |
| N1-M04-018 | 3 | fatorial (laço/acumulador; oculto n=0) |
| N1-M05-016 | 3 | soma dos pares até n (laço+condicional; oculto n=1) |
| N1-M06-017 | 3 | maior do array (laço; oculto n=1) |
| N1-M07-017 | 3 | palavra ao contrário (String/laço) |
| N1-M08-017 | 2 | método maior (método/return; oculto empate) |
| N1-M09-018 | 3 | FizzBuzz (laço/condicional; ordem dos testes) |
| N2-M01-015 | 2 | Retangulo.area (classe/objeto) |
| N2-M02-016 | 3 | Conta.depositar (encapsulamento; oculto depósito negativo) |
| N2-M03-015 | 3 | som() polimórfico (herança/override) |
| N2-M04-016 | 3 | Operacao +,-,* (interface/dispatch) |
| N2-M05-017 | 3 | parseInt com catch (exceção; oculto "abc") |
| N2-M06-017 | 3 | lista ao contrário (ArrayList) |
| N2-M07-015 | 4 | maior<T extends Comparable> (generics) |
| N2-M08-015 | 3 | soma dos pares com stream (lambda/filter) |
| N2-M09-018 | 2 | linha isBlank/strip (Java moderno, subset 13) |
| N2-M10-017 | 3 | primo (algoritmo; oculto n=1) |
| N2-M11-018 | 4 | anagrama (entrevista; String) |
| N3-M09-013 | 2 | média com método media (clean code/naming) |
| N4-M01-013 | 3 | contar positivos/negativos (SRP/métodos) |
| N4-M02-013 | 4 | estratégia soma/produto (Strategy/interface) |
| N4-M03-013 | 3 | Contador AtomicInteger+synchronized (API, sem threads) |
| N4-M04-013 | 4 | distintos em ordem desc (stream/Comparator) |
| N5-M01-011 | 3 | == vs equals vs intern (JVM/internamento) |
| N5-M02-011 | 3 | soma com LongAdder (J.U.C, sem threads) |

Restrições respeitadas: Java 13 (`--release 13`); entrada só com int/String
(decisão de design: evita ambiguidade de locale no `Scanner.nextDouble`);
saídas com acento OK (Judge0 UTF-8 verificado empiricamente em 2026-12-27);
esqueleto ≤ 40 linhas; solução ≤ 60; dicas = 3; explicacao ≥ 30; ≥ 1 caso
visível; enunciados únicos (o validador confere). Concorrência sem threads
de verdade (doc 03 §5): N4-M03/N5-M02 praticam a API (AtomicInteger/
LongAdder) de forma determinística em thread única.

Execução (registros do dia):
- Mapeamento conferido: os 27 arquivos sem BOM, CRLF e anchor único
  `    }` / `  ],` / `  "cartoes": [` (checagem em script de temp).
- Geração por script de temp (fora do repo — R3) espelhando o validador:
  `javac -encoding UTF-8 -proc:none --release 13` + `java -Xmx128m -Xss1m`
  um processo por caso com a entrada bruta no stdin; `saidaEsperada` =
  `normalizar_saida(stdout)` da execução real (R15: gabarito nunca de
  cabeça). O esqueleto também é compilado como porta de qualidade.
- Código Java das 27 (esqueleto + solução) 100% ASCII — strings e
  comentários; acentos ficam só nos textos do JSON. Saídas também em
  ASCII: decode idêntico em qualquer encoding (o Judge0 até suporta
  acento — bytes verificados —, mas ASCII elimina a variável).
- `docs/plano-modulos/` já tem o plano dos 58 módulos (F2–F6); este lote
  é rastreado pela tabela acima, sem arquivos novos (R3).

Resultado (FEITO): os 27 exercícios gravados (códigos da tabela, um por
módulo de Java puro). N5-M01-011 reformulado após a execução real expor
dependência do pool de strings (DECISOES, decisão 4). Evidência: árvore
**61 arquivos | 748 exercícios | 307 cartões | 0 erros | 0 avisos — APROVADO**
(`CODIGO=28`); Judge0 real **81/81 casos Accepted** nas 27 soluções (49 s);
backend religado e o upsert do importador: banco **738 exercícios, 27
CODIGO** (exemplos não são importados — contagens batem). Backend/frontend
sem mudança de código (nenhuma suíte Java/JS rodada neste passo).

## Plano da sessão (EVOLUCAO-2 passo 2.7 — docs finais + relatório da fase) — CONCLUÍDO

1. PROGRESSO: F12 → [x] (escopo absorvido pela EVOLUCAO-2); plano principal
   marca o 2.7 e a "FASE 2 CONCLUÍDA"; tabela de contagem atualizada
   (162/189/131/134/122 = 738 no banco; nota da árvore 748); entrada no log.
2. PLANO-EVOLUCAO: tabela de status — Fase 1 CONCLUÍDA (estava defasada desde
   o fechamento da EVOLUCAO-1) e Fase 2 CONCLUÍDA (2026-12-27); seção da
   Fase 2 ganha o bloco FEITO dos passos 2.1–2.6 (contrato, backend,
   executor, frontend, validador, conteúdo; "mais LACUNA" era fallback — não
   foi necessário).
3. README: nota do fluxo CODIGO na seção Judge0 (Monaco → `/api/execucoes` →
   sandbox; Judge0 fora do ar → 503 `judge0_indisponivel`; correção via
   `/api/respostas` — R9).
4. DECISOES: entrada do passo 2.7 (4 decisões dos docs finais).
5. Verificação: validador na árvore rerodado (evidência final da fase —
   748 APROVADO esperado; conteúdo não mudou); git status limpo; commit
   `evolucao-2: passo 2.7 ...`; relatório final da EVOLUCAO-2 (§6).
   Sem mudança de código (suítes não rerodadas).

## Plano da sessão (F13 — polimento, acessibilidade e deploy)

1. Auditoria de acessibilidade (axe) em Trilha, Exercício, Revisão e Perfil;
   corrigir tudo que for "serious"/"critical" e anexar relatório em `docs/evidencias/`.
2. Tema claro opcional (`prefers-color-scheme`, tokens do doc 04) — avaliar escopo;
   se simplificado, registrar em `DECISOES`.
3. Desempenho: Lighthouse mobile ≥ 90 em Performance na Trilha; "code splitting do
   editor" N/A — o editor Monaco só existe na F12 (adiada); registrar em `DECISOES`.
4. Backup: script `pg_dump` do schema `javaquest` + instruções de restauração no README.
5. Deploy: pesquisar preços/limites atuais (hospedagem estática + contêiner), escolher
   e registrar em `DECISOES.md` (não publicar agora: sem autenticação, usuário único).
6. Aceite: clone limpo seguindo só o `README.md` (comandos colados no relatório);
   relatórios axe/Lighthouse anexados; `PROGRESSO`/`DECISOES` + relatório final.

## Plano da sessão (F11 — conteúdo Nível 5)

1. Criar `conteudo/n5/` com 12 arquivos (11 módulos × 10 + `N5-BOSS-comite-de-arquitetura.json`,
   10 boss) e plano por módulo em `docs/plano-modulos/N5-M01..M11` + `N5-BOSS` (protocolo doc 07);
   um commit por módulo (plano + JSON).
2. Escada dos 55 regulares (doc 03 N5): d1 0% · d2 15% · d3 35% · d4 35% · d5 15% ±10 p.p.
   → alvo `[d1 0, d2 8, d3 22, d4 14, d5 11]` = 0 / 14,5 / 40 / 25,5 / 20%.
   - M01–M02 (Java puro, mistura 20/10/15/5/35/15): regs `[d2 1, d3 2, d4 1, d5 1]`, boss `[3,3,4,4,5]`.
   - Padrão A (M03, M06, M07, M09, M10, M11): regs `[d2 1, d3 2, d4 1, d5 1]`.
   - Padrão B (M04, M05, M08): regs `[d2 0, d3 2, d4 2, d5 1]`.
   - Boss de módulo (11): difs `[3,3,4,4,5]`; N5-BOSS: difs `[3,3,3,4,4,4,4,5,5,5]`.
   - Nível total: `[0,8,47,40,25]/120` = 0 / 6,7 / 39,2 / 33,3 / 20,8% (todas ±10 p.p.).
3. Mistura por módulo: M01–M02 = SAIDA 2 · LACUNA 1 · ACHE 1 · ORDENAR 1 · MULT 3 · VF 2
   (20/10/10/10/30/20 — dentro de ±10 p.p. de 20/10/15/5/35/15); M03–M11 e N5-BOSS =
   MULT 7 · VF 3 (70/30 exato; código só em `trecho`, sem `codigoFonte`).
4. Lições da auditoria F10 aplicadas desde a geração: `trecho` só com comentário de contexto
   (nunca conclusivo), 3ª dica = critério decisivo sem concluir e sem casar literalmente com a
   opção certa, razão de tamanho das opções ≤ 1,3×, enunciado em pergunta, distratores plausíveis,
   d5 = síntese/trade-off de verdade, VF com V e F misturados (sem marcador absoluto óbvio),
   pares de exercícios sem sobreposição de ângulo, letras ≤ 45% por arquivo, sequências de
   gabarito distintas entre arquivos.
5. Validação: `python ferramentas/validar_conteudo.py conteudo/n5/` → APROVADO (0 erros, 0 avisos)
   + checagem de escada/boss/letras/sequências (script próprio).
6. Auditoria doc 06 §4 (`docs/auditorias/N5.md`) e correção de todo CRÍTICO/IMPORTANTE/MENOR.
7. Reiniciar backend (`Conteudo importado ... | arquivos: 56 | exercicios: 711`), conferir API;
   atualizar `PROGRESSO` (F11 [x], contagem N5=120) e `DECISOES`; relatório final (doc AGENTS §6).

## Plano da sessão (F10 — conteúdo Nível 4)

Protocolo do doc 07, um módulo por vez na ordem do catálogo:

1. Por módulo: plano em `docs/plano-modulos/N4-MYY.md` (12 linhas: código, tipo,
   dificuldade, conceito) + arquivo `conteudo/n4/N4-MYY-slug.json`.
2. Mistura por módulo (doc 03 §3): **N4-M01 a M04 (Java puro)** — SAIDA 20/LACUNA 10/
   ACHE 15/ORDENAR 5/MULT 35/VF 15 → regs [1S,1L,1A,3M,1V] (M04 com 1O em vez de 1M);
   boss [1S,1L,1A,2M] (M04: [1S,1A,2M,1V]); **M05–M10 (framework)** regs 5M+2V, boss
   3M+2V. Escada **regulares** d1 10/d2 20/d3 35/d4 25/d5 10 ±10 → módulos
   M01–M04+M10 = [d1 1, d2 1, d3 2, d4 2, d5 1]; M05–M09 = [d1 1, d2 2, d3 2, d4 2, d5 0];
   boss [3,3,4,4,5]; letra correta ≤45% por arquivo; gabaritos distintos entre arquivos.
3. Lotes de 5 + `python ferramentas/validar_conteudo.py <arquivo>` até `APROVADO`
   (corrigir o exercício, nunca o validador); validador da pasta ao fim de cada módulo;
   commit `fase-10: ...` por módulo; tabela de contagem do PROGRESSO.
4. Ao fim do nível: `N4-BOSS` (10, d3–d5, sem dicas, 7 MULT + 3 VF) + auditoria doc 06 §4
   com subagente sem contexto (`docs/auditorias/N4.md`), corrigir CRÍTICO/IMPORTANTE +
   aceite + relatório.

Fora do escopo: F12 (opcional, Judge0).

## Plano da sessão (F9 — conteúdo Nível 3)

Protocolo do doc 07, um módulo por vez na ordem do catálogo:

1. Por módulo: plano em `docs/plano-modulos/N3-MYY.md` (12 linhas: código, tipo,
   dificuldade, conceito) + arquivo `conteudo/n3/N3-MYY-slug.json`.
2. Mistura por módulo (doc 03 §3): **M01–M08 e M10 (framework)** só MULT 70% + VF 30%
   (regulares 5M+2V, boss 3M+2V; código em `trecho` não compilado); **M09 (Java puro)**
   reg 1 SAIDA · 1 LACUNA · 1 ACHE · 1 ORDENAR · 2 MULT · 1 VF e boss 1 SAIDA · 1 LACUNA ·
   1 ACHE · 2 MULT. Escada regular d1 15/d2 25/d3 35/d4 20/d5 5 ±10 → por módulo
   [d1 1, d2 2, d3 3, d4 1, d5 0]; boss [3,3,4,4,5]; letra correta ≤45% por arquivo.
3. Lotes de 5 + `python ferramentas/validar_conteudo.py <arquivo>` até `APROVADO`
   (corrigir o exercício, nunca o validador); validador da pasta ao fim de cada módulo;
   commit `fase-9: ...` por módulo; tabela de contagem do PROGRESSO.
4. Ao fim do nível: `N3-BOSS` (10, d3–d5, sem dicas, 7 MULT + 3 VF) + auditoria doc 06 §4
   com subagente sem contexto (`docs/auditorias/N3.md`), corrigir CRÍTICO/IMPORTANTE +
   aceite + relatório.

Fora do escopo: F12 (opcional, Judge0).

## Plano da sessão (F7 — conteúdo Nível 1)

Protocolo do doc 07, um módulo por vez na ordem do catálogo:

1. Por módulo: plano em `docs/plano-modulos/N1-MYY.md` (15 linhas: código, tipo,
   dificuldade, conceito — fechando meta, mistura N1 SAIDA 35/LACUNA 15/ACHE 15/ORDENAR 15/
   MULT 10/VF 10 ±10 e escada d1 25/d2 35/d3 25/d4 10/d5 5 ±10) + arquivo
   `conteudo/n1/N1-MYY-slug.json`.
2. Lotes de 5 exercícios; após cada lote `python ferramentas/validar_conteudo.py <arquivo>`
   até `APROVADO` (corrigir o exercício apontado, nunca o validador).
3. Regras por lote: letra correta ≤2 por lote e ≤45% por arquivo; boss com `dicas: []`
   e `boss: true` (2×d3, 2×d4, 1×d5); códigos `N1-MYY-001..015` (o importador faz upsert
   e o conteúdo real substitui os exemplos de mesmo código).
4. Ao fim de cada módulo: validador na pasta `conteudo/n1/` e atualizar a tabela de
   contagem do `PROGRESSO.md`.
5. Ao fim do nível: `N1-BOSS` (10, d3–d5, sem dicas) + auditoria do doc 06 §4 com
   subagente sem contexto (relatório em `docs/auditorias/N1.md`) + aceite + docs + relatório.

Fora do escopo: F12 (opcional, Judge0).

## Plano da sessão (F8 — conteúdo Nível 2)

Mesmo protocolo do doc 07 da F7, com as metas do N2 (doc 03 §2/§3/§4):

1. Por módulo (`N2-M01`..`N2-M11`): plano em `docs/plano-modulos/N2-MYY.md`
   (14 linhas: 9 regulares + 5 boss `boss: true`/`dicas: []`, 2×d3 2×d4 1×d5) +
   `conteudo/n2/N2-MYY-slug.json`.
2. Mistura regular por módulo: SAIDA 3 · LACUNA 1 · ACHE 2 · ORDENAR 1 · MULT 1 · VF 1
   (33/11/22/11/11/11%, dentro de 35/15/15/15/10/10 ±10). Escada regular: d1 3 · d2 4 · d3 2.
3. Lotes de 5 + `python ferramentas/validar_conteudo.py <arquivo>` até `APROVADO`
   (corrigir o exercício, nunca o validador); validador da pasta ao fim de cada módulo;
   commit `fase-8: ...` por módulo; tabela de contagem do PROGRESSO.
4. Ao fim do nível: `N2-BOSS` (10, d3–d5, sem dicas) + auditoria doc 06 §4 com subagente
   sem contexto (`docs/auditorias/N2.md`), corrigir CRÍTICO/IMPORTANTE + aceite + relatório.

Fora do escopo: F12 (opcional, Judge0).

## Plano da sessão (F6 — gamificação e retenção)

Auditoria inicial: backend F3 já tem `ConquistaService` (todas as condições do doc 03 §7),
`RevisaoService` (hoje/caderno), `PerfilService`, boss 4/5 aprovado e `?fase=BOSS`. Lacunas:
testes por conquista, reprovação 3/5, grade com conquistas bloqueadas, regra de nova tentativa
após rever 5 itens (doc 03 §6.2.4) e todo o frontend (revisão, caderno, perfil, boss, celebrações).

1. Backend: testes para **cada conquista** do doc 03 §7 que ainda falta (CEM, QUINHENTOS,
   SEQ_30, RASTREADOR, CACADOR_DE_BUGS, REVISOR, PERFEICAO, NIVEL_1).
2. Backend: fluxo de boss — teste de **reprovação com 3/5** (e aprovação 7/10 no boss de nível)
   e a regra §6.2.4 (rever 5 itens do Caderno libera nova tentativa no mesmo dia).
3. Backend: `/api/perfil` devolve **todas** as conquistas (bloqueadas com `obtidaEm` ausente)
   para a grade do doc 04 §4.7.
4. Frontend: extrair `ConteudoDoExercicio` (+ rótulos de tipo) para componente compartilhado.
5. Frontend: página `/revisao` — cartão "Revisão de hoje" (vazio: "Nada para revisar hoje.
   Volte amanhã!") + Caderno de erros com filtros por módulo, conceito e caixa; rota real.
6. Frontend: **sessão de revisão** — cabeçalho "Revisão · N itens", itera `GET /api/revisao/hoje`,
   mesmos componentes de tipo/feedback/resumo e atalhos de teclado.
7. Frontend: página `/perfil` — nível + barra de XP, streak atual/recorde, meta diária com anel,
   estatísticas derivadas da trilha e grade de conquistas (obtidas em cor, bloqueadas em cinza).
8. Frontend: **boss** na `ExercicioPage` (`?fase=BOSS`) — cartão de entrada com a cor do nível,
   vidas simbólicas, limite 5/10, sem dicas e tela final (vitória com confete / reprovação com
   as regras de nova tentativa).
9. Frontend: **celebrações** — overlay de subir de nível/concluir (confete ≤1,2 s, pulável,
   `prefers-reduced-motion`) e toast de conquista; integrar nas sessões.
10. Aceite: saída dos testes, SQL + `GET /api/revisao/hoje` com itens vencidos, reduced-motion
    (teste/captura); `PROGRESSO`, `DECISOES`, `README` e relatório.

Fora do escopo desta fase (opcional do roadmap): teste de nivelamento `POST /modulos/{c}/nivelamento`.


## Plano da sessão (F5 — telas de exercício)

1. Tipos `RespostaEnviada`, `RespostaRequest`, `Resultado`, `Dica` em `src/api/tipos.ts`.
2. Componentes por tipo em `src/componentes/exercicio/`: `MultiplaEscolha`, `VerdadeiroFalso`,
   `SaidaDoCodigo`, `Lacuna`, `AcheOBug`, `OrdenarLinhas` (arrastar + subir/descer), cada um
   com teste (selecionar, verificar, feedback).
3. `PainelDeFeedback` (aria-live, foco em Continuar, microcopy do doc 04) e `ResumoDaSessao`.
4. `ExercicioPage`: sessão até 10 via `GET /proximo` em laço até 204, barra de progresso, Dica
   (próxima em faixa warning, some em boss), Verificar só com resposta, atalhos `1–4`/`V`/`F`/
   `Enter`/`D`, opções embaralhadas no cliente, `X` com confirmação de saída.
5. Rota `/modulos/:codigo` na página real; `Layout` esconde barra/navegação no exercício.
6. Aceite: testes dos 6 tipos, sessão real com os 9 exemplos (XP sobe no `/api/perfil`),
   sem `dangerouslySetInnerHTML`, tudo operável no teclado.
7. `PROGRESSO`, `DECISOES`, `README` e relatório.

## Plano da sessão (EVOLUCAO-1 — estudo que cola)

1. ~~Contrato~~ **FEITO (2026-12-27):** doc 03 seção 5/9 + doc 05 seções 2.1/3/4/6 +
   `docs/sql/V4__cartoes.sql` (validado contra banco descartável) + DECISOES (9 decisões de
   design) + PLANO-EVOLUCAO. Commit `evolucao-1`.
2. ~~Migração V4 no backend + entidades `Cartao`/`CartaoRevisao` + repositórios.~~ **FEITO
   (2026-12-27):** commits `284fb5f`/`20de741`/`e57cf1f`; Flyway V1→V4 `success=t`;
   `mvnw test` 109/0 verde; stack reiniciada e conferida ao vivo (711 exercícios, R9 ok).
3. ~~Importador (`cartoes` + `contexto_mercado`) + validador de cartões.~~ **FEITO:**
   commit `cf37ea4` (importador + separador + 5 testes; `mvnw test` 114/0) + validador
   (checkes de cartão provados em scratch + fixture APROVADO + árvore inteira).
4. ~~`CartaoService`/`CartaoController` (Leitner com autoavaliação; streak; sem XP) + testes.~~
   **FEITO:** commits `6d241b8`/`af7b434`/`f38b4bd`; `mvnw test` **131/0** (17 novos: 12 de
   serviço + 5 HTTP); ao vivo `GET /api/cartoes/hoje` → 200 `total=0` (conteúdo vem no item 7)
   e POST em cartão inexistente → 404; R9 intacto.
5. ~~`RecapSemanal` (endpoint + testes).~~ **FEITO:** commits `db05866`/`cdfef1e`;
   `mvnw test` **138/0** (7 novos); ao vivo `GET /api/recap/semanal` → 200 com o shape exato
   do contrato (período 2026-12-21..27, percentual nulo sem respostas).
6. ~~Frontend: rota "Hoje" (modo dia a dia), tela de cartões que viram, cartão `contextoMercado`,
   resumo semanal, medidor de empregabilidade + MENORs da auditoria.~~ **FEITO (2026-12-27):**
   subpassos a–h, um commit cada — a) `eaefd46` `contextoMercado` no `ModuloDetalheDto`
   (`@JsonInclude(NON_NULL)`; asserções em serviço + HTTP); b) `3b016af` tipos da API +
   `CartaoDeTeoria` (virar → declarar → revelar — R9 absoluta, ver DECISOES) + 9 testes;
   c) `c61b63c` `HojePage` (dose doc 03 §9.5) + rota `/hoje` + nav "Hoje" + 10 testes;
   d) `3f5cbb9` cartão `contextoMercado` na folha do módulo; e) `76a16a4`
   `MedidorDeEmpregabilidade` (12 habilidades → módulos concluídos) na Perfil;
   f) `4384efc`+`02c2b18` lote MENOR da auditoria (código morto verificado sem imports,
   "Streak"→"Sequência", opções travadas em `verificando`, invalidação pós-resposta,
   `aria-live` nas dicas, `formatarData` compartilhado, copy do 404, confirmação de saída
   na Revisão via `DialogoSaida` compartilhado); g) `5b8f348` lote IMPORTANTE (`cliente.test.ts`
   8 contratos, fluxos 404/409/offline nas páginas de exercício/revisão, trap de foco +
   restauração na folha da TrilhaPage). Evidência: `npm test` **110/0** (22 arquivos;
   baseline 73), lint limpo, `npm run build` ✓, ao vivo `/hoje` → 200 (Vite). Conteúdo real
   ainda sem cartões (`total=0` até o item 7). Detalhes em DECISOES (passo 6).
7. ~~Conteúdo: 5–10 cartões + `contextoMercado` nos módulos do N1/N2; validador APROVADO na
   árvore inteira.~~ **FEITO (2026-12-27):** escopo conforme o PLANO (N1/N2 primeiro e
   N3–N5 depois): 305 cartões (6 por módulo NORMAL, N1-M05 com 5) + `contextoMercado` nos
   51 módulos; BOSS intocado. Árvore inteira APROVADO (61 arquivos, 720 exercícios, 307
   cartões, 0 erros, 0 avisos). N5-M01/M02 (formatação compacta) inseridos via texto —
   diff com 0 deleções. Ao vivo: `/api/cartoes/hoje` total=6; módulo com `contextoMercado`.
   Commits `3b43eea`/`1314cf2`/`b5d41e8`/`f76b9a4`. Detalhes em DECISOES (passo 7).
8. ~~`PROGRESSO`/`DECISOES`/`PLANO-EVOLUCAO` atualizados + relatório §6.~~ **FEITO:** docs
   neste commit; relatório §6 emitido ao Jorge — EVOLUCAO-1 encerrada, próxima: Fase 2.

Detalhe dos próximos passos em `docs/PLANO-EVOLUCAO.md` seção "Fase 1".

## Plano da sessão (Auditoria geral 2026-12-31 — qualidade, sem avançar de fase)

O Jorge pediu uma auditoria/qualidade geral (não é fase do PLANO-EVOLUCAO; prefixo de
commit `auditoria:`). Passos, um por vez e sequenciais (aviso de RAM do PLANO §4):

1. ~~Checagens mecânicas~~ **FEITO**: sem TODO/FIXME no backend; sem `System.out.println`/
   `printStackTrace`; sem `Runtime.exec`/`ProcessBuilder`/`orElse(null)` (R8/R11); sem Lombok
   (R11); nenhum segredo real em arquivo versionado (`git grep` conferido — só boilerplate do
   `mvnw`, placeholders `${DB_PASSWORD}`, strings fake de teste e conteúdo didático);
   `.env`/`target/`/`node_modules/` fora do git; `.env.example` só com nomes (R7).
   Achado: `.serena/` (estado da ferramenta Serena) sem ignore → entra no `.gitignore`.
2. ~~Suíte backend (164 esperados) sem tocar o progresso do Jorge~~ **FEITO**: backup
   (`backups/javaquest-20261231-125307.dump`, 336 KB — inclui a tentativa #32 que ocorreu no
   site no ar às 12:52, antes de tudo) → banco `javaquest_test` via `DB_URL` do ambiente
   (vence o import do `.env`) → `mvnw test` **164/0 + BUILD SUCCESS** (25 s); Flyway do zero
   + 9 fixtures no banco de teste; banco dev intocado pela suíte (738/305/2; a única mudança
   foi a #32, prévia à suíte) → banco dropado. Backend parado durante a suíte e religado em
   janela própria (`/api/saude` ok). Decisão no DECISOES; alternativa documentada no README.
3. ~~Suíte frontend~~ **FEITO**: `npm test` **129/0** (24 arquivos, 9,4 s), oxlint sem
   achados, `npm run build` (`tsc -b` + vite) ✓ 1,95 s — aviso de chunk `DesafioDeCodigo`
   (4 MB, Monaco local lazy) é esperado (DECISOES).
4. ~~Validador~~ **FEITO**: `61 arquivos | 748 exercícios | 307 cartões | 0 erros |
   0 avisos — APROVADO` (exit 0; `CODIGO=28` = 27 reais + 1 exemplo; banco confere 27).
5. ~~Spot-check ao vivo~~ **FEITO**: `/api/saude` ok; R9 — 204 (M01/M02 concluídos), 200 sem
   gabarito (boss M02 → `N1-M02-012`), 409 (M03/M04 bloqueados); banco 738/305/**27
   CODIGO**; smoke Judge0 no `N1-M01-016` via `POST /api/exercicios/{codigo}/execucoes`:
   certo 2/2 visíveis (~79 ms/38 MB), errado 0/2 com divergência, oculto nunca executado
   (não grava tentativa — zero impacto no progresso).
6. ~~Drift de docs~~ **FEITO (8 itens MINOR)**: README (baselines 164/129; contagens
   748/738/748; endpoints reais de `/execucoes` e `/respostas`; +4 linhas na tabela da API;
   8081→8080 em 3 linhas; rotina de testes com alternativa que preserva progresso) +
   `roteiro-api.http` (18× 8081→8080) + `.gitignore` (`.serena/`); relatório em
   `docs/auditorias/GERAL-2026-12-31.md`. Nenhum código alterado.
7. ~~`PROGRESSO`/`DECISOES` + commit por passo + relatório §6~~ **FEITO** (esta seção +
   log + DECISOES; commits `auditoria:`).

Fora do escopo: Fase 3 (Portfólio); E2E de navegador do Monaco (pendência registrada na
pausa EVOLUCAO-2); MENORs estruturais das auditorias N1/N2/N3 (registrados como opcionais).

## Plano da sessão (Bug 2026-12-31 — botão "morto" após concluir os regulares do módulo)

Bug relatado pelo Jorge: ao terminar os regulares do N1-M02 e clicar no botão de avançar
("Próxima sessão") da tela "Sessão concluída", nada acontecia; "Voltar à trilha" funciona.

**Diagnóstico** (leitura de código + histórico de tentativas no banco dev — nada alterado):

- Estado real: N1-M02 com 12/12 regulares respondidos (100%); o desbloqueio do chefe
  (`bossLiberado`) vira `true` exatamente na última resposta (`N1-M02-016`, 12:19 BRT);
  chefe = `011`–`015` (4 de 5 para vencer); `011` foi respondida às 12:52 (chegou até ela
  voltando pela trilha, que recarrega os dados); N1-M03 com 409 — **correto** (o módulo só
  conclui depois do chefe; `RegrasDeDesbloqueio.bossAprovado` ≥ 4/5).
- **Causa raiz:** `verificar()` do `ExercicioPage` invalida `['perfil']` e `['trilha']`, mas
  não invalida `['modulo']` — a query que alimenta o `chefePendente` (banner "Chefe do módulo
  liberado" + cartão de entrada do chefe) na própria página. O desbloqueio acontece justo na
  última resposta regular; a página continua com `bossLiberado: false` velho → o banner nunca
  aparece → "Próxima sessão" (`reiniciarSessao`) busca 204 e remonta o mesmo resumo (0/0) =
  botão morto. A folha da trilha recarrega (`['modulo']` fica velho após 30 s) — por isso o
  Jorge encontrou o chefe voltando para a trilha.

Passos (um por vez, commit por passo, prefixo `bug:` — registrado em DECISOES):

1. ~~Diagnóstico~~ **FEITO** (acima; evidências: `ExercicioPage.tsx` — invalidações em
   `verificar()` vs `chefePendente`; `GET /api/modulos/N1-M02` → `bossLiberado: true`;
   tentativas 29–32 no banco; `ExercicioService.proximoBoss` devolve `012` hoje).
2. ~~Teste de regressão em `ExercicioPage.test.tsx`~~ **FEITO**: detalhe do módulo com dado
   velho + resposta que libera o chefe → banner "Chefe do módulo liberado" tem de aparecer e
   "Próxima sessão" tem de levar ao cartão do chefe. **RED** confirmado antes do fix (o teste
   falhava com o ResumoDaSessao sem banner) e **GREEN** depois.
3. ~~Fix em `ExercicioPage.tsx`: invalidar `['modulo']` também em `verificar()`~~ **FEITO**
   (commit `8407967`; uma linha + comentário). Evidência: `npm test` → `Test Files 24 passed`,
   `Tests 130 passed (130)`; `npm run lint` → exit 0; `npm run build` → `✓ built in 1.96s`
   (exit 0). Backend intocado.
4. ~~Conferência no navegador (trilha → M02 → chefe)~~ **FEITO** (Playwright em
   `localhost:5173`, **só navegação** — "Verificar" nunca clicado, nenhuma tentativa gravada;
   `UsuarioFixo` = id 1, então a janela caiu no estado real do Jorge). Botão → endereço, um
   por um:
   - Nó M02 na trilha → `FolhaDoModulo` abre com dado fresco ("12 de 12 exercícios · 100%",
     chips "Em andamento" + "Chefe liberado", botões "Continuar" e "Enfrentar o chefe");
   - Folha "Continuar" → `/modulos/N1-M02` → `CartaoEntradaBoss` ("Chefe do módulo",
     "4 acertos para vencer");
   - Cartão "Enfrentar o chefe" → `?fase=BOSS` + sessão iniciada → questão `N1-M02-012`
     (LACUNA) carregou — `011`, respondida hoje, é pulada corretamente pelo `proximoBoss`;
   - "Sair da sessão" → diálogo "Sair da sessão?" ("Continuar aqui" / "Sair") → "Sair"
     navegou para `/` (trilha fresca: M01 concluído, M02 100% em andamento, M03 bloqueado);
   - Hoje "Praticar" → `/modulos/N1-M02` (cartão); Hoje "Enfrentar o chefe" →
     `?fase=BOSS` — aí o **cartão de entrada aparece primeiro por design**
     (`emBoss && !bossIniciado`, `ExercicioPage` linha 551; o botão do cartão inicia a
     sessão — conferido no passo acima); Hoje "Revisar agora" → `/revisao`;
   - Console: **0 erros** (12 mensagens, nenhuma de erro/warning) em toda a navegação.
   Conclusão: **nenhum botão morto restou** — todos obedecem aos endereços designados; o
   beco sem saída relatado era exatamente o bug corrigido no passo 3.
5. ~~`PROGRESSO`/`DECISOES` + relatório §6~~ **FEITO** (esta seção + DECISOES + relatório).
   Achados a reportar (não corrigir sem decisão do Jorge): (a) módulo CONCLUÍDO ainda mostra
   "Sessão concluída 0/0" e "Próxima sessão" remonta a mesma tela — `chefePendente` exige
   `!bossAprovado`, então o cartão do chefe não aparece para módulo já concluído (atingível
   hoje pelo M01); (b) "Tentar de novo" do chefe no mesmo dia remonta a mesma derrota
   (comportamento testado — doc 03 §6.2.4: o chefe só volta no dia seguinte ou após 5
   revisões do Caderno de erros); (c) chefe dividido em várias sessões no mesmo dia: o
   `desfecho` do frontend usa só os contadores da sessão atual, mas o backend
   (`aprovarBossSeCompleto`, `RespostaService` linha 175) conta os acertos do dia entre
   sessões — ex.: `011` certa na sessão 1 + 3 de 4 na sessão 2 → backend conclui o módulo,
   porém a sessão mostra "O chefe resistiu desta vez" (3/5). Atingível no estado atual do
   Jorge; não perde progresso (voltar à trilha mostra M02 CONCLUÍDO; "Tentar de novo" então
   mostra vitória, pois `modulo.data.bossAprovado` já foi atualizado pela invalidação).

## Plano da sessão (EVOLUCAO-3 — Destravar a lógica + tutor de IA)

Jorge aprovou em 2026-12-31 (após pesquisa na internet com firecrawl — 13 buscas + 2
aprofundamentos, fontes no plano): **todas as ideias** da análise de lacunas
"Destravar a Lógica" + **tutor de IA** ("a pessoa também pode ligar uma IA aos seus
estudos") + "**sempre documente fase a fase**". Plano completo em
`docs/PLANO-EVOLUCAO-3.md` (complementa o PLANO-EVOLUCAO; prefixo `evolucao-3:`).

Passos:
1. ~~E3-0 — documento do plano~~ **FEITO** (2026-12-31): `PLANO-EVOLUCAO-3.md` + decisões
   da sessão em DECISOES (infra do tutor: litellm `:4000` e freellmapi `:3001` exigem
   chave — verificado ao vivo; nenhuma chave procurada, R7) + commits
   `3c5b4d8`/`350e431`/`d2bfab7`.
2. ~~Confirmar com o Jorge a ordem de execução~~ **FEITO** (2026-12-31): "faça na
   ordem que é mais coerente" → recomendada do §8 do plano (E3-1 → E3-2/E3-3 → … →
   E3-8 → E3-9); tutor: **fallback offline primeiro** (IA de verdade quando a chave
   do endpoint local existir).
3. ~~E3-1 — E2E do Monaco com CODIGO real~~ **FEITO** (2026-12-31, commit `616ea53`):
   `ferramentas/verificar_codigo.py` + harness isolado `ferramentas/e2e_codigo.ps1`
   (`javaquest_test` em 8081/5174, seed N1-M01-001–015 para o seletor servir o
   CODIGO N1-M01-016, descarte ao final). Run verde: Monaco monta, colar a solução
   habilita Executar, **Judge0 passa 2 de 2 casos visíveis**, feedback de acerto, XP
   0→66 no banco de teste, 0 erros de console — capturas em `docs/evidencias/` +
   `HARNESS: APROVADO`. Smoke ao vivo em 5173 somente-leitura (módulo N1-M01
   concluído mostra "Sessão concluída 0 de 0"; progresso do Jorge intacto — XP
   1.122, nível 5, M03 desbloqueado). Detalhes do harness e desvios do PowerShell
   5.1 em DECISOES.
4. ~~E3-2 + E3-3 — POE/calibração + autoexplicação~~ **FEITO** (2026-12-31):
   contrato commitado antes de codar (`26e3c0a`); E3-2 backend (`efe8e01`:
   `confianca` 1..3 nulável + V5), E3-2 frontend (`6e85b80` + `2a96e79`:
   portão `SeletorDeConfianca` com atalhos N/M/S, linha de calibração no
   `PainelDeFeedback`, POE no `DesafioDeCodigo`), E3-3 (`6028490` + `a7a3221`:
   V6 + `POST /api/exercicios/{codigo}/autoexplicacao` 204/404/422 e UI de
   reflexão no `PainelDeFeedback`), harness (`cbf6fe0`: POE + portão +
   calibração — `e2e_codigo.ps1` **HARNESS: APROVADO**). Suítes: backend
   **175/0**, frontend **146/146**. Conteúdo intocado (nada para o validador
   R15; o E2E reimportou os 738 exercícios sem erro).
 5. ~~E3-4 — problemas reais sem esqueleto~~ **FEITO** (2026-12-31):
    contrato pré-código (`be6756b`); `esqueleto` opcional + `etapas`
    (`926ce57` backend **179/0**; `f7b1b40` frontend `PlanejamentoDeEtapas`
    **153/153**); validador com as regras novas (`d45e8fb`); lote de 5
    problemas reais sem esqueleto e com etapas (`aaec070`, validador
    **753/CODIGO=33 APROVADO**); regressão E2E (`a02e573`, **HARNESS:
    APROVADO**, importador logou 743). A seguir: E3-5 (depuração com erro
    real) na ordem do §8 do plano.

## Plano da sessão (EVOLUCAO-3 passo E3-2+E3-3 — POE/calibração + autoexplicação) — CONCLUÍDA

1. **Contrato antes de codar** (AGENTS §7 + plano §7): entrada em DECISOES com o
   design de E3-2 (POE só no frontend + `confianca` 1..3 em `RespostaRequest` e
   `tentativa`, migração V5) e de E3-3 (autoexplicação via
   `POST /api/exercicios/{codigo}/autoexplicacao` + colunas em `tentativa`,
   migração V6; opções geradas dos distratores reais do exercício) + atualizar
   `docs/05-DADOS-E-API.md`. Commit.
2. **E3-2 backend**: `confianca` na request (validação 1..3 ou nulo), coluna
   `tentativa.confianca` (V5), persistência em `RespostaService` + testes; suíte
   rodando com `DB_URL=javaquest_test` (criar → rodar → descartar; nunca o banco
   real). Commit.
3. **E3-2 frontend**: POE em `DesafioDeCodigo` (previsão por caso visível antes do
   primeiro `Executar`; `saidaEsperada` escondida até a execução; comparação
   previsto × `saidaUsuario` depois), seletor "que confiante você está?" portão do
   `Verificar` em `ExercicioPage` + `RevisaoPage`, linha de calibração em
   `PainelDeFeedback`; Vitest verde. Commit.
4. **E3-3 backend**: colunas de autoexplicação (V6), endpoint + serviço + testes.
   Commit.
5. **E3-3 frontend**: autoexplicação em `PainelDeFeedback` (só após erro: opções
   dos distratores reais + texto livre opcional) + wiring nas duas páginas;
   Vitest verde. Commit.
6. Ajustar `ferramentas/verificar_codigo.py` (confiança antes do `Verificar`) e
   rerodar o harness como evidência de que o fluxo CODIGO continua verde.
7. Fechar: suítes completas, PROGRESSO/DECISOES atualizados, relatório §6.

**Resultado (2026-12-31):** contrato `26e3c0a` → E3-2 backend `efe8e01`
(suíte 166/0) → E3-2 frontend `6e85b80` + `2a96e79` (135/137 + POE) →
E3-3 backend `6028490` (**175/0**) → E3-3 frontend `a7a3221`
(**146/146** + `tsc --noEmit` limpo) → harness `cbf6fe0`
(**HARNESS: APROVADO**: POE "20" previsto + veredito, portão "Sei",
calibração, Judge0 2/2, XP 0→66, 0 erros de console; `javaquest_test`
criado e descartado). Os 7 passos feitos; 6 entradas de fase em DECISOES.

## Plano da sessão (EVOLUCAO-3 passo E3-4 — problemas reais sem esqueleto) — CONCLUÍDA

1. **Contrato antes de codar** (AGENTS §7 + plano §5/§7): entrada em DECISOES —
   `esqueleto` vira **opcional** no CODIGO (fading: o apoio diminui conforme a
   dificuldade/progresso; o lote de problemas reais nasce **sem** esqueleto) +
   campo público opcional novo `etapas` (2 a 8 textos de etapa do algoritmo —
   scaffold pedagógico de planejamento, **sem correção**, sem mudar
   `RespostaRequest`/endpoints); atualizar docs 03 §5, 05 §3/§4 e 04 (painel
   de planejamento). Commit.
2. **Validador**: `esqueleto` opcional (presente → mesmas regras: ≤ 40 linhas,
   `class Main`, proibidos); `etapas` só no CODIGO (lista de 2 a 8 textos não
   vazios; outros tipos vetam); rodar na árvore sem mudança de conteúdo →
   APROVADO (748). Commit.
3. **Backend**: `SeparadorDeGabarito` (`esqueleto` opcional; `etapas` → público
   + validação estrutural), `ExercicioDto.etapas`; testes — o caso `X-C1` de
   `codigoMalFormadoERejeitado` deixa de valer para o contrato novo (R14,
   justificado em DECISOES), novos testes (CODIGO sem esqueleto aceito;
   `etapas` vai ao público; `etapas` malformada rejeitada). Suíte com
   `DB_URL=javaquest_test` (criar → rodar → descartar). Commit.
4. **Frontend**: `tipos.ts` (`etapas?: string[]`); componente
   `PlanejamentoDeEtapas` (arrastar + subir/descer, mesma interação do
   `OrdenarLinhas`; etapas embaralhadas na exibição; sem correção) + wiring em
   `DesafioDeCodigo` (painel acima do editor quando o exercício tem `etapas`);
   Vitest + `tsc --noEmit`. Commit.
5. **Lote de conteúdo (5 problemas reais, sem esqueleto, com `etapas`)**:
   N1-M03-017 (condicionais), N1-M04-019 (laços), N1-M07-018 (strings),
   N2-M06-018 (Collections), N2-M10-018 (algoritmos). Enunciado em linguagem
   natural + contexto real; casos conferidos por máquina (R15 — o validador
   compila e roda a referência). Validador APROVADO (753). Commit.
6. **Regressão E2E**: `e2e_codigo.ps1` no ambiente isolado (8081/5174,
   `javaquest_test`) — o fluxo M01 (com esqueleto) continua APROVADO e o
   conteúdo novo importa na mesma subida (log do importador).
7. **Fechar**: suítes completas, PROGRESSO/DECISOES/README, relatório §6.
   A reinicialização do backend do Jorge importa os 5 problemas novos
   (upsert do importador; progresso intocado).

**Resultado (2026-12-31):** contrato `be6756b` → validador `d45e8fb`
(sanity das regras novas 10/10; árvore segue APROVADO 748) → backend
`926ce57` (**179/0** no `javaquest_test`; X-C1 virou "esqueleto vazio"
com justificativa em DECISOES) → frontend `f7b1b40` (**153/153** + `tsc`
+ oxlint limpos; drive-by trocou o effect que descartava previsões por
ajuste-durante-render) → lote `aaec070` (5 problemas reais sem esqueleto
e com etapas; saídas pré-computadas com javac --release 13 + stdin bruto;
validador **753/CODIGO=33 APROVADO**) → regressão `a02e573`
(`e2e_codigo.ps1` **HARNESS: APROVADO**; importador logou 743; POE/portão/
calibração do M01 seguem verdes). Os 7 passos feitos; progresso do Jorge
intocado (tudo em `javaquest_test`, criado → rodado → descartado).

## Plano da sessão (EVOLUCAO-3 passos E3-5…E3-9 — final da "Destravar a lógica") — CONCLUÍDA

Pedido do Jorge (2026-12-31): "SIGA ATÉ ACABAR TODAS ETAPAS" — executar as fases
restantes na ordem confirmada (PLANO-EVOLUCAO-3 §8): E3-5 → E3-6 → E3-7 → E3-8 →
E3-9. Regras de cada fase: contrato antes de codar (DECISOES + AGENTS §7), commit
por passo (`evolucao-3:`), suíte da área tocada verde (R4), conteúdo passa no
validador (R15), progresso do Jorge sagrado (backend/E2E no `javaquest_test`),
containers dele não param.

### E3-5 — Depuração com erro real (DIAGNOSTICO + CORRIJA)
1. Contrato em DECISOES + docs 03 §3/§5 e 05 (inclui Flyway **V7** — CHECK de
   `exercicio.tipo`).
2. Validador: DIAGNOSTICO (pilha real: roda o código com bug, confere a linha da
   exceção + os frames `at Main...`) e CORRIJA (com bug compila com --release 13,
   termina e falha em ≥1 caso visível; referência passa em todos) + sanidade.
3. Backend: V7 + enum + `pilha` público + CORRIJA reaproveita o pipeline CODIGO
   (`executar`/`RespostaService`/DTO); testes no `javaquest_test`.
4. Frontend: `DiagnosticoDePilha` (pilha + código + opções); CORRIJA via
   `DesafioDeCodigo` com editor preenchido do `codigoFonte`; guardas de
   `ExercicioPage`/`RevisaoPage`; testes + `tsc` + lint.
5. Lote de 6 (evitando N1-M01 CONCLUÍDO e N1-M02 com chefe em andamento):
   DIAGNOSTICO N1-M06-018 (arrays, d3), N1-M07-019 (strings, d2), N2-M01-016
   (NPE, d3); CORRIJA N1-M04-020 (laços, d2), N1-M09-019 (padrões, d3),
   N2-M06-019 (collections, d3); pilhas e saídas pré-computadas (R15).
6. Regressão E2E + fechamento (PROGRESSO/DECISOES/README).

   **Resultado E3-5 (2026-12-31):** contrato `affadbe` → validador
   `850503f` + `76465c0` (sanidade 12/12 e 5/5; árvore segue APROVADO) →
   backend `e010d6f` (**186/0** no `javaquest_test`; V7 conferida no banco
   do Jorge com ROLLBACK) → frontend `1200576` (**157/157** + `tsc` +
   oxlint limpos) → lote `c0a654e` (6 exercícios; validador **759/
   CORRIJA=3/DIAGNOSTICO=3 APROVADO**; saídas e pilhas pré-computadas —
   a pilha real corrigiu o texto de N1-M07-019) → regressão `e2e_codigo.ps1`
   **HARNESS: APROVADO** (V1→V7 do zero; importador 749; M01 verde).
   Restart do backend do Jorge: um só, no fechamento final da sessão
   (importa E3-5…E3-9 de uma vez). Segue: E3-6.

### E3-6 — Rastreio passo a passo interativo
1. Contrato (campo público `rastreio` — passos `{linha, explicacao, estado,
   saidaAcumulada}`; sem correção; só `SAIDA_DO_CODIGO`, conteúdo em N1-M05)
   em DECISOES + docs 03 §3/§5 e 05 §3/§4.
2. Validador: `rastreio` só em `SAIDA_DO_CODIGO` — estrutura + semântica
   (`linha` no arquivo, variáveis existem no código, `saidaAcumulada` cresce
   monotonicamente e a última bate com a execução real) + sanidade.
3. Backend: `rastreio` em `CAMPOS_PUBLICOS` + validação estrutural no
   `SeparadorDeGabarito` + `ExercicioDto` (`PassoRastreioDto`/`EstadoVariavelDto`)
   + `montarDto`; **sem migração** (coluna `publico` é JSON); testes no
   `javaquest_test`.
4. Frontend: `RastreioPassoAPasso` (stepper: destaque da linha, tabela de
   variáveis, saída até agora, explicação do passo; "Passo anterior/Próximo
   passo"; sem correção) dentro de `SaidaDoCodigo` — a revisão usa o mesmo
   componente de graça; tipos; testes + `tsc` + lint.
5. Conteúdo: `rastreio` nos 6 `SAIDA_DO_CODIGO` de N1-M05 (001, 002, 003,
   006, 011, 015), gerado por execução instrumentada com conferência
   cruzada (última saída acumulada == execução real == `saidaEsperada`;
   R15 — nada de cabeça); validador.
6. Regressão E2E + fechamento (PROGRESSO/DECISOES/README).

   **Resultado E3-6 (2026-12-31):** contrato `618581a` → validador
   `2298d81` (sanidade 14/14 + refino 4/4) → backend `33b402d`
   (**189/0** no `javaquest_test`; sem migração — `publico` é JSON) →
   frontend `f15b15b` (**28 arquivos/161 testes** + `tsc` + oxlint
   limpos) → lote `a2b4cde` (6 exercícios, 53 passos no total, execução
   instrumentada; validador **759 APROVADO**) → `e2e_codigo.ps1`
   **HARNESS: APROVADO** (o importador passou os 6 rastreios pelo
   `validarRastreio`; fluxo M01 verde). Segue: E3-7.

### E3-7 — Desafio do dia
1. Contrato (DECISOES + docs 05 §4/§4.3 e 03 §9.5): `GET /api/desafio-do-dia`
   (`DesafioDoDiaDto`: exercício + módulo + status de hoje + sequência de
   desafios); `GET /api/exercicios/{codigo}` (deep link do desafio — só DTO
   público); `PerfilDto` += `sequenciaDesafios`. Pool: exercícios ativos não
   boss de módulos **disponíveis** (ordem da trilha), d5 primeiro com
   fallback d4→d1, escolha determinística pela data; sequência = dias
   seguidos com acerto no desafio (hoje em andamento não quebra; teto 365
   dias). **Sem migração** (tudo derivado de `tentativa` + `progresso_modulo`);
   a resposta passa pelo endpoint existente de respostas (XP/streak/revisão
   de graça).
2. Backend: `RegrasDoDesafioDoDia` (pura: escolha + sequência) +
   `DesafioDoDiaService` + `DesafioDoDiaController` +
   `ExercicioService.porCodigo`; testes no `javaquest_test` (criar → rodar →
   descartar).
3. Perfil "resolvedor de problemas": `PerfilDto`/`PerfilService` +=
   `sequenciaDesafios`; testes.
4. Frontend: cartão "Desafio do dia" na HojePage (status + "Enfrentar o
   desafio" → `/modulos/{m}?exercicio={c}`); modo `?exercicio=` no
   ExercicioPage (busca `/api/exercicios/{codigo}`; sair volta para /hoje);
   "Desafios seguidos" no PerfilPage; tipos; testes + `tsc` + lint.
5. Verificação do endpoint em ambiente isolado (`javaquest_test`: desafio →
   responder → status/sequência) + fechamento (PROGRESSO/DECISOES/README).

### E3-8 — Tutor de IA (fallback offline primeiro — decisão do Jorge)
11. Contrato (`POST /api/tutor/...`; variáveis `TUTOR_*` no `.env`; teor da
    conversa nunca vai log) + docs.
12. Backend: fallback offline curado por tipo/módulo (perguntas socráticas);
    cliente compatível OpenAI com timeout + fallback; guardas anti-spoiler
    (prompt de sistema + teste com tentativa de spoiler); rate limit; testes.
13. Frontend: "Travei" + "explique este erro"; testes; fechamento.

### E3-9 — Mini-projetos guiados por mundo (Fase 3 do PLANO-EVOLUCAO)
14. Contrato: DECISOES + doc 03 §11 + doc 05 §2.2/§4.5 (antes de codar).
15. Backend: migração V8 + `Projeto`/`ProjetoProgresso` + importador
    (`conteudo/projetos/`) + `ProjetoService` (desbloqueio por mundo, ordem
    dos passos, checklist do recrutador) + `ProjetoController`; testes no
    `javaquest_test` (criar → rodar → descartar).
16. Frontend: `/projetos` (lista por mundo) + `/projetos/:codigo` (passos +
    checklist "roda? tem teste? README explica?") + "Meus projetos" no
    perfil + navegação; tipos; testes + `tsc` + lint.
17. Conteúdo: validador de projetos + 5 projetos guiados (um por mundo);
    árvore APROVADO (R15).
18. Verificação isolada (harness: usuário novo, desbloqueio, guardas,
    404/409/422) + fechamento final: suítes completas,
    PROGRESSO/DECISOES/README/PLANO-EVOLUCAO, relatório EVOLUCAO-3,
    **um só restart do backend do Jorge**.

    **Resultado E3-9 (2026-12-31):** contrato `f44107c` → backend
    `af784ed`/`885b127`/`4e5e7fa`/`6923cd3` (V8 + modelo + importador +
    serviço/controlador; suíte **259/0** no `javaquest_test`) → frontend
    `9b934f7`/`441107b`/`3790aaf` (**31 arquivos/189 testes** + `tsc` +
    oxlint limpos) → conteúdo `b7f7560`/`be02f23`/`2900296` (validador com
    `checar_projeto` + 5 projetos; árvore **66 arquivos | 759 exercícios |
    307 cartões | 5 projetos APROVADO**) → harness descartável
    `verificar_projetos_e39.ps1` **APROVADO** (49 linhas [OK], 0 falhas) →
    **um só restart do backend do Jorge** (V7+V8 no banco dele; progresso
    intocado — evidências no Log de sessões abaixo). **EVOLUCAO-3 ENCERRADA**
    (E3-0…E3-9). Detalhes: DECISOES (E3-9 contrato + implementação) e Log de
    sessões abaixo.

## Plano da sessão (tutor com chave aberta — pedido do Jorge, fora do PLANO-EVOLUCAO)

Jorge: "podemos colocar chave aberta pra a pessoa usar a ia que quiser seja
compativel com openai ou ia local ou qualquer outra?" → escolheu **"chave
aberta + receitas"** (quando perguntado). Prefixo de commit: `tutor-aberto:`.

1. Contrato: DECISOES + doc 05 §4.4 + `.env.example` (chave opcional;
   `configurado` = URL + modelo; header `Authorization` só com chave).
2. Backend: `ClienteTutorDeIA` (header condicional + nova regra) +
   `TutorService` (javadoc) + testes adaptados (R14: mudança de contrato,
   cobertura ampliada) + suíte no `javaquest_test`.
3. README: receitas por provedor (Ollama, LM Studio, litellm, OpenAI,
   OpenRouter, "qualquer outra" = formato OpenAI ou via litellm) + fechamento
   (PROGRESSO/DECISOES).

Decisões de escopo (Jorge): configuração **por pessoa** (tela "Minha IA")
fica para a **Fase 5** (autenticação/multiusuário) — hoje o site tem um
usuário só, então a chave aberta é global (`.env`). O backend dele **não
precisa de restart imediato**: sem `TUTOR_*` no `.env` o comportamento é
idêntico (OFFLINE); o próximo restart compila o código novo sozinho.

## Plano da sessão (aba Tutor — "Minha IA" por pessoa - pedido do Jorge, fora do PLANO-EVOLUCAO)

Jorge: "se tivesse uma aba adicione sua ia de preferencia tutor ou professor
e ai a pessoa coloca o endpoint a url e a chave" → escolheu **"Agora: salvar
+ status"** (quando perguntado). Nome da aba: **Tutor**. Prefixo de commit:
`tutor-aba:`.

1. Contrato: DECISOES + doc 05 (§2.3 V9 `config_ia`, tabela de endpoints,
   §4.4 "Minha IA") + doc 03 §10.
2. Backend A: migração `V9__config_ia.sql` + entidade `ConfigIa` +
   `ConfigIaRepository` (3 arquivos novos) + suíte no `javaquest_test`.
3. Backend B: `ConfiguracaoIaDto` + `ConfiguracaoIaRequest` +
   `ConfiguracaoIaService` + endpoints no `TutorController` +
   `ClienteTutorDeIA.para()` + prioridade no `TutorService` + suíte.
4. Backend C: testes (prioridade da pessoa, upsert, chave write-only,
   validações, HTTP) + suíte.
5. Frontend: rota `/tutor` + item de navegação + `TutorPage` (status +
   formulário "Minha IA") + tipos + testes (vitest/tsc/oxlint).
6. Docs: PROGRESSO + DECISOES (implementação) + README. Restart único do
   Jorge (houve mudança de código — permitido) + verificação ao vivo
   (navigation-only) + backup novo.

## Log de sessões

- 2026-12-16 — F0 — CONCLUÍDA — repo, backend Spring Boot 4.2.0 com `GET /api/saude`, frontend Vite 8 + React 19 + Tailwind 4, README. Verificado com Postgres 17 local em Docker (`.env` aponta para ele; será trocado pelo Supabase).
- 2026-12-16 — F1 — CONCLUÍDA — Flyway V1–V3 no schema `javaquest` (9 tabelas + histórico), 9 entidades com `ddl-auto=validate`, 9 repositórios. `mvnw test` com contexto Spring subindo: 3 testes, 0 falhas. `public` sem tabelas.
- 2026-12-16 — F2 — CONCLUÍDA — validador `APROVADO` (5 arquivos, 9 exercícios, 0 erros); `catalogo.json` conferido contra o doc 03 (5 níveis, 51 módulos + 5 chefes, sem divergência); `SeparadorDeGabarito` puro com 11 testes (um por tipo + varredura dos campos proibidos); `ConteudoImportador` com upsert por `codigo` e transação única. `mvnw test`: 17 testes, 0 falhas. Banco com 5 níveis, 56 módulos e 9 exercícios; 2 subidas seguidas com `APP_CONTEUDO_INCLUIR_EXEMPLOS=true` mantêm 9; `publico::text` sem nenhum campo de gabarito.
- 2026-12-17 — F3 — CONCLUÍDA — 7 regras puras testadas (`CalculadoraXp`, `NivelDoJogador`, `RegrasDeStreak`, `CaixasLeitner`, `SeletorDeProximoExercicio`, `RegrasDeDesbloqueio`, `AvaliadorDeResposta`); 6 services (`Trilha`, `Exercicio`, `Resposta`, `Conquista`, `Revisao`, `Perfil`) + `UsuarioAtual`/`UsuarioFixo`; DTOs `record` do doc 05; controllers de `trilha`, `modulos`, `exercicios`, `revisao` e `perfil` com `ProblemDetail` (400/404/409/422/503); `docs/roteiro-api.http` com 18 requisições. `mvnw test`: **99 testes, 0 falhas**. Roteiro rodou de ponta a ponta contra o backend em 8081 com os 9 exemplos: `ROTEIRO APROVADO (0 falhas)` — 200/204/409/422/400/404 conferidos, `GET /api/modulos/*/proximo` sem `respostaCorreta` nem `explicacao`, resposta errada gravou `revisao_item` caixa 1 com `proxima_revisao` = amanhã. Limite registrado: os exemplos não têm exercícios `boss`, então nenhum módulo conclui pela API com o conteúdo de exemplo (fluxo de conclusão verificado por teste que cria os 5 boss do módulo).
- 2026-12-18 — F4 — CONCLUÍDA — tokens do doc 04 no `@theme` do `index.css` (Tailwind 4) + fontes Inter/JetBrains Mono; 9 componentes (`Botao`, `Cartao`, `BarraDeProgresso`, `Chip`, `NoDaTrilha`, `BlocoDeCodigo`, `Esqueleto`, `EstadoVazio`, `EstadoDeErro`) com 14 testes (4 estados do nó, estados de API, contraste de foco); cliente de API tipado em `src/api/` com `ProblemDetail` (400/404/409/422) e estados carregando/erro/vazio; `Layout` com barra superior (XP, streak, nível via `GET /api/perfil`), navegação lateral no desktop e inferior no celular; `TrilhaPage` consumindo `GET /api/trilha` com TanStack Query — 5 mundos, 56 nós nos 4 estados, folha do módulo em dialog (Escape fecha) e mundos bloqueados com requisito; rotas `/`, `/revisao`, `/perfil`, `/modulos/:codigo` (as três últimas com placeholder "Em breve.", telas da F5/F6). `npm run build` ok; `npm test`: **19 testes, 0 falhas**; `npm run lint` (oxlint) sem achados. Aceite de navegador com `python ferramentas/verificar_trilha.py` (Playwright, backend 8081 + Vite 5173): **`RESULTADO: APROVADO (0 falhas)`** — 360 px e 1280 px sem rolagem horizontal (`scrollWidth` = `innerWidth` e nenhum elemento fora da viewport), 0 erros de console, topbar com dados reais (5 mundos, 56 nós), teclado alcança 56/56 nós e 3/3 links, anel de foco `2px solid #38BDF8` com offset 2 px e os 13 contrastes WCAG iguais aos do doc 04. Capturas em `docs/evidencias/`.
- 2026-12-18 — F5 — CONCLUÍDA — tipos `RespostaEnviada`/`RespostaRequest`/`Resultado`/`Dica` em `src/api/tipos.ts`; os 6 componentes de exercício (`MultiplaEscolha`, `VerdadeiroFalso`, `SaidaDoCodigo`, `Lacuna`, `AcheOBug`, `OrdenarLinhas` — arrastar + subir/descer) cada um com teste (selecionar, feedback, travar após verificar); `PainelDeFeedback` (aria-live, foco em Continuar, microcopy do doc 04, resposta correta, nota de revisão, código corrigido com linha destacada em ACHE_O_BUG) e `ResumoDaSessao` (acertos com barra, XP, tempo, streak, conquistas, "Voltam na revisão", Próxima sessão/Voltar à trilha) com testes; `ExercicioPage` com sessão de até 10 via `GET /api/modulos/{c}/proximo` em laço até 204, barra `min(10, totalRegulares)`, dica (`D`) em faixa warning que some em boss e ao acabar, Verificar só com resposta, atalhos `1–4`/`V`/`F`/`Enter`/`D`/`X` (confirmação de saída com Escape), opções embaralhadas no cliente, erros inline com `role="alert"` e tela de resumo; rota `/modulos/:codigo` real e `Layout` escondendo barra/navegação em `/modulos/*`. `npm run build` ok; `npm test`: **55 testes, 0 falhas** (14 arquivos); `npm run lint` (oxlint) **sem achados**; `git grep dangerouslySetInnerHTML` sem ocorrências. Aceite de navegador com `python ferramentas/verificar_sessao.py` (Playwright, backend 8081 + Vite 5173): **`RESULTADO: APROVADO (0 falhas)`** — módulo N1-M01, 2 exercícios respondidos **só no teclado** (dica com `D`, atalhos numéricos, `Enter` verifica e continua), explicação conferida no painel, XP `0 -> 24` no `GET /api/perfil`, tela sem navegação do Layout e 0 erros de console. Capturas `docs/evidencias/f5-{exercicio,feedback,resumo}-*.png`. Correção no caminho: a rota usa `:codigo` e a página passou a ler `codigo` (antes `useParams().codigoModulo` era `''` e gerava `/api/modulos//`).
- 2026-12-19 — F6 — CONCLUÍDA — Backend: `ConquistaServiceTest` com 14 testes (todas as condições do doc 03 §7), `RespostaServiceTest` com reprovação de boss 3/5, `ExercicioService.proximoBoss` + regra §6.2.4 (`cincoRevisoesApos`: a 5ª revisão de item do caderno após a 1ª tentativa libera nova tentativa no mesmo dia) e `/api/perfil` devolvendo **todas** as conquistas (obtidas primeiro com `obtidaEm`, bloqueadas com `obtidaEm` null) — `mvnw test`: **109 testes, 0 falhas** (18 classes). Frontend: `rotulos.ts` extraído (`ROTULOS_DE_TIPO`/`TIPO_SEM_CODIGO_PROPRIO`); `RevisaoPage` com hub ("Revisão de hoje" + Caderno de erros com filtros módulo/conceito/caixa) e sessão de revisão (cabeçalho "Revisão · N itens", atalhos, `X` sai invalidando `['revisao']`+`['perfil']`); `PerfilPage` (nível + barra de XP, sequência atual/recorde, meta diária com anel SVG `role="progressbar"`, estatísticas derivadas da trilha, grade de conquistas com Trophy/Lock); boss na `ExercicioPage` (`?fase=BOSS`, cartão de entrada com cor do nível e microcopy do doc 04 §4.5, vidas 5/10 só visuais, limite 4/5–7/10, sem dicas, vitória "Chefe vencido!" com confete / derrota com as regras de nova tentativa / bloqueio 80%); `Celebracao` (overlay + `Confete` ≤1,14 s, `prefers-reduced-motion`, pulável por Escape/fundo) e `ToastDeConquista` (`aria-live="polite"` no topo, 4 s) integrados nas sessões de exercício e revisão. `npm test`: **71 testes, 0 falhas** (18 arquivos); `npm run lint` (oxlint) **sem achados**. Aceite: resposta errada gravou caixa 1 com `proxima_revisao` = hoje+1 (doc 03 §6.8), `UPDATE ... CURRENT_DATE - 1` simula o passar do tempo, SQL `WHERE proxima_revisao <= CURRENT_DATE` listou o item e `GET /api/revisao/hoje` devolveu `total: 1` (+ `/api/revisao/caderno` com caixa 1 e data); teste `desliga o confete com prefers-reduced-motion` verde; backend reiniciado após o reset do schema com `APP_CONTEUDO_INCLUIR_EXEMPLOS=true` (9 exercícios, 19 conquistas restaurados).
- 2026-12-20 — F7 — CONCLUÍDA — Conteúdo do Nível 1: 10 arquivos em `conteudo/n1/` (9 módulos + `N1-BOSS-guardiao-da-logica.json`) com **153 exercícios** (meta mínima 145 superada: 98 regulares + 45 boss de módulo + 10 do chefe de nível), mistura do doc 03 (SAIDA 63 · ACHE 28 · LACUNA 20 · ORDENAR 19 · MULT 13 · VF 10), exatamente 5 boss por módulo (2×d3, 2×d4, 1×d5, `dicas: []`) e escada N1 dentro das faixas ±10 p.p. (d1 15,0% · d2 25,5% · d3 31,4% · d4 19,6% · d5 8,5%; letra de resposta máx. 28,2% por arquivo). Auditoria do doc 06 §4 com subagente sem contexto (`docs/auditorias/N1.md`, nota ~5.9/10): 3 CRÍTICO e 18 IMPORTENTE **todos corrigidos** — enunciados de ACHE_O_BUG com a intenção declarada (M04-008, M05-007, M01-013, M07-013, M08-008), ORDENAR M08-005 com esqueleto fixo, trocas M01-009→identificadores, M03-012→switch expression, M03-015→curto-circuito com efeito colateral, M06-012→reatribuição de referência, M07-007 com `new String` nas duas strings, distratores/explicações corrigidos; 8 exercícios novos cobrindo tópicos obrigatórios (divisão inteira, `continue`, for-each, mínimo, StringBuilder, sobrecarga, primos, inverter array); 8 d4 rebaixados para d1/d2/d3 sem tocar boss (MENORs estruturais pendentes registrados na auditoria). `python ferramentas/validar_conteudo.py conteudo/n1/`: **153 exercícios, 0 erros, APROVADO** (10/10 arquivos). Verificação de ponta a ponta: Docker/`javaquest-pg` resubidos (Docker Desktop estava desligado — causa do 1º `spring-boot:run` falho com `Permission denied: connect`), backend reiniciado e `ConteudoImportador` logou `niveis: 5 | arquivos: 10 | exercicios: 153`; API confere `totalRegulares` (N1-M01 = 10, N1-M04 = 12) e `/api/modulos/N1-M04/proximo` devolve 409 (módulo BLOQUEADO). Planos `docs/plano-modulos/N1-M01..M09` sincronizados com o conteúdo; `PROGRESSO`, `DECISOES` e `docs/auditorias/N1.md` atualizados; commits `e280a2d` (correções) + docs.

- 2026-12-22 — F8 — CONCLUÍDA — Conteúdo do Nível 2: 12 arquivos em `conteudo/n2/` (11 módulos + `N2-BOSS-mestre-dos-objetos.json`) com **178 exercícios** (meta mínima 164 superada: 113 regulares + 55 boss de módulo + 10 do chefe), mistura do doc 03 (SAIDA 63 · ACHE 35 · LACUNA 27 · ORDENAR 25 · MULT 16 · VF 12), exatamente 5 boss por módulo (`boss: true`, `dicas: []`, difs [3,3,4,4,5]) e escada dentro das faixas ±10 p.p. **nas duas bases** — regulares: d1 29,2% · d2 40,7% · d3 22,1% · d4 8,0% · d5 0,0%; nível total: 18,5% · 25,8% · 28,1% · 19,7% · 7,9% — letra de resposta máx. por arquivo e mix por módulo conferidos por script. Auditoria do doc 06 §4 com subagente sem contexto (`docs/auditorias/N2.md`, nota 6.5/10): 2 CRÍTICO e 14 IMPORTENTE **todos corrigidos** — M09-005 e M10-012 com a intenção declarada no enunciado (padrão do instanceof; laço 1-based), M07-012 com `new String` na linha 5, 4 dicas que entregavam `linhaDoBug` (M02-008, M04-008, M11-005, M11-008) sem o número, explicação de M06-007 ("31-2"), e **14 exercícios novos** cobrindo a escada + todos os tópicos obrigatórios ausentes (M02 imutabilidade/final, M04 composição×herança, M05 exceção customizada + try-with-resources, M06 equals/hashCode + Comparable/Comparator, M09 text blocks + sealed + virtual threads, M10 two pointers + mapa de frequência, M11 parênteses + duplicatas + matrizes); 14 MENORs de texto corrigidos + 3 dicas extras com `linhaDoBug` achadas por varredura; 7 MENORs estruturais adiados como pendência registrada no próprio relatório. `python ferramentas/validar_conteudo.py conteudo/n2/`: **178 exercícios, 0 erros, APROVADO** (12/12 arquivos). Reinício do backend: `ConteudoImportador` logou `niveis: 5 | arquivos: 22 | exercicios: 331` (153 N1 + 178 N2); API confere `GET /api/modulos/N2-M09` → `totalRegulares: 12`, `N2-M05` → 11, `/proximo` → 409 (BLOQUEADO). Planos `docs/plano-modulos/N2-*` já existentes; `PROGRESSO`, `DECISOES` e `docs/auditorias/N2.md` atualizados; commits `e851cbe` (críticos/importantes), `6ab79d5` (+14), `ad16754` (menores) + docs.

- 2026-12-23 — F9 — CONCLUÍDA — Conteúdo do Nível 3: 11 arquivos em `conteudo/n3/` (10 módulos + `N3-BOSS-revisor-de-pull-request.json`) com **130 exercícios** (meta mínima 130 alcançada: 70 regulares + 50 boss de módulo + 10 do chefe), mistura do doc 03 §3 (MULT 83 · VF 41 · SAIDA 2 · LACUNA 2 · ACHE 1 · ORDENAR 1; M09 Java puro com os 5 tipos, demais módulos framework 70/30), exatamente 5 boss por módulo (`boss: true`, `dicas: []`, difs [3,3,4,4,5]) e escada do nível dentro das faixas ±10 p.p. (d1 7,7% · d2 15,4% · d3 41,5% · d4 26,2% · d5 9,2%; letra de resposta máx. 27,3% por arquivo; 11 sequências de gabarito distintas). Planos `docs/plano-modulos/N3-M01..M10` + `N3-BOSS` escritos antes de cada arquivo (protocolo do doc 07). Auditoria do doc 06 §4 com subagente sem contexto (`docs/auditorias/N3.md`, nota 7.0/10): 0 CRÍTICO e 28 IMPORTENTE **todos corrigidos** — gabarito repetido em 5 arquivos resolvido por rotação de pares MULT (11 sequências distintas), 9 3ªs dicas que entregavam a resposta reescritas como critério sem concluir, 12 boss com conteúdo abaixo do rótulo reescritos (M01-012 idempotência, M02-012 precedência de config, M03-010 conversão→400, M03-012 `@Validated` em classe, M06-012 especificidade de handler, M07-011 matchers do Mockito, M07-012 `@MockitoBean`, M08-010 hotfix em branch protegida, M09-012 refatoração×feature, M10-009 causa encadeada, M10-012 nível+traceId, BOSS-009 contrato público, BOSS-010 dado sensível em log), `@MockBean`→`@MockitoBean` em M07-005 (API removida no Boot 4), M09-001..004 reescritos como executáveis de Clean Code (extração/nome de intenção, efeito colateral, cadeia bruto→desconto→líquido), M09-008 com enunciado deduplicado; 34 MENORs com pendências estruturais adiadas registradas na auditoria. `python ferramentas/validar_conteudo.py conteudo/n3/`: **130 exercícios, 0 erros, APROVADO** (11/11 arquivos). Reinício do backend: `ConteudoImportador` logou `niveis: 5 | arquivos: 33 | exercicios: 461` (153 N1 + 178 N2 + 130 N3); API confere `GET /api/modulos/N3-M01` → `totalRegulares: 7`, `/proximo` → 409 (BLOQUEADO). `PROGRESSO`, `DECISOES` e `docs/auditorias/N3.md` atualizados; commits das correções + docs.

- 2026-12-23 — F10 — CONCLUÍDA — Conteúdo do Nível 4: 11 arquivos em `conteudo/n4/` (10 módulos + `N4-BOSS-arquiteto-de-plantao.json`) com **130 exercícios** (meta mínima 130 alcançada: 70 regulares + 50 boss de módulo + 10 do chefe), mistura do doc 03 §3 (MULT 74 · VF 32 · SAIDA 8 · LACUNA 7 · ACHE 8 · ORDENAR 1; M01–M04 Java puro, M05–M10 e BOSS framework 70/30), exatamente 5 boss por módulo (`boss: true`, `dicas: []`, difs [3,3,4,4,5]) e escada dos regulares do nível dentro das faixas ±10 p.p. (d1 14,3% · d2 21,4% · d3 28,6% · d4 28,6% · d5 7,1%; nível total d3 33,1% · d4 33,8%; letra de resposta máx. 29,7% no nível; 11 sequências de gabarito distintas). Planos `docs/plano-modulos/N4-M01..M10` + `N4-BOSS` escritos antes de cada arquivo (protocolo do doc 07). Auditoria do doc 06 §4 com subagente sem contexto (`docs/auditorias/N4.md`, nota 6.5/10): **3 CRÍTICO, 20 IMPORTANTE e 7 MENOR — todos corrigidos** — 3 dicas que executavam o exercício (M01-001 soma, M04-001 contagem, M04-007 refutação), `trecho` com comentário conclusivo em 54 dos 82 exercícios de framework (M05 9 · M06 12 · M07 11 · M08 5 · M09 9 · M10 10 · BOSS 10) virou contexto, 10 dicas que fechavam a alternativa por matching viraram critério decisivo sem concluir, 56 MC com razão correta/mediana > 1,3 equalizados até ≤ 1,3 (pior: M01-012 2,74× → 1,17×), 14 distratores absurdos viraram enganos plausíveis, 5 itens com conteúdo abaixo do rótulo reescritos (M01-007, M02-005, M04-005, M10-006 + 3 boss d5 M06-012/M08-012/M10-012), 40 enunciados fechados com pergunta, padrão "marcador absoluto → F" quebrado (5 VF F→V: M01-007, M04-007, M06-012, M08-009, M10-012), 8 pares sobrepostos com ângulo variado, `httptrace` → `httpexchanges` (M05-007) e mojibake em M06-010 corrigido; **0 pendências MENOR** (diferente de F7–F9). `python ferramentas/validar_conteudo.py conteudo/n4/`: **130 exercícios, 0 erros, APROVADO** (11/11 arquivos). Reinício do backend: `ConteudoImportador` logou `niveis: 5 | arquivos: 44 | exercicios: 591` (153+178+130+130); API confere `GET /api/modulos/N4-M01` → `totalRegulares: 7`, `titulo: SOLID`, `/proximo` → 409 (BLOQUEADO). `PROGRESSO`, `DECISOES` e `docs/auditorias/N4.md` atualizados.

- 2026-12-27 — F11 — CONCLUÍDA — Conteúdo do Nível 5: 12 arquivos em `conteudo/n5/` (11 módulos + `N5-BOSS-comite-de-arquitetura.json`) com **120 exercícios** (meta mínima 120 alcançada: 55 regulares + 55 boss de módulo + 10 do chefe), mistura do doc 03 §3 (MULT 76 · VF 34 · SAIDA 4 · LACUNA 2 · ACHE 2 · ORDENAR 2; M01–M02 Java puro 20/10/10/10/30/20, M03–M11 e BOSS framework 70/30), exatamente 5 boss por módulo (`boss: true`, `dicas: []`, difs [3,3,4,4,5]) e escada dos regulares do nível dentro das faixas ±10 p.p. (d1 0% · d2 14,5% · d3 40% · d4 25,5% · d5 20%; nível total 0/6,7/39,2/33,3/20,8%; letra de resposta máx. 33,3% por arquivo; 12 sequências de gabarito distintas). Planos `docs/plano-modulos/N5-M01..M11` + `N5-BOSS` escritos antes de cada arquivo (protocolo do doc 07; um commit por módulo). Auditoria do doc 06 §4 com subagente sem contexto (`docs/auditorias/N5.md`, nota 6.0/10): **4 CRÍTICO, 5 IMPORTANTE e 14 MENOR — todos corrigidos, zero pendências** — 4 gabaritos ambíguos fechados (M05-001 ordem por partição, M08-003 roteamento pós-failover, M10-008 serialização, BOSS-009 ponto único), 18 `trecho` conclusivos reescritos como contexto, 9 dicas que fechavam a alternativa viraram critério sem concluir, M01-005 V→F (G1/MaxGCPauseMillis), M02-007 lambda alinhado, M06-003 trecho coerente com o enunciado, 16 pares sobrepostos com ângulo variado (M01-009→JIT e M01-010→vazamento fecham os gêmeos de virtual threads com M02), 7 distratores fracos plausibilizados, 4 d5 de reconhecimento reescritos como síntese, 6 correções de português, nota JEP 491 (JDK 24) em M02-009; escada por módulo NÃO alterada (arredondamento com 5 regulares, cláusula do doc 03). `python ferramentas/validar_conteudo.py conteudo/n5/`: **120 exercícios, 0 erros, APROVADO** (12/12 arquivos) + escada NENHUMA FALHA + 12/12 sequências distintas. Reinício do backend: `ConteudoImportador` logou `niveis: 5 | arquivos: 56 | exercicios: 711` (591 + 120); API confere `GET /api/modulos/N5-M01` → `totalRegulares: 5`, `/proximo` → 409 (BLOQUEADO). `PROGRESSO`, `DECISOES` e `docs/auditorias/N5.md` (seção de correções) atualizados; commits `fa8011c`..`8ed7d10` (conteúdo + correções) + docs.

- 2026-12-27 — F13 — CONCLUÍDA — Polimento, acessibilidade e deploy. **Acessibilidade:** auditoria Lighthouse (axe) nas 4 telas (Trilha, Exercício, Revisão, Perfil) contra o build de produção; corrigidos todos os problemas sérios/críticos — contraste dos blocos bloqueados (`opacity-60`→`85` na Trilha, `70`→`85` no Perfil; WCAG AA), `role="img"` no medidor de dificuldade (Exercício e Revisão), `<main>` na tela de exercício (Layout) e **WCAG 2.5.3 no `NoDaTrilha`** (o nome acessível agora contém o texto visível na mesma ordem — "60% M04, em andamento"; só aparecia com módulo a 100%, por isso as auditorias com banco zerado não pegaram). Relatórios em `docs/evidencias/f13-lighthouse-*-a11y.html`: **score 1.0 / 0 violações nas 4 telas**. **Desempenho:** code splitting das páginas (`React.lazy` + `Suspense`); TBT da Trilha caiu de ~560 ms para ~240 ms na melhor run; Lighthouse mobile Performance = **90** (2 runs em máquina ociosa; variância 66–90 por carga de fundo — Defender/dwm/Chrome; o trabalho de script do app é consistente ~540 ms CPU sob throttle 4×; CLS 0, FCP ~0,9 s). "Code splitting do editor" N/A (Monaco só na F12, adiada). **Backup:** `ferramentas/backup.ps1` + `backup.sh` (`pg_dump -Fc` do schema `javaquest` → `backups/`, ignorado pelo Git) + restauração no README; dump de 274 KB validado restaurando 711 exercícios em banco descartável. **Deploy:** pesquisa de preços atuais registrada em DECISOES (Cloudflare Pages + Railway Free + Supabase Free); publicação adiada até a fase de autenticação (hoje usuário único). **README:** setup local com Docker (`docker run javaquest-pg`) + valores do `.env` para clone limpo; contagem de exercícios corrigida (711/720). **Aceite de clone limpo:** clone do HEAD seguindo só o README — container, `.env`, backend (`{"status":"ok","banco":"ok"}` + 711 importados), frontend (`npm install` + dev), `verificar_trilha.py` **APROVADO (0 falhas)** e `verificar_sessao.py` **APROVADO (0 falhas)** (XP 105→173). **Ferramenta corrigida (R14):** `verificar_sessao.py` estava obsoleto da F5 — agora lê o gabarito de todo o conteúdo (não só `exemplos/`), resolve o exercício pelo `codigo` do `/proximo` (enunciados se repetem nos que têm `codigoFonte`), tolera 204 (corpo vazio) e ignora o ruído do HMR do Vite no console. **Tema claro opcional (passo 2):** não implementado — registrado em DECISOES. Commits `e211e34`..`92a028e`.

- 2026-12-27 — EVOLUCAO-0 — CONCLUÍDA — Rede de proteção (auditoria `docs/auditorias/GERAL-2026-12-27.md`: 1 CRÍTICO, 4 IMPORTANTES, lote de MENORs; plano completo em `docs/PLANO-EVOLUCAO.md`, criado a pedido do Jorge para novas sessões retomarem sem se perder). **Testes de backend (CRÍTICO):** quebrados desde a F7 — `@SpringBootTest` no banco de dev compartilhado importava os 711 exercícios reais enquanto fixtures/asserções tinham sido escritas para os 9 exemplos (`expected: <9> but was: <711>`; chave única `(N1-M01, 11)`). Correção sem enfraquecer teste (R14): `backend/src/test/resources/application.properties` sobrepõe o principal só nos testes + `backend/src/test/resources/conteudo-fixture/` (os 5 JSONs de `conteudo/exemplos/` + cópia do `catalogo.json` completo — o cenário exato F2–F6). Evidência: antes 7 falhas + 4 erros; depois `Tests run: 109, Failures: 0, Errors: 0, Skipped: 0` + `BUILD SUCCESS` (rodado 2×, a 2ª com todas as mudanças da fase no working tree). **Validador:** hash de duplicidade agora inclui o conteúdo do exercício (`CAMPOS_CONTEUDO_DUP`: `linhas`, `ordemCorreta`, `saidaEsperada`, `respostaCorreta`, `linhaDoBug`, `codigoCorrigido`, `opcoes`) — esqueletos genéricos de ORDENAR_LINHAS pararam de colidir (2 falsos positivos eliminados), duplicidade real continua pega (regra estritamente mais precisa). Run completo: `Arquivos: 61 | Exercícios: 720 | Erros: 0 | Avisos: 0 — RESULTADO: APROVADO.` (antes: REPROVADO com 3 erros). **Conteúdo:** `N1-M01-002` deixou de duplicar `exemplos/N1-M02-001`: agora `int a=10; int b=3; println(a/b)` → saída `3`, com `saidaEsperada`/`opcoes` (A "3" correta; B "3.33" float; C "4" arredonda; D "1" confunde com `10 % 3`)/dicas/`explicacao`/`erroComum` atualizados; o validador recompila e confere a saída real (R15). **Deprecation:** `HttpStatus.UNPROCESSABLE_ENTITY` → `UNPROCESSABLE_CONTENT` em `TratadorDeProblemas` (migração oficial Spring 7; mesmo 422 no fio; doc 05 não muda; frontend não referencia 422); `mvnw compile` sem warnings. **Docs:** README (baseline frontend 71→73 testes; nota de que os testes de backend rodam com fixtures próprias), DECISOES (6 entradas da fase, inclusive o bônus +200 em módulo BOSS pendente de confirmação do Jorge), PLANO-EVOLUCAO (mapa + estado do ambiente + armadilhas). **Aceite ao vivo pós-fase:** reset de schema + `iniciar-javaquest.ps1` → `GET /api/saude` `{"status":"ok","banco":"ok"}`; 711 exercícios no banco; `/api/modulos/N1-M01/proximo?fase=NORMAL` 200 sem `respostaCorreta`/`explicacao` (R9); frontend 5173 status 200; `/api/perfil` Jorge XP 0 (progresso zerado pelo reset da rotina de testes — já disclosed ao Jorge). Commits `16a0718` (plano), `5817dd9` (fixtures), `5f6e618` (constante Spring 7), `a57af9b` (hash do validador), `a1e7cd5` (N1-M01-002) + docs.
- 2026-12-27 — EVOLUCAO-1 — CONCLUÍDA — Estudo que cola (modo dia a dia). **Contrato + banco:** doc 03 §5/§9 e doc 05 emendas, migração V4 (`cartao` + `cartao_revisao` + `modulo.contexto_mercado`), entidades/repositórios; `ConteudoImportador` (`cartoes` + `contextoMercado`) com `SeparadorDeGabarito.separarCartao` e validador de cartões. **Backend:** `CartaoService`/`CartaoController` (Leitner com autoavaliação — novo erro → caixa 1, novo acerto → caixa 2, caixa 5 acertado → dominado; cartão não dá XP mas conta para a sequência; `GET /api/cartoes/hoje` = vencidos + novos de módulos iniciados, cap 10) e `RecapService` (`GET /api/recap/semanal`); `mvnw test` **138/0**. **Frontend:** `/hoje` (dose do dia: cartões + revisão + prática + desafio + resumo semanal), `CartaoDeTeoria` (virar → declarar → POST → revelar — **R9 absoluta**; estilo Anki pendente de decisão do Jorge), `contextoMercado` na folha do módulo, `MedidorDeEmpregabilidade` (12 habilidades → módulos concluídos), lotes MENOR/IMPORTANTE da auditoria (código morto, "Sequência", travamento em `verificando`, invalidação pós-resposta, `aria-live`, `formatarData`, copy do 404, `DialogoSaida` na Revisão, `cliente.test.ts`, fluxos 404/409/offline, trap de foco na Trilha); `npm test` **110/0** (22 arquivos), lint limpo, build ✓. **Conteúdo (passo 7):** 305 cartões (6 por módulo NORMAL, N1-M05 com 5) + `contextoMercado` nos 51 módulos de N1–N5, fiéis aos `conceitos` reais de cada módulo; BOSS intocado. Validador da árvore inteira **APROVADO** (61 arquivos, 720 exercícios, 307 cartões, 0 erros, 0 avisos). N5-M01/M02 tinham formatação compacta → inserção via texto (diff com 0 deleções — R6). Ao vivo após reinício do backend: `/api/cartoes/hoje` → total 6 (`N1-M01-C01..C06`); `/api/modulos/N1-M01` com `contextoMercado`; banco com 305 cartões e 51 módulos com contexto. Docs: PLANO/PROGRESSO/DECISOES + README (baseline de testes e importação de cartões). Commits `evolucao-1`..`4e6529e` (passos 1–6 + docs), `3b43eea` (N1/N2), `1314cf2` (N3), `b5d41e8` (N4), `f76b9a4` (N5) + docs.
- 2026-12-27 — EVOLUCAO-2 — **Passo 1 (Fase 2): infra Judge0 CONCLUÍDA** — Reteste do bloqueio antigo (Judge0 exigia cgroup v1; ambiente atual: Docker Desktop 29.10 + WSL2 com cgroup v2) resolvido **sem fork**: Judge0 CE 1.13.1 (imagem oficial, release zip) subiu em `C:\Users\JORCARD_DEV\judge0\judge0-v1.13.1\` (server + workers + postgres:16.2 + redis 7.2.4; porta 2358 só em `127.0.0.1`; `restart: always`; fora do repo — conf com senhas, R7). Workaround da issue oficial fechada #567 (conferido no fonte `isolate_job.rb`): flags per-process → isolate 1.8.1 sem `--cg` (RLIMIT_AS) + `/box` provisionado no boot. Memória: 128 MB do roadmap inviável para OpenJDK 13 (reserva virtual ~3,3 GB: class space 1 GiB + code cache 240 MB + heap ~1,94 GB; `ulimit -v` 2G/4G falham, 5G passa) → `MEMORY_LIMIT`/`MAX_MEMORY_LIMIT`=5 GiB (só virtual; RSS real ~38 MB). Endurecimento: telemetria off, rede off, `COUNT=2`, senhas aleatórias. **Evidência:** submissão Java (soma 3+5 via stdin, language_id 62) → `Accepted`, `stdout "8"`, 0.077 s, RSS 38416 KB; stack ~421 MiB RAM. Armadilhas: API só via `127.0.0.1` (`localhost`→`::1` falha), Java = id 62 (cuidado com "JavaScript"), boot do server re-seeda 89 linguagens (~3 min na 1ª subida). Sem mudanças de código no repo (só docs); próximo passo: tipo `CODIGO` + `ExecutorDeCodigo` (contrato nos docs 03/05 antes de codar). Detalhes: DECISOES (EVOLUCAO-2 passo 1).
- 2026-12-27 — EVOLUCAO-2 — **Passo 2.3 (backend CODIGO) CONCLUÍDO** — `ExecutorDeCodigo` é o único componente que fala com o Judge0 (language 62, CPU 2 s/parede 5 s/mem 5 GiB, sem rede, base64 MIME com quebras de linha, `wait=true` inline + poll defensivo 500 ms×20, comparação CRLF→LF+trim+exata, nunca loga código/stdout). Formatos da API **verificados empiricamente** no 1.13.1 (R5, sem chute): sem auth em create/show (tokens vazios no conf oficial); `time` chega como string; compilação → status 6 com javac em `compile_output`; NZEC → 11; TLE → 5; Internal Error → 13 tratado como 503. `POST /api/exercicios/{codigo}/execucoes` roda só os casos visíveis (sem XP/revisão/streak; corpo ausente → 422); `POST /respostas` ganhou a rota CODIGO (todos os casos do gabarito inclusive ocultos; `correto = compilou && todosPassaram`; tentativa grava `{"codigoFonte"}`; oculto devolve só numero+passou+mensagem — R9 travado por teste; `codigoReferencia` = `solucaoReferencia` só depois de responder) + 503 com `codigoErro: judge0_indisponivel`. 13 testes novos (`ExercicioControllerTest`: 200 com/sem compilação, 404, 422, 503+codigoErro; `ExercicioServiceTest`: só visíveis ao Judge0, validação 1..10000 sem tocar o executor, 404; `RespostaServiceTest`: certa → XP 11+streak+referência, errada → caixa 1, não compila → reprova, inválida → 422) — `mvnw test` **163/0** (era 150). **Smoke ao vivo** contra o Judge0 real com exercício sintético `SMOKE-COD1` (inserido via psql, removido no fim): código certo 2/2 passaram (~85 ms, ~38 MB); errado (n×3) 0/2 com mensagem de divergência; não compila → `compilou=false` com a mensagem do javac; resposta certa → `correto=true`, XP 11, streak 1, `codigoReferencia` presente, `respostaCorreta` null; errada → caixa 1 sem vazar oculto; 404/422 conferidos. Banco de volta ao estado pré-smoke (711 exercícios, XP/streak 0). Detalhes: DECISOES (EVOLUCAO-2 passo 2.3, 13 decisões). Próximo: passo 2.4 frontend (Monaco + botão Executar + painel de resultados).
- 2026-12-27 — EVOLUCAO-2 — **Passo 2.4 (frontend CODIGO) CONCLUÍDO** — Monaco direto (`monaco-editor` 0.58.0, **local, zero CDN**, worker empacotado pelo Vite via `?worker`, tema `javaquest` com a paleta do app) em `EditorDeCodigo` (criado uma vez; `readOnly` via `updateOptions`; troca de exercício remonta por `key`). `DesafioDeCodigo`: esqueleto no editor + casos visíveis + botão **Executar** + painel por caso (erro de compilação em destaque; oculto só com numero/passou/mensagem — R9), carregado por `React.lazy` (Monaco só no chunk do CODIGO; cumpre o "code splitting do editor" que a F12 registrou como N/A). `ExercicioPage` **e `RevisaoPage`** com a mesma wiring: `codigoFonte` inicia no `esqueleto`, digitar descarta a execução anterior, **Executar** → `POST /execucoes` `{codigoFonte}` (sem XP), **Verificar** envia `{codigoFonte, dicasUsadas, tempoMs}` (sem chave `resposta`) e só habilita com código não vazio; guarda de atalhos quando o foco está em INPUT/TEXTAREA/contentEditable/`.monaco-editor` (digitar "x" não abre a saída). `PainelDeFeedback`: "Resultado dos casos" sempre visível + **solução de referência só no erro** (o backend a envia sempre após responder; no acerto, a solução do próprio Jorge já está na tela). Rótulo do tipo: "Escreva o código". Evidência: `npm test` **129/0** (era 110: +4 `EditorDeCodigo`, +9 `DesafioDeCodigo`, +2 `ExercicioPage`, +2 `PainelDeFeedback`, +2 `RevisaoPage`), `tsc -b` limpo, oxlint limpo. Commits `663b724` (2.4a), `255a0b1` (2.4b), `16181cb` (2.4c), `714e221` (2.4d) + docs. Detalhes: DECISOES (EVOLUCAO-2 passo 2.4, 10 decisões). Próximo: passo 2.5 (validador CODIGO + exemplo em `conteudo/exemplos/`).
- 2026-12-27 — EVOLUCAO-2 — **Pendências do Jorge fechadas (cartão + bônus BOSS)** — Jorge respondeu as duas decisões em aberto: (1) fluxo de revelação do cartão = **"virar → declarar → revelar"** (R9 absoluta) — exatamente o que já estava implementado desde o EVOLUCAO-1 passo 6, **sem mudança de código**; (2) **bônus +200 XP ao concluir módulo BOSS confirmado ("sim")** — o código já concedia `BONUS_NIVEL` (200) a módulo tipo BOSS concluído (vs. `BONUS_MODULO` 50 do NORMAL); o que faltava era teste: novo `bossDeNivelConcluidoDaBonusDe200` em `RespostaServiceTest` (N1-M01 virado tipo BOSS dentro do teste — primeiro da trilha, boss liberado = disponível; 10 boss sintéticos; 7 acertos = mínimo + últimos errados; a última resposta errada não dá XP, então `xpGanho` final = 200 exatos; helper `criarBossDoModulo` com `%02d`, códigos B01..B05 inalterados). Evidência: `mvnw test` **164/0** (era 163; `RespostaServiceTest` 16/0); `/api/saude` ok após religar a stack. Detalhes: DECISOES (entrada "Decisões pendentes do Jorge"). Próximo: passo 2.5 (validador CODIGO + exemplo em `conteudo/exemplos/`).
- 2026-12-27 — EVOLUCAO-2 — **Passo 2.5 (validador CODIGO + exemplo) CONCLUÍDO** — `validar_conteudo.py` agora conhece o tipo `CODIGO`: esquema espelhando o contrato (esqueleto ≤ 40 linhas, solução de referência ≤ 60, `class Main` nas duas, casos `{entrada, saidaEsperada, visivel}` com ≥ 1 visível, campos de outros tipos vetados) e execução de verdade (R15): a referência compila com `javac --release 13` — o Java do Judge0, conferido empiricamente (record Java 16 reprova com "records are not supported in -source 13"; `var` passa) — e roda **um processo por caso** com a entrada no stdin bruto (espelho do backend), comparando stdout com a semântica do contrato (CRLF→LF + trim do fim, igual a `ExecutorDeCodigo.normalizar`). `System.in` liberado **só** no CODIGO (`PROIBIDOS_CODIGO` = `PROIBIDOS` − `System\.in`, doc 03 §5). Exemplo `N1-M04-004` (soma de 1 a n; visíveis 5→15 e 10→55, oculto 1→1) em `conteudo/exemplos/N1-M04-lacos.json` — modelo para o 2.6. Fixtures de teste do backend **não** sincronizam (congeladas na F2–F6; `ConteudoImportadorTest` trava 9 exercícios; nota no `application.properties` de teste). Evidência: árvore inteira **61 arquivos | 721 exercícios | 307 cartões | 0 erros | 0 avisos — APROVADO** (`CODIGO=1`) + bateria negativa **9/9** (saída errada pega, record reprova, `class Main` ausente, todos ocultos, `visivel` ausente, campo de outro tipo, `System.exit` reprova, `System.in` passa, esqueleto 41 linhas reprova). Backend/frontend intocados. Detalhes: DECISOES (EVOLUCAO-2 passo 2.5, 7 decisões). Próximo: passo 2.6 (conteúdo CODIGO em lotes N1→N5).
- 2026-12-27 — EVOLUCAO-2 — **Passo 2.6 (conteúdo CODIGO em lotes) CONCLUÍDO** — 27 exercícios "escreva você" gravados: **1 por módulo de Java puro** (N1-M01..M09, N2-M01..M11, N3-M09, N4-M01..M04, N5-M01/M02), cada um com esqueleto ≤ 40 linhas, solução de referência ≤ 60 e casos com entrada/saída conferidos por máquina. Geração por script de temp espelhando o validador (`javac --release 13` + um processo por caso com stdin bruto + `saidaEsperada` = stdout real — R15); inserção append no fim de `exercicios` com text surgery CRLF-safe (âncora `    }` / `  ],` / `  "cartoes": [` conferida nos 27 arquivos). Armadilha pega pela execução real: `N5-M01-011` tinha comparação dependente do pool de strings (`intern()` devolve o receiver quando o valor ainda não está no pool — "java"/"abacate" davam `true`, "ola" `false`); reformulado para comparar com o `novo String` (determinístico: `false`/`false`/`true`). Concorrência (N4-M03/N5-M02) em thread única conforme doc 03 §5; código Java 100% ASCII; entrada só int/String. Evidência: árvore **61 arquivos | 748 exercícios | 307 cartões | 0 erros | 0 avisos — APROVADO** (`CODIGO=28`) + **Judge0 real 81/81 casos Accepted** (49 s) + banco pós-reimport **738 exercícios / 27 CODIGO** (upsert do importador; exemplos não são importados). Backend/frontend sem mudança de código. Detalhes: DECISOES (EVOLUCAO-2 passo 2.6, 7 decisões). Próximo: passo 2.7 (docs finais + relatório).
- 2026-12-27 — EVOLUCAO-2 — **Passo 2.7 (docs finais + relatório) CONCLUÍDO — EVOLUCAO-2 ENCERRADA** — Docs de fechamento da fase: **F12 marcada [x]** no PROGRESSO (o escopo do roadmap antigo "editor de código com execução via Judge0" foi entregue pelos passos 1–2.6); plano principal marca a **FASE 2 (MÃO NA MASSA) CONCLUÍDA**; tabela de contagem atualizada (N1 162 / N2 189 / N3 131 / N4 134 / N5 122 = **738 no banco**; a árvore validada soma 748 — os 10 de `conteudo/exemplos/` não são importados); PLANO-EVOLUCAO com a tabela de status corrigida (Fase 1 passou a CONCLUÍDA — estava defasada desde o fechamento da EVOLUCAO-1; Fase 2 CONCLUÍDA 2026-12-27) e a seção da Fase 2 ganha o bloco FEITO dos passos 2.1–2.6; README com a nota do fluxo CODIGO (Monaco → `POST /api/execucoes` → sandbox; Judge0 fora do ar → 503 `judge0_indisponivel`; correção com casos ocultos só via `POST /api/respostas` — R9). Sem mudança de código (suítes backend/frontend não rerodadas — nenhuma classe/tsx tocado). Evidência final da fase: validador na árvore **61 arquivos | 748 exercícios | 307 cartões | 0 erros | 0 avisos — APROVADO** (exit 0). Detalhes: DECISOES (EVOLUCAO-2 passo 2.7, 4 decisões). Próxima: Fase 3 do PLANO-EVOLUCAO (Portfólio — capstones), quando o Jorge quiser.
- 2026-12-27 — EVOLUCAO-2 — **Pausa para teste do Jorge** — a fase foi
  entregue com a árvore limpa (HEAD `8fe867f`) e a stack no ar; o Jorge vai
  jogar o site antes da próxima fase. Pontos de retomada:
  1. **Teste do Jorge:** os 27 CODIGO ("escreva você") na trilha — o último
     exercício da fase NORMAL de cada módulo de Java puro (N1-M01..M09,
     N2-M01..M11, N3-M09, N4-M01..M04, N5-M01/M02). Stack sobe com
     `C:\Users\JORCARD_DEV\iniciar-javaquest.ps1`; site em
     `http://localhost:5173`. Bug que ele achar vira o próximo passo (ritual
     normal: docs + teste + commit).
  2. **Pendência que o teste fecha:** E2E do Monaco com CODIGO real no
     navegador (camadas verificadas separadamente na 2.6 — validador 748,
     Judge0 81/81, suítes 164/0 + 129/0, banco 738/27).
  3. **Próxima fase (quando o Jorge mandar):** **Fase 3 — Portfólio** do
     PLANO-EVOLUCAO (projetos capstone + seção "Meus projetos" no perfil).

- 2026-12-31 — Auditoria Geral (qualidade, sem avançar de fase) — CONCLUÍDA — Pedido do
  Jorge (fora do PLANO-EVOLUCAO; prefixo de commit `auditoria:`). **As quatro portas de
  verificação verdes:** suíte backend `Tests run: 164, Failures: 0, Errors: 0, Skipped: 0`
  + `BUILD SUCCESS` (25 s); frontend `Test Files 24 passed / Tests 129 passed` + oxlint sem
  achados + `tsc -b`/`vite build` ✓ (1,95 s); validador da árvore `61 arquivos | 748
  exercícios | 307 cartões | 0 erros | 0 avisos — APROVADO` (exit 0); API ao vivo:
  `/api/saude` ok, R9 limpo (204/200 sem gabarito/409), smoke do Judge0 no `N1-M01-016`
  via API (certo 2/2 visíveis ~79 ms/38 MB; errado 0/2 com divergência; oculto nunca
  executado; não grava tentativa). **Checagens estáticas limpas:** sem TODO/FIXME, sem
  `System.out.println`/`printStackTrace`, sem `Runtime.exec`/`ProcessBuilder`/`orElse(null)`
  (R8/R11), sem Lombok, sem `console.log`/`dangerouslySetInnerHTML`, sem segredos reais,
  `package-lock.json` presente, `.env`/`target/`/`node_modules`/`dist`/`backups` fora do git.
  **Progresso do Jorge preservado em todas as etapas:** backup prévio
  (`backups/javaquest-20261231-125307.dump`, 336 KB) + suíte em banco separado
  (`javaquest_test` via `DB_URL` do ambiente — vence o `.env`; Flyway do zero + 9 fixtures
  lá, banco dev intocado pela suíte) + verificação pós-suíte. Durante a sessão ocorreu a
  tentativa #32 no site no ar (`N1-M02-011`, +41 XP → 841; 12:52 BRT, antes do backup e da
  suíte — uso real do Jorge, não bug). **Achados: 0 CRÍTICO / 0 IMPORTANTE / 8 MINOR
  (drift de docs e processo), todos corrigidos:** baselines do README (138→164; 22/110→
  24/129), contagens (720→748; 711/720→738/748, exemplos hoje com 10), endpoints errados
  (`/api/execucoes`→`/api/exercicios/{codigo}/execucoes`; `/api/respostas`→`/api/exercicios/{codigo}/respostas`;
  causa raiz: DECISOES 2.7 usou formas abreviadas), +4 endpoints na tabela da API, porta
  8081→8080 (README 3 linhas + roteiro 18 requisições), `.serena/` no `.gitignore`, rotina
  de testes do README com alternativa que preserva progresso (banco de teste). Relatório:
  `docs/auditorias/GERAL-2026-12-31.md`. **Nenhum código alterado.** Pendências conhecidas
  fora do escopo: E2E de navegador do Monaco; MENORs estruturais das auditorias N1/N2/N3;
  Fase 3 (Portfólio) quando o Jorge der o sinal. Stack no ar ao fim (backend 8080 + frontend
  5173 + Judge0 2358 + `javaquest-pg`); árvore git limpa.
- 2026-12-31 — EVOLUCAO-3 (E3-2+E3-3) — CONCLUÍDA — "Destravar a lógica": POE +
  calibração + autoexplicação. **Contrato antes de codar** (AGENTS §7 + plano §7):
  DECISOES + doc 05 §4.2 (`26e3c0a`). **E3-2 backend** (`efe8e01`): `confianca`
  1..3 nulável em `RespostaRequest` persistida em `tentativa` (V5 + check
  constraint), fora da faixa → 422. **E3-2 frontend** (`6e85b80`, `2a96e79`):
  `SeletorDeConfianca` ("Que confiante você está?") portoa o botão `Verificar`
  e o atalho Enter nas duas sessões (teclado: N/M/S); linha de calibração no
  `PainelDeFeedback` (declarada × resultado); POE no `DesafioDeCodigo`
  (previsão por caso visível **antes** do `Executar`, `saidaEsperada` escondida
  até executar — exposição só diminui, R9; veredito previsão × `saidaUsuario`
  com a normalização do doc 05 §4.1; previsões descartam ao mudar código/
  exercício). **E3-3** (`6028490`, `a7a3221`): `POST
  /api/exercicios/{codigo}/autoexplicacao` (`{opcao?, texto?}`, ao menos um;
  204/404/422) atualiza a `tentativa` **errada mais recente** (V6); a UI
  pergunta "Qual raciocínio explica seu engano?" só no erro — opções geradas
  do **distrator real escolhido** + 3 razões metacognitivas genéricas + texto
  livre opcional (≤ 2000); CODIGO/ORDENAR (sem `opcoes`) só texto; envio
  opcional e fire-and-forget no "Continuar"; cliente ganhou `enviar()`
  (204 = sucesso, diferente de `buscar`). **Harness** (`cbf6fe0`):
  `verificar_codigo.py` preenche a previsão do caso 1 vinda do conteúdo,
  assevera o veredito, declara "Sei" (`exact=True`) antes do `Verificar` e
  confere a calibração; `verificar_sessao.py` prime `s` antes de esperar o
  `Verificar` habilitar. Evidência: `e2e_codigo.ps1` (ambiente isolado
  8081/5174) → **HARNESS: APROVADO** (POE + portão + calibração, Judge0 2/2,
  XP 0→66, 0 erros de console; `javaquest_test` descartado). Suítes: backend
  **175/0** (`javaquest_test` via `DB_URL`, criar → rodar → descartar),
  frontend **146/146** + `tsc --noEmit` limpo. Progresso do Jorge intocado:
  nenhuma suíte/E2E tocou o banco real. A seguir: E3-4 (problemas reais sem
  esqueleto).
- 2026-12-31 — EVOLUCAO-3 (E3-4) — CONCLUÍDA — "Destravar a lógica":
  problemas reais sem esqueleto + planejamento. **Contrato antes de codar**
  (AGENTS §7): `esqueleto` opcional no CODIGO (fading — o apoio diminui com
  a dificuldade) + campo público `etapas` (2 a 8 textos; scaffold de
  planejamento **sem correção**, nada em `RespostaRequest`/gabarito) —
  `be6756b`. **Backend** (`926ce57`): `SeparadorDeGabarito` valida o
  esqueleto só quando presente + `validarEtapas`; `etapas` em
  `CAMPOS_PUBLICOS` e em `ExercicioDto`; R14 justificado: X-C1 (CODIGO sem
  esqueleto rejeitado) saiu da lista de inválidas e virou "esqueleto
  presente, mas vazio" — suíte **179/0**. **Frontend** (`f7b1b40`):
  `PlanejamentoDeEtapas` (arrastar + subir/descer, etapas embaralhadas fora
  da ordem de redação, sem certo/errado) no `DesafioDeCodigo` acima do
  editor; sem esqueleto o Monaco abre vazio; drive-by: warning
  pré-existente `react(set-state-in-effect)` (effect do E3-2 que descartava
  previsões) trocado por ajuste-durante-render — oxlint limpo de fato;
  **153/153** + `tsc`. **Conteúdo** (`aaec070`): 5 problemas reais sem
  esqueleto e com etapas — N1-M03-017 (desconto da lojinha), N1-M04-019
  (eleição, votos nulos), N1-M07-018 (palíndromo), N2-M06-018 (frequência
  de palavras com LinkedHashMap), N2-M10-018 (dois produtos que somam o
  cupom); saídas esperadas pré-computadas (javac --release 13 + stdin
  bruto, R15); validador **753 exercícios / CODIGO=33 APROVADO** (0 erros,
  0 avisos). **Regressão E2E** (`a02e573`): `e2e_codigo.ps1` **HARNESS:
  APROVADO** — o importador do ambiente isolado logou 743 exercícios (o
  lote entrou sem erro) e o fluxo M01 (POE/portão/calibração/Judge0 2/2/
  XP 0→66) segue verde; `javaquest_test` descartado. README com as
  contagens novas (179; 26/153; 753; 743) + nota do painel de planejamento
  e do fading. Fechamento operacional: backend do Jorge reiniciado em
  janela própria (~15s fora do ar) — o importador subiu o banco para 743
  exercícios e os 5 novos foram conferidos no banco e na API (o próximo do
  Jorge é revisão, M03-009; `/proximo` é leitura pura). A única mudança no
  progresso foi jogo dele durante a janela de reinício (tentativa 47,
  N1-M03-016, +16 XP — registrada completa; nenhuma suíte nem E2E tocou o
  banco real). A seguir: E3-5 (depuração com erro real).
- 2026-12-31 — EVOLUCAO-3 — E3-5 — CONCLUÍDA — Depuração com erro real
  (DIAGNOSTICO + CORRIJA). **Contrato** (`affadbe`): docs 03 §3/§5 e 05
  §3/§4/§4.1/§6; Flyway **V7** alarga o CHECK de `exercicio.tipo`
  (aditivo, não toca dados — os comandos foram conferidos no banco do
  Jorge dentro de transação com ROLLBACK: nada mudou). **Validador**
  (`850503f` + `76465c0`): DIAGNOSTICO confere a pilha contra execução
  real (o código com bug precisa arremessar exceção de verdade; a pilha
  deve conter a linha real da exceção e todos os frames `at Main.`, nos
  dois sentidos — `rodar_excecao` sem truncar o stderr); CORRIJA (o bug
  compila com --release 13, termina e falha em ≥1 caso visível; a
  referência passa em todos); `checar_casos` extraído (CODIGO/CORRIJA);
  opções A–D do DIAGNOSTICO caem no bloco genérico de `opcoes` (o ramo
  próprio voltava antes — sanidade 12/12 + 5/5). **Backend** (`e010d6f`):
  enum +2, `pilha` público, CORRIJA reaproveita todo o pipeline CODIGO
  (`/execucoes` e `/respostas`), `ExercicioDto` +`pilha`; suíte
  **186/0** no `javaquest_test` (criar → rodar → descartar).
  **Frontend** (`1200576`): `DiagnosticoDePilha` (código com bug + pilha
  lado a lado, causas A–D); CORRIJA via `DesafioDeCodigo` (editor abre
  preenchido com o código com defeito); guardas de `ExercicioPage`/
  `RevisaoPage` incluem CORRIJA; **157/157** + `tsc` + oxlint limpos.
  **Lote** (`c0a654e`): 6 exercícios — DIAGNOSTICO N1-M06-018 (arrays,
  off-by-one no laço), N1-M07-019 (strings, charAt(length())), N2-M01-016
  (classes, NPE em referência null); CORRIJA N1-M04-020 (laços, soma
  1..n), N1-M09-019 (padrões, FizzBuzz sem %15), N2-M06-019
  (collections, maior do ArrayList com maior=0); pilhas e saídas
  pré-computadas por script (R15 — a traço real até corrigiu o texto de
  N1-M07-019: "JavaQuest" tem 9 caracteres, não 10); validador **759 /
  CORRIJA=3 / DIAGNOSTICO=3 APROVADO** (0 erros, 0 avisos).
  **Regressão E2E**: `e2e_codigo.ps1` **HARNESS: APROVADO** — Flyway
  V1→V7 do zero no banco de teste, importador logou **749** exercícios
  (o lote entrou sem erro) e o fluxo M01 (POE/portão/calibração/Judge0
  2/2/XP 0→66) segue verde; `javaquest_test` descartado. README com o
  parágrafo E3-5 + `/execucoes` (CODIGO/CORRIJA). O progresso do Jorge
  não foi tocado (nenhuma suíte nem E2E tocou o banco real; a reinicialização
  do backend dele fica para o fechamento final da sessão — um só restart
  para importar tudo o que as fases E3-5…E3-9 trouxerem). A seguir: E3-6
  (rastreio passo a passo).
- 2026-12-31 — EVOLUCAO-3 — E3-6 — CONCLUÍDA — Rastreio passo a passo
  interativo. **Contrato** (`618581a`): campo público `rastreio`
  (opcional, só `SAIDA_DO_CODIGO`) — 2 a 40 passos em ordem cronológica
  `{linha, explicacao, estado, saidaAcumulada}`, **sem correção** (igual
  `etapas`); docs 03 §3/§5 e 05 §3/§4. **Validador** (`2298d81`):
  estrutura (chaves exatas por passo/item — campo inesperado é vetado;
  `linha` inteiro ≥ 1; `CITA_LETRA` no passo) + semântica no ramo
  `SAIDA_DO_CODIGO` (`linha` dentro do arquivo, variáveis de `estado`
  existem no código, `saidaAcumulada` cresce monotonicamente e a última
  bate com a execução real); sanidade 14/14 + refino 4/4 (campos
  inesperados). **Backend** (`33b402d`): `rastreio` em `CAMPOS_PUBLICOS`,
  `validarRastreio` (chaves exatas), `ExercicioDto` com
  `PassoRastreioDto`/`EstadoVariavelDto`, `passosRastreio` no `montarDto`;
  o guard de vazamento pula a recursão dentro de `rastreio` (o
  `explicacao` do passo é narração pública — refino no DECISOES,
  precedente `casosVisiveis`); **sem migração** (coluna `publico` é JSON);
  suíte **189/0** no `javaquest_test` (criar → rodar → descartar).
  **Frontend** (`f15b15b`): `RastreioPassoAPasso` — stepper com
  `BlocoDeCodigo` de `linhaDestacada`, tabela de variáveis, saída até
  agora, explicação do passo e "Passo anterior/Próximo passo" com
  `aria-live`; dentro de `SaidaDoCodigo` (a revisão usa de graça);
  **28 arquivos/161 testes** + `tsc` + oxlint limpos. **Lote**
  (`a2b4cde`): `rastreio` nos 6 `SAIDA_DO_CODIGO` de N1-M05 (001=4,
  002=8, 003=6, 006=4, 011=19, 015=12 passos — 53 no total), gerado por
  **execução instrumentada** (println de estado nas linhas rastreadas,
  escopo por chaves/laços — o `i` do laço some do estado depois do laço,
  como na Java de verdade) com valores reais e conferência cruzada
  (última saída acumulada == execução real == `saidaEsperada`);
  validador **759 APROVADO** (diff puramente aditivo: 955+, 0−).
  **Regressão E2E**: `e2e_codigo.ps1` **HARNESS: APROVADO** (importador
  logou 749 com os 6 rastreios passando pelo `validarRastreio`; fluxo M01
  verde; `javaquest_test` descartado). O progresso do Jorge não foi
  tocado. Restart do backend dele: um só, no fechamento final da sessão.
  A seguir: E3-7 (desafio do dia).
- 2026-12-31 — EVOLUCAO-3 — E3-7 — CONCLUÍDA — Desafio do dia. **Contrato**
  (`713a441`): `GET /api/desafio-do-dia` (`DesafioDoDiaDto`: exercício +
  módulo + status de hoje + sequência de desafios), `GET
  /api/exercicios/{codigo}` (deep link, sem gate de desbloqueio) e
  `PerfilDto` += `sequenciaDesafios`; docs 05 §4.3 + 03 §9.5. **Regras +
  DTO** (`5c44115`): `RegrasDoDesafioDoDia` (pura: `poolDoDia` com
  fallback d5→d1, `indiceDoDia` determinístico via
  `floorMod(epochDay, tamanho)`, `contarSequencia` — hoje em andamento não
  quebra, teto 365) + 8 testes. **Backend** (`13385cd`):
  `DesafioDoDiaService` (pool dos módulos disponíveis reconstruído de
  `progresso_modulo.concluido_em`; status de hoje e sequência agregando
  `tentativa` no fuso do projeto — **sem tabela nova**) +
  `DesafioDoDiaController` + `ExercicioService.porCodigo` (R9, sem gate);
  suíte **207/0** no `javaquest_test`. **Perfil** (`16bee47`):
  `PerfilService` injeta o serviço do desafio (perfil nunca quebra por
  causa dele: sem pool → 0); `PerfilServiceTest` 5/5 +
  `DesafioDoDiaControllerTest` 2/2; suíte **210/0**. **Frontend**
  (`6cd1c5b`): cartão "Desafio do dia" na HojePage (entre Revisão e
  Prática: pendente/já tentou/vencido + sequência), modo desafio
  `?exercicio=` no ExercicioPage (tem precedência sobre `?fase=BOSS`;
  sair/continuar invalidam `['desafio']` e voltam para /hoje) e "Desafios
  seguidos" no PerfilPage; **28 arquivos/167 testes** + `tsc -b` + oxlint
  limpos. **Verificação isolada** (passo 5 do plano): harness descartável
  (banco `javaquest_test` + backend na porta 8081; 8080/5173 e containers
  do Jorge intocados; banco descartado no fim) com convergência tripla da
  escolha do dia (conteúdo × banco de teste × API): usuário novo → pool
  d3 de N1-M01 (sem d5/d4 regular — só boss; 3 regulares d3), índice 1/3
  (epochDay 20818) → **N1-M01-007** (SAIDA_DO_CODIGO); resposta pelo
  endpoint existente → `correto=true`, XP 27, streak de estudo 1,
  `sequenciaDesafios` 0→1 no desafio e no perfil; R9 limpo no desafio e
  no deep link; mesma escolha em chamada repetida; 404 no exercício
  inexistente — **27 conferências [OK], 0 falhas, `VERIFICACAO E3-7:
  APROVADO`**. Conteúdo intocado desde o validador **759 APROVADO**
  (último commit em `conteudo/`: `a2b4cde`). O progresso do Jorge não foi
  tocado; o restart do backend dele segue uma só vez, no fechamento
  final da sessão. A seguir: E3-8 (tutor de IA).

  Log do harness de verificação (trecho final — linhas [OK]):

    [OK] R9: nada de gabarito no DTO do desafio
    [OK] GET /api/exercicios/N1-M01-007 -> 200
    [OK] deep link devolve o mesmo exercício
    [OK] R9: deep link só com público
    [OK] mesma escolha em chamada repetida (estável no dia)
    [OK] POST respostas -> correto=true (tipo SAIDA_DO_CODIGO)
    [OK] XP ganho: 27
    [OK] streak de estudo: 1
    [OK] respondidoHoje/acertouHoje = true após responder
    [OK] sequenciaDesafios = 1 (acerto de hoje)
    [OK] GET /api/perfil: sequenciaDesafios = 1
    [OK] GET /api/perfil: respondidasHoje = 1
    [OK] GET /api/exercicios/NAO-EXISTE -> 404 (obtido: 404)
    [OK] banco javaquest_test descartado
    [OK] processos de teste encerrados

    VERIFICACAO E3-7: APROVADO
- 2026-12-31 — EVOLUCAO-3 — E3-8 — CONCLUÍDA — Tutor de IA (fallback
  offline primeiro). **Contrato** já registrado em DECISOES antes de codar
  (`18fe581`). **Backend** (`725e2af`→`346eda5`): `TutorDto` (modo
  OFFLINE|IA + 1 a 3 mensagens), `PerguntasSocraticas` (banco curado por
  tipo — os 9 tipos — com âncora nos conceitos públicos do módulo e escolha
  determinística pelo código do exercício), `TraveiRequest`/
  `ExplicarErroRequest`, `LimitadorDeChamadas` (10 requisições/min por
  usuário, janela deslizante em memória, relógio injetável),
  `ClienteTutorDeIA` (OpenAI-compatível `chat/completions`; `TUTOR_API_URL`/
  `TUTOR_MODELO`/`TUTOR_API_KEY`/`TUTOR_TIMEOUT_MS` padrão 8 s; toda falha
  vira `TutorIaFalhouException`), `TutorService` (offline primeiro; prompt
  só com dados públicos — `erroComum` vai à IA apenas no explicar-erro;
  guarda anti-spoiler troca vazão pela versão offline; guarda 409 via
  `tentativa` (R9); teor da conversa nunca vai log — R11) e
  `TutorController` (`@RequestBody(required=false)` → corpo ausente vira
  validação do serviço, 422 no padrão do projeto). `TratadorDeProblemas`
  ganhou 429 `tutor_rate_limit` e 409 `tutor_responda_primeiro`. 28 testes
  novos: suíte **238/0** no `javaquest_test` (baseline 210 + 5 socráticas +
  3 cliente + 4 limitador + 10 serviço + 6 controller). **Frontend**
  (`7a6b79d`→`c8a6fd7`): tipos do tutor, `RespostaDoTutor` compartilhado
  (badge Curado|IA, estados pensando/falha, região viva), botão **"Travei"**
  na página do exercício (escondido em boss — mesmo espírito das dicas;
  estado reinicia ao trocar de exercício; falha vira alerta sem travar o
  estudo) e **"Explique este erro"** no `PainelDeFeedback` (só no erro e
  com o código do exercício; `respostaEnviada` = id da alternativa ou
  código-fonte cortado em 2000) — **29 arquivos/179 testes** + `tsc -b` +
  oxlint limpos. **Verificação isolada**: harness descartável (banco
  `javaquest_test` + backend na porta 8081 com `TUTOR_*` forçados vazios —
  a chave do Jorge, se existir, nunca foi lida; 8080/5173 intocados; banco
  descartado no fim): travei 200 OFFLINE com 3 perguntas (R9 limpo),
  404/422/422, R11 (marcador da conversa fora do log), 409 +
  `tutor_responda_primeiro` sem tentativa, resposta pelo endpoint existente
  (`correto=true`), explicar-erro 200 OFFLINE com a introdução fixa, rate
  limit (5×200 e 429 `tutor_rate_limit` na sexta) — **22 conferências
  [OK], 0 falhas, `VERIFICACAO E3-8: APROVADO`**. Conteúdo intocado desde
  o validador **759 APROVADO** (último commit em `conteudo/`: `a2b4cde`).
  O progresso do Jorge não foi tocado; o restart do backend dele segue uma
  só vez, no fechamento final da sessão. A seguir: E3-9 (mini-projetos
  guiados por mundo).

  Log do harness de verificação (trecho final — linhas [OK]):

    [OK] POST /api/tutor/travei -> 200 (obtido: 200)
    [OK] modo = OFFLINE (TUTOR_* vazios; obtido: OFFLINE)
    [OK] 3 mensagens socraticas (obtidas: 3)
    [OK] todas as mensagens nao vazias e em forma de pergunta
    [OK] R9: resposta do travei nao traz literal de gabarito
    [OK] travei inexistente -> 404 (obtido: 404)
    [OK] travei codigo vazio -> 422 (obtido: 422)
    [OK] travei mensagem 501 caracteres -> 422 (obtido: 422)
    [OK] travei com mensagem -> 200 (obtido: 200)
    [OK] R11: marcador da conversa NAO aparece no log do backend
    [OK] explicar-erro sem tentativa -> 409 (obtido: 409)
    [OK] codigoErro = tutor_responda_primeiro (obtido: tutor_responda_primeiro)
    [OK] POST respostas -> correto=true (tipo MULTIPLA_ESCOLHA)
    [OK] explicar-erro com tentativa -> 200 (obtido: 200)
    [OK] modo = OFFLINE (obtido: OFFLINE)
    [OK] 429 alcancado na iteracao 6 da martelada
    [OK] 5 chamadas 200 na martelada (cota restante; obtidas: 5)
    [OK] rate limit estourado -> 429 dentro da janela
    [OK] codigoErro = tutor_rate_limit (obtido: tutor_rate_limit)
    [OK] banco javaquest_test descartado
    [OK] processos de teste encerrados

    VERIFICACAO E3-8: APROVADO

- 2026-12-31 — EVOLUCAO-3 — E3-9 — CONCLUÍDA — Mini-projetos guiados por
  mundo (início da Fase 3 "Portfólio" do PLANO-EVOLUCAO) — **EVOLUCAO-3
  ENCERRADA (E3-0…E3-9)**. **Contrato** registrado em DECISOES antes de codar
  (`f44107c`) + doc 03 §11 e doc 05 §2.2/§4.5. **Backend**
  (`af784ed`→`6923cd3`): migração **V8** (`projeto` + `projeto_progresso` com
  flags do checklist) + modelos + importador de `conteudo/projetos/` (log agora
  mostra `projetos: N`); `ProjetoService` (desbloqueio por mundo = BOSS do
  mundo anterior CONCLUÍDO; ordem guiada dos passos; marcação **idempotente**;
  checklist 422 se não vierem os três "sim"; **sem XP e sem streak**) +
  `ProjetoController` (`required=false` → 422 pelo serviço, padrão do projeto)
  + `TratadorDeProblemas` (404/409 com `codigoErro`) — suíte **239/0 → 259/0**
  no `javaquest_test` (+12 serviço com PRJ-N2-99 sintético, +8 controller).
  **Frontend** (`9b934f7`→`3790aaf`): `ProjetosPage` (agrupada por mundo,
  chips de status, progresso, Trophy), `ProjetoDetalhePage` (passos +
  critério, marcar passo com a mensagem do servidor, banner BLOQUEADO, banner
  pronto, checklist como rascunho local com POST único dos 3 booleans),
  "Meus projetos" no perfil (só não bloqueados; teste montado com
  `MemoryRouter` — adaptação, não enfraquecimento, R14) + navegação
  "Projetos" (Briefcase) — **31 arquivos/189 testes** + `tsc -b` + oxlint
  limpos. **Conteúdo** (`b7f7560`→`2900296`): validador com `checar_projeto`
  (esquema puro por nome de arquivo — o artefato fica na máquina do aluno;
  fixture negativa comprovou as 6 checagens) + **5 mini-projetos guiados**
  (PRJ-N1-01 app de tarefas no console, 6 passos; PRJ-N2-01 biblioteca, 6;
  PRJ-N3-01 VagaTrack API REST, 7; PRJ-N4-01 VagaTrack em produção, 7;
  PRJ-N5-01 VagaTrack em escala, 5) — orientação pura, sem gabarito (R9
  N/A). Árvore completa **APROVADO: 66 arquivos | 759 exercícios | 307
  cartões | 5 projetos | 0 erros | 0 avisos** (exit 0). **Verificação
  isolada**: harness descartável `verificar_projetos_e39.ps1` (Temp —
  `javaquest_test` + porta 8081, `TUTOR_*` vazios; 8080/5173 do Jorge
  intocados): usuário novo vê N1 DISPONIVEL e N2–N5 BLOQUEADO; detalhe com 6
  passos em ordem e checklist zerado; 404 `projeto_nao_encontrado`; mundo
  bloqueado GET 200/POST 409 `projeto_mundo_bloqueado`; passo 2 antes do 1 →
  409 `projeto_passo_fora_de_ordem`; passo 1 → 200 EM_ANDAMENTO e repetir é
  idempotente; checklist parcial/sem corpo → 422; todos os passos →
  CONCLUIDO e checklist completo → `prontoParaPortfolio=true`; perfil
  idêntico antes/depois (**sem XP, sem streak**); SQL marcando N1-BOSS → N2
  vira DISPONIVEL (N3 continua BLOQUEADO) e aceita o passo 1 — **49 linhas
  [OK], 0 falhas, `VERIFICACAO E3-9: APROVADO`** (exit 0); banco descartado.
  **Fechamento**: suíte backend **259/0** + `BUILD SUCCESS` (`clean test`
  limpo); frontend **31 arquivos/189 testes** + `tsc -b` + oxlint; validador
  **66/759/307/5 APROVADO** (exit 0). **Restart único do backend do Jorge**
  (17:45): Flyway aplicou **V7+V8** no banco dele (histórico em 8) e o
  importador logou `749 | 305 | projetos: 5`; o progresso dele ficou
  **intocado** — evidências: a última `tentativa` (id 50, N1-M03-010) é das
  16:25, antes do restart, e zero tentativas após 20:00 UTC (janela da
  sessão); `progresso_modulo` sem linha N1-BOSS (o SQL do harness foi só no
  `javaquest_test`); Flyway estava em V6 até o restart. XP 1299/nível 5/50
  tentativas = jogo próprio dele (N1-M02 vencido às 14:11 + N1-M03 em
  andamento). O Vite 5173 estava fora do ar no fim da sessão → religado com o
  mesmo comando do `iniciar-javaquest.ps1` (`npm run dev`; `/projetos` →
  200). Log do backend dele: `Temp\opencode\javaquest-jorge-backend.log`.
  Docs: PROGRESSO (contagem 749/759 + 5 projetos e este log), DECISOES (E3-9
  implementação), README (baselines 259/0 + 31/189, validador 66/5 projetos,
  parágrafo E3-9, telas), PLANO-EVOLUCAO (Fase 3 → EM ANDAMENTO) e
  PLANO-EVOLUCAO-3 (etapas concluídas).

  Log do harness de verificação (trecho final — linhas [OK]):

    [OK] log de importacao mostra projetos: 5 (conteudo real)
    [OK] PRJ-N1-01 DISPONIVEL para usuario novo (obtido: DISPONIVEL)
    [OK] PRJ-N2-01 BLOQUEADO sem o boss do mundo anterior (obtido: BLOQUEADO)
    [OK] ordem consecutiva de 1 a 6 (obtida: 1,2,3,4,5,6)
    [OK] GET projeto inexistente -> 404 (obtido: 404)
    [OK] passo 2 antes do 1 -> 409 (obtido: 409)
    [OK] codigoErro = projeto_passo_fora_de_ordem (obtido: projeto_passo_fora_de_ordem)
    [OK] passo em mundo bloqueado -> 409 (obtido: 409)
    [OK] EM_ANDAMENTO com 1/6 concluido (obtido: EM_ANDAMENTO/1)
    [OK] repetir passo 1 e idempotente (obtido: 200/1)
    [OK] checklist sem corpo (content-type json) -> 422 (obtido: 422)
    [OK] todos os passos -> CONCLUIDO 6/6 (obtido: CONCLUIDO/6)
    [OK] checklist completo -> prontoParaPortfolio=true (obtido: 200/True)
    [OK] projeto nao da XP (xpTotal 0 -> 0)
    [OK] N1-BOSS concluido no SQL -> PRJ-N2-01 DISPONIVEL (obtido: DISPONIVEL)
    [OK] banco javaquest_test descartado

    VERIFICACAO E3-9: APROVADO

- 2026-12-31 — Tutor com chave aberta — CONCLUÍDO — pedido do Jorge (fora
  do PLANO-EVOLUCAO; prefixo `tutor-aberto:`): "podemos colocar chave aberta
  pra a pessoa usar a ia que quiser?" — escolheu **"chave aberta + receitas"**
  (quando perguntado); configuração **por pessoa** ("Minha IA" no perfil)
  ficou para a **Fase 5** (autenticação/multiusuário). **Contrato**
  (`1cb0bc1`): DECISOES + doc 05 §4.4 + `.env.example` — `TUTOR_API_KEY`
  opcional (`configurado` = URL + modelo; o header `Authorization: Bearer` só
  é mandado quando a chave não é vazia). **Código** (`473b2c1`):
  `ClienteTutorDeIA` (header condicional + nova regra; construtor de teste sem
  o parâmetro da chave) + javadoc do `TutorService`; testes adaptados ao
  contrato (**R14** — mudança de contrato, cobertura ampliada: configura sem
  chave pelo caminho real de construção + `headerDoesNotExist` + sem URL/modelo
  continua vetado). Primeira run falhou 1 teste (erro meu: depois da mudança
  de assinatura, o 2º argumento do construtor de teste é o `modelo` — o teste
  usava a ordem antiga); corrigido e rerodado. **Evidência**: suíte
  **261/0** + `BUILD SUCCESS` no `javaquest_test` (`ClienteTutorDeIATest`
  5/0; banco descartado). **README**: seção "Ligando a sua IA ao tutor
  (chave aberta)" — receitas (Ollama, LM Studio, LiteLLM, OpenAI, OpenRouter
  e "qualquer outra" = formato OpenAI ou via LiteLLM traduzindo) + guardas.
  O backend do Jorge **não precisa de restart imediato**: sem `TUTOR_*` no
  `.env` o comportamento é idêntico (OFFLINE); o próximo restart compila o
  código novo sozinho.

  Evidência (final da saída real):

    [INFO] Running br.com.academiadosdevs.javaquest.servico.ClienteTutorDeIATest
    [INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.179 s
    [INFO] Tests run: 261, Failures: 0, Errors: 0, Skipped: 0
    [INFO] BUILD SUCCESS    (exit 0; javaquest_test descartado)

- 2026-12-31 — Aba Tutor ("Minha IA" por pessoa) — CONCLUÍDO — pedido do
  Jorge (fora do PLANO-EVOLUCAO; prefixo `tutor-aba:`): "se tivesse uma aba
  adicione sua ia de preferencia tutor ou professor e ai a pessoa coloca o
  endpoint a url e a chave" — escolheu **"Agora: salvar + status"** (quando
  perguntado). Nome da aba: **Tutor** ("Professor" registrado como
  alternativa em DECISOES). **Contrato** (`016cb05`): DECISOES + doc 05
  (§2.3 V9 `config_ia`, endpoints GET/PUT `/api/tutor/configuracao` na
  tabela, §4.4 "Minha IA") + doc 03 §10. **Backend** (`c03baef` + `77fa4bb`
  + `179e601`): V9 + `ConfigIa` + `ConfigIaRepository`;
  `ConfiguracaoIaDto/Request` + `ConfiguracaoIaService` (upsert 1 linha por
  usuário, validação 422, chave write-only — vazia mantém a atual, URL
  `http(s)://` com barras do fim removidas); endpoints no `TutorController`;
  `ClienteTutorDeIA.para()` (chave aberta + timeout do env); prioridade no
  `TutorService` (pessoa > `.env` > OFFLINE; linha incompleta cai no
  global). **Frontend** (`5b14b3d`): `TutorPage` em `/tutor` (status "sua IA
  / IA do site / sem IA" + formulário "Minha IA" com rascunho local e PUT
  único) + item de navegação + tipos. **Restart único do Jorge** (houve
  mudança de código — permitido): a 1ª tentativa (cmd oculto + redirect,
  formato da sessão anterior) morreu em silêncio logo após o bootstrapping
  (sem hs_err, sem erro no log, Flyway parado em V8); o restart seguiu **o
  formato do launcher oficial** (`Start-Process powershell -NoExit` com
  `mvnw.cmd spring-boot:run` — o mesmo padrão do Vite, que sobrevive) e subiu
  certo: V9 aplicada no banco dele, progresso intocado (749 exercícios, 50
  tentativas, XP 1299; `config_ia` com 0 linhas).

  Evidência (final da saída real):

    [INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.597 s -- in br.com.academiadosdevs.javaquest.servico.ConfiguracaoIaServiceTest
    [INFO] Tests run: 12, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.630 s -- in br.com.academiadosdevs.javaquest.servico.TutorServiceTest
    [INFO] Tests run: 10, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.274 s -- in br.com.academiadosdevs.javaquest.web.TutorControllerTest
    [INFO] Tests run: 272, Failures: 0, Errors: 0, Skipped: 0
    [INFO] BUILD SUCCESS    (exit 0; javaquest_test descartado)

    Test Files  32 passed (32)
         Tests  194 passed (194)

  Ao vivo (navigation-only): `GET /api/tutor/configuracao` → 200
  `{"apiUrl":null,"modelo":null,"chaveConfigurada":false,"globalConfigurada":false}`;
  Vite `/tutor` → 200; Flyway em v9; `/api/saude` ok/ok.

- 2027-01-01 — Jorcard-AI (pedido do Jorge, fora do PLANO-EVOLUCAO; prefixo
  `jorcard-ai:`): botão flutuante da IA + tutor que conhece a lição. Decisões
  do Jorge (confirmadas por pergunta): (1) **botão flutuante** fixo no canto
  da tela; (2) a IA passa a ver a **lição do módulo** (descrição + contexto
  de mercado — nunca o gabarito). Plano da sessão:
  1. backend — `TutorService.cabecalho()` passa a incluir a lição do módulo
     (titulo, descricao, contextoMercado, truncados) no "Travei" e no
     "Explique este erro"; prompt de sistema orienta usar a lição; testes em
     `TutorServiceTest` (lição no prompt + truncamento).
  2. frontend — `BotaoJorcardAI` (ícone Sparkles + rótulo "Jorcard-AI", fixo
     no canto): na tela de exercício (não-boss) abre painel com campo de
     pergunta → `POST /api/tutor/travei` (reaproveita `RespostaDoTutor` e as
     guardas: 10/min, anti-spoiler, fallback offline); nas demais páginas e
     no boss, clicar → `/tutor`; some na própria página `/tutor`. Montagem no
     Layout + ExercicioPage; testes.
  3. docs (PROGRESSO/DECISOES/README) + restart único do backend (mudança de
     código) + verificação ao vivo + relatório §6.

- 2027-01-01 — Jorcard-AI — CONCLUÍDO — (1) **Backend** (`c73ac5f`):
  `TutorService.cabecalho()` (comum a "Travei" e "Explique este erro") passa a
  incluir a lição do módulo — `titulo`, `descricao` (truncada em 600) e
  `contextoMercado` (truncado em 400) — conteúdo público do módulo, gabarito
  continua fora (R9 + guarda anti-spoiler intactas); prompt de sistema orienta
  usar a lição para exemplos e analogias. 2 testes novos (lição no prompt +
  truncamento). (2) **Frontend** (`3b2b6b0`): `BotaoJorcardAI` — botão
  flutuante (Sparkles + rótulo "Jorcard-AI", fixo no canto acima da nav
  mobile): na tela de exercício (não-boss) abre painel com campo de pergunta →
  `POST /api/tutor/travei` via `RespostaDoTutor` (guardas de sempre: 10/min,
  anti-spoiler, offline); no boss e nas demais páginas o clique leva a
  `/tutor`; na própria `/tutor` some (política do Layout — o componente é
  puro, sem `useLocation`, e o mock de `react-router-dom` do
  `ExercicioPage.test` não foi tocado); `key={codigo}` zera o estado ao
  trocar de exercício (oxlint acusou `set-state-in-effect` no reset por
  effect — trocado por remontagem). Montado no Layout e no ExercicioPage.
  (3) **Restart único do Jorge** (houve mudança de código — permitido):
  formato do launcher oficial (`powershell -NoExit` + `mvnw.cmd
  spring-boot:run`), no ar em ~6s (PID 21348, criado na hora do restart).

  Evidência (final da saída real):

    [INFO] Tests run: 274, Failures: 0, Errors: 0, Skipped: 0
    [INFO] BUILD SUCCESS    (exit 0; javaquest_test descartado)

     Test Files  33 passed (33)
          Tests  199 passed (199)

  oxlint exit 0 (sem achados após o ajuste da key); tsc -b + vite build ok.
  Ao vivo: `/api/saude` ok/ok; `POST /api/tutor/travei` → OFFLINE com 3
  mensagens (sem IA configurada — fallback esperado); Vite `/`, `/tutor` e
  `/modulos/N1-M01` → 200.

- 2027-01-01 — Jorcard-AI chat (ampliação pedida pelo Jorge — ele clicou no
  botão fora de exercício, caiu na aba de config e "não achou o chat";
  confirmou por pergunta: **"Sim, e com histórico da conversa"**). Contrato
  registrado em DECISOES (endpoint novo `POST /api/tutor/perguntar`). Plano:
  1. backend — `PerguntarTutorRequest` (mensagem ≤500; `codigoExercicio`
     opcional — 404 se não existir; `historico` ≤4 pares, cada ≤500) +
     `TutorService.perguntar` (contexto: exercício+lição ou geral; histórico
     no prompt; guardas de sempre — rate limit, anti-spoiler quando há
     exercício, fallback offline com orientação honesta) + endpoint no
     `TutorController` + testes (serviço e controller).
  2. frontend — `ChatTutorProvider` (histórico compartilhado entre telas —
     sessão do app, não persistido) + `BotaoJorcardAI` vira painel de chat
     em QUALQUER tela (bolhas aluno/tutor + chip IA/Curado, input ≤500,
     limpar, link "Configurar minha IA"); em exercício manda o código
     (contexto+lição), fora dele pergunta geral; testes.
  3. docs + restart único do backend + verificação ao vivo do endpoint novo
     + relatório §6.

- 2027-01-01 — Jorcard-AI chat — CONCLUÍDO — Jorge clicou no botão fora do
  exercício, caiu na config e não achou o chat; confirmou "Sim, e com
  histórico da conversa". (1) **Backend** (`5e41078`): `POST
  /api/tutor/perguntar` — `PerguntarTutorRequest` (mensagem ≤500
  obrigatória; `codigoExercicio` opcional, 404 se não existir; `historico`
  ≤4 pares, cada campo ≤500); contexto com exercício+lição ou geral +
  histórico no prompt; prompt de sistema ganha continuidade + exemplos
  simples; guarda anti-spoiler só com exercício; **offline honesto**
  (orienta em vez de fingir resposta). 10 testes novos (7 serviço + 3
  controller). (2) **Frontend** (`3d28484`): `ChatTutorProvider` (conversa
  compartilhada entre telas — sessão do app; histórico = últimos 4 pares no
  corpo; falha tira a pergunta da lista — retry limpo) + `BotaoJorcardAI`
  agora é painel de chat em QUALQUER tela (bolhas aluno/tutor + chip
  IA/Curado, limpar conversa, link "Configurar minha IA"); em exercício leva
  o código (contexto+lição), fora dele é geral. `Layout.test`/
  `ExercicioPage.test` adaptados (provider + Link real via `importActual` —
  R14). (3) O Docker Desktop caiu no meio da sessão (2ª vez) — subiu de
  novo; o backend morreu junto (perdeu a conexão com o banco) e o Vite
  também — os dois re.subidos no formato do launcher oficial.

  Evidência (final da saída real):

    [INFO] Tests run: 284, Failures: 0, Errors: 0, Skipped: 0
    [INFO] BUILD SUCCESS    (exit 0; javaquest_test descartado)

     Test Files  33 passed (33)
          Tests  201 passed (201)

  oxlint exit 0 (sem achados — hook/contexto foram para `chatTutorContexto.ts`
  pelo fast-refresh); tsc -b + vite build ok. Ao vivo: `/api/saude` ok/ok;
  `POST /api/tutor/perguntar` → OFFLINE com orientação honesta (sem IA
  ligada); Vite 200 em `/`, `/tutor` e `/modulos/N1-M01`; progresso intacto
  (749 exercícios, 50 tentativas, XP 1299).

- 2027-01-01 — Jorcard-AI chat — CORREÇÃO DE BUG (evidência do Jorge: ele
  ligou a IA local dele em `http://127.0.0.1:8084` com o modelo
  `qwen4-local` e o chat respondeu "Sem IA ligada eu nao respondo perguntas
  livres"). Causa raiz verificada com evidência na hora: (1) a URL salva foi
  **sem `/v1`** — o cliente pede `{base}/chat/completions` e o servidor do
  Jorge (Basalt, OpenAI-compatível) só responde `/v1/chat/completions`
  (prova: `/chat/completions` → 404; `/v1/chat/completions` → 200 em 1,3 s
  com `content` preenchido); (2) quando a IA falha, o chat caía no
  `chatOffline`, que diz "Sem IA ligada" — **falso** quando a IA está ligada
  e só falhou. Plano:
  1. backend — a URL salva completa a base com `/v1` quando o caminho estiver
     vazio (convenção OpenAI-compatível — Ollama/LM Studio/LiteLLM) +
     mensagem **honesta** no chat quando a IA ligada falha ou quando a guarda
     anti-spoiler bloqueia + testes (TutorServiceTest + ConfiguracaoIaServiceTest).
  2. corrigir a linha `config_ia` do Jorge (`http://127.0.0.1:8084` →
     `http://127.0.0.1:8084/v1`) + restart único do backend + verificação ao
     vivo: `POST /api/tutor/perguntar` deve responder **modo IA** com a IA dele.
  3. docs (PROGRESSO/DECISOES/README) + relatório §6.

- 2027-01-01 — Jorcard-AI chat — BUG CORRUIDO. (1) `ebc9ebd`: a URL salva
  sem caminho ganha `/v1` automaticamente (convenção OpenAI-compatível) e o
  chat passou a ser **honesto quando a IA ligada falha** ("não respondeu
  agora" + dica do `/v1`, em vez de mentir "Sem IA ligada"); guarda
  anti-spoiler no chat também explica o bloqueio. Testes: falha
  fortalecida/renomeada (R14) + vazão da guarda + normalização `/v1` —
  suíte **286/0** em `javaquest_test`. (2) A linha do Jorge já estava
  corrigida por ele mesmo (re-salvou com `/v1` às 15:49 — evidência:
  `atualizado_em`; o UPDATE de replantio casou 0 linhas). (3) Restart único
  do backend no formato oficial (novo PID 1800) + verificação ao vivo:
  saude ok/ok; `POST /api/tutor/perguntar` → **modo IA** — o
  `qwen4-local` do Basalt respondeu em PT-BR com analogia (caixa de sapato).
  Chat com IA local ligada, funcionando.

- 2027-01-01 — Jorcard-AI chat — LACUNTA DE CONTEXTO NA REVISÃO (o Jorge
  estava **dentro de um exercício**, perguntou "vc consegue ver o desafio que
  estou?" e ouviu "só consigo ver a tela de desafios"). Evidência: (1) com o
  código do exercício a IA vê o desafio exato — reproduzido duas vezes com o
  `N1-M03-010` dele (com e sem histórico: descreveu o `if/else` sem `else`);
  (2) sem código, ela responde que não vê; (3) auditoria das telas com
  exercício inline: só duas — `/modulos/...` (ExercicioPage, botão leva o
  código ✓) e `/revisao` (RevisaoPage — o botão da Layout lá ia **sem
  código** ✗ e a página não tem botão "Travei"). O "desafio do dia" vai por
  deep link para `/modulos/...?exercicio=...` ✓. Plano:
  1. frontend — a Layout deixa de montar o botão genérico em `/revisao`;
     `SessaoDeRevisao` monta o `BotaoJorcardAI` com o código do exercício em
     revisão (mesmo padrão da ExercicioPage); testes adaptados
     (RevisaoPage.test: `importActual` + provider — R14; Layout.test: /revisao)
     + teste novo (o chat da revisão leva o código no pedido).
  2. backend — resposta geral honesta: sem exercício no contexto, quando o
     aluno pergunta qual desafio está fazendo, a IA diz que não vê e orienta
     a abrir o chat de dentro do desafio (só prompt — sem mudança de contrato).
  3. restart único do backend + verificação ao vivo + docs + relatório §6.

- 2027-01-01 — Jorcard-AI chat — LACUNTA DA REVISÃO CORRUIDA. (1) `18e1df2`:
  `SessaoDeRevisao` monta o `BotaoJorcardAI` com o código do exercício em
  revisão (mesmo padrão da ExercicioPage; a key zera o estado ao trocar) e a
  Layout deixa de montar o botão genérico em `/revisao`. Testes:
  RevisaoPage.test adaptado (`importActual` + provider + `MemoryRouter` — o
  painel usa `<Link>`) + teste novo provando o código no pedido +
  Layout.test (botão ausente em /revisao). (2) `61c3c69`: prompt geral
  honesto — sem exercício, quando o aluno pergunta qual desafio está
  fazendo, a IA diz que não vê e orienta abrir o chat de dentro do desafio.
  (3) Restart único do backend (novo PID 16644) + verificação ao vivo:
  geral → "Abra o chat de dentro do desafio (lá o botão leva o código)";
  com `N1-M03-010` → "Você está no exercício N1-M03-010, do módulo de
  Condicionais… if/else if sem else". Suítes: backend **286/0**, frontend
  **33 arquivos/203 testes** + tsc + oxlint 0.

- 2027-01-01 — Jorcard-AI chat — CONSCIÊNCIA DE TELA + PEDAGOGIA (pedido do
  Jorge, na íntegra: "quero que ele saiba tudo sobre todos exercicios pagina
  por pagina e tela por tela onde ele esta, e tbm livre mas sempre tente
  ajudar e não de a resposta de bandeja pro aluno explique perqunte ao aluno
  mostre exemplos diferentes que faça o aluno pensar, ache meios diferentes
  de ajudar ludicamente, exemplos de cenarios do dia dia que ajude o aluno
  as paginas tem que se ligar a ia assim que são abertas ela deve ver"). A
  mensagem dele = aprovação da mudança de contrato (campos novos no
  request). Escopo:
  1. contrato — `PerguntarTutorRequest` ganha `tela` (rótulo da tela ≤50) e
     `codigoModulo` (≤16; 404 se não existir); o provider (App, dentro do
     BrowserRouter) rastreia a rota e manda tela+módulo em todo pedido —
     "páginas se ligam à IA assim que abertas" (contexto sai da rota na
     hora; o código do exercício já vem do botão da página). O gabarito
     nunca entra (R9): "tudo sobre todos os exercícios" = enunciado, código,
     lição, mercado, conceitos.
  2. backend — prompt ganha "O aluno está na tela: X" + a lição do módulo
     em tela (mesmo sem exercício); `PROMPT_SISTEMA` ganha a pedagogia do
     Jorge: sempre ajudar, não dar de bandeja, explicar, perguntar ao aluno,
     exemplos variados, ludicidade, cenários do dia a dia. Testes (serviço +
     controller).
  3. frontend — provider com `useLocation` → `derivarTela` (Trilha, Hoje,
     Revisão, Exercício+módulo da URL, Projetos, Projeto, Perfil, Tutor,
     não encontrada) + corpo do pedido; adaptações R14 (ExercicioPage.test
     com MemoryRouter; BotaoJorcardAI.test com tela/codigoModulo no corpo)
     + testes novos.
  4. restart único do backend + verificação ao vivo + docs + relatório §6.
  Nota de escopo: a IA vê o exercício em que o aluno está + a lição do
  módulo em tela; não consulta códigos arbitrários sozinha (arquitetura sem
  tool calls) - se o Jorge quiser, fase futura. Dados mais profundos por
  tela (progresso da sessão, contagem de revisão) - iteração futura.

- 2027-01-01 — Jorcard-AI chat — CONSCIÊNCIA DE TELA + PEDAGOGIA —
  CONCLUÍDA. (1) `df4172a`: backend — `PerguntarTutorRequest` ganha `tela`
  (≤50 → 422) e `codigoModulo` (≤16 → 422; 404 se não existir) com
  construtor legado de 3 args; `TutorService` injeta `ModuloRepository`, o
  prompt ganha "O aluno está na tela: X" e a lição do módulo em tela mesmo
  sem exercício (`cabecalhoModulo` extraído); `PROMPT_SISTEMA` ganha a
  pedagogia do Jorge (sempre ajudar, não dar de bandeja, explicar +
  perguntar ao aluno, exemplos variados + cenários do dia a dia,
  ludicidade). Suíte **290/0** em javaquest_test. (2) `e48da93`: frontend —
  `ChatTutorProvider` usa `useLocation` + `derivarTela` (rota → rótulo;
  `/modulos/:codigo` leva também o módulo) e manda tela + módulo em todo
  pedido; R14: `ExercicioPage.test` com `MemoryRouter`; `BotaoJorcardAI.test`
  com tela no corpo + rota real `/modulos/N1-M01` (prova `codigoModulo`) +
  teste novo da tela na Revisão. Suítes **33 arquivos/204 testes** + build +
  oxlint 0. (3) Restart único do backend (novo PID 18732) + verificação ao
  vivo: tela=Revisão → a IA diz "Você está na tela de Revisão…"; módulo
  N1-M03 sem exercício → explica Condicionais com cenário de delivery +
  pergunta ao aluno; com N1-M03-010 → descreve o exercício exato (if/else
  if) sem dar de bandeja; tela 51 chars → 422; módulo NAO-EXISTE → 404.
- 2027-01-01 — PROJETO NO GITHUB — pedido do Jorge ("suba pro github com
  commit explicação de cada detalhe do projeto"). (1) `4559086`: novo
  `docs/VISAO-GERAL.md` — radiografia completa (o que é o jogo, stack fixa,
  estrutura do repo, 11 controllers + serviços, 8 páginas + 9 tipos de
  exercício, 749 exercícios + 5 mini-projetos + validador R15, segurança
  R7/R8/R9, Jorcard-AI com consciência de tela + pedagogia, como rodar/testar,
  estado atual F0–F13 + EVOLUCAO-1/2/3) + README linka o documento. (2) Push
  de **156 commits** para `origin/main`
  (https://github.com/jorcardjunior/javaquest): `9534012..4559086`, tree
  limpo, `main...origin/main` em dia. (3) Checagem R7: `git ls-files` só tem
  `.env.example` (nomes de variáveis, sem valores); `.env` nunca foi
  versionado. 447 arquivos no repo.
- 2027-01-01 — VITRINE NO GITHUB (pedido do Jorge: "o quanto mais deixar esse
  github que chame a atenção quando eu for aplicar pra vagas"). Passo 1 da
  conversa de portfólio (o passo 2, deploy público + demo, e o 3, login — são
  a Fase 5 do PLANO-EVOLUCAO, decisão futura do Jorge). Escopo desta sessão,
  sem mudança de contrato: (1) capturas REAIS do site rodando (Playwright:
  trilha, exercício CODIGO com Monaco, chat Jorcard-AI respondendo com a IA
  do Jorge ligada, revisão, perfil) salvas em `docs/img/`; (2) README
  reescrito como vitrine para recrutador (hero + features + decisões de
  engenharia + stack + testes + como rodar preservado + links docs);
  (3) descrição + tópicos do repo no GitHub e fixar o repo no perfil
  (tentativa; se a autenticação não permitir, instrução manual de 2 cliques);
  (4) push + log PROGRESSO/DECISOES + relatório §6.
- 2027-01-01 — VITRINE NO GITHUB — CONCLUÍDA (passo 1). (1) Capturas REAIS
  do site rodando via Playwright (tema escuro, 1440×900): trilha (progresso
  real: 1.299 XP, M03 91%, chefe do mundo), exercício CODIGO N1-M01-016 com
  Monaco + casos de teste (saída esperada só depois de executar — R9 visível
  na interface), chat Jorcard-AI respondendo no exercício com cenário do dia
  a dia (entregadora) + pergunta ao aluno, revisão (3 vencidos + caderno de
  erros com caixas), perfil (medidor de empregabilidade). Salvas em
  `docs/img/` (2 lotes, R3). (2) README reescrito no topo como vitrine
  (hero + 5 capturas em tabela com `<img width>` + "o que torna este projeto
  diferente" + stack + links); seções operacionais preservadas. Commits
  `bb5d490` (plano), `a1a5415` (capturas 1/2), lote 2 + `1d03d9e` (README);
  push `c81d2c6..1d03d9e`. (3) GitHub: descrição do repo + 18 tópicos
  configurados via REST API com a credencial do Git Credential Manager
  (token nunca impresso — R7). (4) Pin no perfil: a mutação GraphQL de pin
  de repositório não existe no schema atual (introspecção só traz pin de
  issue/ambiente) — instrução manual de 2 cliques dada ao Jorge. (5) Deploy
  público + login seguem como Fase 5 do PLANO-EVOLUCAO (decisão do Jorge).
- 2027-01-01 — REPO PUBLICADO (OK do Jorge após checagem de segredos) — o
  repo era privado (anônimo 404); `PATCH /repos` → public; propagação ~20 s;
  verificação anônima: repo 200, capturas em raw 200, página 200. Ver
  DECISOES para a checagem prévia.
- 2027-01-01 — AUDITORIA DO PERFIL GITHUB + MELHORIAS (pedido do Jorge:
  "olhe todos os repositorios e veja o que pode ser melhorado no meu github
  pra deixar profissional"). Achados: perfil sem nome/bio/local, nada
  pinado, README do perfil desatualizado (sem JavaQuest), repos duplicados
  e vazios, nomes em CAPS com hífens, demo quebrada (Vercel 402). Aplicado
  via API (token tem gist/repo/workflow): README do perfil reescrito em
  PT-BR com JavaQuest em destaque + capturas (commit 549bf8f no repo
  jorcardjunior); renomes `GERENCIAMENTO-DE-ESTOQUE-...`→`estoque-rest`,
  `PONTO-DAS-OFERTAS-NOVO-PROJETO`→`ponto-das-ofertas`,
  `BYLET.PERSONALIZADOS`→`bylet-personalizados`, `Ponto-Das-Ofertas-`→
  `ponto-das-ofertas-legado` (com descrição de registro e link de demo
  quebrada removido); redirect dos nomes antigos verificado (HTTP 200).
  NÃO deu via API (ver DECISOES): campos do perfil (falta escopo user),
  pin (schema não expõe), archive (`is_archived` ignorado em 3 tentativas,
  R13) — instrução manual dada ao Jorge. Demo pública do javaquest segue
  como Fase 5.
- 2027-01-01 — DEMO PÚBLICA (tunnel, escolha do Jorge) — stack demo no ar:
  banco `javaquest_demo` (cópia pg_dump do real), backend demo 8081,
  Vite demo 5174 (`VITE_API_TARGET` + `--bypass-lock`), tunnel cloudflared
  (`C:\Users\JORCARD_DEV\tools`); `vite.config.ts` com
  `allowedHosts: ['.trycloudflare.com']` (sem isso o Vite devolve 403 no
  Host do tunnel). Verificação pela URL pública: página HTTP 200,
  `/api/saude` ok/ok, `/api/trilha` 5 níveis; suíte frontend 204/204 +
  build + oxlint 0 após a mudança de config. Script
  `C:\Users\JORCARD_DEV\demo-javaquest.ps1` (subir/derrubar com `-Parar`).
  Limites documentados em DECISOES (URL temporária, PC ligado, consumo
  local de CPU/RAM; deploy permanente = fase futura).
- 2027-01-01 — SAÍDA NO CHEFE (pedido do Jorge): o cartão de entrada do
  chefe (`CartaoEntradaBoss`, tela do boss) só tem "Enfrentar o chefe" —
  quem não se sente seguro fica num beco sem saída. Plano: (1) botão
  secundário "Voltar à trilha" no cartão (mesma linguagem do chefe
  bloqueado, que já tem esse botão), com `aoVoltar` = `navigate('/')` — a
  trilha permite escolher outro módulo e a navegação leva à Revisão;
  (2) passar o botão nos dois pontos que montam o cartão (deep link
  `?fase=BOSS` e pós-conclusão do módulo com chefe pendente); (3) teste
  novo provando a saída; (4) suítes + docs + commit.
- 2027-01-01 — SAÍDA NO CHEFE — CONCLUÍDA. `CartaoEntradaBoss` ganhou o
  botão secundário "Voltar à trilha" (prop `aoVoltar`) nos dois pontos que
  o montam (deep link `?fase=BOSS` e pós-conclusão do módulo com chefe
  pendente); teste novo prova a saída. Commits `753d2a7` (plano) +
  `0e41a38` (código). Suíte frontend **205/205** + build + oxlint 0.
