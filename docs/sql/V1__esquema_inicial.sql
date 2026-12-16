-- JavaQuest: esquema inicial (schema 'javaquest' criado pelo Flyway)
create table nivel (
  codigo      varchar(4)   primary key,
  ordem       int          not null unique,
  titulo      varchar(80)  not null,
  subtitulo   varchar(160),
  cor         varchar(9)   not null,
  faixa       varchar(40)
);

create table modulo (
  codigo        varchar(12)  primary key,
  nivel_codigo  varchar(4)   not null references nivel(codigo),
  ordem         int          not null,
  tipo          varchar(8)   not null check (tipo in ('NORMAL','BOSS')),
  titulo        varchar(120) not null,
  descricao     text,
  unique (nivel_codigo, ordem)
);

create table exercicio (
  codigo         varchar(16) primary key,
  modulo_codigo  varchar(12) not null references modulo(codigo),
  ordem          int         not null,
  tipo           varchar(24) not null check (tipo in
                   ('MULTIPLA_ESCOLHA','VERDADEIRO_FALSO','SAIDA_DO_CODIGO','LACUNA','ACHE_O_BUG','ORDENAR_LINHAS','CODIGO')),
  dificuldade    smallint    not null check (dificuldade between 1 and 5),
  boss           boolean     not null default false,
  publico        jsonb       not null,
  gabarito       jsonb       not null,
  ativo          boolean     not null default true,
  unique (modulo_codigo, ordem)
);
create index idx_exercicio_modulo on exercicio(modulo_codigo, boss, dificuldade);

create table usuario (
  id                   bigint generated always as identity primary key,
  nome                 varchar(80) not null,
  xp_total             int         not null default 0,
  streak_atual         int         not null default 0,
  maior_streak         int         not null default 0,
  ultimo_dia_estudo    date,
  meta_diaria          int         not null default 10
);

create table tentativa (
  id                  bigint generated always as identity primary key,
  usuario_id          bigint      not null references usuario(id),
  exercicio_codigo    varchar(16) not null references exercicio(codigo),
  correto             boolean     not null,
  resposta            jsonb       not null,
  dicas_usadas        smallint    not null default 0,
  tempo_ms            int,
  primeira_tentativa  boolean     not null,
  xp_ganho            int         not null default 0,
  criado_em           timestamptz not null default now()
);
create index idx_tentativa_usuario_ex on tentativa(usuario_id, exercicio_codigo, criado_em desc);

create table progresso_modulo (
  usuario_id     bigint      not null references usuario(id),
  modulo_codigo  varchar(12) not null references modulo(codigo),
  boss_aprovado  boolean     not null default false,
  concluido_em   timestamptz,
  primary key (usuario_id, modulo_codigo)
);

create table revisao_item (
  usuario_id        bigint      not null references usuario(id),
  exercicio_codigo  varchar(16) not null references exercicio(codigo),
  caixa             smallint    not null check (caixa between 1 and 5),
  proxima_revisao   date        not null,
  primary key (usuario_id, exercicio_codigo)
);
create index idx_revisao_proxima on revisao_item(usuario_id, proxima_revisao);

create table conquista (
  codigo     varchar(24) primary key,
  titulo     varchar(80) not null,
  descricao  varchar(200) not null,
  icone      varchar(40) not null
);

create table usuario_conquista (
  usuario_id       bigint      not null references usuario(id),
  conquista_codigo varchar(24) not null references conquista(codigo),
  obtida_em        timestamptz not null default now(),
  primary key (usuario_id, conquista_codigo)
);
