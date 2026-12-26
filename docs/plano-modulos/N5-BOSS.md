# Plano - N5-BOSS · Chefe: Comitê de Arquitetura

**Contexto do módulo:** Nível 5 (Sênior). Chefe de nível: o comitê do JavaQuest reúne as decisões de
arquitetura do sistema — JVM, concorrência/JMM, arquitetura, sistemas distribuídos, Kafka, resiliência,
observabilidade, dados em escala, system design e liderança técnica. Mistura FRAMEWORK (doc 03 §3):
sem `codigoFonte`, só `trecho` — 7 MULT + 3 VF (70/30).

Meta: 10 (todos boss, `boss: true` e `dicas: []`). Aprovação com ≥ 7 acertos.
Escada [d3 3, d4 4, d5 3]. Letras: 7 com A-D → A2 B2 C2 D1 (máx. 2 = 28,6%); VF: 2 V + 1 F (007, 010 V; 003 F).
Cenário-âncora: pauta de uma reunião do comitê de arquitetura do JavaQuest — cada exercício é um item
de decisão de um módulo diferente do Nível 5.

| código | tipo | dificuldade | conceito |
|---|---|---|---|
| N5-BOSS-001 | MULT | 3 | M01 — `OutOfMemoryError: Metaspace` com heap em 45%: metadado fora da heap, revisar classloading (A) |
| N5-BOSS-002 | MULT | 3 | M02 — `get()`/`set()` em quatro threads perde pontos: `updateAndGet` atômico (B) |
| N5-BOSS-003 | VF | 3 | M03 — ADR só muda com reescrita completa do sistema (F) |
| N5-BOSS-004 | MULT | 4 | M04 — timeout na cobrança duplica o débito: idempotência + outbox (C) |
| N5-BOSS-005 | MULT | 4 | M05 — mensagem envenenada trava a partição 7: limite de tentativas + DLQ (D) |
| N5-BOSS-006 | MULT | 4 | M06 — retry imediato enche o pool: backoff com jitter + disjuntor (A) |
| N5-BOSS-007 | VF | 4 | M07 — alerta por orçamento de erro com CPU em 40%: alerta por sintoma (V) |
| N5-BOSS-008 | MULT | 5 | M08 — seq scan em 40 milhões de linhas: índice composto cobrindo filtro e ordenação (B) |
| N5-BOSS-009 | MULT | 5 | M10+M03 — encurtador: faixas de contador + unicidade na gravação + cache, aceitando eventual (C) |
| N5-BOSS-010 | VF | 5 | M11 — PR orientado a resultado + postmortem que ataca o processo, não a pessoa (V) |

## Intenção pedagógica

- **N5-BOSS-001 (d3, MULT):** combinar a localização da Metaspace (fora da heap) com o sintoma
  "heap em 45%" para separar limite de metadado de limite de objetos — a tentação é aumentar `-Xmx`.
- **N5-BOSS-002 (d3, MULT):** combinar leitura-modificação-escrita em dois passos com o que cada
  primitivo do AtomicInteger garante: atomicidade de `updateAndGet` x visibilidade de `volatile`.
- **N5-BOSS-003 (d3, VF):** combinar a finalidade de uma ADR (contexto + decisão + consequências)
  com a vida do documento: a validade acompanha o contexto, e a revisão substitui mantendo histórico.
- **N5-BOSS-004 (d4, MULT):** análise com armadilha: timeout x lock x transação distribuída parecem
  corrigir a duplicação, mas a causa é reprocesso de etapa externa sem memória — idempotência + outbox.
- **N5-BOSS-005 (d4, MULT):** análise com armadilha: recriar tópico ou zerar o grupo soa como
  recuperação, mas não tira a mensagem envenenada do caminho — limite de tentativas + DLQ + offset avança.
- **N5-BOSS-006 (d4, MULT):** análise com armadilha: remover o retry ou aumentar o timeout atacam
  sintomas; a amplificação de carga se resolve com backoff exponencial com jitter e disjuntor.
- **N5-BOSS-007 (d4, VF):** análise com armadilha: CPU em 40% sugere "sem problema", mas o alerta
  correto é sobre o sintoma que consome o orçamento de erro — SLI/SLO vencem a leitura por causa interna.
- **N5-BOSS-008 (d5, MULT):** síntese de trade-off: escolher o índice que cobre igualdade + ordenação
  (menor custo de escrita) diante de três alternativas plausíveis (filtro, data, cache).
- **N5-BOSS-009 (d5, MULT):** síntese de trade-off real de system design: escala de gravação, escala
  de leitura e unicidade no mesmo desenho, aceitando consistência eventual como custo registrado.
- **N5-BOSS-010 (d5, VF):** síntese de liderança: revisão que comenta comportamento e testes sem ditar
  implementação + postmortem que ataca o processo e não a pessoa — as duas condutas se complementam.
