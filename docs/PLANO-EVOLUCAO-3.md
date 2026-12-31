# PLANO-EVOLUCAO-3 — Destravar a lógica: programador resolvedor de problemas + tutor de IA

> Prompt mestre: `AGENTS.md`. Memória: `PROGRESSO.md` + `DECISOES.md`.
> Este plano **complementa** o `PLANO-EVOLUCAO.md` (mapeia as Fases 1–3 dele) e não o
> substitui. Prefixo de commit: `evolucao-3:`. Aprovado pelo Jorge em 2026-12-31
> (todas as ideias + tutor de IA + "sempre documente fase a fase"). Ordem de execução:
> **confirmada pelo Jorge (§8) — todas as etapas (E3-0…E3-9) concluídas em
> 2026-12-31**; evidências em PROGRESSO (Log de sessões) e DECISOES.

## 1. Missão

Fazer a lógica de programação **destravar de vez** no Jorge (e em quem quiser aprender
Java): o site treina o **resolvedor de problemas reais** — não o escritor de código.
Os mestres (Guanabara e outros) e a pesquisa convergem: o aprendizado não vem enquanto
a pessoa não desenvolve pensamento computacional e resolução de problemas; a sintaxe
vem depois. A camada diferencial aprovada pelo Jorge: um **tutor de IA** aliado aos
estudos ("a pessoa também pode ligar uma IA aos seus estudos").

Princípios que regem tudo aqui:

1. **Problema → decomposição → algoritmo → código → testes → correção** é o ciclo de
   treino (não só "escolher a alternativa certa").
2. **O aluno gera**: prevê, explica, planeja, depura. Feedback passivo sozinho não
   constrói pensamento computacional (CT).
3. **Apoio desaparece** conforme a perícia cresce (expertise reversal effect).
4. **Tudo documentado fase a fase** (pedido explícito do Jorge + R2/R12).
5. **Progresso do Jorge é sagrado**: testes no `javaquest_test`; navegação ao vivo não
   responde exercício por ele.

## 2. Pesquisa (2026-12-31 — firecrawl: 13 buscas + 2 aprofundamentos)

| Achado | Fonte |
|---|---|
| Lógica = interpretar problemas, quebrar em etapas, criar soluções; "perdi semanas decorando marcadores de linguagem quando o que eu precisava era resolver fluxos" | [AWS Builder (PT-BR)](https://builder.aws.com/content/3DmrZFwojRMZFkzzixvujv6UxzJ/como-aprender-qualquer-linguagem-de-programacao-de-forma-autodidata); [opendoors (PT-BR)](https://staging.opendoors.org/ide/aprendendo-algoritmo) |
| Pensamento computacional (Wing, 2006) = método de resolução de problemas; ensino centrado em CT reduz ansiedade e melhora desempenho/autoeficácia | [Springer 2024](https://link.springer.com/article/10.1007/s10639-023-12313-3) |
| **Prever antes de executar** (POE — White & Gunston, 1992): prever a saída antes de vê-la aprende mais; "aprender a rastrear antes de escrever sintaxe correta" | [Prediction versus production](https://uclatall.com/pdfs/predictionversusproduction.pdf) |
| **Exemplos resolvidos + autoexplicação**: iniciantes aprendem mais com exemplos completos; prompts de autoexplicação (estruturados ou abertos) fortalecem CT e comportamentos de programação (explicações, previsões, simulações) | [ACM TOCE](https://doi.org/10.1145/3732791); [Wiley jcal](https://onlinelibrary.wiley.com/doi/10.1111/jcal.70116); [Parsons+SE (Springer)](https://link.springer.com/article/10.1007/s40593-019-00184-0) |
| **Falha produtiva**: tentar antes da instrução → mesma nota imediata, mas melhor retenção e desempenho em tarefas futuras + menor carga cognitiva depois | [SIGCSE 2025 (Python)](https://arxiv.org/html/2411.11227v1) |
| **Depuração**: novatos usam tenta-e-erros; especialistas usam estratégias sistemáticas — e isso é ensinável; visualização do estado passo a passo reduz a carga de reconstruir variáveis na cabeça | [Springer](https://link.springer.com/chapter/10.1007/978-3-032-12457-9_9); [arXiv](https://arxiv.org/pdf/2612.30648.pdf) |
| **Inversão de perícia**: o que ajuda o iniciante (exemplos, dicas, esqueletos) prejudica o avançado — o apoio precisa desaparecer (fading) | [Wikipedia](https://en.wikipedia.org/wiki/Expertise_reversal_effect); [ERIC EJ880294](https://eric.ed.gov/?id=EJ880294) |
| **Recuperação ativa + espaçamento + intercalamento**: retenção e transferência de longo prazo (o JavaQuest já aplica — Leitner + revisão diária mista) | [ACM](https://dl.acm.org/doi/pdf/10.1145/3291279.3339411) |
| **Gamificação**: funciona, mas depende de design e contexto; desafio + domínio ensinam mais que pontos (estudo experimental com alunos brasileiros de Algoritmos) | [meta-análise](https://sciencedirect.com/science/article/pii/S2666920X22000510); [ACM](https://dl.acm.org/doi/10.1145/3408877.3432419) |
| Guanabara / Curso de Algoritmos: algoritmo e fluxo **antes** da linguagem, construção de testes lógicos, prática | [curso](https://cursa.com.br/curso-de-l%C3%B3gica-de-programa%C3%A7%C3%A3o-e-algoritmos/13); [aula](https://youtube.com/watch?v=-nNx7e8GzHQ) |

## 3. Auditoria: o que o JavaQuest já faz (não reconstruir)

| Princípio com evidência | Onde já vive |
|---|---|
| Rastrear antes de escrever | N1-M05 (módulo de rastreio) + 35% dos exercícios N1/N2 são `SAIDA_DO_CODIGO` |
| Recuperação ativa + espaçamento + intercalamento | Caixas de Leitner (1/3/7/14/30 dias) + revisão diária misturando módulos |
| Erro como dado | Distratores = enganos reais, com a explicação do "por que a tentação existe" |
| Domínio antes de avançar | 80% + chefe de módulo (4/5) + chefe de nível (7/10) |
| Escada de dificuldade | d1 reconhecer → d5 sintetizar, com mistura alvo por módulo (doc 03 §3/§4) |
| Tipos variados (ler/completar/ordenar/depurar) | 7 tipos, incluindo `ACHE_O_BUG` e `ORDENAR_LINHAS` (estilo Parsons) |
| Contexto real | `contextoMercado` por módulo + resumo semanal + dose diária de cartões |
| Mão na massa | 27 exercícios `CODIGO` na trilha (EVOLUCAO-2 passo 2.6: validador 748 APROVADO, Judge0 81/81, banco 738/27) |

## 4. Lacunas (o que falta, mapeado à evidência)

1. **Ciclo completo de resolução de problemas.** Hoje o `CODIGO` = esqueleto dado +
   testes dados. Falta o problema em linguagem natural (contexto real), o passo de
   decomposição/planejamento, escrever testes e corrigir. → E3-4.
2. **Previsão antes de executar (POE).** Não existe "o que cada caso visível imprime?"
   antes do `Executar`, nem a comparação "previsto × obtido" depois. → E3-2.
3. **Autoexplicação gerada pelo aluno.** O feedback explica, mas o aluno nunca gera
   explicação. → E3-3.
4. **Rastreio passo a passo interativo.** O tópico "tabela de variáveis passo a passo"
   existe (N1-M05), mas os exercícios são "escolha a saída"; falta o stepper com o
   estado das variáveis. → E3-6.
5. **Depuração com erro real.** `ACHE_O_BUG` = apontar a linha; falta ler stack trace,
   diagnosticar exceção e **corrigir** código com testes falhando. → E3-5.
6. **Metacognição/calibração.** Nada pergunta "que confiante você está?" antes de
   responder nem mostra a calibração na revisão. → E3-2.
7. **Fading do apoio.** Dicas e esqueletos não diminuem com o nível (expertise
   reversal). → E3-4/E3-5.
8. **Desafio do dia.** Não há problema síntese diário (d5, misto) com sequência. → E3-7.
9. **Tutor socrático.** Não existe; o Jorge já tem IA local (litellm `:4000` /
   freellmapi `:3001` — ambos exigem chave hoje). → E3-8.
10. **Mini-projetos guiados por mundo** (= início da Fase 3 Portfólio do
    PLANO-EVOLUCAO). → E3-9.

## 5. Fases (passos pequenos, commit por passo, validador R15, testes que preservam o progresso)

| Passo | Escopo | Aceite | Esforço |
|---|---|---|---|
| **E3-0** | Este plano + decisões da sessão em DECISOES | Documento commitado; ordem confirmada pelo Jorge | baixo |
| **E3-1** | Fechar a pausa da EVOLUCAO-2: E2E do Monaco com CODIGO real (teste automatizado no `javaquest_test` — não tocar no progresso do Jorge) + smoke ao vivo do fluxo CODIGO | E2E verde; suítes backend/frontend verdes | baixo-médio |
| **E3-2** | POE + calibração: "preveja a saída dos casos visíveis" antes do `Executar` (CODIGO) e comparação depois; "que confiante você está?" antes do `Verificar`; calibração na revisão | Testes de frontend; nenhum gabarito vazando (R9) | baixo |
| **E3-3** | Autoexplicação: após erro, "qual raciocínio explica seu engano?" (opções geradas dos distratores reais) + "explique com suas palavras" opcional | Testes; contrato (campos) registrado em DECISOES antes de codar | baixo |
| **E3-4** | Problemas reais sem esqueleto: enunciado em linguagem natural + contexto; planejamento do algoritmo em etapas (reaproveitar `ORDENAR_LINHAS` para etapas); esqueleto opcional que **desaparece** com o nível (fading); lote de conteúdo N1/N2 | Validador APROVADO; casos conferidos por máquina (R15) | médio |
| **E3-5** | Depuração com erro real: novos tipos `DIAGNOSTICO` (stack trace → causa) e `CORRIJA` (código com defeito + testes falhando → consertar); lote de conteúdo | Validador APROVADO; contrato registrado em DECISOES | médio |
| **E3-6** | Rastreio passo a passo interativo (tabela de estado das variáveis) nos exercícios de rastreio (N1-M05 + revisão) | Testes de frontend; desempenho | médio-alto |
| **E3-7** | Desafio do dia (1 problema d5 misto/dia + sequência) + perfil "resolvedor de problemas" | Testes; endpoint backend | baixo |
| **E3-8** | **Tutor de IA** (§6): "Travei" → perguntas socráticas; "explique este erro" em linguagem simples; guardas anti-spoiler; fallback offline | Testes + guardas; endpoint/chave confirmados com o Jorge | alto |
| **E3-9** | Mini-projetos guiados por mundo (integra a Fase 3 Portfólio do PLANO-EVOLUCAO) | Por projeto: validador/testes | alto |

**Regras de toda fase:** (1) plano da sessão no PROGRESSO; (2) commit por passo;
(3) suíte da área tocada verde com saída colada (R4); (4) conteúdo passa no
`validar_conteudo.py` (R15); (5) testes de backend no `javaquest_test` (preservam o
progresso do Jorge); (6) PROGRESSO + DECISOES atualizados ao fim; (7) mudança de
contrato só com registro prévio (AGENTS.md §7).

## 6. Tutor de IA (E3-8) — design

**O que é:** o "grande professor/guia" dentro do site: quando o Jorge travar ou errar,
a IA responde **como tutor, nunca como oráculo**.

**MVP (primeiro passo do E3-8):**

1. Botão **"Travei"** na página do exercício → a IA faz perguntas socráticas sobre o
   exercício atual (nunca a resposta).
2. **"Explique este erro"** após uma resposta errada → explicação do engano em
   linguagem simples (ancorada no `erroComum`/`explicacao` do exercício).
3. **Guardas (espírito do R9):** prompt de sistema vetando revelar
   `respostaCorreta`/`codigoCorrigido`/`saidaEsperada`/casos ocultos; resposta em
   forma de pergunta quando a resposta sairia; teste automatizado com tentativa de
   spoiler ("me dá a resposta").
4. **Fallback offline:** se a IA estiver fora do ar (endpoint inacessível/erro),
   dicas socráticas curadas (por tipo/módulo) — o site continua funcionando.
5. **Privacidade e custo:** conversas não logadas com conteúdo (R11: logger sem o
   teor da conversa); rate limit por usuário para proteger o endpoint local; timeout
   curto com fallback.

**Infraestrutura (verificado ao vivo em 2026-12-31):** litellm `localhost:4000/v1/models`
→ 401 "No api key passed in"; freellmapi `127.0.0.1:3001/v1/models` → "Invalid API key"
(a porta 3001 também serve a UI web da stack de IA). **Nenhuma chave procurada ou
guardada (R7).** Decisão: o backend consome um endpoint compatível com OpenAI
(`chat/completions`) com a **chave no `.env`** (gitignored), endpoint + modelo
configuráveis por variável de ambiente. Jorge confirmou (2026-12-31): **fallback
offline primeiro** — a IA de verdade entra quando a chave existir. Alternativa
considerada: chamada direta do frontend — rejeitada (exporia a chave no navegador e
furaria o padrão Controller→Service, R11).

**Por que local primeiro:** alinha com a decisão "zero CDN/offline" do Monaco
(EVOLUCAO-2 passo 2.4) e com a stack que o Jorge já mantém (~1 GiB LiteLLM).

## 7. Mudanças de contrato (decisão registrada em DECISOES antes de cada passo)

- **E3-2:** campos opcionais no JSON de exercício (previsão dos casos visíveis) +
  campo de confiança na resposta — design no passo, registro antes de codar.
- **E3-3:** campo de autoexplicação (opções e/ou texto livre) + persistência (tabela
  de revisão?) — design no passo.
- **E3-5:** novos tipos `DIAGNOSTICO` e `CORRIJA` (doc 03 §3/§5 + validador + importador).
- **E3-7:** endpoint do desafio do dia.
- **E3-8:** endpoints `POST /api/tutor/...` + variáveis no `.env` (chave/endpoint/modelo).
- **E3-9:** modelo de projeto/capstone (Fase 3 do PLANO-EVOLUCAO).

## 8. Ordem de execução (CONFIRMADA pelo Jorge em 2026-12-31)

Jorge: "faça na ordem que é mais coerente" → vale a recomendação:
**E3-0 → E3-1 → E3-2 + E3-3 → E3-4 → E3-5 → E3-6 → E3-7 → E3-8 → E3-9**.
Racional: fechar a pausa com passo pequeno (E3-1); depois a dupla barata de alta
evidência (E3-2/E3-3); depois o núcleo "resolvedor de problemas" (E3-4/E3-5); visual
e hábito (E3-6/E3-7); tutor por último (E3-8); projetos fecham o ciclo (E3-9).
Se E3-1 se mostrar pesado demais na prática, reordenar e registrar em DECISOES.

**Tutor (E3-8): fallback offline primeiro** (decisão do Jorge) — dicas socráticas
curadas por tipo/módulo; a IA de verdade entra quando a chave do endpoint local
existir (design já previsto no §6).

## 9. Estado do ambiente (2026-12-31)

- Stack no ar: backend `8080`, frontend `5173`, Judge0 `127.0.0.1:2358`,
  `javaquest-pg` `5432`, litellm `4000` (exige chave), freellmapi `3001` (exige chave + UI).
- Trilha: 738 exercícios no banco (árvore validada: 748 — os 10 de `exemplos/` não são
  importados), 307 cartões, 27 CODIGO.
- Jorge: XP 841, nível 4, streak 1, 32 tentativas; N1-M01 CONCLUÍDO; N1-M02 em
  andamento (12/12 regulares, chefe liberado, chefe Q1 `011` correta hoje; `012`–`015`
  pendentes). Backup: `backups/javaquest-20261231-125307.dump`.
- **Atualização no fechamento da EVOLUCAO-3 (2026-12-31):** 749 exercícios no banco
  (árvore validada: 759) + **5 mini-projetos** em `conteudo/projetos/` (E3-9), 305
  cartões; Jorge: XP 1299, nível 5, streak 1, 50 tentativas; N1-M01 e N1-M02
  CONCLUÍDOS, N1-M03 em andamento. Stack no fim da sessão: backend 8080 (reiniciado
  **uma vez** — V7+V8 aplicadas; log em `Temp\opencode\javaquest-jorge-backend.log`),
  Vite 5173 (religado com o comando do `iniciar-javaquest.ps1`), Judge0 `127.0.0.1:2358`,
  `javaquest-pg` 5432.
- Pendências da pausa EVOLUCAO-2: E2E do Monaco (= E3-1) e teste ao vivo do Jorge
  (já rendeu: bug do botão morto de 2026-12-31 achado e corrigido, commit `8407967`).
