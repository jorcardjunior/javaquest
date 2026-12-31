-- EVOLUCAO-3 E3-3 (autoexplicacao): raciocinio do engano, preenchido depois
-- do erro (doc 05, secao 4.2). Colunas nulaveis: so a ultima tentativa
-- errada do usuario recebe; tentativas antigas ficam nulas.
-- Mantenha sincronizado com o doc 05-DADOS-E-API.
alter table tentativa add column autoexplicacao_opcao varchar(64);
alter table tentativa add column autoexplicacao_texto text;