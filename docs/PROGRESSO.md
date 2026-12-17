# PROGRESSO — JavaQuest

> Memória do projeto. Toda IA lê este arquivo ao começar e atualiza ao terminar.
> Marque `[x]` somente quando a checklist de aceite da fase passou DE VERDADE (com evidência no relatório).

## Fases

- [x] **F0** Fundação do repositório (backend + frontend + conexão com o banco)
- [x] **F1** Banco de dados (Flyway) e entidades
- [x] **F2** Contrato de conteúdo, validador e importador
- [ ] **F3** Motor do jogo (API: trilha, exercício, resposta, XP, desbloqueio)
- [ ] **F4** Frontend: base, design system e trilha
- [ ] **F5** Frontend: telas de exercício (6 tipos) e feedback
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

1. ~~F0~~, ~~F1~~ e ~~F2~~ concluídas.
2. F3: (a) regras puras em `regras/` — `CalculadoraXp`, `NivelDoJogador`, `RegrasDeStreak`,
   `CaixasLeitner`, `SeletorDeProximoExercicio`, `RegrasDeDesbloqueio`, `AvaliadorDeResposta`,
   cada uma com teste; (b) `UsuarioAtual` + DTOs `record` do doc 05; (c) services
   (`Trilha`, `Exercicio`, `Resposta`, `Revisao`, `Perfil`, `Conquista`); (d) controllers finos +
   `ProblemDetail`; (e) `docs/roteiro-api.http` de ponta a ponta.
3. F4: base do frontend, design system e trilha.

## Log de sessões

- 2026-12-16 — F0 — CONCLUÍDA — repo, backend Spring Boot 4.2.0 com `GET /api/saude`, frontend Vite 8 + React 19 + Tailwind 4, README. Verificado com Postgres 17 local em Docker (`.env` aponta para ele; será trocado pelo Supabase).
- 2026-12-16 — F1 — CONCLUÍDA — Flyway V1–V3 no schema `javaquest` (9 tabelas + histórico), 9 entidades com `ddl-auto=validate`, 9 repositórios. `mvnw test` com contexto Spring subindo: 3 testes, 0 falhas. `public` sem tabelas.
- 2026-12-16 — F2 — CONCLUÍDA — validador `APROVADO` (5 arquivos, 9 exercícios, 0 erros); `catalogo.json` conferido contra o doc 03 (5 níveis, 51 módulos + 5 chefes, sem divergência); `SeparadorDeGabarito` puro com 11 testes (um por tipo + varredura dos campos proibidos); `ConteudoImportador` com upsert por `codigo` e transação única. `mvnw test`: 17 testes, 0 falhas. Banco com 5 níveis, 56 módulos e 9 exercícios; 2 subidas seguidas com `APP_CONTEUDO_INCLUIR_EXEMPLOS=true` mantêm 9; `publico::text` sem nenhum campo de gabarito.
