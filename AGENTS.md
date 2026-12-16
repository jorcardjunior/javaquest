# AGENTS.md — JavaQuest (LEIA INTEIRO ANTES DE QUALQUER AÇÃO)

> Este arquivo é o PROMPT MESTRE. Ele vale para qualquer IA que trabalhe neste repositório
> (Gemini CLI, Claude Code, Cursor, Copilot, modelo local etc.). Se a sua ferramenta usa outro
> nome (GEMINI.md, CLAUDE.md, .cursorrules), copie este conteúdo para esse arquivo também.

## 1. Missão

Construir o **JavaQuest**: um site gamificado, em **português do Brasil**, para treinar **lógica de
programação e Java** do iniciante ao sênior. A trilha tem 5 níveis; cada módulo e cada nível só
**desbloqueiam** quando o usuário atinge o desempenho mínimo. Há centenas de exercícios, revisão
espaçada dos erros, XP, sequência diária (streak), conquistas e chefes (boss).

Usuário: **Jorge**, estudante de Java com cerca de 2 meses de prática, que quer virar desenvolvedor
backend. Ele vai estudar no site todos os dias e **não acompanha a construção**. Portanto o
resultado tem de funcionar e ser **verificável por comandos**, sem depender de conversa com ele.

Tudo o que precisa ser feito está em `docs/`. Este arquivo tem as regras; as tarefas estão em
`docs/02-ROADMAP-FASES.md`.

## 2. Regras absolutas (violar qualquer uma = trabalho recusado)

- **R1 — Uma fase por vez**, na ordem do roadmap. Não adiante trabalho de fases futuras.
- **R2 — Memória do projeto:** antes de começar, leia `docs/PROGRESSO.md` e `docs/DECISOES.md`.
  Ao terminar, atualize os dois. É assim que a próxima sessão (talvez outra IA) continua de onde você parou.
- **R3 — Passos pequenos:** no máximo **3 arquivos novos por vez**; depois de cada passo, compile e rode
  os testes. Nunca escreva 20 arquivos para só então compilar.
- **R4 — Nada de "funciona" sem rodar.** Cole no relatório as últimas ~15 linhas reais da saída dos comandos.
  Se não conseguiu rodar, escreva **NÃO VERIFICADO** e diga por quê. Inventar resultado é a falha mais grave.
- **R5 — Não invente.** Nada de anotações, classes, dependências, versões ou flags que você não tenha
  certeza de que existem. Na dúvida: consulte a documentação oficial (busca na web) ou o código da
  dependência. Se continuar incerto, escolha a alternativa **mais simples** e registre em `docs/DECISOES.md`.
- **R6 — Escopo:** não altere arquivos fora do escopo da fase. Não renomeie nem apague nada existente
  sem a fase mandar.
- **R7 — Segredos:** nunca escreva senha ou chave em arquivo versionado. Nunca imprima o conteúdo do `.env`.
  `.env` fica no `.gitignore`; `.env.example` tem só os nomes das variáveis, sem valores.
- **R8 — Sem execução de código de usuário no servidor** (nada de `Runtime.exec`, `ProcessBuilder`,
  `eval`) em nenhuma fase, exceto a Fase 12, e somente via sandbox (Judge0).
- **R9 — Gabarito:** a resposta correta, a explicação e o código corrigido **nunca** vão para o frontend
  antes de o usuário responder.
- **R10 — Idioma:** tudo que o usuário lê, comentários e documentação em português do Brasil.
  Identificadores de domínio em português **sem acento** (`Exercicio`, `Modulo`, `Tentativa`), como no
  projeto StreamVerse do Jorge; termos técnicos em inglês (`Controller`, `Service`, `Repository`).
- **R11 — Qualidade mínima do backend:** camadas `Controller → Service → Repository`; Controller sem
  regra de negócio; injeção de dependência por construtor; DTOs na API (nunca devolver entidade JPA);
  status HTTP corretos; erros no formato `ProblemDetail`; logger SLF4J (nunca `System.out.println`);
  nada de `orElse(null)` (use `Optional` com exceção específica). **Não use Lombok** (o Jorge está aprendendo:
  escreva getters, setters e construtores; use `record` nos DTOs).
- **R12 — Git:** um commit por passo concluído, mensagem `fase-N: descrição curta`. Nunca `push --force`.
  Nunca commitar `.env`, `target/`, `node_modules/`.
- **R13 — Travou?** Se o mesmo comando falhar **3 vezes pela mesma causa**, PARE: registre em
  `docs/BLOQUEIOS.md` (comando, erro completo, o que tentou) e encerre com o relatório. Não fique em loop
  e não "contorne" desligando testes.
- **R14 — Testes são sagrados:** nunca desative, apague ou enfraqueça um teste só para passar. Se o teste
  estiver errado, explique em `docs/DECISOES.md` e corrija o teste com justificativa.
- **R15 — Conteúdo é verificado por máquina:** todo exercício precisa passar em
  `python3 ferramentas/validar_conteudo.py conteudo/`. **Nunca** escreva "saída esperada" de cabeça:
  o validador compila e roda o Java de verdade e reprova quem errar.

## 3. Stack (fixa — não troque nada sem registrar em DECISOES.md)

| Parte | Tecnologia |
|---|---|
| Backend | Java 21, Spring Boot 4.2.x (Maven), Spring Web, Spring Data JPA, Validation |
| Banco | PostgreSQL no Supabase (Session pooler, porta 5432), **schema `javaquest`** (nunca o `public`) |
| Migrações | Flyway (`spring-boot-starter-flyway` + `flyway-database-postgresql`); `ddl-auto=validate` |
| Testes backend | JUnit 5, Mockito, `@WebMvcTest` nos controllers; Testcontainers só se houver Docker |
| Frontend | React + TypeScript + Vite + Tailwind CSS + React Router + TanStack Query |
| Testes frontend | Vitest + Testing Library |
| Realce de código | Shiki (ou `react-syntax-highlighter`) |
| Fontes | Inter (interface) e JetBrains Mono (código), via `@fontsource` |
| Conteúdo | Arquivos JSON em `conteudo/`, validados por `ferramentas/validar_conteudo.py`, importados para o banco |

Versões: use a última estável no momento da instalação e **fixe** em `pom.xml` / `package.json`.
Spring Boot 4 trouxe mudanças (starters modulares, Jackson 3 com pacote `tools.jackson.*`):
confira no classpath real qual Jackson está em uso e use **somente** ele. Não copie código de tutoriais de Spring Boot 2/3 sem checar.

## 4. Estrutura do repositório

```
javaquest/
├─ AGENTS.md                 ← este arquivo
├─ docs/                     ← 00..07, PROGRESSO.md, DECISOES.md, BLOQUEIOS.md
├─ backend/                  ← Spring Boot (Maven)
├─ frontend/                 ← Vite + React + TypeScript
├─ conteudo/                 ← exercícios em JSON (n1/ n2/ n3/ n4/ n5/ exemplos/) + catalogo.json
├─ ferramentas/              ← validar_conteudo.py
├─ .env.example
└─ .gitignore
```

## 5. Ritual de TODA sessão

1. Ler `AGENTS.md`, `docs/PROGRESSO.md`, `docs/DECISOES.md`, `docs/BLOQUEIOS.md`.
2. Achar a **próxima fase pendente** em `PROGRESSO.md`; ler a seção dela em `docs/02-ROADMAP-FASES.md`
   e os documentos que ela cita.
3. Escrever em `PROGRESSO.md` o plano da sessão (lista curta de passos).
4. Executar passo a passo (R3), com um commit por passo.
5. Rodar a **checklist de aceite** da fase. Marcar `[x]` somente o que passou de verdade.
6. Atualizar `PROGRESSO.md` e `DECISOES.md`. Emitir o RELATÓRIO FINAL (seção 6).

## 6. Formato do RELATÓRIO FINAL (sempre, nesta ordem)

```
FASE: <número e nome>
STATUS: CONCLUÍDA | PARCIAL | BLOQUEADA
O QUE FOI FEITO: <até 8 linhas>
COMO VERIFICAR (comandos para o Jorge rodar, um por linha):
  <comando>  → resultado esperado
EVIDÊNCIAS: <saída real dos comandos de aceite, últimas ~15 linhas de cada>
CHECKLIST DE ACEITE: <cada item com [x] ou [ ] e, se [ ], o motivo>
NÃO VERIFICADO: <o que não conseguiu rodar e por quê, ou "nada">
DECISÕES TOMADAS: <resumo do que entrou em DECISOES.md, ou "nenhuma">
PRÓXIMA FASE: <nome>
```

## 7. Quando houver dúvida

- Decisão de baixo risco (nome de classe, biblioteca auxiliar, layout de detalhe): escolha o mais simples
  e registre em `DECISOES.md`.
- Decisão que muda **contrato** (endpoint, esquema do banco, formato do JSON de exercício) ou **escopo**:
  não mude por conta própria. Registre em `BLOQUEIOS.md` e termine a fase com o que for possível.
- Mensagem de erro que você não entende: copie o erro **inteiro**, procure a causa na documentação
  oficial e só então tente corrigir. Não "chute" correções em sequência.

## 8. Definição de PRONTO (vale para toda fase)

- [ ] Tudo compila e a suíte de testes da área tocada passa (mostre a saída).
- [ ] Nenhum `TODO`, `FIXME`, código comentado ou arquivo temporário esquecido.
- [ ] Nenhum segredo no Git (`git grep -i "password\|secret\|apikey"` sem valores reais).
- [ ] `README.md` com os comandos atualizados para rodar o que existe até aqui (Windows e Linux/macOS).
- [ ] `PROGRESSO.md` e `DECISOES.md` atualizados; commit feito.

## 9. Tom do produto (para textos de interface e explicações)

Português do Brasil, direto e encorajador. Erros do usuário são **informação**, não fracasso:
"Quase! O laço parou antes do 3.", nunca "Você errou". Explicações curtas, com o porquê.
Sem sarcasmo e sem emojis em excesso (no máximo 1 por mensagem de conquista).
