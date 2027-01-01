# JavaQuest

**Plataforma gamificada em RPG para aprender lógica de programação e Java em
português do Brasil** — do iniciante ao sênior: trilha de 5 níveis onde cada
módulo só destrava com desempenho mínimo, revisão espaçada que traz os erros
de volta no dia certo, chefes de mundo, mini-projetos guiados, desafio do
dia e um **tutor de IA que sabe em qual tela você está e nunca entrega a
resposta de bandeja**.

Construído e usado todos os dias por quem estuda nele (estudante de Java
rumo a vaga de backend): não é clone nem lista de tarefas — é produto
completo com **749 exercícios validados por máquina** (o validador compila e
roda Java de verdade).

| Trilha e progresso | Exercício "escreva o código" (Monaco + sandbox) |
|---|---|
| <img src="docs/img/01-trilha.png" alt="Trilha com 5 mundos, progresso e chefe do mundo" width="560"> | <img src="docs/img/02-exercicio-codigo.png" alt="Exercício CODIGO com editor Monaco e casos de teste" width="560"> |
| **Trilha**: mundos, módulos que destravam por desempenho, chefe no fim | **Sandbox**: a saída esperada só aparece depois de executar |

| Tutor de IA dentro do exercício | Revisão espaçada + caderno de erros |
|---|---|
| <img src="docs/img/03-chat-jorcard-ai.png" alt="Chat Jorcard-AI respondendo com cenário do dia a dia e pergunta ao aluno" width="560"> | <img src="docs/img/04-revisao.png" alt="Revisão de hoje e caderno de erros com caixas de repetição" width="560"> |
| **Jorcard-AI**: cenário do dia a dia + pergunta ao aluno, sem gabarito | **Revisão**: erros voltam em caixas espaçadas, por conceito |

<img src="docs/img/05-perfil.png" alt="Perfil com XP, sequência, aproveitamento e medidor de empregabilidade" width="560">

**Perfil**: XP, sequência diária, aproveitamento e um *medidor de
empregabilidade* — quanto a trilha já cobra do que vaga júnior de Java pede.

## O que torna este projeto diferente

- **Engenharia de backend de verdade**: Spring Boot 4.2 com camadas estritas
  (Controller → Service → Repository), DTOs, `ProblemDetail`, migrações
  Flyway (V1–V9), injeção por construtor, **sem Lombok** (escolha
  pedagógica registrada).
- **Execução de código em sandbox**: o tipo "escreva você" roda no
  **Judge0** (Docker) — nada de `Runtime.exec` no servidor.
- **Tutor de IA com guardas**: chat flutuante com **consciência de tela**
  (o provider manda tela + módulo da URL em todo pedido), guarda
  anti-spoiler (o gabarito nunca entra no contexto), rate limit, fallback
  honesto (sem IA ligada orienta; ligada e falhando explica; bloqueado pela
  guarda diz que bloqueou) e **IA própria por aluno** (compatível com
  OpenAI; chave write-only).
- **Pedagogia combinada com o aluno**: sempre ajudar, nunca dar de bandeja —
  explicar, perguntar ao aluno, exemplos variados + cenários do dia a dia,
  meios lúdicos.
- **Conteúdo verificado por máquina**: validador que compila e roda Java de
  verdade e reprova exercício com saída esperada errada — **749 exercícios,
  APROVADO nos 5 níveis**.
- **Testes como cultura**: **290 testes de backend** (banco de teste isolado
  create → run → drop) + **204 de frontend** (Vitest + Testing Library).
- **Processo rastreável**: cada passo tem plano, commit, evidência real e
  registro de decisão (`docs/PROGRESSO.md`, `docs/DECISOES.md`).

## Stack

Java 21 · Spring Boot 4.2 (Maven) · PostgreSQL em Docker + Flyway · Judge0
(sandbox) · React + TypeScript + Vite + Tailwind CSS + React Router +
TanStack Query · Monaco · Vitest + Testing Library.

Radiografia completa do projeto (arquitetura, API, conteúdo, segurança,
estado atual): [`docs/VISAO-GERAL.md`](docs/VISAO-GERAL.md). Regras do
repositório: [`AGENTS.md`](AGENTS.md). Roadmap:
[`docs/02-ROADMAP-FASES.md`](docs/02-ROADMAP-FASES.md).

## Pré-requisitos

| Ferramenta | Versão |
|---|---|
| JDK | 21 ou mais novo |
| Node.js | LTS (testado com 24.x) |
| Python | 3.9 ou mais novo (para o validador de conteúdo) |
| Git | qualquer versão recente |
| Banco | PostgreSQL (Supabase Session pooler, porta 5432) |
| Docker | opcional (Fase 12 e banco local de desenvolvimento) |

## Configurar o `.env`

Na **raiz** do repositório, crie o arquivo `.env` (ele está no `.gitignore` e nunca deve ser
versionado nem enviado em chat).

**Banco local com Docker** (recomendado para desenvolver na sua máquina): primeiro crie o
container — se ainda não existir:

```powershell
docker run --name javaquest-pg -e POSTGRES_PASSWORD=postgres -e POSTGRES_DB=postgres -p 5432:5432 -d postgres:17
```

Linux/macOS: mesmo comando. Se o container já existir (está parado), é só
`docker start javaquest-pg`.

Depois, no `.env`, use:

```
DB_URL=jdbc:postgresql://localhost:5432/postgres
DB_USER=postgres
DB_PASSWORD=postgres
```

**Supabase (produção)**, em vez disso:

```
DB_URL=jdbc:postgresql://<HOST_DO_SESSION_POOLER>:5432/postgres?sslmode=require
DB_USER=postgres.<REFERENCIA_DO_PROJETO>
DB_PASSWORD=<senha>
```

Os nomes das variáveis estão em `.env.example`. O backend lê esse arquivo automaticamente
(`spring.config.import=optional:file:../.env[.properties]`).

## Rodar o backend (Windows PowerShell)

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

Linux/macOS:

```bash
cd backend && ./mvnw spring-boot:run
```

Testes:

```powershell
cd backend
.\mvnw.cmd test
```

Verificar:

```powershell
curl http://localhost:8080/api/saude
```

Resposta esperada: `{"status":"ok","banco":"ok"}`.

> **Porta 8080 ocupada na sua máquina?** A porta é configurável sem mudar contrato:
> `SERVER_PORT=8081 .\mvnw.cmd spring-boot:run` (PowerShell: `$env:SERVER_PORT="8081"; .\mvnw.cmd spring-boot:run`).
> Nesse caso o proxy do Vite precisa apontar para a mesma porta:
> `$env:VITE_API_TARGET="http://localhost:8081"` antes de `npm run dev`.

## Rodar o frontend (Windows PowerShell)

```powershell
cd frontend
npm install
npm run dev
```

Linux/macOS:

```bash
cd frontend && npm install && npm run dev
```

Abra <http://localhost:5173>. O Vite faz proxy de `/api` para `http://localhost:8080`
(alterável pela variável `VITE_API_TARGET`).

Build:

```powershell
cd frontend
npm run build
```

Testes e lint:

```powershell
cd frontend
npm test
npm run lint
```

Linux/macOS: `cd frontend && npm test && npm run lint`.

### Conferir a trilha no navegador (Fase 4)

Com o backend e o frontend rodando (ver acima), em outro terminal:

```powershell
python ferramentas/verificar_trilha.py
```

Linux/macOS: `python3 ferramentas/verificar_trilha.py`.

Saída esperada: `RESULTADO: APROVADO (0 falhas)` — checa rolagem horizontal em 360 px e 1280 px,
erros de console, dados reais da API, navegação por teclado em todos os nós, anel de foco e os
contrastes do doc 04. As capturas ficam em `docs/evidencias/`.
Requer `pip install playwright` e `playwright install chromium`.

### Conferir uma sessão de exercício no navegador (Fase 5)

Com o backend e o frontend rodando (ver acima), em outro terminal:

```powershell
python ferramentas/verificar_sessao.py
```

Linux/macOS: `python3 ferramentas/verificar_sessao.py`.

Saída esperada: `RESULTADO: APROVADO (0 falhas)` — joga uma sessão inteira **só com o teclado**
(dica com `D`, atalhos `1–4`/`V`/`F`, confiança com `N`/`M`/`S`, `Enter` para verificar e
continuar), confere o resumo, o XP
subindo no `GET /api/perfil`, a tela de exercício sem navegação e erros de console. Precisa de um
banco com exercícios ainda sem resposta (ou com módulos desbloqueados). As capturas ficam em
`docs/evidencias/`.

### Conferir o editor de código de ponta a ponta (EVOLUCAO-3 — E3-1)

O E2E do Monaco **não usa o banco real do Jorge**. Um comando sobe um ambiente de
teste isolado e o desmonta ao final:

```powershell
powershell -ExecutionPolicy Bypass -File ferramentas/e2e_codigo.ps1
```

O que ele faz: recria o banco `javaquest_test` no container `javaquest-pg`, sobe o
backend na porta **8081** com `DB_URL` apontando para o banco de teste (Flyway +
importação do conteúdo), semeia 15 acertos de N1-M01-001–015 para o seletor servir o
único CODIGO restante — N1-M01-016 —, sobe o frontend na porta **5174** com
`VITE_API_TARGET` para o backend de teste, roda `ferramentas/verificar_codigo.py`
(Playwright) e por fim derruba o banco de teste e os processos de teste. Saída
esperada: `RESULTADO: APROVADO (0 falhas)` + `HARNESS: APROVADO` — Monaco monta,
colar a solução de referência habilita o **Executar**, o Judge0 passa **2 de 2 casos
visíveis**, a **previsão POE** do caso 1 (feita antes do Executar) é conferida pelo
veredito depois, a **confiança** ("Sei") portoa o **Verificar**, o feedback traz a
**linha de calibração**, o XP sobe e não há erro de
console. As capturas ficam em `docs/evidencias/`. O banco real (schema `javaquest`
dentro do banco `postgres`) e os serviços ao vivo (8080/5173) nunca são tocados.
Para manter o ambiente de pé depurando, acrescente `-Manter`. O harness é
PowerShell (Windows); em Linux/macOS reproduza os passos à mão ou via WSL.

### Conferir a gamificação (Fase 6)

Testes (banco limpo para o backend — ver "Rodar o backend" acima para a rotina de reset).
Os testes de integração do backend rodam com um conteúdo fixo próprio
(`backend/src/test/resources/conteudo-fixture/`: os 9 exemplos + o catálogo completo),
independente do conteúdo real de `conteudo/` — justificativa em `docs/DECISOES.md`:

```powershell
cd backend; .\mvnw.cmd test
```

Saída esperada: `Tests run: 290, Failures: 0` e `BUILD SUCCESS`.

```powershell
cd frontend; npm run lint; if ($?) { npm test }
```

Saída esperada: lint sem achados; `Test Files 33 passed (33)` e `Tests 204 passed (204)`.

Conferir a revisão do dia (precisa de um item vencido no banco; o erro mais simples é errar um
exercício pela API e envelhecer o item):

```powershell
# 1) erra N1-M01-001 (alternativa A; a correta é B) — cria revisao_item caixa 1
$corpo = '{"resposta":{"id":"A"},"dicasUsadas":0,"tempoMs":4200}'
Invoke-RestMethod -Uri "http://localhost:8080/api/exercicios/N1-M01-001/respostas" -Method Post -ContentType "application/json" -Body $corpo | Select-Object correto, entrouNaRevisao
# 2) envelhece o item (simula o passar do tempo; caixa 1 vence em 1 dia, doc 03 §6.8)
docker exec javaquest-pg psql -U postgres -d postgres -c "update javaquest.revisao_item set proxima_revisao = current_date - 1;"
# 3) itens vencidos no banco e na API
docker exec javaquest-pg psql -U postgres -d postgres -c "select exercicio_codigo, caixa, proxima_revisao from javaquest.revisao_item where proxima_revisao <= current_date;"
Invoke-RestMethod -Uri "http://localhost:8080/api/revisao/hoje" | ConvertTo-Json -Depth 5
Invoke-RestMethod -Uri "http://localhost:8080/api/revisao/caderno" | ConvertTo-Json -Depth 5
```

Resultado esperado: `correto: False`, `entrouNaRevisao: True`; a seleção devolve 1 linha com a data
de ontem; `/api/revisao/hoje` com `total: 1` e o exercício; `/api/revisao/caderno` com `caixa: 1`.

Conferir as telas no navegador (backend e frontend rodando): `/revisao` (Revisão de hoje + Caderno
de erros com filtros), `/perfil` (XP, sequência, meta diária, conquistas e "Meus projetos"),
`/projetos` (mini-projetos guiados por mundo — E3-9), `/tutor` (status do tutor + "Minha IA") e
`/modulos/N1-M01?fase=BOSS` (cartão de entrada do chefe; com conteúdo de exemplo os chefes não
existem — a tela de bloqueio/entrada é o esperado).

Animações com `prefers-reduced-motion` (o confete é desligado):

```powershell
cd frontend; npx vitest run src/componentes/Celebracao.test.tsx --reporter=verbose
```

Saída esperada: 3 testes verdes, incluindo `desliga o confete com prefers-reduced-motion`.

## Conteúdo (exercícios)

Validar os JSONs (compila e executa o Java dos exercícios):

```powershell
python ferramentas/validar_conteudo.py conteudo/
```

Linux/macOS: `python3 ferramentas/validar_conteudo.py conteudo/`.

Saída esperada: `RESULTADO: APROVADO` com o resumo `Arquivos: 66 | Exercícios: 759 |
Cartões: 307 | Projetos: 5 | Erros: 0 | Avisos: 0` (759 = 749 de n1–n5 + 10 de
`exemplos/`; 307 = 305 de n1–n5 + 2 de `exemplos/`; os 5 projetos são
`conteudo/projetos/PRJ-N*.json` — esquema puro, sem execução de Java, E3-9).

### Importar o conteúdo para o banco

Na subida, o backend lê `conteudo/catalogo.json` e todos os JSONs de exercícios e faz upsert
por código (rodar de novo não duplica nada). Os JSONs de módulo também podem trazer
`contextoMercado` (contexto de mercado) e `cartoes` (cartões de teoria, doc 03 §9) — entram
juntos na importação. Por padrão os exemplos ficam de fora
(`app.conteudo.incluir-exemplos=false`); para importá-los:

```powershell
cd backend
$env:APP_CONTEUDO_INCLUIR_EXEMPLOS="true"; .\mvnw.cmd spring-boot:run
```

Linux/macOS: `APP_CONTEUDO_INCLUIR_EXEMPLOS=true ./mvnw spring-boot:run`.

Conferir no banco (com o container `javaquest-pg` rodando):

```powershell
docker exec javaquest-pg psql -U postgres -d postgres -c "select count(*) from javaquest.exercicio;"
```

Resultado esperado: `749` (todo o conteúdo real de `conteudo/n1/` a `conteudo/n5/`). Com
`APP_CONTEUDO_INCLUIR_EXEMPLOS=true`, `759` (749 + os 10 de `conteudo/exemplos/`). Repetir o
comando depois de subir o app de novo: o número não muda (upsert por código).

Os cartões se conferem do mesmo jeito:

```powershell
docker exec javaquest-pg psql -U postgres -d postgres -c "select count(*) from javaquest.cartao;"
```

Resultado esperado: `305` (cartões de teoria dos 51 módulos NORMAL; N1-M05 tem 5, os demais
6; os BOSS não têm).

### Judge0 — execução de código (Fase 2 em diante)

O Judge0 CE 1.13.1 roda **fora deste repositório**, em
`C:\Users\JORCARD_DEV\judge0\judge0-v1.13.1\` (o `judge0.conf` contém senhas — R7 — por isso
não é versionado). A stack tem `restart: always` e sobe junto com o Docker Desktop; para
subir/reiniciar na mão:

```powershell
cd C:\Users\JORCARD_DEV\judge0\judge0-v1.13.1
docker compose up -d
```

A primeira subida do server demora ~3 min (seed das 89 linguagens); as seguintes, menos de
1 min. Conferir no ar — sempre usando `127.0.0.1` (`localhost` resolve IPv6 e a porta é
mapeada só em IPv4):

```powershell
curl.exe http://127.0.0.1:2358/system_info
```

JSON com informações da máquina = API no ar. Linux/macOS: mesmos comandos (ajuste o caminho
da pasta). Setup completo (workaround cgroup v2, limites de memória, evidências): entrada
EVOLUCAO-2 passo 1 em `docs/DECISOES.md`.

No site, os exercícios do tipo **CODIGO** ("escreva você" — 32 na trilha: 27 com esqueleto +
5 problemas reais sem esqueleto do E3-4) abrem um editor Monaco e rodam o código do aluno
nesse sandbox via `POST /api/exercicios/{codigo}/execucoes` (backend → `127.0.0.1:2358`,
config `app.judge0`). Se o Judge0 estiver fora do ar, a API responde `503` com código
`judge0_indisponivel` — ligue o compose acima e tente de novo. A correção (gabarito com
casos ocultos) só depois de enviar a resposta, via `POST /api/exercicios/{codigo}/respostas`.
Desde o E3-4 os problemas reais abrem o editor **vazio** (fading: o apoio diminui com a
dificuldade) e, quando o exercício traz `etapas`, um painel **"Planeje o algoritmo"**
(etapas reordenáveis, sem correção) aparece acima do editor.

Desde o **E3-5** a trilha tem dois tipos a mais de depuração com erro real (6 exercícios):
**DIAGNOSTICO** ("Diagnóstico do erro" — lê uma pilha de execução de verdade e escolhe a
causa) e **CORRIJA** ("Corrija o código" — o editor abre preenchido com um código com
defeito cujos testes visíveis falham; consertar e Executar até passar). O CORRIJA roda no
mesmo sandbox via os mesmos endpoints do CODIGO.

Desde o **E3-6** os 6 exercícios de rastreio de N1-M05 trazem `rastreio`: um stepper
("Rastreie o programa") que destaca no código a linha executada em cada passo, mostra a
tabela de variáveis com seus valores e a saída até agora — apoio de aprendizado **sem
correção** (a revisão usa o mesmo componente). O campo é opcional: qualquer
`SAIDA_DO_CODIGO` futuro pode trazê-lo.

Desde o **E3-7** a página de hoje (`/hoje`) traz a seção **"Desafio do dia"**: um problema
de síntese diário — exercício ativo não boss dos módulos disponíveis, d5 primeiro com
fallback d4→d1 e escolha determinística pela data (mesmo dia, mesmo problema). Acertar
constrói a **sequência de desafios** (dias seguidos com acerto; hoje em andamento não
quebra; teto de 365 dias), que aparece no perfil ("Desafios seguidos"). O desafio é
respondido pelo mesmo endpoint de respostas (XP, sequência de estudo, revisão Leitner e
conquistas valem de graça) e o deep link `GET /api/exercicios/{codigo}` abre o exercício
sem gate de desbloqueio.

Desde o **E3-8** o tutor de IA acompanha o estudo: **"Travei"** (antes de responder)
pede perguntas socráticas sobre o exercício — nunca a resposta — e **"Explique este
erro"** (depois de errar) explica o engano em linguagem simples. O modo **offline
viria primeiro**: banco curado de perguntas por tipo e o `erroComum` do exercício; a IA
de verdade (endpoint compatível com OpenAI — global no `.env` ou **pessoal na aba
Tutor**) entra quando existir — com guarda anti-spoiler de saída, rate limit de 10
perguntas/min e privacidade total (o teor da conversa nunca vai para log). Chefes
(boss) não têm tutor. Desde a **aba Tutor** (`/tutor`, pedido do Jorge, 2026-12-31)
cada pessoa pode ligar a **própria IA** ("Minha IA": URL/chave/modelo, chave
write-only) com prioridade sobre o `.env` do site. Desde o **Jorcard-AI**
(pedido do Jorge, 2027-01-01) um **botão flutuante** da IA aparece no canto
da tela em qualquer página: o clique abre o **chat** — e a IA **sabe em que
tela você está** (o provider manda a tela e o módulo da URL em todo pedido):
na página do módulo e na Revisão ela responde com a lição do módulo
(descrição + contexto de mercado) e o código do exercício; fora delas, a
pergunta é geral e ela diz que não vê o desafio (orientando abrir o chat de
dentro dele). Ela segue a pedagogia combinada: sempre ajuda, **não dá a
resposta de bandeja** — explica, pergunta ao aluno, traz exemplos diferentes
e cenários do dia a dia. A conversa guarda **histórico**
(últimos pares vão no pedido, via `POST /api/tutor/perguntar`) e continua
entre telas; sem IA ligada, o chat orienta em vez de fingir resposta — e com
IA ligada que falha, explica em vez de dizer "sem IA". A URL base da IA é
completada com `/v1` quando falta o caminho (convenção OpenAI-compatível).

Desde o **E3-9** cada mundo tem um **mini-projeto guiado** (navegação "Projetos" →
`/projetos`): o artefato é construído na máquina do aluno e o site orienta, rastreia e
avalia — N1 app de tarefas no console, N2 sistema de biblioteca, N3–N5 **VagaTrack**
evoluindo (API REST → produção com SOLID/CI → escala com resiliência e observabilidade).
Cada projeto tem passos em **ordem guiada** (marcar 1, 2, 3…; repetir é idempotente) e,
com todos concluídos, o **checklist do recrutador** ("roda? tem teste? README explica?")
libera o selo `prontoParaPortfolio`. Mundo N destrava quando o chefe do mundo N-1 está
concluído (N1 é sempre livre). Projeto **não dá XP nem streak** — o progresso é a
recompensa. O perfil traz a seção **"Meus projetos"** (só os não bloqueados). Contrato:
`docs/05-DADOS-E-API.md` §4.5 e DECISOES (E3-9).

## Ligando a sua IA ao tutor (chave aberta)

O tutor (E3-8) funciona **sem IA** (perguntas curadas — o site funciona sempre) e
aceita **qualquer provedor compatível com OpenAI** (`chat/completions`). Há dois
caminhos para ligar (prioridade: **aba Tutor** > `.env` > offline):

- **Aba Tutor (`/tutor`, "Minha IA")** — sem mexer em arquivo nem reiniciar: a
  pessoa preenche URL/chave/modelo na própria tela (a chave é write-only — nunca
  volta para a tela nem vai para log; vazia, mantém a atual). É o caminho
  recomendado a partir de 2026-12-31 (pedido do Jorge).
- **`.env` global** — coloque na raiz (gitignored — R7) e reinicie o backend:

| IA | `TUTOR_API_URL` | `TUTOR_API_KEY` | `TUTOR_MODELO` |
|---|---|---|---|
| **Ollama** (local, sem chave) | `http://localhost:11434/v1` | *(deixe vazio)* | ex. `llama3.2` (o que você instalar) |
| **LM Studio** (local, sem chave) | `http://localhost:1234/v1` | *(deixe vazio)* | o modelo carregado no Studio |
| **LiteLLM** (proxy — traduz 100+ provedores) | `http://localhost:4000/v1` | a do seu LiteLLM | a do seu config |
| **OpenAI** | `https://api.openai.com/v1` | a sua chave real | ex. `gpt-4o-mini` |
| **OpenRouter** | `https://openrouter.ai/api/v1` | a sua chave real | ex. `openai/gpt-4o-mini` |

`TUTOR_TIMEOUT_MS` é opcional (padrão 8000 ms). **A chave é opcional (chave aberta —
decisão registrada em `docs/DECISOES.md`, 2026-12-31)**: IA local sem autenticação
(Ollama/LM Studio) funciona com a chave vazia — o header `Authorization` só é mandado
quando existe chave. Qualquer outra IA: se falar o formato OpenAI (vLLM, llama.cpp
server, LocalAI, Jan, Groq, Together…) funciona direto; se só tiver API nativa, coloque
o LiteLLM no meio para traduzir.

As guardas valem para qualquer provedor: no prompt só vai dado público (enunciado,
código/trecho, casos visíveis, conceitos) e a nota/resposta do aluno — gabarito e casos
ocultos nunca vão; resposta da IA com literal de ≥ 3 chars do gabarito é trocada pela
versão offline; qualquer falha cai no modo OFFLINE; rate limit de 10 perguntas/min; o
teor da conversa nunca vai para log. A chave nunca aparece no frontend nem em arquivo
versionado.

## Backup e restauração do banco

O container local `javaquest-pg` guarda o schema `javaquest`. Para exportar tudo em um arquivo:

```powershell
# Windows PowerShell
.\ferramentas\backup.ps1
```

```sh
# Linux/macOS
sh ferramentas/backup.sh
```

O dump binário (`pg_dump -Fc`) fica em `backups/javaquest-<data-hora>.dump` (pasta ignorada
pelo Git). Para restaurar — **atenção:** `--clean` apaga e recria todo o schema `javaquest`:

```powershell
# Windows PowerShell (substitua pelo nome do arquivo gerado)
docker cp "backups\javaquest-20261227-023335.dump" javaquest-pg:/tmp/bkp.dump
docker exec javaquest-pg pg_restore -U postgres -d postgres --clean --if-exists -n javaquest /tmp/bkp.dump
```

```sh
# Linux/macOS
docker cp "backups/javaquest-20261227-023335.dump" javaquest-pg:/tmp/bkp.dump
docker exec javaquest-pg pg_restore -U postgres -d postgres --clean --if-exists -n javaquest /tmp/bkp.dump
```

Se o backend estiver rodando, suba de novo depois do restore (o Flyway confere o esquema na
subida). No Supabase, o mesmo dump restaura com `pg_restore` apontando para o Session pooler
(use o `DB_URL` do `.env`, sem imprimir a senha).

## API (Fase 3 — motor do jogo)

| Método | Rota | O que faz |
|---|---|---|
| GET | `/api/saude` | saúde da API e do banco |
| GET | `/api/trilha` | 5 níveis com os módulos e o status de cada um |
| GET | `/api/modulos/{codigo}` | detalhe do módulo (respondidos, percentual, boss) |
| GET | `/api/modulos/{codigo}/proximo?fase=NORMAL` | próximo exercício (204 se não houver, 409 se bloqueado) |
| GET | `/api/exercicios/{codigo}/dicas/{numero}` | dica 1 a 3 do exercício |
| POST | `/api/exercicios/{codigo}/respostas` | corrige, dá XP e devolve `respostaCorreta`/`explicacao` |
| GET | `/api/revisao/hoje` | até 10 itens vencidos, mais antigos primeiro |
| GET | `/api/revisao/caderno` | todos os itens em revisão (caixa e próxima revisão) |
| GET | `/api/perfil` | XP, nível, sequência, meta diária e conquistas |
| POST | `/api/exercicios/{codigo}/execucoes` | roda o código (tipos CODIGO/CORRIJA) só nos casos visíveis, sem XP; `503 judge0_indisponivel` se o sandbox estiver fora |
| GET | `/api/cartoes/hoje` | até 10 cartões de teoria: vencidos + novos de módulos iniciados |
| POST | `/api/cartoes/{codigo}/resposta` | autoavaliação do cartão (Leitner); conta para a sequência, sem XP |
| GET | `/api/recap/semanal` | resumo dos últimos 7 dias vs os 7 anteriores (por módulo + destaques) |

Roteiro completo (18 requisições) em `docs/roteiro-api.http`: abra o arquivo no VS Code
(extensão REST Client) ou no IntelliJ com o backend em `APP_CONTEUDO_INCLUIR_EXEMPLOS=true`.

Os testes de integração partem de **banco limpo** e compartilham o banco de desenvolvimento
com o app. Depois de usar a API, se `mvnw test` falhar com dados que sobraram, resete:

```powershell
docker exec javaquest-pg psql -U postgres -c "DROP SCHEMA javaquest CASCADE;" -c "CREATE SCHEMA javaquest;"
```

O Flyway recria o esquema na próxima subida (app ou testes).

**Alternativa que preserva o progresso** (auditoria 2026-12-31): o reset acima apaga XP e
tentativas reais do banco de desenvolvimento. Para rodar a suíte sem perder progresso,
aponte os testes para um banco separado — variável de ambiente vence o `.env` importado:

```powershell
docker exec javaquest-pg psql -U postgres -c "CREATE DATABASE javaquest_test;"
$env:DB_URL = "jdbc:postgresql://localhost:5432/javaquest_test"
cd backend; .\mvnw.cmd test   # (pare o backend antes, como na rotina acima)
docker exec javaquest-pg psql -U postgres -c "DROP DATABASE javaquest_test;"
```

O conteúdo fixo (`backend/src/test/resources/conteudo-fixture/`) é importado no banco de
teste; o de desenvolvimento fica intocado. Verificado na auditoria de 2026-12-31: suíte
164/0 com o progresso real (32 tentativas, XP 841) preservado.

