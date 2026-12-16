# 07 — PROMPT GERADOR DE EXERCÍCIOS (protocolo de lotes)

Use este protocolo nas **Fases 7 a 11**. Foi escrito para funcionar até com modelos pequenos: tarefa curta, formato fixo, verificação por máquina.

## 1. Regra de ouro

**Nunca escreva a saída esperada de cabeça.** Escreva o código, rode o validador e copie a saída real. O validador compila e executa o Java
e reprova gabarito errado, lacuna ambígua, bug inexistente e ordenação ambígua.

## 2. Preparação (uma vez por módulo)

1. Leia, em `docs/03-CURRICULO-DESAFIOS.md`: a linha do módulo (tópicos obrigatórios e meta), a mistura de tipos da seção 3,
   a escada de dificuldade (seção 4) e a distribuição do nível (seção 2).
2. Leia **dois exemplos** de `conteudo/exemplos/` do tipo que vai gerar.
3. Crie o arquivo `conteudo/nX/NX-MYY-slug.json` com o cabeçalho do módulo e `"exercicios": []`.
4. Faça o **plano do módulo** (uma tabela rápida, em `docs/plano-modulos/NX-MYY.md`): para cada exercício planejado, `codigo | tipo | dificuldade | conceito`.
   A tabela deve fechar a meta de quantidade, a mistura de tipos, a distribuição de dificuldade e os **5 boss** (2×d3, 2×d4, 1×d5; sem dicas).

## 3. Prompt de LOTE (repita até completar o plano)

> **Tarefa:** gerar o próximo lote de **5 exercícios** do módulo `NX-MYY` (`<título do módulo>`), seguindo o plano em `docs/plano-modulos/NX-MYY.md`.
>
> **Contexto:** o aluno é iniciante em Java (nível `<N>`). Os tópicos obrigatórios do módulo são: `<tópicos do doc 03>`.
>
> **Formato:** objetos JSON exatamente como em `conteudo/exemplos/` e na seção 5 do doc 03. Acrescente-os à lista `exercicios` do arquivo do módulo.
> Códigos sequenciais `NX-MYY-NNN` a partir do último existente.
>
> **Para cada exercício:**
> 1. Escolha **um** conceito e **uma** armadilha comum que iniciantes têm com ele.
> 2. Escreva o código (se o tipo exigir) com as regras do doc 03: `public class Main`, determinístico, sem entrada, curto.
> 3. Escreva as 4 alternativas: **cada errada = um engano real** (anote em `erroComum`). Tamanhos parecidos. Sem "todas as anteriores".
> 4. Escreva 3 dicas: 1ª sutil (aponta onde olhar), 2ª média (nomeia o conceito), 3ª direta (quase entrega, **sem** dar a resposta pronta).
> 5. Escreva a explicação: o **porquê** em 1–3 frases, em português do Brasil, sem citar letras de opção.
> 6. Varie a letra correta: nesse lote, nenhuma letra pode ser a correta em mais de 2 exercícios.
>
> **Depois de gravar o lote**, rode `python3 ferramentas/validar_conteudo.py conteudo/nX/NX-MYY-slug.json`.
> Se houver erro, **corrija o exercício apontado** (nunca o validador) e rode de novo, até `APROVADO`.
> Mostre a saída final do validador e liste os códigos criados. **Não** gere o lote seguinte antes de `APROVADO`.

## 4. Receitas por tipo (como pensar cada um)

**SAIDA_DO_CODIGO.** Código curto onde **uma regra do Java** muda o resultado (divisão inteira, `==` x `equals`, `i++` x `++i`, escopo, short-circuit).
Distratores = o resultado de quem aplica a regra errada. Garanta que as 4 saídas sejam diferentes entre si.

**LACUNA.** Uma única `___`. Escolha o ponto que testa o conceito (operador, limite do laço, tipo de retorno, palavra-chave).
Os 3 distratores precisam **falhar de verdade** (compilação ou saída diferente). O validador confere.

**ACHE_O_BUG.** Parta do código **correto** e introduza **um** defeito de uma linha (`>` por `>=`, `=` por `==`, índice `<=` `length`, esquecer `break`...).
Mantenha o mesmo número de linhas e mude **só** a linha do bug. O comportamento errado precisa ser observável na saída.
As 4 opções são "Linha N" plausíveis (linhas com lógica, não só `}`).

**ORDENAR_LINHAS.** Moldura (`class Main`/`main`) fixa com `//__LINHAS__`. Use 4 a 6 linhas **com dependência entre vizinhas**
(declarar antes de usar, abrir antes de fechar, impressão por último). O validador testa as trocas de vizinhas: se alguma troca ainda funciona, a ordem é ambígua; reescreva.

**MULTIPLA_ESCOLHA.** Para conceito e decisão ("qual a causa do erro?", "qual status HTTP?", "qual estrutura usar?"). Em módulos de framework use `trecho` + `linguagem` (não compila).
Se usar `codigoFonte`, ele é executado e verificado.

**VERDADEIRO_FALSO.** Afirmação precisa, que não dependa de interpretação. Para "compila ou não", use `codigoFonte` + `deveCompilar`.
Metade das afirmações do módulo deve ser falsa.

## 5. Escrita de enunciado e explicação

- Enunciado: uma pergunta clara. Evite negações duplas. Não repita na pergunta o que o código já mostra.
- Explicação: começa pela **regra** ("Divisão entre `int` resulta em `int`"), depois aplica ao caso, depois (se couber) cita o engano comum.
- Tom: gentil e direto. Nada de "óbvio", "simples", "trivial".
- Termos técnicos mantidos em inglês quando são o nome oficial (`HashMap`, `Optional`); resto em português.

## 6. Conteúdo que exige cuidado extra

- **Fatos do ecossistema (Spring, Hibernate, Kafka, AWS...):** só afirme o que você conseguir confirmar na documentação oficial **da versão atual**.
  Na dúvida, reformule a pergunta para algo conceitual e estável, ou descarte. Anote a fonte em `origem` quando for um comportamento específico de versão.
- **Concorrência e JVM:** não use código com resultado dependente de agendamento de threads, GC ou tempo. Prefira perguntas conceituais (MC/VF) ou código determinístico (`join`, `CountDownLatch`).
- **Plágio:** não copie enunciados de sites, livros ou bancos de questões. Crie exemplos próprios, com seus próprios nomes e valores.
- **Atualidade:** use Java 21 (records, switch com `->`, `var`) quando for natural, mas ensine também o "jeito antigo" que as vagas ainda cobram.

## 7. Fechamento de módulo e de nível

**Módulo:** rodar o validador em `conteudo/nX/`; conferir no relatório as contagens por tipo e se a letra correta não passa de 45%; atualizar a tabela do `PROGRESSO.md`.

**Nível:** gerar o **boss do nível** (`NX-BOSS`, 10 exercícios, sem dicas, d3 a d5, misturando todos os módulos),
rodar o validador na pasta inteira, executar a **auditoria** (doc 06, seção 4) com outra IA, corrigir críticos e importantes.

## 8. Metas por nível (do doc 03)

| Nível | Módulos | Por módulo | Boss de nível |
|---|---|---|---|
| N1 | 9 | 15 (10 regulares + 5 boss) | 10 |
| N2 | 11 | 14 (9 + 5) | 10 |
| N3 | 10 | 12 (7 + 5) | 10 |
| N4 | 10 | 12 (7 + 5) | 10 |
| N5 | 11 | 10 (5 + 5) | 10 |
