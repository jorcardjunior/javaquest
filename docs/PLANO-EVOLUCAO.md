# PLANO-EVOLUCAO — JavaQuest rumo a "dev júnior empregável em 6–12 meses"

> ## ⚠️ PARA QUEM FOR CONTINUAR — LEIA ISTO PRIMEIRO
>
> 1. Leia o `AGENTS.md` inteiro (regras R1–R15), depois `docs/PROGRESSO.md`, `docs/DECISOES.md` e `docs/BLOQUEIOS.md`.
> 2. Este arquivo é o mapa. Procure em **"3. Status das fases"** a fase `EM ANDAMENTO` (ou a próxima `A FAZER`) e execute o **"Próximo passo"** dela.
> 3. **"4. Estado do ambiente"** tem comandos, portas, rotina de reset do banco e armadilhas conhecidas. Não pule.
> 4. Não refaça o que está marcado `CONCLUÍDA`. Um commit por passo concluído (R12), prefixo `evolucao-N:`.
> 5. Ao terminar cada fase: atualize este arquivo (status + evidências), atualize `PROGRESSO.md`/`DECISOES.md`, commite e emita o relatório no formato do AGENTS.md §6 — com saída REAL dos comandos (R4). Se não rodou, escreva NÃO VERIFICADO.
> 6. Contexto de quem pediu: o Jorge. Mensagens com ele em PT-BR casual, direto e encorajador.

## 1. Missão (aprovada pelo Jorge em 2026-12-27)

O Jorge tem ~2 meses de prática em Java, quer virar **desenvolvedor backend**, tem dificuldade de
memorizar conceitos/bases e desanima quando trav. Criou o JavaQuest para estudar todos os dias.
O plano aprovado:

- Material que realmente funcione para estudo diário → base forte → emprego em 6–12 meses.
- **"Mão na massa" (escrever código) é a prioridade número 1 dele** ("é o que vai me salvar").
- Conteúdo conectado com o mercado de trabalho (pesquisa real, vaga por vaga).
- Explicações lúdicas, visuais (diagramas/imagens) onde fizer diferença.
- Foco no Jorge; oferecer a outros estudantes só no final (fase de autenticação).
- **Salvar estado a cada fase** para qualquer janela/sessão nova continuar sem se perder.

## 2. Pesquisa de mercado (2026-12-27, resumo com fontes)

O que as vagas brasileiras de **Java júnior/backend** realmente pedem (eu.dev.br 07/2026, vagas
Sólides/Netvagas/Recrutei 2026, guias globais 2026):

- **Java core**: POO, Collections, Stream, Optional, exceções, generics, noções de threads.
- **Spring Boot**: injeção de dependência, REST, Spring Data JPA, validação, `@ControllerAdvice`.
- **JPA/Hibernate**: entidades, relacionamentos, **problema N+1** (clássico de entrevista).
- **SQL na mão**: PostgreSQL/MySQL, JOIN, índice, modelo relacional (não só `save`/`findById`).
- **Git de verdade**: branch, commit, PR, code review. **Testes**: JUnit 5 + Mockito.
- **Maven** e noção de deploy; **Docker básico** roda o banco local.
- NÃO se espera de júnior: Kafka avançado, Kubernetes, arquitetura hexagonal, padrões decorativos.
- **Portfólio que abre vaga**: código que roda + teste + README explicando decisões
  (3 projetos: API REST com testes/migration; conserto de N+1 documentado; job de importação em lote).
- **Tendências 2026**: IA no fluxo de dev (68% dos profissionais de TI dizem que dominar IA é
  requisito básico; vagas citam spec-driven development, MCPs), virtual threads (Java 21+),
  observabilidade, Testcontainers/WireMock, Java 25 LTS como alvo de novos projetos.
- Timeline honesta de quem estuda com regularidade: mês 1 Java core → mês 2 SQL+Git →
  mês 3 Spring+JPA → mês 4 testes+projeto → meses 5–6 portfólio+candidaturas.

**Diagnóstico:** o currículo do JavaQuest (56 módulos, N1 Lógica → N5 Sênior) já cobre muito bem
essa lista. Os gaps reais são de **produto/pedagogia**, não de temas: (1) escrever código no site
(F12/Judge0 adiada); (2) projetos de portfólio; (3) retenção de teoria (flashcards); (4) material
visual; (5) IA no fluxo de dev; (6) visão de progresso até a empregabilidade.

## 3. Status das fases

| Fase | Escopo | Status |
|---|---|---|
| 0 — Rede de proteção | Consertar o que a auditoria achou (testes, validador, deprecation, docs) | **CONCLUÍDA (2026-12-27)** |
| 1 — Estudo que cola | Modo dia a dia, flashcards de teoria, contexto de mercado, recap semanal, medidor de empregabilidade | **CONCLUÍDA (2026-12-27)** |
| 2 — Mão na massa | Judge0 via Docker (retestar F12), desafios de laboratório, mais LACUNA | **CONCLUÍDA (2026-12-27)** |
| 3 — Portfólio | 5 projetos capstone (um por nível) + seção "Meus projetos" no perfil | **EM ANDAMENTO (2026-12-31)** — mini-projetos guiados entregues (EVOLUCAO-3 E3-9); capstones completos seguem |
| 4 — Visual e lúdico | Diagramas SVG por conceito, guia de analogias, piloto de ilustrações | A FAZER |
| 5 — Compartilhar | Autenticação, rate limit, deploy, licença | A FAZER (só quando amadurecer) |

### Fase 0 — Rede de proteção (detalhe)

Base: auditoria em `docs/auditorias/GERAL-2026-12-27.md` (1 CRÍTICO, 4 IMPORTANTES, MENORs).

- [x] Auditoria independente (backend manual + subagent frontend + checagens mecânicas).
- [x] **Testes de backend (CRÍTICO).** Causa provada: os testes de serviço são `@SpringBootTest`
  no banco de dev compartilhado e foram escritos na F2–F6, quando `conteudo/` só tinha 9 exemplos;
  desde a F7, cada contexto de teste importa os 711 exercícios reais (`application.properties`
  tem `app.conteudo.importar=true`, `pasta=../conteudo`) e as fixtures/asserções colidem
  (evidência: `expected: <9> but was: <711>`; `expected: <2> but was: <10>`; chave duplicada
  `(N1-M01, 11)`). **Correção:** criar `backend/src/test/resources/conteudo-fixture/` com cópia
  dos 5 JSONs de `conteudo/exemplos/` + o `catalogo.json` completo (o
  `TrilhaServiceTest.trilhaTemCincoNiveisE56Modulos` exige 5 níveis/56 módulos — o catálogo real
  inteiro, com 51 módulos vazios, exatamente como era na F6 quando os testes passavam) e um
  `backend/src/test/resources/application.properties` que sobrepõe o principal apontando
  `app.conteudo.pasta=src/test/resources/conteudo-fixture` e
  `app.conteudo.incluir-exemplos=true`. **Próximo passo:** criar fixtures → parar backend →
  resetar schema → `cd backend; .\mvnw.cmd test` → esperado `Tests run: 109, Failures: 0`.
  Registrar em DECISOES (R14: corrigir teste exige justificativa).
- [x] **Deprecation.** `TratadorDeProblemas.java:53`: `HttpStatus.UNPROCESSABLE_ENTITY` →
  `HttpStatus.UNPROCESSABLE_CONTENT` (migração oficial Spring Framework 7.0, recipe
  `UpgradeSpringFramework_7_0`; mesmo 422 no fio; doc 05 §respostas não muda; frontend não
  referencia 422 — verificado por grep).
- [x] **Validador (IMPORTANTE).** `ferramentas/validar_conteudo.py`: o hash de duplicidade usa só
  `codigoFonte` normalizado → esqueletos genéricos de ORDENAR_LINHAS (`//__LINHAS__` vazio)
  colidem entre si (2 falsos positivos). Correção: incluir no hash os campos de conteúdo/resposta
  (`linhas`, `ordemCorreta`, `saidaEsperada`, `respostaCorreta`, `linhaDoBug`, `codigoCorrigido`,
  `opcoes` — nomes confirmados em `SeparadorDeGabarito.CAMPOS_PROIBIDOS_NO_PUBLICO`). Duplicidade
  real continua pega (é regra estritamente mais precisa, não enfraquecimento).
- [x] **Conteúdo (IMPORTANTE).** `conteudo/n1/N1-M01-variaveis-tipos.json`, exercício `N1-M01-002`
  (SAIDA_DO_CODIGO): `codigoFonte` idêntico ao de `exemplos/N1-M02-001` (`int a=7; int b=2;
  println(a/b)`, saída 3). Trocar por `int a = 10; int b = 3; println(a / b)` → saída `2`;
  atualizar `saidaEsperada` ("2"), `opcoes` (A "2" correta; distratores "3.33" divisão float,
  "4" arredonda, "1" truncamento a menos) e a `explicacao`/dicas que citarem os números.
  O validador recompila e confere a saída de verdade (R15).
- [x] **Docs/README.** README: baseline frontend 71→73 testes; nota de que testes de backend usam
  fixtures; rotina de reset mantida. PROGRESSO.md: entrada da sessão. DECISOES.md: fixtures de
  teste, hash do validador, constante Spring 7, prefixo de commit `evolucao-N:`, interpretação do
  bônus +200 em módulo BOSS (confirmar com o Jorge — doc 03 §6.5 diz "nível concluído +200";
  código dá +200 ao concluir módulo do tipo BOSS; testes só exigem `>= 50`, então não há teste
  amarrando o valor exato).
- **Aceite da fase 0:** `mvnw test` 109/0 verde + `python ferramentas/validar_conteudo.py conteudo/`
  **APROVADO** + compilação sem warnings de deprecation + stack no ar ao final + commits feitos.
- **Resultado (2026-12-27):** TUDO VERDE. `Tests run: 109, Failures: 0, Errors: 0, Skipped: 0` +
  `BUILD SUCCESS`; validador completo `Arquivos: 61 | Exercícios: 720 | Erros: 0 | Avisos: 0 —
  RESULTADO: APROVADO.` (exit 0); `mvnw compile` sem warnings; stack no ar: `/api/saude`
  `{"status":"ok","banco":"ok"}`, 711 exercícios, R9 confere (200 sem gabarito), frontend 5173
  status 200. Detalhes e evidências em `docs/PROGRESSO.md` (entrada EVOLUCAO-0).

### Fase 1 — Estudo que cola (EM ANDAMENTO desde 2026-12-27; começar pelo design)

**Passo 1 — CONTRATO: FEITO (2026-12-27).** Docs 03 (seção 5 + nova seção 9) e 05 (seções
2.1/3/4/6) atualizados: cartões de teoria (chave `cartoes` no arquivo do módulo),
`contextoMercado`, tabelas `cartao`/`cartao_revisao` + coluna `modulo.contexto_mercado`
(migração `V4__cartoes.sql` em `docs/sql/`, validar contra banco descartável antes de
commitar), endpoints `GET /api/cartoes/hoje`, `POST /api/cartoes/{codigo}/resposta` e
`GET /api/recap/semanal` + DTOs. Decisões de design em `docs/DECISOES.md` (entrada EVOLUCAO-1).

**Próximos passos (implementação; um commit por passo, R12):**

1. ~~Copiar V4 para `backend/src/main/resources/db/migration/` + entidades `Cartao`,
   `CartaoRevisao` + repositórios~~ **FEITO (2026-12-27):** V4 copiada byte a byte
   (hash idêntico à de `docs/sql/`), entidades `Cartao`/`CartaoRevisao` + `CartaoRevisaoId`
   (espelhando `Exercicio`/`RevisaoItem`/`RevisaoItemId`), campo `contextoMercado` em
   `Modulo`, repositórios `CartaoRepository`/`CartaoRevisaoRepository`. Evidência:
   `mvnw test` **109/0 verde**; banco novo com Flyway V1→V4 `success=t`; colunas e tabelas
   `cartao`/`cartao_revisao` conferidas via `information_schema`. Commits `284fb5f`,
   `20de741`, `e57cf1f`.
2. ~~`ConteudoImportador` importa `cartoes` + `contexto_mercado`; validador confere
   cartões~~ **FEITO (2026-12-27):** importador faz upsert de `cartoes` (novo
   `SeparadorDeGabarito.separarCartao`: `codigo`/`pergunta`/`conceitos` → público,
   `resposta` → gabarito, R9) e do `contextoMercado` → `modulo.contexto_mercado`
   (gravado **só quando declarado no arquivo**, pra um arquivo não apagar o valor do
   outro quando `APP_CONTEUDO_INCLUIR_EXEMPLOS=true`); log de subida agora reporta
   `cartoes: N`. Validador: código `NX-MYY-C##` (01–99), pertencimento ao módulo,
   unicidade no arquivo, mínimos (10) + interrogação na pergunta, conceitos 1–4,
   BOSS não tem cartões; resumo agora reporta `Cartões: N`. Evidência: `mvnw test`
   **114/0** (5 testes novos); scratch com cartões ruins → todas as checias
   dispararam; fixture **APROVADO** (9 exercícios + 2 cartões); árvore inteira
   **APROVADO** (`61 arquivos | 720 exercícios | 2 cartões | 0 erros`, exit 0);
   stack no ar (711 exercícios, R9 ok). Commits `cf37ea4` (importador) + validador.
3. ~~`CartaoService` (Leitner com autoavaliação, doc 03 9.4; streak via `RegrasDeStreak`;
   **sem XP**) + `CartaoController` + testes com cartões na fixture de teste.~~ **FEITO
   (2026-12-27):** `CartaoService.hoje()` = vencidos (mais antigos primeiro) + novos de
   módulos iniciados (≥1 resposta via nova `TentativaRepository.modulosComRespostaDoUsuario`;
   fallback `N1-M01`), teto 10; `responder()` reaproveita `CaixasLeitner` (novo+errado→caixa 1,
   novo+certo→caixa 2, errado→caixa 1, certo→sobe, caixa 5 certa→dominado/sai) + streak via
   `RegrasDeStreak` + `ConquistaService.verificarNovas`; **sem XP**. `CartaoController`:
   `GET /api/cartoes/hoje` + `POST /api/cartoes/{codigo}/resposta` (404/422 pelo
   `TratadorDeProblemas`). Evidência: `mvnw test` **131/0** (12 de serviço + 5 HTTP); ao vivo
   `hoje` → 200 `total=0` (o conteúdo real ganha cartões no item 6) e POST em cartão
   inexistente → 404. Commits `6d241b8` (DTOs), `af7b434` (serviço), `f38b4bd` (controller).
4. ~~`RecapSemanal` (serviço + endpoint + testes; consultas de 7 dias em `tentativa`).~~
   **FEITO (2026-12-27):** `RecapService.semanal()` = últimos 7 dias (inclusive hoje) vs os 7
   anteriores; uma consulta só (`TentativaRepository.findByUsuarioIdAndCriadoEmGreaterThanEqual…`)
   a partir do início do período antigo, com baldes por dia local do fuso do projeto.
   Percentual na convenção da trilha (0..100 truncado; nulo sem respostas); `porModulo` só com
   módulos que tenham resposta no período (ordenados por código, título do catálogo);
   `destaqueForte`/`destaqueFraco` com empate por mais respostas e, ainda assim, por código.
   `RecapController`: `GET /api/recap/semanal`. Evidência: `mvnw test` **138/0** (5 de serviço
   + 2 HTTP); ao vivo → 200 `{"inicio":"2026-12-21","fim":"2026-12-27","respondidas":0,
   "percentualAcerto":null,…}` (banco dev zerado). Commits `db05866` (serviço), `cdfef1e`
   (controller). Nota: 1ª rodada de testes falhou com `too many clients` por eu ter rodado sem
   parar o backend antes (desvio da rotina do README) — re-executada certo, verde, zero mudança
   de código.
5. ~~Frontend: rota "Hoje" (modo dia a dia), tela de cartão que vira (pergunta → resposta →
   errei/acertei), cartão `contextoMercado` na tela do módulo, resumo semanal, medidor de
   empregabilidade + MENORs do frontend da auditoria (foco do diálogo da TrilhaPage etc.).~~
   **FEITO (2026-12-27):** `/hoje` + nav "Hoje" (sem badge) e `HojePage` compondo só chamadas
   existentes (doc 03 §9.5); fluxo do `CartaoDeTeoria` = virar → declarar → POST → revelar
   (**R9 é absoluta** — o "pergunta → resposta → errei/acertei" original foi corrigido; ver
   DECISOES passo 6, divulgação ao Jorge); `contextoMercado` na folha do módulo (DTO + testes);
   resumo semanal no fim da Hoje; `MedidorDeEmpregabilidade` (12 habilidades → módulos
   concluídos) na Perfil; lotes MENOR e IMPORTANTE da auditoria todos tratados (código morto,
   "Sequência", travamento em `verificando`, invalidação pós-resposta, `aria-live` nas dicas,
   `formatarData` compartilhado, copy do 404, confirmação de saída na Revisão, `cliente.test.ts`,
   fluxos 404/409/offline, trap de foco na TrilhaPage). Evidência: `npm test` **110/0**
   (22 arquivos), lint limpo, build ✓; `/hoje` ao vivo → 200. Commits `eaefd46`..`5b8f348`
   (um por subpasso a–g; docs no próximo commit).
6. ~~Conteúdo: 5–10 cartões + `contextoMercado` nos módulos do N1 e N2 primeiro (base do
   material da pesquisa — PLANO seção 2); N3–N5 depois; validador **APROVADO** na árvore
   inteira ao final (R15).~~
   **FEITO (2026-12-27):** 305 cartões (6 por módulo NORMAL; N1-M05 com 5) + `contextoMercado`
   nos 51 módulos de N1–N5; BOSS intocado. Cartões fiéis aos `conceitos` reais de cada módulo
   (levantados antes da escrita). Árvore inteira: `Arquivos: 61 | Exercícios: 720 | Cartões:
   307 | Erros: 0 | Avisos: 0 — APROVADO` (307 = 305 reais + 2 de `exemplos/`). N5-M01/M02
   têm formatação compacta → inserção via texto (diff só com linhas novas; os outros 49
   arquivos, round-trip JSON idêntico). Ao vivo pós-reinício: `/api/cartoes/hoje` → total 6
   (`N1-M01-C01..C06`, fallback); `/api/modulos/N1-M01` com `contextoMercado`; banco com 305
   cartões e 51 módulos com contexto. Commits `3b43eea` (N1/N2), `1314cf2` (N3), `b5d41e8`
   (N4), `f76b9a4` (N5).
7. ~~Atualizar `PROGRESSO`/`DECISOES`/este arquivo + relatório no formato do AGENTS.md §6.~~
   **FEITO (2026-12-27):** docs neste commit (PROGRESSO itens 7–8 + log da sessão, DECISOES
   passo 7, PLANO itens 6–7, README de cartões/importação); relatório §6 emitido ao Jorge —
   EVOLUCAO-1 encerrada. Próxima: Fase 2 (Mão na massa).
3. Frontend: modo "dia a dia" guiado (revisão de cartões + 3–5 exercícios + 1 desafio),
   recap semanal (mais forte/mais fraco/foco da semana), cartão "contexto de mercado" por módulo,
   medidor de empregabilidade (módulos → habilidades de vaga, % coberto).
4. Conteúdo: cartões de teoria + "contexto de mercado" para os módulos do N1/N2 primeiro
   (base do material da pesquisa da seção 2).
5. MENORs do frontend da auditoria podem ser resolvidos em lote aqui (foco do diálogo da
   TrilhaPage, "Streak"→"Sequência", opções clicáveis durante `verificando`, `aria-live`, etc.).

### Fase 2 — Mão na massa (prioridade declarada do Jorge)

- ~~Retestar **F12/Judge0** com o ambiente atual (Docker Desktop + WSL2; o bloqueio antigo era
  cgroup v1/Windows — o ambiente mudou). R8: execução de código de usuário **somente** via sandbox.~~
  **FEITO (2026-12-27):** Judge0 CE 1.13.1 (imagem oficial) rodando em Docker Desktop/WSL2 com
  cgroup v2 via workaround da issue oficial #567 (isolate sem `--cg`) + 5 GiB de espaço de
  endereçamento (OpenJDK 13 não cabe em menos — medição em DECISOES). Java executa sandboxed:
  submissão de teste → `Accepted`, `stdout "8"` conferido. Stack em
  `C:\Users\JORCARD_DEV\judge0\` (fora do repo — o conf tem senhas, R7); API só via
  `127.0.0.1:2358`. Detalhes + evidências: DECISOES (EVOLUCAO-2, passo 1).
- ~~Se Judge0 não subir: desafios de laboratório com critérios de aceite exatos (entrada/saída)
  para resolver no VS Code + validação assistida; mais LACUNA (complete o código) como complemento.~~
  Não foi necessário — o Judge0 subiu.
- ~~Metas: todo nível ganha ao menos 1 formato de "escreva você" por módulo. Próximo passo:
  tipo `CODIGO` no contrato (docs 03/05 + DECISOES antes de codar) + `ExecutorDeCodigo`.~~
  **FEITO (2026-12-27):** passos 2.1–2.7 — contrato `CODIGO` (doc 03 §5 + doc 05;
  DECISOES 2.1 decisão 9: a meta vale para os módulos de **Java puro**, pois módulo de
  framework/infra não comporta execução de Dockerfile/HTTP/SQL no Judge0); backend
  (`SeparadorDeGabarito` + `ExecutorDeCodigo` + `POST /execucoes`, suíte 164/0); frontend
  Monaco 0.58 local (suíte 129/0); validador com execução real (`javac --release 13`, um
  processo por caso, gabarito do stdout — R15); conteúdo: **27 "escreva você" — 1 por
  módulo de Java puro** (N1-M01..M09, N2-M01..M11, N3-M09, N4-M01..M04, N5-M01/M02).
  Evidência: árvore **748 exercícios APROVADO** + Judge0 real **81/81 casos** + banco
  738/27 CODIGO pós-reimport. O "mais LACUNA" do escopo original era plano de fallback
  (linha acima) — não foi necessário. F12 do roadmap antigo = esta fase (marcada [x]
  no PROGRESSO). Detalhes + evidências: DECISOES (EVOLUCAO-2, passos 1–2.7).

### Fase 3 — Portfólio (capstones)

- N1: app console de tarefas/banco (laços, métodos, strings). N2: sistema de biblioteca com
  POO + collections + exceções + persistência em arquivo. N3: **VagaTrack** — API REST de
  acompanhamento de vagas (Spring Boot + JPA + PostgreSQL + Flyway + testes + Docker + README
  explicando decisões; o próprio backend do JavaQuest serve de modelo de código). N4: a mesma API
  evoluindo (SOLID, padrões, CI com GitHub Actions, cache). N5: versão distribuída/resiliente/observável.
- Perfil: seção "Meus projetos" + checklist na visão do recrutador (roda? tem teste? README explica?).

  **Parcialmente feito (2026-12-31 — EVOLUCAO-3 E3-9):** os 5 mini-projetos **guiados**
  (um por mundo, com os temas acima) estão no ar — o site orienta, rastreia os passos em
  ordem guiada (idempotente, sem XP/streak) e avalia com o checklist do recrutador;
  "Meus projetos" no perfil; destrava por mundo (chefe do anterior concluído). O
  artefato é feito na máquina do aluno (orientação pura, sem gabarito). Evidência:
  harness isolado `VERIFICACAO E3-9: APROVADO` + árvore do validador com 5 projetos
  (detalhes: DECISOES E3-9 + PROGRESSO). **Falta:** os capstones completos (com
  avaliação do artefato do aluno), quando o Jorge chegar lá.

### Fase 4 — Visual e lúdico

- Diagramas SVG por conceito-chave: caixa etiquetada (variável), stack × heap, referência vs valor,
  barramento do HashMap, N+1 com queries repetidas, JVM, fluxo Kafka.
- Guia de analogias para o conteúdo (extensão do tom do doc 03 §9): "variável é caixa etiquetada",
  "GC é o zelador", "interface é Tomada".
- Piloto de ilustrações geradas por IA (2–3 conceitos) pendente de aceite do Jorge.

### Fase 5 — Compartilhar (só quando amadurecer)

- Autenticação + multiusuário + rate limit (doc 06 §6). Deploy já pesquisado: Cloudflare Pages +
  Railway Free + Supabase Free (não publicado — gated nesta fase). Licença do conteúdo.

## 4. Estado do ambiente (2026-12-27)

- Repo: `C:\Users\JORCARD_DEV\javaquest` (branch `main`). Identidade git local configurada como
  `Jorge Cardoso <drumjorge@gmail.com>` (mesma do histórico).
- Stack: Docker Desktop (engine 29.x) + container `javaquest-pg` (postgres:17,
  `--restart unless-stopped`); backend Spring Boot na porta **8080**; frontend Vite na **5173**;
  atalho de desktop `JavaQuest.lnk` → `C:\Users\JORCARD_DEV\iniciar-javaquest.ps1` (idempotente:
  Docker → container → backend → frontend → abre navegador).
- Banco: credenciais no `.env` da raiz do repo — **nunca imprimir** (R7). Schema `javaquest`
  (Flyway V1–V3 + `ConteudoImportador` na subida: 711 exercícios reais; `APP_CONTEUDO_INCLUIR_EXEMPLOS=true`
  somaria 9 exemplos → 720). **O progresso do Jorge foi zerado em 2026-12-27** pelo reset de schema
  da rotina de testes (procedimento documentado do README) — XP 0 de novo.
- Rotina de testes de backend (README §testes): parar backend →
  `docker exec javaquest-pg psql -U postgres -c "DROP SCHEMA IF EXISTS javaquest CASCADE;" -c "CREATE SCHEMA javaquest;"` →
  `cd backend; .\mvnw.cmd test` (~1 min) → resetar de novo → subir a stack (`iniciar-javaquest.ps1`).
- Validador: `python ferramentas/validar_conteudo.py conteudo/` leva ~6 min (compila e roda o Java
  de cada exercício; 720 exercícios). Saída esperada: APROVADO.
- Máquina: ~32 GB RAM mas processos pesados frequentes — **evitar subagentes paralelos** (um morreu
  por RAM nesta auditoria); rodar Maven/validador sequencialmente.
- Armadilha: exemplos do README usam a porta 8081 em alguns trechos; a stack local roda em 8080.

## 5. Registro de decisões

Tudo em `docs/DECISOES.md` (entradas de 2026-12-27: fixtures de teste, hash do validador,
constante Spring 7, prefixo de commit, bônus BOSS pendente de confirmação).
