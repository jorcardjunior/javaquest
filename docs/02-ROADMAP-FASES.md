# 02 — ROADMAP POR FASES

Como usar: a IA lê **só a seção da fase atual** (mais os documentos que ela cita). Cada fase termina com
**critérios de aceite verificáveis por comando**. Não passe para a próxima antes de a checklist estar toda `[x]`.

Convenções de comando (Windows PowerShell | Linux/macOS):
- Backend: `cd backend; .\mvnw.cmd test` | `cd backend && ./mvnw test`
- Subir backend: `.\mvnw.cmd spring-boot:run` | `./mvnw spring-boot:run`
- Frontend: `cd frontend; npm install; npm run dev` (porta 5173)
- Validar conteúdo: `python ferramentas/validar_conteudo.py conteudo/` | `python3 ferramentas/validar_conteudo.py conteudo/`

Ordem e dependências:

```
F0 → F1 → F2 ─┬→ F3 → F4 → F5 → F6 → F12(opc) → F13
              └→ F7, F8, F9, F10, F11 (conteúdo; só dependem da F2; podem rodar em paralelo às F3–F6)
```

---

## FASE 0 — Fundação do repositório

**Objetivo:** repositório rodando de ponta a ponta com um "olá": frontend chama o backend, que fala com o banco.

**Leia antes:** `AGENTS.md` (seções 3 e 4), `docs/05-DADOS-E-API.md` (seção "Configuração").

**Passos**
1. Criar a estrutura de pastas da seção 4 do `AGENTS.md`. Inicializar Git (`main`). Criar `.gitignore`
   (inclua `.env`, `target/`, `node_modules/`, `dist/`) e `.env.example` com `DB_URL=`, `DB_USER=`, `DB_PASSWORD=`.
2. Backend: gerar o projeto com o Spring Initializr (start.spring.io; se não houver acesso, montar o `pom.xml` à mão)
   em `backend/`: Maven, Java 21, Spring Boot 4.2.x, grupo `br.com.academiadosdevs`, artefato `javaquest`.
   Dependências: Spring Web, Spring Data JPA, Validation, PostgreSQL Driver, Flyway (starter + `flyway-database-postgresql`).
3. `application.properties` lendo o `.env` da raiz do repositório, no mesmo estilo do projeto StreamVerse do Jorge
   (`spring.config.import=optional:file:../.env[.properties]` — confirme o caminho relativo de onde o app é executado).
4. Endpoint `GET /api/saude` que executa `SELECT 1` no banco e responde `200 {"status":"ok","banco":"ok"}`
   (ou `503` com `ProblemDetail` se o banco falhar). Controller fino + Service + teste `@WebMvcTest`.
5. Frontend: `npm create vite@latest frontend -- --template react-ts`; instalar Tailwind, React Router, TanStack Query.
   Configurar proxy do Vite: `/api` → `http://localhost:8080`. Página inicial com o texto "JavaQuest" e o estado do `/api/saude`.
6. `README.md` na raiz com: pré-requisitos (JDK 21, Node LTS, Python 3.9+), como criar o `.env`, como subir backend e frontend.

**Aceite**
- [ ] `backend: mvnw test` passa.
- [ ] `mvnw spring-boot:run` sobe sem erro e `curl http://localhost:8080/api/saude` devolve `{"status":"ok","banco":"ok"}`.
- [ ] `frontend: npm run build` termina sem erro; `npm run dev` mostra "JavaQuest" e "API: ok".
- [ ] `git status` limpo; `.env` ignorado; `git grep -i password` não mostra valor real.

**Proibido:** criar entidades ou telas além do "olá".

---

## FASE 1 — Banco de dados (Flyway) e entidades

**Objetivo:** esquema `javaquest` criado por migração, entidades mapeadas, `ddl-auto=validate`.

**Leia antes:** `docs/05-DADOS-E-API.md` (seção "Esquema SQL"). Os SQLs prontos estão em `docs/sql/`.

**Passos**
1. Configurar: `spring.flyway.schemas=javaquest`, `spring.flyway.default-schema=javaquest`,
   `spring.jpa.properties.hibernate.default_schema=javaquest`, `spring.jpa.hibernate.ddl-auto=validate`.
2. Copiar **sem alterar** `docs/sql/V1__esquema_inicial.sql`, `V2__usuario_padrao.sql` e `V3__conquistas.sql` para `backend/src/main/resources/db/migration/` (não improvise colunas; se achar erro no SQL, registre em `BLOQUEIOS.md`).
3. Entidades: `Nivel`, `Modulo`, `Exercicio`, `Usuario`, `Tentativa`, `ProgressoModulo`, `RevisaoItem`,
   `Conquista`, `UsuarioConquista` (chave composta onde o SQL define). Colunas `jsonb` mapeadas com
   `@JdbcTypeCode(SqlTypes.JSON)`. Sem Lombok; getters/setters manuais; construtor vazio protegido para o JPA.
4. Repositórios `JpaRepository` (um por entidade). Nenhuma regra de negócio aqui.
5. O `V2` insere o usuário único (`id = 1`) e o `V3` insere as 19 conquistas.

**Aceite**
- [ ] Ao subir o app, o log mostra o Flyway aplicando V1, V2 e V3 e o Hibernate **não** reclama de schema (validate ok).
- [ ] No painel do Supabase, o schema `javaquest` tem as 9 tabelas (liste-as no relatório via `\dt javaquest.*` ou SQL Editor).
- [ ] `mvnw test` passa (incluindo um teste que sobe o contexto Spring).
- [ ] O schema `public` do Supabase **não** foi alterado.

**Proibido:** `ddl-auto=update` ou `create`; tocar no schema `public`.

---

## FASE 2 — Contrato de conteúdo, validador e importador

**Objetivo:** conteúdo em JSON validado por máquina e importado para o banco.

**Leia antes:** `docs/03-CURRICULO-DESAFIOS.md` (seção "Formato do exercício"), `docs/05-DADOS-E-API.md`.

**Passos**
1. Garantir que `ferramentas/validar_conteudo.py` e `conteudo/exemplos/` existem (já vêm no pacote). Rodar o validador e ver `APROVADO`.
2. Conferir `conteudo/catalogo.json` (já vem pronto: 5 níveis, 51 módulos e 5 chefes de nível, iguais às tabelas do doc 03). Se algo divergir, **o doc 03 manda**; corrija o JSON e registre em `DECISOES.md`.
3. Importador no backend: `ConteudoImportador` (executa na subida se `app.conteudo.importar=true`;
   caminho em `app.conteudo.pasta=../conteudo`). Lê `catalogo.json` e `**/*.json` (ignora `exemplos/` se `app.conteudo.incluir-exemplos=false`).
   Faz *upsert* por `codigo`. **Divide cada exercício em `publico` e `gabarito`** conforme a tabela do doc 05.
4. A divisão público/gabarito fica em uma classe pura (`SeparadorDeGabarito`) com testes unitários cobrindo os 6 tipos:
   o `publico` **nunca** pode conter `respostaCorreta`, `explicacao`, `saidaEsperada`, `codigoCorrigido`, `ordemCorreta`, `linhaDoBug`, `dicas`.
5. Importar duas vezes seguidas não duplica nada (teste).

**Aceite**
- [ ] `python ferramentas/validar_conteudo.py conteudo/` → `APROVADO`.
- [ ] Testes do `SeparadorDeGabarito` passam (um teste por tipo + um que varre os campos proibidos).
- [ ] Após subir o app com `app.conteudo.importar=true` e `incluir-exemplos=true`: `SELECT count(*) FROM javaquest.exercicio` = 9; segunda subida continua 9.
- [ ] `SELECT publico::text FROM javaquest.exercicio` não contém nenhuma das palavras proibidas acima.

---

## FASE 3 — Motor do jogo (backend)

**Objetivo:** API completa de trilha, exercício, resposta, XP, streak, revisão e desbloqueio.

**Leia antes:** `docs/03-CURRICULO-DESAFIOS.md` (seção "Regras de jogo"), `docs/05-DADOS-E-API.md` (seções "API" e "Fórmulas").

**Passos**
1. **Regras puras primeiro**, sem Spring, cada uma testada com tabela de casos: `CalculadoraXp`, `NivelDoJogador`,
   `RegrasDeStreak`, `CaixasLeitner`, `SeletorDeProximoExercicio`, `RegrasDeDesbloqueio`, `AvaliadorDeResposta` (um método por tipo).
2. Services que orquestram as regras e os repositórios: `TrilhaService`, `ExercicioService`, `RespostaService`, `RevisaoService`, `PerfilService`, `ConquistaService`.
3. Controllers finos e DTOs `record` exatamente como no doc 05. Erros via `@RestControllerAdvice` com `ProblemDetail`.
4. `UsuarioAtual` (interface) com implementação que devolve o usuário `id = 1`. **Todos** os services dependem da interface, nunca do número.
5. Arquivo `docs/roteiro-api.http` com uma requisição por endpoint e um fluxo completo (responder certo, errado, usar dica, completar módulo).

**Aceite**
- [ ] `mvnw test` passa com testes para **cada regra pura** (mínimo: XP por dificuldade/dica/tentativa/boss/streak; nível do jogador nos limites; streak em hoje/ontem/quebra; Leitner nas 5 caixas; desbloqueio do 1º módulo, módulo seguinte, 1º módulo do nível seguinte).
- [ ] Com os 9 exercícios de exemplo importados, o `roteiro-api.http` roda de ponta a ponta (cole as respostas reais no relatório).
- [ ] `GET /api/modulos/N1-M04/proximo` **não** contém `respostaCorreta` nem `explicacao`.
- [ ] Resposta errada cria item em `revisao_item` (caixa 1, próxima revisão amanhã).

---

## FASE 4 — Frontend: base, design system e trilha

**Objetivo:** tela inicial com a trilha, no visual definido.

**Leia antes:** `docs/04-DESIGN-UX.md` (inteiro).

**Passos**
1. Tokens de design no `tailwind.config` e variáveis CSS (cores, raios, sombras, tipografia) **exatamente** como no doc 04. Fontes via `@fontsource`.
2. Componentes base: `Botao`, `Cartao`, `BarraDeProgresso`, `Chip`, `NoDaTrilha`, `BlocoDeCodigo`, `Esqueleto` (loading), `EstadoVazio`, `EstadoDeErro`.
3. Layout: barra superior (XP, streak), navegação inferior no celular / lateral no desktop.
4. Página `TrilhaPage` consumindo `GET /api/trilha` (TanStack Query): níveis como "mundos", módulos como nós com 4 estados (bloqueado, disponível, em andamento, concluído).
5. Cliente de API tipado (`src/api/`), tratamento de `ProblemDetail`, estados de carregando/erro/vazio.

**Aceite**
- [ ] `npm run build` e `npm test` passam (teste de renderização dos 4 estados do `NoDaTrilha` e de erro da API).
- [ ] Em 360 px e em 1280 px de largura não há rolagem horizontal (mostre captura de tela ou saída de teste).
- [ ] Contraste e foco conforme doc 04 (seção Acessibilidade); navegação por teclado chega em todos os nós.

---

## FASE 5 — Frontend: telas de exercício

**Objetivo:** jogar os 6 tipos de exercício, com dica, verificação e feedback.

**Leia antes:** `docs/04-DESIGN-UX.md` (telas "Exercício" e "Feedback"), `docs/03-CURRICULO-DESAFIOS.md` (tipos).

**Passos**
1. `ExercicioPage` com sessões de até 10 exercícios (`GET /api/modulos/{c}/proximo` em laço até `204`), barra de progresso, botão Dica (custa XP, mostra a próxima dica) e **Verificar**.
2. Um componente por tipo: `MultiplaEscolha`, `VerdadeiroFalso`, `SaidaDoCodigo`, `Lacuna` (o código mostra a lacuna destacada), `AcheOBug` (toque na linha), `OrdenarLinhas` (arrastar e soltar **e** botões subir/descer para teclado/celular).
3. Opções embaralhadas no cliente a cada exibição (os ids A–D não mudam).
4. Painel de feedback (certo/errado) com explicação, XP ganho, e botão Continuar; atalhos: `1–4` escolhem, `Enter` confirma.
5. Tela de resumo da sessão (acertos, XP, tempo, erros que foram para a revisão).

**Aceite**
- [ ] Testes de componente para os 6 tipos (selecionar, verificar, mostrar feedback).
- [ ] Fluxo real: com o backend rodando e os 9 exemplos importados, completar uma sessão e ver o XP subir no `GET /api/perfil` (cole a saída).
- [ ] Sem `dangerouslySetInnerHTML` com conteúdo do exercício (todo texto é escapado; código é renderizado como texto).
- [ ] Tudo operável só com teclado.

---

## FASE 6 — Gamificação e retenção

**Objetivo:** o que faz o Jorge voltar todo dia.

**Leia antes:** `docs/03-CURRICULO-DESAFIOS.md` ("Regras de jogo", "Conquistas"), `docs/04-DESIGN-UX.md` (telas Revisão, Perfil, Boss, Conclusão).

**Passos**
1. Revisão diária (`/revisao`) e Caderno de erros (lista com filtro por módulo e conceito).
2. Fluxo de **boss de módulo** (5 exercícios seguidos, sem dicas, resultado ao final) e **boss de nível**.
3. Perfil: nível do jogador, barra de XP, streak, meta diária, grade de conquistas (obtidas e bloqueadas).
4. Celebrações: subir de nível, concluir módulo, nova conquista (animação curta; respeitar `prefers-reduced-motion`).
5. `ConquistaService` concedendo cada conquista da tabela do doc 03 (teste por conquista).
6. (Opcional) Teste de nivelamento por módulo: `POST /api/modulos/{c}/nivelamento`.

**Aceite**
- [ ] Testes para cada conquista e para o fluxo de boss (passar com 4/5, reprovar com 3/5).
- [ ] Com dados de exemplo, a revisão do dia lista os itens com `proxima_revisao <= hoje` (cole SQL e resposta da API).
- [ ] Animações desligadas com `prefers-reduced-motion` (teste ou captura).

---

## FASES 7 a 11 — Conteúdo (um nível por fase)

**Objetivo:** criar os exercícios do nível, **verificados por máquina**.

**Leia antes:** `docs/03-CURRICULO-DESAFIOS.md` (módulos do nível e metas), `docs/07-PROMPT-GERADOR-DE-EXERCICIOS.md` (**siga o protocolo de lotes**), `docs/06-QUALIDADE-E-VERIFICACAO.md`.

**Procedimento (para cada módulo do nível, na ordem do catálogo)**
1. Criar `conteudo/nX/NX-MYY-slug.json` com o cabeçalho do módulo e lista vazia.
2. Gerar em **lotes de 5 exercícios** pelo prompt do doc 07. Após cada lote: rodar o validador no arquivo.
   Só continue quando estiver `APROVADO`. Corrija pelo texto do erro; **não** altere o validador.
3. Atingir a meta do módulo: quantidade, mistura de tipos e de dificuldades (doc 03), exatamente 5 `boss`.
4. Ao fim do módulo: rodar o validador na pasta do nível inteira.
5. Ao fim do nível: gerar os 10 exercícios do **boss do nível** (`NX-BOSS`) e rodar a **auditoria** do doc 06 com **outra IA** (ou outra sessão sem contexto).

**Aceite por nível**
- [ ] Validador em `conteudo/nX/` → `APROVADO` com `Erros: 0`.
- [ ] Contagem por módulo igual ou maior que a meta do doc 03 (tabela no `PROGRESSO.md` atualizada).
- [ ] Distribuição de dificuldade dentro das faixas do doc 03 e nenhuma letra de resposta acima de 45% por arquivo (o validador avisa).
- [ ] Relatório de auditoria anexado em `docs/auditorias/NX.md` com todos os itens críticos resolvidos.

---

## FASE 12 — (opcional) Editor de código com execução

**Objetivo:** exercícios em que o usuário **escreve Java** e o sistema testa.

**Pré-requisitos:** F0–F6 concluídas e Docker instalado.

**Passos**
1. Subir o **Judge0 CE na versão ≥ 1.13.1** (as versões até 1.13.0 tiveram vulnerabilidades críticas corrigidas na 1.13.1)
   com `docker compose`, **ligado somente em `localhost`**. Nunca exponha o Judge0 na internet.
   Atenção: o Judge0 1.13.x costuma exigir *cgroup v1*; no Windows/WSL2 pode ser preciso configuração extra.
   Se não subir em 2 tentativas, registre em `BLOQUEIOS.md`.
2. Novo tipo `CODIGO`: enunciado, `esqueleto` (classe com `main` ou método a completar), casos de teste (`stdin` → `stdout`) no **gabarito**.
3. Backend: `ExecutorDeCodigo` que envia ao Judge0 com limites (CPU 2 s, memória 128 MB, sem rede), compara a saída e devolve pass/fail por caso (casos ocultos não revelam entrada/saída).
4. Frontend: editor Monaco com tema do doc 04, botão Executar e painel de resultados.
5. Atualizar o validador para o tipo `CODIGO` (a solução de referência precisa passar em todos os casos).

**Aceite**
- [ ] Solução de referência passa; solução errada falha; laço infinito é interrompido por tempo.
- [ ] O backend **não** executa nenhum código do usuário fora do Judge0 (revise com `git grep -n "ProcessBuilder\|Runtime.getRuntime"` sem resultados).

---

## FASE 13 — Polimento, acessibilidade e deploy

**Passos**
1. Auditoria de acessibilidade (axe ou Lighthouse) em Trilha, Exercício, Revisão e Perfil; corrigir tudo que for "serious" ou "critical".
2. Tema claro opcional (tokens do doc 04), `prefers-color-scheme`.
3. Desempenho: Lighthouse mobile ≥ 90 em Performance na Trilha; *code splitting* do editor.
4. Backup: script que exporta o schema `javaquest` (`pg_dump`) e instruções de restauração no README.
5. Deploy (frontend em hospedagem estática; backend em contêiner): consulte os preços e limites **atuais** antes de escolher e registre em `DECISOES.md`.
6. Se for abrir para outras pessoas: criar fase própria de **autenticação** (hoje é usuário único) antes de publicar.

**Aceite**
- [ ] Relatórios do axe/Lighthouse anexados; zero problemas críticos.
- [ ] Do zero, seguindo só o `README.md`, outra pessoa sobe o projeto (teste com um clone limpo e cole os comandos usados).
