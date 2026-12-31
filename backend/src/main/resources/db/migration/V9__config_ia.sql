-- JavaQuest: configuracao de IA por usuario para o tutor (aba Tutor -
-- pedido do Jorge, 2026-12-31; doc 05 secao 4.4).
-- A chave fica em texto puro no banco local do MVP; cifragem em repouso
-- entra com o deploy publico (Fase 5 - DECISOES). A chave nunca sai pela
-- API (write-only) nem vai para log (R11).
create table config_ia (
  usuario_id      bigint       primary key references usuario(id),
  api_url         varchar(500) not null,
  api_key         varchar(500),
  modelo          varchar(200) not null,
  atualizado_em   timestamptz  not null default now()
);
