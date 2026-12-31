# 03 — CURRÍCULO E DESAFIOS

Este é o documento mais importante do projeto: define **o que** o Jorge vai aprender, **em que ordem**,
**com quais exercícios** e **sob quais regras o jogo libera o próximo passo**.

## 1. Princípios pedagógicos (por que isto destrava a lógica)

1. **Rastrear antes de escrever.** Lógica de programação é, no fundo, simular o programa na cabeça.
   Por isso o Nível 1 tem um módulo inteiro de rastreio (M05) e quase todo exercício de saída exige simular o código.
2. **Escada de dificuldade** (d1 a d5, seção 4): cada conceito é treinado do reconhecimento até a síntese.
3. **Recuperação ativa e repetição espaçada:** errou, o item volta em 1, 3, 7, 14 e 30 dias (caixas de Leitner). Revisar é mais eficiente que reler.
4. **Erro como dado:** cada distrator (alternativa errada) representa **um engano real e comum**, e a explicação diz por que a tentação existe.
5. **Domínio antes de avançar:** módulos só liberam com 80% de acerto e um chefe. Ninguém sobe com buracos.
6. **Mistura (interleaving):** a revisão diária mistura módulos diferentes; isso melhora a retenção de longo prazo.
7. **Tipos variados de exercício:** ler, completar, ordenar e depurar treinam habilidades diferentes. A mistura está na seção 3.
8. **Do mercado para o currículo:** os tópicos de N3 a N5 foram escolhidos a partir do que vagas e entrevistas de Java pedem (seção 7).

## 2. Visão geral: 5 níveis

Mapeamento para as três faixas pedidas: **Iniciante** = N1 e N2 · **Intermediário** = N3 e N4 · **Avançado** = N4 (final) e N5.

| Nível | Nome | Faixa | Módulos | Exercícios dos módulos | + Boss de nível |
|---|---|---|---|---|---|
| N1 | Fundamentos de Lógica | Iniciante | 9 | 135 | 10 |
| N2 | Core Java | Iniciante → Júnior | 11 | 154 | 10 |
| N3 | Backend Júnior | Intermediário (Júnior) | 10 | 120 | 10 |
| N4 | Pleno | Intermediário → Avançado (Pleno) | 10 | 120 | 10 |
| N5 | Sênior | Avançado (Sênior) | 11 | 110 | 10 |
| **Total** | | | **51** | | **689 exercícios** |

Todo módulo tem exatamente **5 exercícios boss** (mini-chefe do módulo) além dos regulares. Metas são **mínimos**: mais exercícios é melhor, desde que passem no validador.

### N1 — Fundamentos de Lógica (Iniciante)

*Pense como um programa.* **O que o mercado pede neste ponto:** Pré-requisito de tudo: sem lógica sólida, nenhuma vaga se sustenta.

Dificuldade dos exercícios **regulares** deste nível: d1 25% · d2 35% · d3 25% · d4 10% · d5 5% (tolerância de 10 pontos percentuais por faixa; em módulos com poucos exercícios, arredonde).

| Código | Módulo | Tópicos obrigatórios | Meta |
|---|---|---|---|
| `N1-M01` | Variáveis, tipos e atribuição | int, double, boolean, char, String; declarar x atribuir; final; var; cast; overflow básico; nomes válidos | 15 (10 regulares + 5 boss) |
| `N1-M02` | Operadores e expressões | aritméticos, divisão inteira, %, ++/--, relacionais, lógicos, curto-circuito, precedência | 15 (10 regulares + 5 boss) |
| `N1-M03` | Condicionais | if/else if/else, switch (clássico e expressão), ternário, condições compostas, valores de fronteira | 15 (10 regulares + 5 boss) |
| `N1-M04` | Laços de repetição | for, while, do-while, break/continue, contadores, acumuladores, laços aninhados, condição de parada | 15 (10 regulares + 5 boss) |
| `N1-M05` | Rastreio de código | tabela de variáveis passo a passo, valor final, ordem de execução, depuração mental | 15 (10 regulares + 5 boss) |
| `N1-M06` | Arrays | declarar e indexar, percorrer, índice fora do limite, soma/máximo/mínimo, cópia x referência | 15 (10 regulares + 5 boss) |
| `N1-M07` | Strings | length, charAt, substring, equals x ==, imutabilidade, concatenação, StringBuilder | 15 (10 regulares + 5 boss) |
| `N1-M08` | Métodos | parâmetros, retorno, void, escopo, passagem por valor, sobrecarga, decomposição de problemas | 15 (10 regulares + 5 boss) |
| `N1-M09` | Padrões clássicos de lógica | contar, somar, máx/mín, filtrar, buscar, inverter, flag, primos, fatorial, Fibonacci, FizzBuzz, troca de valores | 15 (10 regulares + 5 boss) |
| `N1-BOSS` | Chefe: Guardião da Lógica | mistura de TODOS os módulos do nível | 10 (todos boss) |

### N2 — Core Java (Iniciante → Júnior)

*Orientação a objetos e a biblioteca padrão.* **O que o mercado pede neste ponto:** Java 8+ sólido, OO, coleções e exceções: base cobrada em toda entrevista júnior; Collections é o tópico mais testado.

Dificuldade dos exercícios **regulares** deste nível: d1 20% · d2 30% · d3 30% · d4 15% · d5 5% (tolerância de 10 pontos percentuais por faixa; em módulos com poucos exercícios, arredonde).

| Código | Módulo | Tópicos obrigatórios | Meta |
|---|---|---|---|
| `N2-M01` | Classes e objetos | atributos, construtores, this, static x instância, toString, referências, null | 14 (9 regulares + 5 boss) |
| `N2-M02` | Encapsulamento | private/public/protected, getters/setters, invariantes, imutabilidade, final | 14 (9 regulares + 5 boss) |
| `N2-M03` | Herança e polimorfismo | extends, super, @Override, upcast/downcast, ligação dinâmica | 14 (9 regulares + 5 boss) |
| `N2-M04` | Interfaces e classes abstratas | contratos, default methods, abstract, composição x herança | 14 (9 regulares + 5 boss) |
| `N2-M05` | Exceções | try/catch/finally, checked x unchecked, throw/throws, exceção customizada, try-with-resources, ordem dos catch | 14 (9 regulares + 5 boss) |
| `N2-M06` | Collections | List/ArrayList/LinkedList, Set, Map/HashMap/TreeMap, Queue/Deque, equals/hashCode, Comparable/Comparator | 14 (9 regulares + 5 boss) |
| `N2-M07` | Generics, boxing e imutabilidade | generics, wildcards básicos, wrappers, autoboxing, cache de Integer, String pool | 14 (9 regulares + 5 boss) |
| `N2-M08` | Lambdas, Streams e Optional | interfaces funcionais, map/filter/reduce/collect, groupingBy, Optional, method reference | 14 (9 regulares + 5 boss) |
| `N2-M09` | Java moderno (17 a 21) | records, enums, switch expressions, pattern matching, sealed, text blocks, var, virtual threads (conceito) | 14 (9 regulares + 5 boss) |
| `N2-M10` | Algoritmos e complexidade | busca linear e binária, ordenações simples, two pointers, mapa de frequência, recursão, Big-O introdutório | 14 (9 regulares + 5 boss) |
| `N2-M11` | Problemas de entrevista júnior | palíndromo, anagrama, duplicatas, contagem de caracteres, matrizes, parênteses balanceados | 14 (9 regulares + 5 boss) |
| `N2-BOSS` | Chefe: Mestre dos Objetos | mistura de TODOS os módulos do nível | 10 (todos boss) |

### N3 — Backend Júnior (Intermediário (Júnior))

*Pronto para a primeira vaga.* **O que o mercado pede neste ponto:** Vagas júnior pedem Java 8+, Spring Boot, APIs REST, JPA/Hibernate, SQL básico, Git e noções de testes (JUnit/Mockito) e Clean Code.

Dificuldade dos exercícios **regulares** deste nível: d1 15% · d2 25% · d3 35% · d4 20% · d5 5% (tolerância de 10 pontos percentuais por faixa; em módulos com poucos exercícios, arredonde).

| Código | Módulo | Tópicos obrigatórios | Meta |
|---|---|---|---|
| `N3-M01` | HTTP e REST | verbos, status, idempotência, headers, JSON, contratos, versionamento | 12 (7 regulares + 5 boss) |
| `N3-M02` | Spring Boot essencial | IoC/DI, beans, estereótipos, camadas, properties/profiles, starters, auto-configuration | 12 (7 regulares + 5 boss) |
| `N3-M03` | Controllers, DTOs e validação | @RequestBody/@PathVariable/@RequestParam, ResponseEntity, DTO x entidade, Bean Validation, Jackson (setters e construtor vazio) | 12 (7 regulares + 5 boss) |
| `N3-M04` | JPA e Hibernate | @Entity, @Id/IDENTITY, relacionamentos, LAZY/EAGER, N+1, save x merge, ddl-auto, Flyway, transações básicas | 12 (7 regulares + 5 boss) |
| `N3-M05` | SQL | SELECT, WHERE, JOIN, GROUP BY/HAVING, subconsultas, índices, ACID, normalização | 12 (7 regulares + 5 boss) |
| `N3-M06` | Tratamento de erros em APIs | @ControllerAdvice, ProblemDetail, 400/404/409/422/500, mensagens seguras | 12 (7 regulares + 5 boss) |
| `N3-M07` | Testes | pirâmide, JUnit 5, AAA, Mockito, @WebMvcTest, @DataJpaTest, o que testar | 12 (7 regulares + 5 boss) |
| `N3-M08` | Git, Maven e ambiente | branches, commits, PR, merge x rebase, .gitignore, segredos e .env, 12-factor, escopos de dependência | 12 (7 regulares + 5 boss) |
| `N3-M09` | Clean Code | nomes, funções pequenas, comentários, DRY/KISS/YAGNI, code smells, refatoração | 12 (7 regulares + 5 boss) |
| `N3-M10` | Depuração e leitura de erros | stack trace, logs, bugs reais (inclui os do StreamVerse), reproduzir → isolar → corrigir | 12 (7 regulares + 5 boss) |
| `N3-BOSS` | Chefe: Revisor de Pull Request | mistura de TODOS os módulos do nível | 10 (todos boss) |

### N4 — Pleno (Intermediário → Avançado (Pleno))

*Qualidade, escala e autonomia.* **O que o mercado pede neste ponto:** Vagas plenas pedem microsserviços, Docker, CI/CD, testes (JUnit, Mockito, Testcontainers), Spring Security, mensageria (Kafka/RabbitMQ), SOLID, padrões de projeto, Redis e nuvem.

Dificuldade dos exercícios **regulares** deste nível: d1 10% · d2 20% · d3 35% · d4 25% · d5 10% (tolerância de 10 pontos percentuais por faixa; em módulos com poucos exercícios, arredonde).

| Código | Módulo | Tópicos obrigatórios | Meta |
|---|---|---|---|
| `N4-M01` | SOLID | SRP, OCP, LSP, ISP, DIP aplicados em código | 12 (7 regulares + 5 boss) |
| `N4-M02` | Padrões de projeto | Strategy, Factory, Builder, Observer, Decorator, Adapter, Singleton e seus problemas | 12 (7 regulares + 5 boss) |
| `N4-M03` | Concorrência | threads, synchronized, volatile, race condition, deadlock, ExecutorService, CompletableFuture, thread-safety, virtual threads | 12 (7 regulares + 5 boss) |
| `N4-M04` | Collections e Streams avançados | complexidade das coleções, ConcurrentHashMap, imutáveis, collectors, armadilhas de streams | 12 (7 regulares + 5 boss) |
| `N4-M05` | Spring avançado | AOP, @Transactional (armadilhas), cache, eventos, @ConfigurationProperties, Actuator, ciclo de vida dos beans | 12 (7 regulares + 5 boss) |
| `N4-M06` | Segurança | Spring Security, autenticação x autorização, JWT, OAuth2/OIDC básico, OWASP Top 10, SQL injection, CORS/CSRF, BCrypt | 12 (7 regulares + 5 boss) |
| `N4-M07` | Persistência avançada | isolamento de transações, lock otimista e pessimista, paginação, N+1 e soluções, EXPLAIN e índices, Testcontainers | 12 (7 regulares + 5 boss) |
| `N4-M08` | Docker e CI/CD | Dockerfile, compose, camadas, pipelines (GitHub Actions/Jenkins), variáveis, ambientes | 12 (7 regulares + 5 boss) |
| `N4-M09` | Mensageria e integrações | filas, RabbitMQ/Kafka (conceitos), idempotência, retry, REST clients, contratos | 12 (7 regulares + 5 boss) |
| `N4-M10` | Performance, cache e qualidade | Big-O aplicado, gargalos de API, Redis, estratégias de cache, perfilamento, Sonar, TDD, revisão de código | 12 (7 regulares + 5 boss) |
| `N4-BOSS` | Chefe: Arquiteto de Plantão | mistura de TODOS os módulos do nível | 10 (todos boss) |

### N5 — Sênior (Avançado (Sênior))

*Arquitetura, sistemas distribuídos e liderança.* **O que o mercado pede neste ponto:** Vagas sêniores pedem Kafka avançado (partições, consumer groups, DLQ), observabilidade (logs, métricas, tracing), DDD, arquitetura hexagonal, TDD, AWS, resiliência, performance de API, OAuth2/OIDC, code review e mentoria.

Dificuldade dos exercícios **regulares** deste nível: d1 0% · d2 15% · d3 35% · d4 35% · d5 15% (tolerância de 10 pontos percentuais por faixa; em módulos com poucos exercícios, arredonde).

| Código | Módulo | Tópicos obrigatórios | Meta |
|---|---|---|---|
| `N5-M01` | JVM por dentro | heap/stack/metaspace, GC (G1, ZGC), classloading, JIT, vazamento de memória, flags básicas | 10 (5 regulares + 5 boss) |
| `N5-M02` | Concorrência avançada e Java Memory Model | happens-before, locks, atômicos, contenção, estruturas lock-free, virtual threads em profundidade | 10 (5 regulares + 5 boss) |
| `N5-M03` | Arquitetura | Clean/Hexagonal, DDD (agregados, contextos), monólito modular x microsserviços, trade-offs, ADRs | 10 (5 regulares + 5 boss) |
| `N5-M04` | Sistemas distribuídos | CAP, consistência eventual, Saga, Outbox, idempotência, ordenação, relógios, "exactly-once" | 10 (5 regulares + 5 boss) |
| `N5-M05` | Kafka e mensageria avançada | partições, consumer groups, offsets, rebalanceamento, DLQ, retenção, ordenação e entrega | 10 (5 regulares + 5 boss) |
| `N5-M06` | Resiliência | timeouts, retry com backoff e jitter, circuit breaker, bulkhead, rate limiting, backpressure, degradação | 10 (5 regulares + 5 boss) |
| `N5-M07` | Observabilidade | logs estruturados, métricas, tracing distribuído, SLI/SLO, alertas, runbooks, diagnóstico de incidente | 10 (5 regulares + 5 boss) |
| `N5-M08` | Dados em escala | índices avançados, particionamento, replicação, estratégias de cache, SQL x NoSQL, migrações sem downtime | 10 (5 regulares + 5 boss) |
| `N5-M09` | Cloud e Kubernetes | AWS essencial (EC2, S3, RDS, IAM, Lambda, API Gateway), contêineres, Kubernetes básico, IaC | 10 (5 regulares + 5 boss) |
| `N5-M10` | System design | encurtador de URL, rate limiter, fila de pedidos, feed, notificações: decisões e trade-offs | 10 (5 regulares + 5 boss) |
| `N5-M11` | Liderança técnica | code review, mentoria, estimativas, dívida técnica, incidentes e postmortem, comunicação, uso responsável de IA | 10 (5 regulares + 5 boss) |
| `N5-BOSS` | Chefe: Comitê de Arquitetura | mistura de TODOS os módulos do nível | 10 (todos boss) |


## 3. Tipos de exercício e mistura alvo

| Tipo | O que o usuário faz | Treina |
|---|---|---|
| `SAIDA_DO_CODIGO` | Lê o código e escolhe a saída exata | rastreio, precisão |
| `LACUNA` | Completa um trecho do código escolhendo a peça certa | sintaxe, condições |
| `ACHE_O_BUG` | Aponta a linha com defeito | depuração, casos de borda |
| `ORDENAR_LINHAS` | Coloca linhas na ordem certa | sequência, dependências |
| `MULTIPLA_ESCOLHA` | Escolhe a melhor resposta (4 opções) | conceito, decisão |
| `VERDADEIRO_FALSO` | Julga uma afirmação ou se o código compila | precisão conceitual |
| `CODIGO` | **Escreve o Java** a partir de um esqueleto; o sistema compila, roda e confere os casos (stdin → stdout) | programação de verdade, testes, depuração |
| `DIAGNOSTICO` | Lê uma **pilha de execução real** (E3-5) e escolhe a causa do erro | depuração, leitura de stack trace |
| `CORRIJA` | **Conserta um código com defeito** cujos testes falham (E3-5); o sistema compila, roda e confere os casos | depuração sistemática, testes |

Mistura alvo **por módulo** (tolerância ±10 pontos percentuais):

| Grupo | SAIDA | LACUNA | ACHE_O_BUG | ORDENAR | MULT. ESCOLHA | V/F |
|---|---|---|---|---|---|---|
| N1 e N2 | 35% | 15% | 15% | 15% | 10% | 10% |
| N3 a N5, módulos de **Java puro** (N3-M09, N4-M01 a M04, N5-M01, M02) | 20% | 10% | 15% | 5% | 35% | 15% |
| N3 a N5, módulos de **framework/infraestrutura/arquitetura** (demais) | 0% | 0% | 0% | 0% | 70% | 30% |

Nos módulos de framework, o código aparece em `trecho` (exibido, **não** compilado) e a pergunta é conceitual ou de diagnóstico ("qual a causa do erro?", "qual status HTTP?", "o que acontece?").

`CODIGO` é **adicional** à mistura alvo (não entra nos percentuais): a meta do
PLANO-EVOLUCAO (Fase 2) é ao menos 1 exercício "escreva você" por módulo de Java puro
(DECISOES, EVOLUCAO-2 passo 2.1, decisão 9). A inclusão ocorre em lotes por nível
(N1/N2 primeiro), e cada lote precisa passar no validador (R15).

`DIAGNOSTICO` e `CORRIJA` (EVOLUCAO-3 E3-5 — depuração com erro real) também são
**adicionais** à mistura alvo (fora dos percentuais), entram em lotes por nível e
passam pelo validador (R15): a pilha do `DIAGNOSTICO` é conferida executando o
código com bug de verdade, e o código com defeito do `CORRIJA` precisa falhar em
ao menos 1 caso visível (testes falhando de verdade).

## 4. Escada de dificuldade

| d | Nome | O que exige | Exemplo (laços) |
|---|---|---|---|
| 1 | Reconhecer | identificar o conceito, 1 passo de raciocínio | "Qual laço repete enquanto a condição for verdadeira?" |
| 2 | Aplicar | simular 1 conceito com valores pequenos | saída de um `for` somando 1..4 |
| 3 | Combinar | 2–3 conceitos juntos, com uma armadilha comum | laço + condicional com `continue` |
| 4 | Analisar | caso de borda, bug sutil, efeito colateral | `<=` x `<` com array e `IndexOutOfBounds` |
| 5 | Sintetizar | problema de entrevista, trade-off, mais de uma etapa | inverter palavras sem `split` |

**Exercícios boss de módulo (5):** 2 de d3, 2 de d4 e 1 de d5 (ou o máximo do nível), **sem dicas** (`"dicas": []`, `"boss": true`).
**Boss de nível (10):** misturam todos os módulos do nível, d3 a d5, sem dicas.

## 5. Formato do exercício (contrato do JSON)

Um arquivo por módulo: `conteudo/nX/NX-MYY-slug.json`.

```json
{
  "modulo": "N1-M04",
  "nivel": 1,
  "titulo": "Laços de repetição (for, while)",
  "descricao": "Repetir ações e acumular resultados.",
  "contextoMercado": "opcional — onde isso aparece em vaga (seção 9.3)",
  "exercicios": [ /* ... */ ],
  "cartoes": [ /* ... */ ]
}
```

`cartoes` (flashcards de teoria) e `contextoMercado` são **opcionais** — módulos sem eles
continuam válidos. Cartões só existem em módulos NORMAL (detalhes na seção 9).

**Campos comuns a todo exercício**

| Campo | Obrigatório | Regra |
|---|---|---|
| `codigo` | sim | `NX-MYY-NNN` (ou `NX-BOSS-NNN`), único, e começa com o código do módulo |
| `tipo` | sim | um dos 6 tipos |
| `dificuldade` | sim | inteiro de 1 a 5 |
| `enunciado` | sim | claro, curto, termina com a pergunta; no mínimo 10 caracteres |
| `dicas` | sim | **exatamente 3**, da mais sutil à mais direta; em boss: `[]` |
| `explicacao` | sim | mínimo de 30 caracteres; explica o **porquê**; **nunca cita letras de opção** ("opção B"); cite o texto |
| `conceitos` | sim | lista com 1 a 4 conceitos |
| `boss` | só nos boss | `true` |
| `erroComum` | recomendado | qual engano o principal distrator representa |
| `origem` | opcional | por exemplo "bug real do StreamVerse" |
| `trecho` + `linguagem` | opcional | código só para exibir (não compila). `linguagem`: java, sql, yaml, properties, json, bash, dockerfile, http, xml |
| `rastreio` | opcional (só `SAIDA_DO_CODIGO` — E3-6) | traço passo a passo: 2 a 40 passos `{linha, explicacao, estado: [{variavel, valor}], saidaAcumulada}`; **sem correção** (ver abaixo) |

**Campos por tipo**

| Tipo | Campos específicos | O que o validador confere rodando o Java |
|---|---|---|
| `SAIDA_DO_CODIGO` | `codigoFonte`, `saidaEsperada`, `opcoes` (A–D), `respostaCorreta`; opcional `rastreio` (E3-6, sem correção) | compila, roda e imprime exatamente `saidaEsperada`; **uma** opção igual à saída real; se houver `rastreio`, a última `saidaAcumulada` bate com a execução real |
| `LACUNA` | `codigoFonte` com **uma** `___`, `saidaEsperada`, `opcoes`, `respostaCorreta` | a opção certa produz a saída; **cada distrator falha** (compila errado ou saída diferente) |
| `ACHE_O_BUG` | `codigoFonte` (com bug), `codigoCorrigido`, `linhaDoBug`, `saidaEsperada`, `opcoes` ("Linha N"), `respostaCorreta` | corrigido imprime a saída; o com bug **não**; as versões diferem **só** na `linhaDoBug` |
| `ORDENAR_LINHAS` | `codigoFonte` com a linha `//__LINHAS__`, `linhas` (embaralhadas), `ordemCorreta` (índices), `saidaEsperada` | na ordem certa roda e imprime; **trocar quaisquer duas linhas vizinhas quebra** (garante ordem única) |
| `MULTIPLA_ESCOLHA` | `opcoes` (A–D), `respostaCorreta`; opcionais: `codigoFonte` (executável, verificado), `deveCompilar`, `saidaEsperada` | se houver `codigoFonte`, confere compilação/saída |
| `VERDADEIRO_FALSO` | `opcoes` fixas `V` "Verdadeiro" e `F` "Falso", `respostaCorreta`; opcionais como acima | idem |
| `CODIGO` | `esqueleto` (**opcional** — fading, ver abaixo), `etapas` (opcional, 2 a 8 textos), `casos` (cada um `{entrada, saidaEsperada, visivel}`), `solucaoReferencia` | a **solução de referência** compila (`javac --release 13`) e, para cada caso, imprime `saidaEsperada` a partir de `entrada` (stdin); `casosVisiveis` públicos = os `visivel: true`, na mesma ordem |
| `DIAGNOSTICO` | `codigoFonte` (com bug), `pilha` (stack trace real), `opcoes` (A–D, causas), `respostaCorreta` | roda o código com bug e exige **exceção real**; a `pilha` deve conter a linha real da exceção e todos os frames `at Main...` |
| `CORRIJA` | `codigoFonte` (com bug — ponto de partida do editor), `casos` (mesmo contrato do CODIGO), `solucaoReferencia` | o código com bug compila (`javac --release 13`), termina e **falha em ≥1 caso visível**; a solução de referência compila e passa em **todos** os casos |

Exemplos reais, **já aprovados pelo validador**, estão em `conteudo/exemplos/`. **Use-os como modelo.**

**Regras do código executável (`codigoFonte`, `codigoCorrigido`)**
- Classe `public class Main` com `main`, Java 21, sem dependências externas, sem entrada do usuário (`System.in` é proibido).
- Determinístico: sem `Random`, data/hora, `hashCode()` impresso, identidade de objeto, threads sem sincronização determinística.
- Não imprima iterando `HashMap`/`HashSet` com ordem imprevisível: use `TreeMap`, `LinkedHashMap` ou ordene antes.
- Tamanho: até 12 linhas no N1 e até 25 nos demais.
- Proibidos (o validador recusa): `System.exit`, `Runtime`, `ProcessBuilder`, arquivos, rede, `Thread.sleep`, reflexão.

**Regras do `CODIGO` (`esqueleto`, `etapas` e `solucaoReferencia`)**
- `public class Main` com `main`; lê de `System.in` (pode usar `Scanner`) e escreve em
  `System.out`. Diferente do `codigoFonte` dos outros tipos (onde `System.in` é proibido),
  aqui a entrada do usuário é o coração do exercício.
- **`esqueleto` é opcional (fading — EVOLUCAO-3 E3-4):** o apoio diminui conforme a
  dificuldade e o progresso. Quando presente, vale tudo que já valia (abaixo);
  quando ausente, o editor abre vazio e o problema é resolvido a partir do enunciado.
  Problemas reais (lote E3-4 e futuros) nascem **sem** esqueleto — a decomposição vem
  das `etapas`, das dicas e do enunciado em linguagem natural.
- **`etapas` é opcional (só no CODIGO):** lista de 2 a 8 textos não vazios com os passos
  do algoritmo. O frontend exibe as etapas embaralhadas para o aluno ordenar
  ("Planeje o algoritmo") antes de escrever o código — **sem correção**: o plano do
  aluno vale em qualquer ordem (todo algoritmo válido pode ter outra sequência de
  etapas) e nada de etapas entra em resposta ou gabarito (R9 intocado).
- **Compatível com Java 13** — o Judge0 CE só oferece OpenJDK 13.0.1 (`language_id` 62),
  embora a stack do site seja Java 21. Proibidos: `record` (16), text blocks (15), switch
  expressions (14), pattern matching para `instanceof` (16). Permitidos: `var` (10),
  `List.of` (9), streams, `String.repeat` (11). O validador compila a referência com
  `javac --release 13` para garantir isso.
- Determinístico, sem dependências externas, sem threads.
- Tamanho: esqueleto até 40 linhas (quando presente); solução de referência até 60.
- Proibidos nos dois (o validador recusa): `System.exit`, `Runtime`, `ProcessBuilder`,
  arquivos, rede, `Thread.sleep`, reflexão. No código digitado pelo usuário, esses limites
  são garantidos pelo sandbox (isolate: sem rede, escrita só dentro do `/box`, limites de
  CPU/wall time e memória) — o backend não analisa o código.

**Regras do `DIAGNOSTICO` e do `CORRIJA` (EVOLUCAO-3 E3-5 — depuração com erro real)**
- `DIAGNOSTICO`: o `codigoFonte` (com bug) segue as regras dos outros tipos que o
  têm (`class Main`, sem `System.in`, determinístico, até 12 linhas no N1 e 25 nos
  demais, proibidos do validador) e precisa **arremessar uma exceção de verdade** —
  o validador roda o código e exige `ERRO_EXECUCAO`. A `pilha` é o stack trace real
  (o autor copia da execução; o validador confere): deve conter a linha da exceção
  (`Exception in thread "main" ...`) e todos os frames `at Main...` — frames de
  `java.base` são opcionais. As opções A–D são **causas** (texto livre); a correção
  é a da múltipla escolha (`resposta.id == respostaCorreta`). O código é exibido ao
  lado da pilha — ler traço × código é a habilidade treinada.
- `CORRIJA`: o `codigoFonte` (com bug) é o **ponto de partida do editor** (público)
  e segue as regras do `codigoFonte` do CODIGO (`class Main`, `System.in` permitido
  — os casos têm stdin, até 40 linhas, Java 13, proibidos do CODIGO). Os `casos`
  têm o mesmo contrato do CODIGO (`entrada`, `saidaEsperada`, `visivel`; ≥1
  visível). A `solucaoReferencia` é obrigatória (fica só no gabarito do validador —
  nunca vai a público; revelada ao aluno só depois de responder, no padrão de
  `codigoReferencia` do CODIGO). **Não** usa `esqueleto` nem `etapas`. O validador
  exige: o código com bug compila com `--release 13`, termina e falha em ≥1 caso
  visível (testes falhando de verdade); a referência passa em todos. A correção é a
  do CODIGO: `/execucoes` roda os casos visíveis (botão Executar) e `/respostas`
  roda todos no Judge0 — correto só se todos passarem.

**Rastreio passo a passo (`rastreio` — EVOLUCAO-3 E3-6)**
- Campo opcional de `SAIDA_DO_CODIGO` (por ora só N1-M05 tem): lista de 2 a 40
  passos em ordem **cronológica** — laço pode revisitar a mesma linha. Cada
  passo: `linha` (a linha, 1-based, do `codigoFonte` executada no passo),
  `explicacao` (o que aconteceu; não cita letras de opção), `estado` (valores
  das variáveis em escopo **depois** de executar aquela linha — em linha de
  cabeçalho `for`: os valores na checagem daquela volta; variável que saiu do
  bloco não aparece) e `saidaAcumulada` (tudo que foi impresso até ali;
  string vazia vale).
- **Sem correção**: o frontend exibe um stepper ("Passo anterior/Próximo
  passo") com destaque da linha no código, tabela de variáveis, saída até
  agora e a explicação do passo — apoio de aprendizado; nada de `rastreio`
  entra em resposta ou gabarito (R9 intocado, igual `etapas` do E3-4).
- Validador (R15): `rastreio` só é permitido em `SAIDA_DO_CODIGO`; `linha`
  tem de estar dentro do arquivo, as variáveis de `estado` têm de existir no
  código e a `saidaAcumulada` cresce monotonicamente — **a última bate com a
  execução real** (normalizada). Os traços são gerados por script (simulação
  do subconjunto de Java dos exercícios), com conferência cruzada contra a
  execução real — nada de cabeça.

**Regras das alternativas**
- Sempre 4 (A–D). Cada errada precisa corresponder a **um engano plausível**; tamanhos parecidos.
- Proibido "todas as anteriores", "nenhuma das anteriores", "A e B".
- Distribua a letra correta: nenhuma acima de 45% no arquivo (o validador avisa).

## 6. Regras de jogo (fonte única da verdade; o backend implementa exatamente isto)

**6.1 Estados do módulo:** `BLOQUEADO`, `DISPONIVEL`, `EM_ANDAMENTO`, `CONCLUIDO`.
- `N1-M01` começa `DISPONIVEL`. O módulo seguinte fica `DISPONIVEL` quando o anterior está `CONCLUIDO`.
- O `NX-BOSS` fica `DISPONIVEL` quando **todos** os módulos do nível estão `CONCLUIDO`.
- O primeiro módulo do nível seguinte fica `DISPONIVEL` quando o `NX-BOSS` do nível anterior está `CONCLUIDO`.
- `EM_ANDAMENTO` = disponível com ao menos 1 resposta registrada.

**6.2 Conclusão do módulo**
1. Todos os exercícios **regulares** do módulo respondidos ao menos uma vez; **e**
2. considerando o **último resultado** de cada regular, **≥ 80%** corretos. Então o **boss do módulo** é liberado; **e**
3. no boss (5 exercícios seguidos, sem dicas): **≥ 4 de 5** certos. Aprovado: módulo `CONCLUIDO` (+50 XP).
4. Reprovou no boss: pode tentar de novo **no dia seguinte** ou depois de **rever 5 itens** do Caderno de erros.

**6.3 Boss de nível:** 10 exercícios, sem dicas, aprovado com **≥ 7 de 10** (+200 XP). Reprovou: mesma regra de nova tentativa.

**6.4 Próximo exercício regular (adaptativo)** — implementar de forma pura e testada:
- `alvo` começa em 1. Depois de 2 acertos seguidos: `alvo+1` (máx. 5). Depois de 2 erros seguidos: `alvo-1` (mín. 1). Zere as sequências ao mudar o alvo.
- Candidatos = regulares **nunca respondidos** + regulares cujo último resultado foi erro **e** que tiveram ao menos 2 outros exercícios respondidos desde então (reforço espaçado).
- Escolha o candidato com menor `|dificuldade - alvo|`; empate: menor `ordem`. Sem candidatos: não há próximo regular (`204`).

**6.5 XP por resposta**
`base`: d1 = 10 · d2 = 15 · d3 = 25 · d4 = 40 · d5 = 60.
`xp = base × fator_tentativa × fator_dicas × fator_boss × fator_streak`, arredondado para baixo.
- `fator_tentativa`: 1,0 se certo na 1ª tentativa daquele exercício; 0,5 se certo em tentativa posterior; 0 se errou.
- `fator_dicas`: `max(0,25; 1 − 0,25 × dicasUsadas)`.
- `fator_boss`: 1,5 em exercício boss; 1,0 nos demais.
- `fator_streak`: `1 + min(0,5; 0,10 × diasDeStreak)`.
- Bônus fixos: módulo concluído +50; nível concluído +200.

**6.6 Nível do jogador:** XP total necessário para o nível `L` = `50 × L × (L − 1)` (L1 = 0, L2 = 100, L3 = 300, L4 = 600, L5 = 1000...). O nível é o maior `L` cujo mínimo foi atingido.

**6.7 Streak:** conta o dia (fuso `America/Sao_Paulo`, configurável) em que houve **ao menos 1 resposta**. Se o último dia estudado foi ontem: `+1`; se foi hoje: mantém; caso contrário: volta a `1`. Guardar também o maior streak.

**6.8 Revisão espaçada (Leitner):** caixas 1 a 5 com intervalos de 1, 3, 7, 14 e 30 dias.
- Errou qualquer exercício (em qualquer contexto): entra/volta para a **caixa 1**, próxima revisão = hoje + 1 dia.
- Acertou na revisão: sobe uma caixa e a próxima revisão = hoje + intervalo da nova caixa. Acertou estando na caixa 5: o item sai da revisão (dominado).
- A revisão diária entrega até **10** itens com `proxima_revisao <= hoje`, mais antigos primeiro, misturando módulos.

**6.9 Dicas:** 3 por exercício, reveladas em ordem; cada uma reduz o XP (fator em 6.5). Boss não tem dicas.

**6.10 Teste de nivelamento (opcional, Fase 6):** 10 questões d3–d4 do módulo; ≥ 9 certas marcam o módulo `CONCLUIDO` sem o bônus de XP de módulo.

## 7. Conquistas

| Código | Título | Condição |
|---|---|---|
| `PRIMEIRO_PASSO` | Primeiro passo | responder o 1º exercício |
| `CEM_EXERCICIOS` | Maratonista | 100 exercícios respondidos |
| `QUINHENTOS` | Veterano | 500 exercícios respondidos |
| `SEQ_3` | Pegando o ritmo | streak de 3 dias |
| `SEQ_7` | Semana de fogo | streak de 7 dias |
| `SEQ_30` | Hábito de ferro | streak de 30 dias |
| `DEZ_SEGUIDOS` | Em chamas | 10 acertos seguidos |
| `SEM_DICAS` | Sem muletas | concluir um módulo sem usar nenhuma dica |
| `RASTREADOR` | Rastreador | 20 acertos em `SAIDA_DO_CODIGO` |
| `CACADOR_DE_BUGS` | Caçador de bugs | 20 acertos em `ACHE_O_BUG` |
| `MODULO_1` | Módulo concluído | concluir o 1º módulo |
| `PERFEICAO` | Perfeição | 5 de 5 em um boss de módulo |
| `RESILIENTE` | Resiliente | acertar um exercício que já errou 3 vezes |
| `REVISOR` | Revisor | 50 itens acertados na revisão |
| `NIVEL_1` … `NIVEL_5` | Nível N concluído | concluir o boss do nível N |

## 8. O que o mercado pede (base da seleção de tópicos)

Levantamento feito em vagas brasileiras de Java (Indeed, CI&T, Accenture e outras) e em guias de entrevista de 2026. Resumo:

- **Júnior:** Java 8+ e Spring Boot, APIs REST, JPA/Hibernate, SQL e bancos relacionais, Git, e noções de testes (JUnit/Mockito) e Clean Code.
- **Pleno:** microsserviços, Docker, CI/CD, testes (JUnit 5, Mockito, Testcontainers), Spring Security, mensageria (Kafka, RabbitMQ), bancos SQL e NoSQL, nuvem, SOLID e padrões de projeto, cache com Redis.
- **Sênior:** Kafka avançado (tópicos, partições, consumer groups, DLQ), observabilidade (logs, métricas, tracing), DDD e arquitetura hexagonal, TDD, AWS, resiliência e performance de API, OAuth2/OIDC, code review e mentoria, e uso de IA no dia a dia com padrão de qualidade.
- **Entrevistas:** Collections é o tópico mais cobrado; Java 17–21 (records, sealed classes, pattern matching, virtual threads) aparece cada vez mais; para sênior, JVM/GC, concorrência avançada e system design.

Fontes consultadas (dezembro de 2026):
- https://br.indeed.com/q-java-junior-vagas.html e https://br.indeed.com/q-java-spring-boot-developer-vagas.html
- https://jobs.lever.co/ciandt/387f1f26-b175-4da6-993f-7ed83d597bb0 (sênior: TDD, DDD, hexagonal)
- https://jobs.lever.co/bv/7f603308-47b2-41a4-8cbd-e8b1d8ae6f33 (sênior: Kafka, CI/CD, observabilidade)
- https://jobs.lever.co/jobgether/95eca220-3861-459f-94d3-2dcc5f48b980 (Kafka avançado, DDD, CQRS)
- https://jobs.lever.co/ciandt/989677cc-9d10-4108-9684-5e918ddb23b3 (OWASP, JUnit, Mockito)
- https://job-boards.greenhouse.io/vagasinternas/jobs/7528397003 (performance de API, AWS)
- https://www.datacamp.com/blog/java-interview-questions
- https://hackajob.com/talent/technical-assessment/java-technical-interview-preparation-guide
- https://www.scaler.com/blog/must-have-java-developer-skills/

## 9. Cartões de teoria e contexto de mercado (evolucao-1 — "estudo que cola")

Aprovado pelo Jorge em 2026-12-27 (`docs/PLANO-EVOLUCAO.md`, fase 1). Objetivo: **retenção** —
além dos exercícios, cada módulo ganha flashcards de teoria girando no **mesmo motor de
revisão espaçada** (seção 6.8), porque memorizar conceitos é o ponto difícil do estudo diário.

### 9.1 O que é um cartão

O **cartão de teoria** (`cartao`) é um flashcard com pergunta na frente e resposta no verso
(sem código, sem alternativas). Treina **memorização e recordação** dos conceitos do módulo
(ex.: "O que a palavra-chave `static` faz?"). **Não é exercício**: não tem `tipo`, dica nem
dificuldade, não conta para a conclusão do módulo (seções 6.1/6.2) nem para a mistura do
seção 3, e não entra no adaptativo da seção 6.4.

### 9.2 Contrato do JSON do cartão (chave `cartoes` no arquivo do módulo)

| Campo | Obrigatório | Regra |
|---|---|---|
| `codigo` | sim | `NX-MYY-C##` (## = 01 a 99), único, começa com o código do módulo; nunca colide com exercício (`NX-MYY-NNN`) |
| `pergunta` | sim | lado da pergunta; mínimo 10 caracteres; termina com interrogação |
| `resposta` | sim | lado da resposta; mínimo 10 caracteres. **Nunca vai ao frontend antes de o usuário responder** (R9); só é revelada em `POST /api/cartoes/{codigo}/resposta` |
| `conceitos` | sim | 1 a 4 conceitos (mesma regra dos exercícios) |

- Recomendado de **5 a 10 cartões por módulo**; a chave é opcional.
- **Só módulos NORMAL** têm cartões (módulos `NX-BOSS` não têm).
- O validador confere formato, unicidade e mínimos; cartão não tem código compilável.

### 9.3 `contextoMercado` (por módulo)

Texto livre opcional no arquivo do módulo: **onde esse conteúdo aparece em vaga de verdade**
(com base na seção 8 e na pesquisa de `docs/PLANO-EVOLUCAO.md` seção 2). Ex.: no módulo de
JPA, "vaga júnior raramente pede 'sabe JPA/Hibernate' sem cobrar isso; problema N+1 é clássico
de entrevista". O frontend exibe num cartão da tela do módulo. Não afeta regra de jogo.

### 9.4 Revisão dos cartões (Leitner reaproveitado, seção 6.8)

Mesmas caixas (1 a 5) e intervalos (1, 3, 7, 14 e 30 dias), com **autoavaliação**: o usuário
vira o cartão e declara "errei" ou "acertei".

- Cartão novo (nunca respondido): primeira resposta **errada** → caixa 1 (revisão em 1 dia);
  primeira resposta **certa** → caixa 2 (3 dias). Errar cartão de caixa 2 a 5 → volta à caixa 1.
- Acertou na revisão: sobe uma caixa; próxima revisão = hoje + intervalo da nova caixa.
  Acertou estando na caixa 5: o cartão sai da revisão (**dominado**).
- Responder cartão **não dá XP** (ferramenta de retenção; XP continua sendo dos exercícios)
  mas **conta como dia de estudo para o streak** (seção 6.7: "ao menos 1 resposta").
- Sem dicas, sem boss, sem afetar desbloqueio ou conclusão de módulo.

### 9.5 Dose diária e resumo semanal

- **Modo dia a dia** (frontend, rota "Hoje", composto por chamadas existentes): cartões de
  hoje (`GET /api/cartoes/hoje`, até 10: vencidos mais antigos primeiro + **novos** de módulos
  já iniciados pelo usuário — sem nenhum iniciado, de `N1-M01`) + revisão de exercícios
  (`GET /api/revisao/hoje`) + **desafio do dia** (`GET /api/desafio-do-dia` — problema de
  síntese diário, d5 misto dos módulos disponíveis, com sequência de desafios; E3-7, doc 05
  §4.3) + 3 a 5 exercícios novos do módulo em andamento (`GET /api/modulos/{codigo}/proximo`)
  + o boss do módulo como "prática de hoje" quando liberado e não aprovado.
- **Resumo semanal** (`GET /api/recap/semanal`): respostas e acertos dos últimos 7 dias
  (comparado aos 7 anteriores), módulo mais forte, mais fraco e foco da próxima semana.
- **Medidor de empregabilidade** (só frontend): mapeia módulos concluídos → habilidades de
  vaga júnior (seção 8) e mostra o percentual coberto. Sem mudança de backend.

## 10. Tutor de IA (E3-8 — "o grande professor dentro do site")

- **Papel**: tutor, nunca oráculo. Quando o aluno trava, a IA faz **perguntas
  socráticas** sobre o exercício (nunca a resposta); após um erro, explica o engano
  em linguagem simples, ancorada no `erroComum`/`explicacao` (já públicos depois de
  responder — R9; contrato em doc 05 §4.4).
- **"Travei"** fica disponível na fase normal; em **boss** não há tutor (mesmo
  espírito das dicas — §6: boss não tem apoio).
- **Fallback offline primeiro** (decisão do Jorge, 2026-12-31): banco curado de
  perguntas socráticas por tipo; a IA de verdade (endpoint local compatível com
  OpenAI) só entra quando existir chave no `.env` (`TUTOR_*`). IA fora do ar →
  fallback OFFLINE — o site funciona sempre.
- **Guardas (espírito do R9)**: nunca revelar `respostaCorreta`/`codigoCorrigido`/
  `saidaEsperada`/casos ocultos; se a resposta fosse sair, responder em forma de
  pergunta; guarda anti-spoiler de saída (literal de gabarito na resposta da IA é
  substituída pela versão offline) e teste automatizado com tentativa de spoiler
  ("me dá a resposta").
- **Rate limit e privacidade**: 10 requisições/min por usuário; o teor da conversa
  nunca vai para log (doc 05 §4.4/§7).
- **"Minha IA" (aba Tutor, pedido do Jorge 2026-12-31)**: a pessoa pode
  guardar a própria IA (URL/chave/modelo em `config_ia`, V9) e ela tem
  prioridade sobre o `.env` do site; a chave é *write-only* (nunca volta ao
  frontend nem vai para log). Quem não configura nada continua com o fluxo
  offline/global de sempre. Contrato: doc 05 §4.4.

## 11. Mini-projetos guiados (E3-9 — início da Fase 3 Portfólio)

A Fase 3 do PLANO-EVOLUCAO ("portfólio que abre vaga") pede 5 projetos capstone,
um por nível, mais a seção "Meus projetos" no perfil. O E3-9 entrega o **início**
dessa fase: **um projeto guiado por mundo**. O projeto é construído pelo aluno
**na máquina dele** (artefato de portfólio: código que roda + teste + README
explicando decisões); o site **guida com passos, registra o progresso e avalia com
o checklist do recrutador** ("roda? tem teste? README explica?"). Sem execução de
código do aluno no servidor (R8).

### 11.1 Os 5 projetos

| Mundo | Projeto | O que pratica |
|---|---|---|
| N1 | App de tarefas no console | laços, métodos, strings, arrays |
| N2 | Sistema de biblioteca | POO + collections + exceções + persistência em arquivo |
| N3 | VagaTrack — API REST de acompanhamento de vagas | Spring Boot + JPA + PostgreSQL + Flyway + testes + Docker + README |
| N4 | VagaTrack, agora em produção | SOLID, padrões, CI com GitHub Actions, cache |
| N5 | VagaTrack em escala | distribuição, resiliência, observabilidade |

### 11.2 Contrato do JSON do projeto (`conteudo/projetos/`)

Um arquivo por projeto (`PRJ-N{mundo}-01.json`), formato chapado como os arquivos
de módulo:

```json
{
  "nivel": "N1",
  "codigo": "PRJ-N1-01",
  "titulo": "App de tarefas no console",
  "resumo": "Construa um app de console que gerencia tarefas: adicionar, listar, marcar como feita e remover.",
  "passos": [
    {
      "ordem": 1,
      "titulo": "Projeto e menu",
      "instrucao": "Crie o projeto com uma classe principal que mostra um menu e roda em laço até o aluno escolher sair.",
      "criterio": "O app compila, mostra o menu e só sai quando o aluno manda."
    }
  ]
}
```

Regras cobradas por `ferramentas/validar_conteudo.py`: `codigo` casa com
`PRJ-N\d-\d{2}` e começa com o prefixo do mundo; `nivel` existe no catálogo;
`titulo` ≤ 120 e `resumo` ≤ 400; `passos` de 3 a 12 com `ordem` consecutiva a
partir de 1; cada passo com `titulo` (≤ 120), `instrucao` (≤ 1200) e `criterio`
(≤ 400) não vazios. **Sem gabarito**: projeto não tem `gabarito` — tudo é
orientação (R9 não se aplica). A pasta `projetos/` é separada dos arquivos de
módulo: o importador não a varre como exercícios (contrato no doc 05 §2.2/§4.5;
decisões em DECISOES).

### 11.3 Progresso, desbloqueio e portfólio

O projeto de um mundo fica disponível quando **o mundo está liberado na trilha**
(N1 sempre; N2+ exige o BOSS do mundo anterior CONCLUÍDO — mesma regra do §6.1
para o primeiro módulo do nível). Status: BLOQUEADO, DISPONIVEL (0 passos),
EM_ANDAMENTO (parcial) e CONCLUIDO (todos os passos). Os passos são marcados
**em ordem** (o passo N exige o N-1 concluído). Projeto não dá XP nem mexe no
streak. O checklist do recrutador (3 perguntas booleanas) fica salvo por
projeto; `prontoParaPortfolio` = todos os passos + três "sim" no checklist. A
seção "Meus projetos" do perfil mostra os projetos não bloqueados.
