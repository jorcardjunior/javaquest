# VISÃO GERAL — JavaQuest

> Radiografia completa do projeto: o que é, como é feito, como rodar e onde
> está cada coisa. Este documento é a porta de entrada de quem chega (pessoa
> ou IA). Regras absolutas: `AGENTS.md`. Histórico de trabalho:
> `docs/PROGRESSO.md` + `docs/DECISOES.md`. Plano seguinte:
> `docs/PLANO-EVOLUCAO.md` / `docs/PLANO-EVOLUCAO-3.md`.

## 1. O que é

**JavaQuest** é um site gamificado, em **português do Brasil**, para treinar
**lógica de programação e Java** do iniciante ao sênior. Feito para o Jorge
(estudante de Java, quer virar dev backend), que estuda no site todos os dias.

O jogo: uma **trilha** com **5 níveis** (N1 Fundamentos de Lógica, N2 Core
Java, N3 Backend Júnior, N4 Pleno, N5 Sênior), dividida em **módulos** que só
**desbloqueiam** quando o aluno atinge o desempenho mínimo. Errar gera
**revisão espaçada** (o site re-apresenta o erro nos dias certos), acerto dá
**XP**, estudar todo dia mantém a **sequência (streak)**, e há **conquistas**,
**chefes (boss)** no fim de cada nível, **mini-projetos guiados** por mundo,
**desafio do dia** (problema de síntese) e **cartões de teoria** (dose diária
com autoavaliação). O aluno nunca vê o gabarito antes de responder.

## 2. Stack (fixa — trocar algo exige registro em DECISOES)

| Parte | Tecnologia |
|---|---|
| Backend | Java 21, Spring Boot 4.2.x (Maven), Spring Web, Spring Data JPA, Validation |
| Banco | PostgreSQL em Docker (`javaquest-pg`, porta 5432), **schema `javaquest`** |
| Migrações | Flyway (V1–V9, ver §4); `ddl-auto=validate` |
| Execução de código | Judge0 CE 1.13.1 em Docker (sandbox — R8), API só via `127.0.0.1:2358` |
| Frontend | React + TypeScript + Vite + Tailwind CSS + React Router + TanStack Query |
| Editor de código | Monaco (exercícios CODIGO) |
| Testes | Backend: JUnit 5 + Mockito (+`@WebMvcTest`); Frontend: Vitest + Testing Library |
| Conteúdo | JSON em `conteudo/`, validados por `ferramentas/validar_conteudo.py` (R15) e importados ao banco |

## 3. Estrutura do repositório

```
javaquest/
├─ AGENTS.md                  ← regras absolutas (R1–R15) e ritual de sessão
├─ 00-LEIA-PRIMEIRO.md        ← leitura inicial
├─ README.md                  ← como rodar (Windows e Linux/macOS)
├─ docs/                      ← 02..07 (roadmap, currículo, design, dados/API,
│                                qualidade, gerador), PROGRESSO, DECISOES,
│                                BLOQUEIOS, planos de evolução, auditorias/,
│                                evidencias/, sql/, plano-modulos/
├─ backend/                   ← Spring Boot (Maven; mvnw.cmd no Windows)
├─ frontend/                  ← Vite + React + TypeScript
├─ conteudo/                  ← n1/ n2/ n3/ n4/ n5/ + exemplos/ + projetos/
├─ ferramentas/               ← validar_conteudo.py (validador de conteúdo)
├─ backups/                   ← cópias de segurança
└─ .env / .env.example        ← segredos fora do Git (R7)
```

## 4. Backend (Spring Boot)

Camadas estritas `Controller → Service → Repository` (R11): Controller só
mapeia HTTP; regra de negócio vive no Service; DTOs na API (nunca entidade
JPA); injeção por construtor; **sem Lombok**; erros em `ProblemDetail`;
logger SLF4J; status HTTP corretos (422 corpo inválido, 404 não existe,
409 conflito/regra de jogo, 429 rate limit).

**API (11 controllers em `web/`)** — detalhe completo em `docs/05-DADOS-E-API.md`
e `docs/roteiro-api.http`:

- `TrilhaController` — a trilha (módulos, desbloqueio, progresso).
- `ModuloController` — detalhe do módulo + próximo exercício.
- `ExercicioController` — buscar exercício (sem gabarito antes de responder).
- `PerfilController` — XP, streak, conquistas, perfil do aluno.
- `RevisaoController` — fila de revisão espaçada (erros antigos voltam).
- `CartaoController` — cartões de teoria: dose diária + autoavaliação.
- `DesafioDoDiaController` — problema de síntese do dia + sequência.
- `RecapController` — resumo semanal (últimos 7 dias vs. os 7 anteriores).
- `ProjetoController` — mini-projetos guiados por mundo.
- `TutorController` — aba Tutor (ligar a própria IA) + **Jorcard-AI**
  (`/api/tutor/perguntar`, ver §9).
- `SaudeController` — `/api/saude` (status da aplicação e do banco).

**Serviços principais (`servico/`)**: `TrilhaService`, `ModuloService`
(via TrilhaService), `ExercicioService`, `RespostaService` (corrige, dá XP,
alimenta revisão), `RevisaoService`, `ConquistaService`, `PerfilService`,
`ProjetoService`, `DesafioDoDiaService`, `RecapService`, `CartaoService`,
`SaudeService`, `ConteudoImportador` (JSON → banco), `ExecutorDeCodigo`
(Judge0), `TutorService` + `ConfiguracaoIaService` + `ClienteTutorDeIA`
(Jorcard-AI), `LimitadorDeChamadas` (rate limit), `UsuarioAtual`/`UsuarioFixo`
(aluno atual — hoje usuário fixo, login futuro), `SeparadorDeGabarito`
(gabarito nunca cruza para o frontend antes da resposta — R9).

**Banco**: migrações Flyway `V1` (esquema inicial) a `V9` (`config_ia` — a IA
própria de cada aluno; a chave é write-only). Schema sempre `javaquest`.

## 5. Frontend (React + Vite)

Páginas (`src/paginas/`): `TrilhaPage` (`/`), `HojePage` (`/hoje` — resumo do
dia), `RevisaoPage` (`/revisao`), `ProjetosPage` + `ProjetoDetalhePage`
(`/projetos`, `/projetos/:codigo`), `TutorPage` (`/tutor` — ligar a própria
IA), `PerfilPage` (`/perfil`), `ExercicioPage` (`/modulos/:codigo` — monta os
9 tipos de exercício) e página 404. O `Layout` traz navegação + o botão
flutuante do Jorcard-AI. Componentes de exercício em
`src/componentes/exercicio/` (um por tipo). Testes com Vitest + Testing
Library (`npm test`); design system em Tailwind; fontes Inter (interface) e
JetBrains Mono (código).

**Tipos de exercício (enum `TipoExercicio`, 9)**: `MULTIPLA_ESCOLHA`,
`VERDADEIRO_FALSO`, `SAIDA_DO_CODIGO`, `LACUNA`, `ACHE_O_BUG`,
`ORDENAR_LINHAS`, `CODIGO` (escreva você, executado no Judge0 via Monaco),
`DIAGNOSTICO` (pilha de execução real → causa do erro) e `CORRIJA`
(consertar código com defeito cujos testes falham).

## 6. Conteúdo (exercícios)

- `conteudo/n1/` … `n5/`: **749 exercícios no banco** — N1: 169, N2: 193,
  N3: 131, N4: 134, N5: 122 (incluindo os BOSS de cada nível). A árvore
  validada soma 759 (os 10 de `conteudo/exemplos/` não são importados).
- `conteudo/projetos/`: **5 mini-projetos guiados** (um por mundo, E3-9).
- **Validador (R15)**: `python3 ferramentas/validar_conteudo.py conteudo/`
  compila e roda o Java de verdade — ninguém escreve "saída esperada" de
  cabeça. Todos os níveis: APROVADO.
- Importador: `ConteudoImportador` (backend) lê os JSON e popula o banco.

## 7. Gamificação e fluxo de jogo

Resposta → `RespostaService` corrige contra o gabarito (que nunca foi
enviado) → XP + streak + conquistas; erro → entra na fila de **revisão
espaçada** (voltará nos dias certos, com o mesmo conceito em exercícios
novos quando possível); módulo só desbloqueia com desempenho mínimo; boss no
fim do nível (sem tutor); desafio do dia e cartões de teoria dão dose diária;
recap semanal mostra a evolução. Tom do produto: erro é **informação**, não
fracasso ("Quase! O laço parou antes do 3.").

## 8. Segurança e regras que moldam o código

- **R7**: segredos fora do Git (`.env` no `.gitignore`); a chave da IA do
  aluno é **write-only** (nunca selecionada em claro — nem em log).
- **R8**: nada de executar código do aluno no servidor, exceto via Judge0
  (sandbox).
- **R9**: gabarito (resposta correta, código corrigido, casos ocultos) nunca
  vai ao frontend/IA antes da resposta.
- **R10**: UI, docs e comentários em PT-BR; identificadores de domínio em
  português **sem acento** (`Exercicio`, `Modulo`, `Tentativa`).
- Privacidade do chat: o teor das perguntas nunca vai para log.

## 9. Jorcard-AI (tutor de IA)

- **Botão flutuante** em qualquer página (some em `/tutor` e na `/revisao`,
  onde a própria página monta o botão com contexto). O clique abre um
  **painel de chat**; a conversa vive no `ChatTutorProvider` (nível de App)
  e **continua entre telas** (os últimos 4 pares vão no pedido; recarregou a
  página, recomeça).
- **Consciência de tela**: o provider rastreia a rota (`derivarTela`) e manda
  `tela` (+ `codigoModulo` da URL) em todo pedido — as páginas se ligam à IA
  assim que abertas. Com `codigoExercicio` (botão da página do módulo/revisão)
  o prompt leva enunciado + conceitos + lição do módulo; o gabarito nunca
  entra (R9).
- **Pedagogia** (combinada com o Jorge): sempre tentar ajudar; **nunca dar a
  resposta de bandeja** — explicar, perguntar ao aluno, deixar ele chegar ao
  resultado; exemplos diferentes variando cenários + **cenários do dia a
  dia** (delivery, pedágio, playlist…); meios lúdicos (analogias, "e se…?").
- **Endpoint**: `POST /api/tutor/perguntar` — `mensagem` (≤500),
  `codigoExercicio?`, `tela?` (≤50), `codigoModulo?` (≤16; 404 se não
  existir), `historico?` (≤4 pares). Rate limit 10/min (429).
- **Honestidade**: sem IA ligada → orienta ("Sem IA ligada…"); IA ligada que
  falha → explica em vez de dizer "sem IA" (dica: a URL precisa de `/v1`);
  guardas anti-spoiler bloquearam → diz que bloqueou; fora de exercício, se
  o aluno pergunta qual desafio está fazendo → diz que não vê e orienta
  abrir o chat de dentro dele.
- **Minha IA** (aba `/tutor`): cada pessoa liga a própria IA
  (OpenAI-compatível; URL/chave/modelo; chave write-only) com prioridade
  sobre o `.env` do site. A URL base é completada com `/v1` quando falta o
  caminho (convenção dos servidores locais, ex.: Basalt).
- Chefes (boss) não têm tutor (contrato permanente).

## 10. Como rodar (resumo — comandos completos no README)

Pré-requisitos: Docker Desktop (containers `javaquest-pg` e Judge0), Java
21, Node.

```
# banco (docker) + judge0 já sobem sozinhos com o Docker Desktop
cd backend;  .\mvnw.cmd spring-boot:run        # API em http://localhost:8080
cd frontend; npm install; npm run dev          # site em http://localhost:5173
```

Testes (isolados, create → run → drop):

```
# backend (suite 290/0)
docker exec javaquest-pg psql -U postgres -c "CREATE DATABASE javaquest_test;"
cd backend; $env:DB_URL='jdbc:postgresql://localhost:5432/javaquest_test'; .\mvnw.cmd test
docker exec javaquest-pg psql -U postgres -c "DROP DATABASE javaquest_test;"
# frontend (33 arquivos / 204 testes)
cd frontend; npm test
# conteúdo (R15)
python3 ferramentas/validar_conteudo.py conteudo/
```

## 11. Estado atual

- Fases **F0–F13 concluídas** + **EVOLUCAO-1/2/3** entregues (Judge0 +
  Monaco + exercícios "escreva você", DIAGNOSTICO/CORRIJA, desafios do dia,
  mini-projetos, revisão espaçada, cartões, recap…). Ver `PROGRESSO.md` (log
  de sessões) e `DECISOES.md` (porquês).
- Suítes verdes: backend **290/0**, frontend **33 arquivos/204 testes**,
  validador de conteúdo **APROVADO** em todos os níveis.
- O site está **em uso diário** (Jorge estuda no site; a IA dele ligada ao
  Basalt local respondendo).
- Próxima fila: `PLANO-EVOLUCAO` (capstones da Fase 3 + Fases 4/5).

## 12. Ritual de trabalho (para qualquer IA que continuar)

1. Ler `AGENTS.md` + `PROGRESSO.md` + `DECISOES.md` + `BLOQUEIOS.md`.
2. Plano antes de código; **commit por passo** (mensagem ASCII, prefixo da
   frente, ex.: `jorcard-ai:`).
3. Testes da área tocada + evidência real no relatório (R4 — nada de
   "funciona" sem rodar).
4. Mudança de **contrato** (endpoint, banco, formato de exercício) só com OK
   explícito do Jorge; registrar em `BLOQUEIOS.md` se travar (R13).
5. Atualizar `PROGRESSO.md` + `DECISOES.md` + README e emitir o relatório
   §6 ao fim.