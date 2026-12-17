# PROGRESSO — JavaQuest

> Memória do projeto. Toda IA lê este arquivo ao começar e atualiza ao terminar.
> Marque `[x]` somente quando a checklist de aceite da fase passou DE VERDADE (com evidência no relatório).

## Fases

- [x] **F0** Fundação do repositório (backend + frontend + conexão com o banco)
- [ ] **F1** Banco de dados (Flyway) e entidades
- [ ] **F2** Contrato de conteúdo, validador e importador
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

1. F0: estrutura do repositório, backend `/api/saude`, frontend com "JavaQuest" + estado da API, README.
2. F1: Flyway V1–V3 no schema `javaquest`, entidades e repositórios com `ddl-auto=validate`.

## Log de sessões

- 2026-12-16 — F0 — CONCLUÍDA — repo, backend Spring Boot 4.2.0 com `GET /api/saude`, frontend Vite 8 + React 19 + Tailwind 4, README. Verificado com Postgres 17 local em Docker (`.env` aponta para ele; será trocado pelo Supabase).
