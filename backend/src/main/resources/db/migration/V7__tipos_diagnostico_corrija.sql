-- EVOLUCAO-3 E3-5 (depuracao com erro real): tipos novos DIAGNOSTICO (pilha
-- de execucao -> causa) e CORRIJA (consertar codigo com defeito + testes
-- falhando). Mudanca aditiva: alarga apenas o CHECK de exercicio.tipo, sem
-- tocar em nenhum dado.
-- Mantenha sincronizado com o doc 05-DADOS-E-API.
alter table exercicio drop constraint exercicio_tipo_check;
alter table exercicio
  add constraint exercicio_tipo_check check (tipo in
    ('MULTIPLA_ESCOLHA','VERDADEIRO_FALSO','SAIDA_DO_CODIGO','LACUNA',
     'ACHE_O_BUG','ORDENAR_LINHAS','CODIGO','DIAGNOSTICO','CORRIJA'));
