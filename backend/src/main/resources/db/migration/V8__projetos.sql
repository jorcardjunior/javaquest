-- JavaQuest: mini-projetos guiados (doc 03, secao 11 — EVOLUCAO-3 E3-9).
-- Conteudo (projeto) + progresso e checklist do recrutador por usuario (projeto_progresso).
create table projeto (
  codigo        varchar(16) primary key,
  nivel_codigo  varchar(4)   not null references nivel(codigo),
  ordem         int          not null,
  titulo        varchar(120) not null,
  resumo        text         not null,
  passos        jsonb        not null,
  ativo         boolean     not null default true,
  unique (nivel_codigo, ordem)
);

create table projeto_progresso (
  usuario_id      bigint      not null references usuario(id),
  projeto_codigo  varchar(16) not null references projeto(codigo),
  passos          jsonb       not null default '[]'::jsonb,
  roda            boolean     not null default false,
  tem_testes      boolean     not null default false,
  readme_explica  boolean     not null default false,
  atualizado_em   timestamptz not null default now(),
  primary key (usuario_id, projeto_codigo)
);
