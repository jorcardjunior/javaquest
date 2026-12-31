-- EVOLUCAO-3 E3-2 (calibracao): confianca declarada antes do "Verificar".
-- Coluna nulavel: pedidos antigos, sem o campo, seguem validos (doc 05, secao 4).
-- Mantenha sincronizado com o doc 05-DADOS-E-API.
alter table tentativa add column confianca smallint;
alter table tentativa
  add constraint tentativa_confianca_faixa check (confianca is null or confianca between 1 and 3);
