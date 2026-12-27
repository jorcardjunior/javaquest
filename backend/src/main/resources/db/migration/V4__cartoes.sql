-- JavaQuest: cartoes de teoria (doc 03, secao 9 — evolucao-1).
-- Conteudo (cartao) + revisao Leitner por usuario (cartao_revisao) + contexto de mercado (modulo.contexto_mercado).
-- A tabela de revisao de exercicios (revisao_item) fica intencionalmente intocada: PK/FK cobertos por testes.
create table cartao (
  codigo         varchar(16) primary key,
  modulo_codigo  varchar(12) not null references modulo(codigo),
  ordem          int         not null,
  publico        jsonb       not null,
  gabarito       jsonb       not null,
  ativo          boolean     not null default true,
  unique (modulo_codigo, ordem)
);

create table cartao_revisao (
  usuario_id       bigint      not null references usuario(id),
  cartao_codigo    varchar(16) not null references cartao(codigo),
  caixa            smallint    not null check (caixa between 1 and 5),
  proxima_revisao  date        not null,
  primary key (usuario_id, cartao_codigo)
);
create index idx_cartao_revisao_proxima on cartao_revisao(usuario_id, proxima_revisao);

alter table modulo add column contexto_mercado text;
