# Plano - N4-BOSS · Chefe: Arquiteto de Plantao

Meta: 10 (todos boss, `boss: true` e `dicas: []`). Mistura (FRAMEWORK — sem `codigoFonte`, só `trecho`): 7 MULT + 3 VF (70/30, base framework do doc 03 §3).
Escada [d3 3, d4 4, d5 3]. Letras: 7 com A-D → A2 B2 C2 D1 (máx. 2 = 28,6%); VF: 3 V + 0 F (003, 006, 008).
Cenário-âncora: plantão de um arquiteto no JavaQuest durante um incidente de pico de vendas — cada exercício ataca um módulo diferente do Nível 4.

| código | tipo | dificuldade | conceito |
|---|---|---|---|
| N4-BOSS-001 | MULT | 3 | M01/M02 — `new PagamentoPix()` no service: desacoplar com DIP + Strategy (C) |
| N4-BOSS-002 | MULT | 3 | M03 — `valor++` em duas threads perde atualizações no pico: AtomicInteger (A) |
| N4-BOSS-003 | VF | 3 | M05 — `this.liberarReserva()` interno escapa do `@Transactional` (V) |
| N4-BOSS-004 | MULT | 4 | M07 — 501 selects + lock perdido: fetch join primeiro, `@Version` depois (C) |
| N4-BOSS-005 | MULT | 4 | M08 — deploy derrubou prod: build único promovido por digest, rollback por tag (B) |
| N4-BOSS-006 | VF | 4 | M09 — reentrega da fila sem idempotência duplica o estorno (V) |
| N4-BOSS-007 | MULT | 4 | M10 — relatório de 6 s: perfilar antes de cachear ou otimizar (B) |
| N4-BOSS-008 | VF | 5 | M04 — `parallelStream` sobre lista compartilhada mutável no relatório (V) |
| N4-BOSS-009 | MULT | 5 | M06+M08 — contrato v2 compatível + secrets por ambiente + imagem por digest (D) |
| N4-BOSS-010 | MULT | 5 | síntese — medir → corrigir gargalo → proteger dados → publicar com pipeline seguro (A) |
