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
- [ ] **F6** Gamificação e retenção (revisão, streak, conquistas, perfil, boss)
- [ ] **F7** Conteúdo Nível 1 — Fundamentos de Lógica
- [ ] **F8** Conteúdo Nível 2 — Core Java
- [ ] **F9** Conteúdo Nível 3 — Backend Júnior
- [ ] **F10** Conteúdo Nível 4 — Pleno
- [ ] **F11** Conteúdo Nível 5 — Sênior
- [ ] **F12** (opcional) Editor de código com execução via Judge0
- [ ] **F13** Polimento, acessibilidade e deploy

> As fases F7–F11 só dependem da F2. Podem ser feitas **em paralelo** com F3–F6 por outra sessão de IA.

## Contagem de conteúdo (atualize ao fim das fases F7–F11)

| Nível | Meta mínima | Feitos | Validador |
|---|---|---|---|
| N1 | 135 + boss 10 | 0 | — |
| N2 | 154 + boss 10 | 0 | — |
| N3 | 120 + boss 10 | 0 | — |
| N4 | 120 + boss 10 | 0 | — |
| N5 | 110 + boss 10 | 0 | — |

## Plano da sessão atual

1. ~~F0~~, ~~F1~~, ~~F2~~, ~~F3~~, ~~F4~~ e ~~F5~~ concluídas.
2. Próxima: **F6** — Gamificação e retenção (revisão, streak, conquistas, perfil, boss).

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

## Log de sessões

- 2026-12-16 — F0 — CONCLUÍDA — repo, backend Spring Boot 4.2.0 com `GET /api/saude`, frontend Vite 8 + React 19 + Tailwind 4, README. Verificado com Postgres 17 local em Docker (`.env` aponta para ele; será trocado pelo Supabase).
- 2026-12-16 — F1 — CONCLUÍDA — Flyway V1–V3 no schema `javaquest` (9 tabelas + histórico), 9 entidades com `ddl-auto=validate`, 9 repositórios. `mvnw test` com contexto Spring subindo: 3 testes, 0 falhas. `public` sem tabelas.
- 2026-12-16 — F2 — CONCLUÍDA — validador `APROVADO` (5 arquivos, 9 exercícios, 0 erros); `catalogo.json` conferido contra o doc 03 (5 níveis, 51 módulos + 5 chefes, sem divergência); `SeparadorDeGabarito` puro com 11 testes (um por tipo + varredura dos campos proibidos); `ConteudoImportador` com upsert por `codigo` e transação única. `mvnw test`: 17 testes, 0 falhas. Banco com 5 níveis, 56 módulos e 9 exercícios; 2 subidas seguidas com `APP_CONTEUDO_INCLUIR_EXEMPLOS=true` mantêm 9; `publico::text` sem nenhum campo de gabarito.
- 2026-12-17 — F3 — CONCLUÍDA — 7 regras puras testadas (`CalculadoraXp`, `NivelDoJogador`, `RegrasDeStreak`, `CaixasLeitner`, `SeletorDeProximoExercicio`, `RegrasDeDesbloqueio`, `AvaliadorDeResposta`); 6 services (`Trilha`, `Exercicio`, `Resposta`, `Conquista`, `Revisao`, `Perfil`) + `UsuarioAtual`/`UsuarioFixo`; DTOs `record` do doc 05; controllers de `trilha`, `modulos`, `exercicios`, `revisao` e `perfil` com `ProblemDetail` (400/404/409/422/503); `docs/roteiro-api.http` com 18 requisições. `mvnw test`: **99 testes, 0 falhas**. Roteiro rodou de ponta a ponta contra o backend em 8081 com os 9 exemplos: `ROTEIRO APROVADO (0 falhas)` — 200/204/409/422/400/404 conferidos, `GET /api/modulos/*/proximo` sem `respostaCorreta` nem `explicacao`, resposta errada gravou `revisao_item` caixa 1 com `proxima_revisao` = amanhã. Limite registrado: os exemplos não têm exercícios `boss`, então nenhum módulo conclui pela API com o conteúdo de exemplo (fluxo de conclusão verificado por teste que cria os 5 boss do módulo).
- 2026-12-18 — F4 — CONCLUÍDA — tokens do doc 04 no `@theme` do `index.css` (Tailwind 4) + fontes Inter/JetBrains Mono; 9 componentes (`Botao`, `Cartao`, `BarraDeProgresso`, `Chip`, `NoDaTrilha`, `BlocoDeCodigo`, `Esqueleto`, `EstadoVazio`, `EstadoDeErro`) com 14 testes (4 estados do nó, estados de API, contraste de foco); cliente de API tipado em `src/api/` com `ProblemDetail` (400/404/409/422) e estados carregando/erro/vazio; `Layout` com barra superior (XP, streak, nível via `GET /api/perfil`), navegação lateral no desktop e inferior no celular; `TrilhaPage` consumindo `GET /api/trilha` com TanStack Query — 5 mundos, 56 nós nos 4 estados, folha do módulo em dialog (Escape fecha) e mundos bloqueados com requisito; rotas `/`, `/revisao`, `/perfil`, `/modulos/:codigo` (as três últimas com placeholder "Em breve.", telas da F5/F6). `npm run build` ok; `npm test`: **19 testes, 0 falhas**; `npm run lint` (oxlint) sem achados. Aceite de navegador com `python ferramentas/verificar_trilha.py` (Playwright, backend 8081 + Vite 5173): **`RESULTADO: APROVADO (0 falhas)`** — 360 px e 1280 px sem rolagem horizontal (`scrollWidth` = `innerWidth` e nenhum elemento fora da viewport), 0 erros de console, topbar com dados reais (5 mundos, 56 nós), teclado alcança 56/56 nós e 3/3 links, anel de foco `2px solid #38BDF8` com offset 2 px e os 13 contrastes WCAG iguais aos do doc 04. Capturas em `docs/evidencias/`.
- 2026-12-18 — F5 — CONCLUÍDA — tipos `RespostaEnviada`/`RespostaRequest`/`Resultado`/`Dica` em `src/api/tipos.ts`; os 6 componentes de exercício (`MultiplaEscolha`, `VerdadeiroFalso`, `SaidaDoCodigo`, `Lacuna`, `AcheOBug`, `OrdenarLinhas` — arrastar + subir/descer) cada um com teste (selecionar, feedback, travar após verificar); `PainelDeFeedback` (aria-live, foco em Continuar, microcopy do doc 04, resposta correta, nota de revisão, código corrigido com linha destacada em ACHE_O_BUG) e `ResumoDaSessao` (acertos com barra, XP, tempo, streak, conquistas, "Voltam na revisão", Próxima sessão/Voltar à trilha) com testes; `ExercicioPage` com sessão de até 10 via `GET /api/modulos/{c}/proximo` em laço até 204, barra `min(10, totalRegulares)`, dica (`D`) em faixa warning que some em boss e ao acabar, Verificar só com resposta, atalhos `1–4`/`V`/`F`/`Enter`/`D`/`X` (confirmação de saída com Escape), opções embaralhadas no cliente, erros inline com `role="alert"` e tela de resumo; rota `/modulos/:codigo` real e `Layout` escondendo barra/navegação em `/modulos/*`. `npm run build` ok; `npm test`: **55 testes, 0 falhas** (14 arquivos); `npm run lint` (oxlint) **sem achados**; `git grep dangerouslySetInnerHTML` sem ocorrências. Aceite de navegador com `python ferramentas/verificar_sessao.py` (Playwright, backend 8081 + Vite 5173): **`RESULTADO: APROVADO (0 falhas)`** — módulo N1-M01, 2 exercícios respondidos **só no teclado** (dica com `D`, atalhos numéricos, `Enter` verifica e continua), explicação conferida no painel, XP `0 -> 24` no `GET /api/perfil`, tela sem navegação do Layout e 0 erros de console. Capturas `docs/evidencias/f5-{exercicio,feedback,resumo}-*.png`. Correção no caminho: a rota usa `:codigo` e a página passou a ler `codigo` (antes `useParams().codigoModulo` era `''` e gerava `/api/modulos//`).
