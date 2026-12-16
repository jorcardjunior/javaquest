# JavaQuest — pacote de prompts e especificações (LEIA PRIMEIRO)

Este pacote tem tudo para uma IA construir, **em fases pequenas e verificáveis**, um site gamificado de lógica de programação e Java
(do iniciante ao sênior), enquanto você estuda. Ele foi montado para que mesmo uma IA mais fraca não se perca: cada fase tem
critérios de aceite por comando, e o conteúdo dos exercícios é **conferido por máquina** (o Java é compilado e executado de verdade).

## O que tem dentro

```
AGENTS.md                      ← PROMPT MESTRE (regras R1–R15). Vai na RAIZ do repositório
docs/
  02-ROADMAP-FASES.md          ← as 14 fases (F0 a F13), com passos e aceite
  03-CURRICULO-DESAFIOS.md     ← 5 níveis, 51 módulos, 689 exercícios, regras de jogo, conquistas, mercado
  04-DESIGN-UX.md              ← identidade visual, tokens, telas, acessibilidade, microcopy
  05-DADOS-E-API.md            ← esquema do banco, API, DTOs
  06-QUALIDADE-E-VERIFICACAO.md← falhas típicas de IA, auditorias, o que VOCÊ confere
  07-PROMPT-GERADOR-DE-EXERCICIOS.md ← protocolo de lotes para criar os exercícios
  PROGRESSO.md, DECISOES.md, BLOQUEIOS.md  ← memória do projeto (a IA atualiza)
  sql/                         ← V1, V2, V3 prontos para o Flyway
conteudo/
  catalogo.json                ← níveis e módulos
  exemplos/                    ← 9 exercícios modelo, já aprovados pelo validador
ferramentas/
  validar_conteudo.py          ← compila e roda o Java dos exercícios e reprova erros
```

## Como usar (6 passos)

1. **Crie a pasta do projeto** (por exemplo `javaquest/`) e copie **todo** o conteúdo deste pacote para a raiz dela. Rode `git init`.
2. **Instale:** JDK 21, Node.js LTS, Python 3.9 ou mais novo, Git. (Docker só será necessário na Fase 12, que é opcional.)
3. **Crie o `.env`** na raiz com `DB_URL`, `DB_USER` e `DB_PASSWORD` do **Session pooler** do seu projeto Supabase (modelo no `docs/05-DADOS-E-API.md`).
   **Não cole esse arquivo em chat nenhum.** A IA usa um schema novo (`javaquest`) e não encosta no `public`, onde está a sua tabela do StreamVerse.
4. **Abra a pasta** na ferramenta de IA que for usar (Gemini CLI, Claude Code, VS Code com sua IA local etc.) e envie o **prompt de início**:

   ```
   Leia AGENTS.md e docs/PROGRESSO.md. Depois execute SOMENTE a próxima fase pendente descrita em
   docs/02-ROADMAP-FASES.md, seguindo o protocolo do AGENTS.md (regras R1 a R15). Ao final, entregue o
   RELATÓRIO FINAL no formato da seção 6 do AGENTS.md.
   ```
5. **Ao fim de cada fase:** leia o relatório (2 minutos) e faça a verificação humana da fase em `docs/06-QUALIDADE-E-VERIFICACAO.md`, seção 3 (5 minutos).
   Se estiver certo, abra uma sessão nova e envie o mesmo prompt de início. Se algo falhou, cole o relatório para a IA e peça para corrigir **só aquilo**.
6. **Conteúdo em paralelo (opcional, recomendado):** depois da Fase 2, outra sessão de IA pode criar os exercícios (Fases 7 a 11) enquanto a primeira constrói o app:

   ```
   Leia AGENTS.md e docs/07-PROMPT-GERADOR-DE-EXERCICIOS.md. Execute a Fase <7, 8, 9, 10 ou 11> (Nível <1 a 5>),
   módulo por módulo, em lotes de 5 exercícios, rodando o validador a cada lote. Não passe para o lote seguinte sem "APROVADO".
   ```

Sem acesso a arquivos (IA de chat comum)? Cole o `AGENTS.md` e, em seguida, só a seção da fase que ela vai fazer.
Se a IA "perder o fio", use o prompt de retomada em `docs/06-QUALIDADE-E-VERIFICACAO.md`, seção 7.

## Qual IA usar em cada coisa

| Parte | Recomendação |
|---|---|
| F0 a F3 (base e motor do jogo) | o **melhor modelo que você tiver**: é onde um erro de arquitetura custa caro |
| F4 a F6 (interface) | modelo bom; o design está especificado em detalhe |
| F7 a F11 (exercícios) | até um modelo menor consegue, porque o **validador** reprova erros; mas a **auditoria** (doc 06, seção 4) deve ser feita por **outra IA**, de preferência mais forte |
| F12 (editor com execução) | melhor modelo; envolve segurança |

## Seu papel (mínimo)

Você não precisa parar de estudar. Seu trabalho é: **(1)** mandar o prompt de início, **(2)** ler o relatório, **(3)** fazer a checagem de 5 minutos da fase,
**(4)** só então liberar a próxima. A checagem humana é a garantia de que a IA não está dizendo que funciona sem funcionar.

## O que eu verifiquei e o que NÃO

**Verificado (executado):**
- O `validar_conteudo.py` roda nos 9 exemplos (`APROVADO`) e **reprova** 10 defeitos plantados de propósito: gabarito errado, saída falsa, lacuna ambígua,
  ordem ambígua, bug inexistente, código proibido, explicação citando letra, dicas faltando, "compila?" errado e módulo fora do catálogo.
- Os exemplos foram compilados e executados com o JDK 21.
- Os SQLs (V1, V2, V3) passam em um parser de PostgreSQL. A sintaxe está validada; **não** foram executados em um banco.
- Os contrastes de cor do design foram calculados (todos acima de 4,5:1).
- O `catalogo.json` tem 5 níveis, 51 módulos e 5 chefes; as metas somam 689 exercícios.

**Não verificado:**
- O aplicativo em si ainda não existe: este pacote é o plano e as regras para construí-lo.
- Detalhes do **Spring Boot 4.2** (nomes de starters, Jackson 3) e do **Judge0** no seu Windows: as fases mandam conferir no projeto real e registrar em `DECISOES.md`/`BLOQUEIOS.md`.
- Os 689 exercícios ainda precisam ser escritos (Fases 7 a 11); só há 9 de modelo.

## Segurança do validador

`validar_conteudo.py` **compila e executa** o Java que está nos JSONs. Ele recusa chamadas perigosas e usa limite de tempo e memória, mas só rode conteúdo que
a sua IA gerou ou que você revisou.
