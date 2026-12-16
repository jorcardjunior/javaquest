# 06 — QUALIDADE E VERIFICAÇÃO

Objetivo: fazer com que **mesmo uma IA fraca** entregue algo correto, porque o trabalho é **cercado de verificações automáticas**
e de uma **segunda opinião** independente. Confiar na IA é bom; verificar por máquina é melhor.

## 1. Falhas típicas de IA e a contramedida de cada uma

| Falha comum | Como aparece | Contramedida neste projeto |
|---|---|---|
| Declara sucesso sem rodar | "Pronto, está funcionando!" sem saída de comando | **R4**: relatório exige a saída real; "NÃO VERIFICADO" é obrigatório quando não rodou |
| Inventa API/anotação/dependência | código que não compila, `import` inexistente | **R5**: consultar documentação; compilar a cada passo (**R3**) |
| Mistura versões (Spring Boot 2/3 x 4) | pacotes antigos (`javax.*`), Jackson errado | `AGENTS.md` seção 3 avisa; conferir o classpath real |
| Escreve muito de uma vez e se perde | 20 arquivos sem compilar | **R3**: máximo 3 arquivos por passo |
| Enfraquece teste para passar | `@Disabled`, `assertTrue(true)` | **R14**; revisão com `git diff` na auditoria |
| Esquece o contexto entre sessões | refaz ou desfaz trabalho | **R2**: `PROGRESSO.md` e `DECISOES.md` |
| Muda contrato (API/esquema) por conta própria | frontend e backend deixam de casar | docs 03 e 05 são a fonte única; mudança vai para `BLOQUEIOS.md` |
| Gabarito errado em exercício | "saída esperada" calculada de cabeça | **R15**: o validador compila e executa o Java; reprova divergências |
| Alternativas ruins | 3 distratores absurdos, "todas as anteriores" | regras do doc 03 + auditoria por IA independente |
| Vaza segredo | senha em `application.properties` ou commit | **R7** + `git grep` na definição de pronto |
| Loop de tentativas | repete o mesmo comando 20 vezes | **R13**: 3 falhas iguais → `BLOQUEIOS.md` e parar |

## 2. Camadas de verificação

1. **Máquina primeiro:** compilação, testes, `validar_conteudo.py`, `npm run build`, `npm test`.
2. **Evidência no relatório:** saída real dos comandos (últimas ~15 linhas).
3. **Auditoria independente** (outra IA ou sessão **sem** o contexto de quem construiu): usa o prompt da seção 4.
4. **Verificação humana mínima do Jorge** (5 minutos por fase), seção 3.

## 3. Verificação humana mínima (o que o Jorge confere sem ser especialista)

| Fase | O que olhar |
|---|---|
| F0 | `GET http://localhost:8080/api/saude` no navegador mostra `ok`; o site abre e mostra "API: ok" |
| F1 | No painel do Supabase, o schema `javaquest` tem as tabelas e o schema `public` continua como estava |
| F2 | `python ferramentas/validar_conteudo.py conteudo/` termina com **APROVADO** |
| F3 | Rodar o `docs/roteiro-api.http` no Thunder Client: respostas coerentes; erro devolve JSON de problema, não página de erro |
| F4–F5 | Abrir no **celular** (mesma rede) e responder 3 exercícios; ver se tudo cabe na tela |
| F6 | Errar de propósito 1 exercício e ver se ele aparece na Revisão; ver o XP e a sequência mudarem |
| F7–F11 | Fazer 10 exercícios sorteados do nível e anotar os que parecerem estranhos; mandar para a auditoria |

## 4. Prompt de AUDITORIA (use em outra IA, sem contexto prévio)

> Você é um revisor sênior de Java e de didática. Não escreva código novo. Receberá arquivos JSON de exercícios do JavaQuest
> e o documento `docs/03-CURRICULO-DESAFIOS.md`. Para **cada** exercício, avalie e liste **somente os problemas**:
>
> 1. **Correção técnica:** a resposta marcada é a única correta? Há mais de uma defensável? O enunciado é ambíguo?
> 2. **Distratores:** cada alternativa errada reflete um engano real? Alguma é absurda, óbvia ou parecida demais com outra?
> 3. **Dificuldade:** o `dificuldade` declarado condiz com o nível e com a escada d1–d5 do doc 03?
> 4. **Dicas:** são 3, em ordem do sutil ao direto, e a terceira **não entrega** a resposta por completo?
> 5. **Explicação:** diz o *porquê*, é correta, cabe em poucas linhas e não cita letras de opção?
> 6. **Português:** erros de ortografia, termos em inglês sem necessidade, tom adequado (gentil, direto)?
> 7. **Atualidade:** algo desatualizado para Java 21 / Spring Boot 4 / práticas atuais?
> 8. **Repetição:** exercício quase igual a outro do mesmo módulo?
>
> Responda em tabela: `codigo | gravidade (CRÍTICO, IMPORTANTE, MENOR) | problema | correção sugerida`.
> CRÍTICO = resposta errada, ambígua ou conceito falso. Se não houver problemas num exercício, não o liste.
> Ao final, dê uma nota geral de 0 a 10 para o arquivo e as 3 melhorias de maior impacto.

Quem construiu corrige **todos os CRÍTICOS e IMPORTANTES**, roda o validador de novo e salva o relatório em `docs/auditorias/`.

## 5. Prompt de AUDITORIA DE CÓDIGO (backend/frontend)

> Você é um revisor sênior. Não escreva funcionalidades novas. Revise o diff/arquivos indicados contra `AGENTS.md`
> (regras R1–R15) e `docs/05-DADOS-E-API.md`. Procure: (a) vazamento de gabarito ao cliente; (b) regra de negócio em Controller;
> (c) entidade JPA exposta na API; (d) `orElse(null)`, `System.out.println`, Lombok; (e) testes desativados ou fracos;
> (f) segredos no Git; (g) SQL injection ou concatenação de SQL; (h) divergência entre código e fórmulas do doc 03, seção 6;
> (i) tratamento de erro sem `ProblemDetail`; (j) acessibilidade básica no frontend (rótulos, foco, contraste).
> Responda em tabela `arquivo:linha | gravidade | problema | correção`.

## 6. Segurança (resumo executável)

- Sem execução de código do usuário fora do Judge0 (Fase 12). Judge0 ≥ 1.13.1, só em `localhost`, nunca público.
- O validador de conteúdo **executa** o Java dos JSONs: rode apenas conteúdo que você gerou ou revisou, de preferência em uma pasta/usuário sem dados sensíveis.
- Dependências: fixar versões; rodar `npm audit` e o *dependency check* do Maven antes de publicar.
- Se publicar na internet com mais de um usuário: autenticação obrigatória antes (fase própria) e limitação de taxa (*rate limit*) nos endpoints de resposta.

## 7. Como retomar quando a IA "perdeu o fio"

Comece uma sessão nova e envie só isto:

> Leia `AGENTS.md`, `docs/PROGRESSO.md`, `docs/DECISOES.md` e `docs/BLOQUEIOS.md`. Descreva em 5 linhas onde o projeto está,
> o que está pendente e qual é a próxima fase. **Não altere nada ainda.** Depois aguarde meu "pode seguir".

Se a descrição não bater com o que você sabe, corrija o `PROGRESSO.md` à mão antes de continuar.
