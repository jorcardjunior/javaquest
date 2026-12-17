# DECISÕES — JavaQuest

> Registre aqui toda decisão técnica que não estava especificada ou que desviou do especificado.
> Formato: data — fase — decisão — motivo — alternativa descartada.

## Decisões já tomadas (fixas)

- Schema próprio `javaquest` no PostgreSQL; nunca usar o schema `public` (que pode conter dados de outros projetos).
- Schema gerenciado só por Flyway; `spring.jpa.hibernate.ddl-auto=validate`.
- Gabarito separado do conteúdo público no banco (`publico` / `gabarito`, ambos `jsonb`).
- MVP com **um único usuário** (id fixo), mas todas as tabelas já têm `usuario_id` para permitir autenticação depois.
- Sem Lombok. DTOs como `record`.
- Conteúdo em arquivos JSON versionados no Git; importação idempotente por `codigo`.

## Decisões da execução

- 2026-12-16 — F0 — Versão do Spring Boot fixada em **4.2.0** (sem sufixo `.RELEASE`) — o
  `start.spring.io` devolveu o `pom.xml` com `4.2.0.RELEASE`, que **não existe** no Maven Central
  (HTTP 404 em `spring-boot-starter-parent-4.2.0.RELEASE.pom`); o metadata de `repo.maven.apache.org`
  lista `4.2.0` (publicado em 2026-11-19). Alternativa descartada: usar `4.2.0.RELEASE`.
- 2026-12-16 — F0 — Pacote do `@WebMvcTest` em Spring Boot 4:
  `org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest` (o de Spring Boot 3,
  `org.springframework.boot.test.autoconfigure.webmvc`, não existe mais). Confirmado com
  `ZipFile` sobre `spring-boot-webmvc-test-4.2.0.jar`.
- 2026-12-16 — F0 — Porta HTTP: `server.port=${SERVER_PORT:8080}` e proxy do Vite com
  `target: process.env.VITE_API_TARGET ?? 'http://localhost:8080'` — a porta 8080 desta máquina
  está ocupada pelo serviço `AgentService.exe` (MiniTool ShadowMaker), que o Spring não consegue
  substituir. O padrão continua 8080 (contrato do doc 05); a variável só permite rodar em outra
  porta. Alternativa descartada: fixar 8081 no arquivo (foge do contrato).
- 2026-12-16 — F0 — Banco de **desenvolvimento/verificação**: PostgreSQL 17 em container Docker
  (`javaquest-pg`, porta 5432), com o `.env` (não versionado) apontando para ele. O contrato do
  código não mudou: quando o `.env` do Supabase estiver pronto, basta substituir as três
  variáveis. Aprovado pelo usuário nesta sessão.
- 2026-12-16 — F0 — Pacotes do backend: `web` (controllers, DTOs de API, tratador de problemas),
  `servico` (services e exceções de domínio); `dominio` e `repositorio` serão criados na F1.
  Motivo: o docs/ não define pacotes; escolhido o mais simples, com termos técnicos em inglês
  (R10).
- 2026-12-16 — F1 — Chaves compostas (`progresso_modulo`, `revisao_item`, `usuario_conquista`)
  mapeadas com `@IdClass` + campos básicos (`usuarioId`, `moduloCodigo`, …) e `@ManyToOne`
  **somente leitura** (`insertable = false, updatable = false`). Alternativa descartada:
  `@EmbeddedId` (consultas do Spring Data ficariam mais verbosas).
- 2026-12-16 — F1 — Colunas `jsonb` (`exercicio.publico`, `exercicio.gabarito`,
  `tentativa.resposta`) mapeadas como `String` com `@JdbcTypeCode(SqlTypes.JSON)`, como manda o
  doc 05. O `ddl-auto=validate` passou com essas colunas (Hibernate 7.4 + PostgreSQLDialect).
- 2026-12-16 — F1 — Derivação de query do Spring Data: `findAllByOrdem()` foi rejeitada na subida
  do contexto ("Method expects at least 1 arguments"); corrigido para `findAllByOrderByOrdem()`.
  Nenhum teste foi alterado ou desativado.
- 2026-12-16 — F1 — Migrações copiadas de `docs/sql/` para
  `backend/src/main/resources/db/migration/` com hash idêntico ao original (verificado com
  `Get-FileHash`). Nenhuma linha de SQL foi editada.
- 2026-12-16 — F2 — Jackson **3** (`tools.jackson.databind.*`) confirmado no classpath com
  `mvnw dependency:tree` (`tools.jackson.core:jackson-databind:3.1.8`); anotações continuam em
  `com.fasterxml.jackson.annotation`. `SeparadorDeGabarito` e `ConteudoImportador` usam só esse
  Jackson (`readTree`, `writeValueAsString`, `JsonNode.asString/asBoolean/asInt`, exceção não
  checada `JacksonException`). Alternativa descartada: `com.fasterxml.jackson.databind.ObjectMapper`
  (não está no classpath).
- 2026-12-16 — F2 — `ordem` do exercício **não existe** no JSON de conteúdo (o doc 03 define só
  `codigo`, `tipo`, `dificuldade`, …); o importador grava a posição do exercício no arquivo
  (1, 2, 3, …). Seguro porque o doc 03 manda "um arquivo por módulo". Alternativa descartada:
  pedir `ordem` no JSON (mudaria o contrato do conteúdo).
- 2026-12-16 — F2 — Divisão público/gabarito: `publico` é **whitelist**
  (`enunciado`, `codigoFonte`, `trecho`, `linguagem`, `opcoes`, `linhas`, `conceitos` +
  `dicasDisponiveis`); `codigo`, `tipo`, `dificuldade` e `boss` vão só para as colunas; **todo o
  resto vai para `gabarito`**, inclusive campos futuros que ainda não existam. Assim nada se perde
  e nada vaza. Alternativa descartada: lista fechada de campos do gabarito (um campo novo seria
  silenciosamente descartado).
- 2026-12-16 — F2 — O cabeçalho do arquivo de exercício (`nivel`, `titulo`, `descricao`) é
  **ignorado** na importação: `catalogo.json` é a fonte da verdade de níveis e módulos (o doc 03
  diz que ele é o catálogo). O `modulo` do cabeçalho é que liga o arquivo ao módulo, e o
  importador falha com mensagem clara se esse módulo não existir no catálogo.
- 2026-12-16 — F2 — Importação **só insere/atualiza** (upsert por `codigo`); exercício removido do
  conteúdo não é apagado do banco. Motivo: apagar em lote poderia quebrar `tentativa` e
  `revisao_item` de quem já respondeu. Alternativa descartada: sincronização com delete (fora do
  escopo da F2).
- 2026-12-16 — F2 — Construtores sem argumentos de `Nivel`, `Modulo` e `Exercicio` mudaram de
  `protected` para `public`: o importador (pacote `servico`) usa `findById(...).orElseGet(X::new)`
  e não enxerga construtor protegido de outro pacote. Alternativa descartada: fábrica estática
  `X.novo()` em cada entidade (mais código para o mesmo efeito).
- 2026-12-16 — F2 — `@Transactional` está em `ConteudoImportador.run()`: a importação inteira
  (catálogo + arquivos) é uma transação, e o `ApplicationRunner` chamado pela subida do Spring
  passa pelo proxy. O teste chama `importador.run(null)` justamente para atravessar o proxy.
  Atenção confirmada: `@SpringBootTest` **executa** os `ApplicationRunner` na subida do contexto.
- 2026-12-16 — F2 — Propriedade `app.conteudo.incluir-exemplos` só pode ser ligada por
  variável de ambiente (`APP_CONTEUDO_INCLUIR_EXEMPLOS=true`) ou `@DynamicPropertySource` no
  teste; o default do `application.properties` continua `false` como manda o doc 05. No
  desenvolvimento local, o backend roda com essa variável para ter os 9 exemplos no banco.


