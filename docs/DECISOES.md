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

_(nada ainda)_
