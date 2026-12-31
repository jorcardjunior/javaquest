# 04 — DESIGN, UI E UX

Nome de trabalho: **JavaQuest** (troque à vontade; o nome só aparece em `src/config/marca.ts` e no título da página).

## 1. Princípios

1. **Foco no exercício.** A tela de exercício não tem distrações: sem menus grandes, sem anúncios, sem pop-ups.
2. **Feedback imediato e gentil.** Cada resposta mostra, na hora, certo/errado, o porquê e o XP. Erro nunca é punição.
3. **Mobile-first.** O uso principal é no celular, em sessões curtas de 5 a 15 minutos. Projete em **360 px** e expanda para o desktop.
4. **Progresso sempre visível.** O usuário sabe onde está, o que falta e o que ganhou, em qualquer tela.
5. **Gamificação a serviço do aprendizado.** XP, sequência e conquistas incentivam o hábito; nunca competem com a leitura do código.
6. **Código é cidadão de primeira classe.** Fonte monoespaçada, realce de sintaxe, linhas numeradas, rolagem horizontal **dentro** do bloco.
7. **Escuro por padrão** (estudo à noite), com tema claro opcional na Fase 13.

## 2. Tokens (use exatamente estes valores)

### 2.1 Cores (tema escuro)

Contrastes calculados (WCAG 2.1) sobre `surface`; todos acima de 4,5:1 (texto normal).

| Token | Valor | Uso | Contraste |
|---|---|---|---|
| `bg` | `#0B0F14` | fundo da página | — |
| `surface` | `#121923` | cartões, blocos | — |
| `surface-2` | `#1A2330` | elementos elevados, hover | — |
| `border` | `#263243` | divisórias | — |
| `text` | `#E6EDF3` | texto principal | 14,95:1 |
| `muted` | `#8B9BB0` | texto secundário | 6,23:1 |
| `primary` | `#F89820` | ações principais, XP | 7,99:1 |
| `on-primary` | `#0B0F14` | texto sobre `primary` | 8,70:1 |
| `success` | `#22C55E` | acerto | 7,75:1 |
| `danger` | `#F87171` | erro | 6,38:1 |
| `warning` | `#FACC15` | atenção, dica | 11,53:1 |
| `info` | `#38BDF8` | informação | 8,24:1 |

Cores dos níveis (mundos): **N1** `#34D399` · **N2** `#38BDF8` · **N3** `#A78BFA` · **N4** `#F59E0B` · **N5** `#FB7185`
(contrastes sobre `surface`: 9,19 · 8,24 · 6,49 · 8,22 · 6,56).

Fundos de feedback: acerto `rgba(34,197,94,0.12)` com borda `success`; erro `rgba(248,113,113,0.12)` com borda `danger`.
**Nunca** use só a cor para comunicar estado: sempre junto com **ícone e texto**.

Realce de sintaxe (código): palavra-chave `#C792EA`, string `#C3E88D`, número `#F78C6C`, comentário `#6B7A90`, tipo/classe `#FFCB6B`, texto `#E6EDF3`, fundo do bloco `#0F151D`.

### 2.2 Tipografia

- Interface: **Inter** (400, 500, 600, 700). Código: **JetBrains Mono** (400, 500). Via `@fontsource`, com `font-display: swap`.
- Escala: `xs 12/16` · `sm 14/20` · `base 16/24` · `lg 18/28` · `xl 20/28` · `2xl 24/32` · `3xl 30/36`. Texto corrido nunca abaixo de 16 px no celular; código 14 px mínimo.

### 2.3 Espaço, forma e movimento

- Espaçamento em múltiplos de 4 px (`4 8 12 16 24 32 48`). Padding de tela: 16 px (mobile) e 24 px (desktop).
- Raios: `sm 8` · `md 12` · `lg 16` · `full 9999`. Sombras só em elementos flutuantes (`0 8px 24px rgba(0,0,0,.35)`).
- Toque: alvo mínimo **44×44 px**. Largura máxima do conteúdo: 720 px (exercício) e 960 px (demais telas).
- Movimento: 150 ms (microinterações), 250 ms (painéis), `ease-out`. Celebrações até 1,2 s.
  Com `prefers-reduced-motion: reduce`, substitua animações por troca instantânea de estado.

Snippet para o Tailwind (adapte à versão instalada, mas mantenha os valores):

```ts
// tailwind.config.ts (trecho)
export default {
  darkMode: ["class"],
  theme: {
    extend: {
      colors: {
        bg: "#0B0F14", surface: "#121923", "surface-2": "#1A2330", border: "#263243",
        text: "#E6EDF3", muted: "#8B9BB0",
        primary: "#F89820", "on-primary": "#0B0F14",
        success: "#22C55E", danger: "#F87171", warning: "#FACC15", info: "#38BDF8",
        n1: "#34D399", n2: "#38BDF8", n3: "#A78BFA", n4: "#F59E0B", n5: "#FB7185",
      },
      fontFamily: { sans: ["Inter", "system-ui", "sans-serif"], mono: ["JetBrains Mono", "ui-monospace", "monospace"] },
      borderRadius: { sm: "8px", md: "12px", lg: "16px" },
    },
  },
};
```

## 3. Componentes

| Componente | Variações e estados |
|---|---|
| `Botao` | primário (`primary`), secundário (`surface-2`), fantasma, perigo; estados: normal, hover, foco (anel 2 px `info` + 2 px de offset), pressionado, desabilitado, carregando |
| `Cartao` | padrão e clicável (hover eleva para `surface-2`) |
| `BarraDeProgresso` | com rótulo acessível (`role="progressbar"`, `aria-valuenow`); versões fina (sessão) e grossa (XP) |
| `Chip` | tipo do exercício, dificuldade (d1–d5 como 1–5 pontos preenchidos), XP, streak |
| `NoDaTrilha` | 4 estados: **bloqueado** (cadeado, cinza), **disponível** (cor do nível, pulsa 1×), **em andamento** (anel de progresso), **concluído** (check, preenchido). Boss: forma de escudo e ícone de espadas |
| `BlocoDeCodigo` | números de linha, realce, rolagem horizontal interna, `aria-label` "Código Java"; linha destacável (usada no ACHE_O_BUG) |
| `OpcaoDeResposta` | normal, selecionada, correta, incorreta, desabilitada; mostra o número do atalho (1–4) |
| `PainelDeFeedback` | folha inferior (mobile) / cartão fixo no rodapé (desktop); variantes certo e errado |
| `EstadoVazio`, `EstadoDeErro`, `Esqueleto` | todos com texto útil e ação (tentar de novo) |
| `ToastDeConquista` | ícone, título, descrição; fecha em 5 s ou ao tocar |

Ícones: **lucide-react** (Flame = streak, Zap = XP, Lock, Check, Lightbulb = dica, Swords = boss, Trophy = conquistas, RotateCcw = revisão, Target = meta). Sem emojis na interface.

## 4. Telas

Navegação principal (barra inferior no celular; lateral no desktop): **Trilha · Revisão · Perfil**.
Barra superior fixa (exceto no exercício): nome, `Zap` XP total, `Flame` streak, nível do jogador.

### 4.1 Trilha (tela inicial)

```
┌────────────────────────────────┐
│ JavaQuest        Zap 1.240   Flame 7 │
├────────────────────────────────┤
│  MUNDO 1 · Fundamentos de Lógica     │
│  ▓▓▓▓▓▓░░░ 6 de 9 módulos            │
│                                │
│            ( Check ) M01             │
│        ( Check )  M02                │
│            ( Check ) M03             │
│        ( ◉ 60% ) M04   ← em andamento│
│            ( Lock ) M05              │
│        ( Lock )  M06                 │
│            ...                       │
│        [ Swords ] Chefe do mundo     │
│                                │
│  MUNDO 2 · Core Java   (bloqueado)   │
├────────────────────────────────┤
│  Trilha     Revisão (3)    Perfil    │
└────────────────────────────────┘
```
- Cada **mundo** usa a cor do nível. Os nós formam um caminho em zigue-zague (deslocamento horizontal alternado de ±48 px).
- Tocar em um nó abre uma **folha** com: título, tópicos, progresso (respondidos/total, % de acerto), botão **Continuar** (ou **Começar**) e, se liberado, **Enfrentar o chefe**. Nó bloqueado explica o que falta ("Conclua M03 para liberar").
- O mundo seguinte aparece esmaecido, com o cadeado e o requisito.
- Card fixo "Revisão de hoje: N itens" quando N > 0.

### 4.2 Exercício (tela principal)

```
┌────────────────────────────────┐
│ X  ▓▓▓▓▓░░░░░  5/10      Zap +25  │
│ [SAÍDA DO CÓDIGO] [●●○○○]          │
│ O que o programa imprime?          │
│ ┌────────────────────────────┐ │
│ │ 1 public class Main {            │
│ │ 2   public static void main(...) │
│ │ 3     int a = 7;                 │
│ │ 4     System.out.println(a / b); │
│ └────────────────────────────┘ │
│ ( 1 ) 3.5        ( 2 ) 3             │
│ ( 3 ) 4          ( 4 ) 3.0           │
│                                │
│ [ Lightbulb Dica  (-25% XP) ]        │
│ [          VERIFICAR           ]     │
└────────────────────────────────┘
```
Regras da tela:
- O botão **Verificar** só habilita com uma resposta selecionada (CODIGO: com código não vazio no editor). Depois de verificar, as opções ficam travadas.
- **Dica:** cada toque revela a próxima (máx. 3) numa faixa `warning`; mostra "Dica 2 de 3". Em boss, o botão não aparece.
- **X** abre confirmação "Sair da sessão? O progresso das respostas já feitas fica salvo."
- Barra do topo mostra progresso da **sessão** (até 10 exercícios).

Variações por tipo:
- **MULTIPLA_ESCOLHA / VERDADEIRO_FALSO:** opções em coluna (mobile) ou grade 2×2 (desktop). V/F: dois botões grandes lado a lado.
- **SAIDA_DO_CODIGO:** código acima, opções de saída em fonte monoespaçada (saídas com várias linhas usam bloco).
- **LACUNA:** o `___` aparece como espaço destacado no código; ao escolher a peça ela **preenche a lacuna** em tempo real.
- **ACHE_O_BUG:** tocar em uma linha do código a seleciona (borda `warning`); as opções "Linha N" ficam como atalho. Linha correta fica `success`; a escolhida errada, `danger`.
- **ORDENAR_LINHAS:** lista de cartões de linha; **arrastar** (pointer) **e** botões "subir/descer" por linha (acessível por teclado e toque). O código-moldura aparece fixo ao redor.
- **CODIGO ("Escreva o código"):** editor Monaco (tema escuro com a paleta do app) pré-carregado com o `esqueleto` — **quando o exercício não tem esqueleto (fading, E3-4), abre vazio**; acima do editor, quando houver `etapas`, o painel **"Planeje o algoritmo"** (mesma interação do ORDENAR_LINHAS — arrastar + subir/descer — com as etapas embaralhadas; **sem correção**: o plano do aluno vale em qualquer ordem); acima dele, o painel de casos visíveis (`entrada → esperado`). O botão **Executar** (`POST /execucoes`, só casos visíveis, sem XP) mostra o resultado caso a caso: erro de compilação em destaque `danger`; caso oculto aparece só como "Caso N" ✓/✗ (R9). Com o foco no editor, os atalhos da sessão (1–4/V/F/D/X/Enter) ficam desligados — digitar "x" não pode abrir a saída.

### 4.3 Painel de feedback

```
┌────────────────────────────────┐
│ Check  Isso aí!            +25 XP    │   ← verde
│ Divisão entre int resulta em int:    │
│ 7 / 2 dá 3; a parte decimal some.    │
│                  [   Continuar   ]   │
└────────────────────────────────┘
```
- **Errou:** ícone X, texto "Quase!" (variações em 8), mostra a resposta correta, a explicação e a nota "Este exercício volta na revisão de amanhã". Em ACHE_O_BUG mostra também o código corrigido (diferença destacada).
- **CODIGO:** o painel mostra sempre o "Resultado dos casos" (visíveis a fundo, ocultos no mínimo); no erro, mostra também a **solução de referência** (só enviada depois de responder — R9). No acerto ela fica escondida: a solução do próprio usuário já está no editor.
- `aria-live="polite"` e o foco vai para o botão Continuar.
- Atalhos: `1`–`4` escolhem, `V`/`F` no verdadeiro-falso, `Enter` verifica/continua, `D` pede dica.

### 4.4 Resumo da sessão

Título "Sessão concluída", acertos (ex.: 8/10) com barra, XP ganho, tempo, streak, conquistas novas, lista curta dos erros ("Voltam na revisão") e botões **Próxima sessão** e **Voltar à trilha**.

### 4.5 Boss

Entrada com cartão cheio (cor do nível, ícone de espadas): "5 questões seguidas. Sem dicas. 4 acertos para vencer." Barra de **vidas simbólicas** (5 pontos que apagam a cada erro; só visual). Resultado final com animação curta de vitória ou, se reprovou, mensagem de apoio e quando poderá tentar de novo.

### 4.6 Revisão e Caderno de erros

- **Revisão de hoje:** sessão igual à de exercício (mistura de módulos), cabeçalho "Revisão · N itens".
- **Caderno de erros:** lista com filtros por módulo, conceito e caixa (1–5). Cada item mostra o enunciado, o conceito e a próxima data de revisão. Toque abre o exercício para treinar.

### 4.7 Perfil

Nível do jogador com barra de XP até o próximo, streak atual e recorde, meta diária (exercícios/dia, padrão 10) com anel de progresso, estatísticas (respondidos, % de acerto, por tipo) e **grade de conquistas** (obtidas em cor, bloqueadas em cinza com a condição visível).

### 4.8 Celebrações

- **Subir de nível do jogador / concluir módulo / concluir mundo:** tela cheia curta com confete leve (≤ 1,2 s), título, XP e botão Continuar. Pulável com toque.
- **Conquista:** toast no topo.
- Sons: **desligados por padrão**; opção nas configurações.

## 5. Responsividade

| Largura | Layout |
|---|---|
| < 640 px | uma coluna; navegação inferior; folhas inferiores |
| 640–1023 px | uma coluna centralizada (máx. 720 px) |
| ≥ 1024 px | navegação lateral esquerda (240 px); exercício em duas colunas (enunciado e código à esquerda, opções à direita); trilha centralizada |

Nunca deve haver rolagem horizontal da página (apenas dentro do bloco de código).

## 6. Acessibilidade (critério de aceite, não enfeite)

- WCAG 2.1 AA: contrastes da seção 2.1; foco sempre visível; navegação completa por teclado; ordem de tabulação lógica.
- Todo estado tem **ícone + texto**, não só cor.
- Leitores de tela: `aria-live` nos feedbacks, `role="progressbar"`, rótulos nos botões de ícone, blocos de código com `aria-label` e **texto selecionável** (nada de imagem de código).
- Respeitar `prefers-reduced-motion` e `prefers-color-scheme`.
- Zoom de texto até 200% sem perda de função.
- Alvos de toque ≥ 44 px; espaço de 8 px entre alvos.

## 7. Microcopy (português do Brasil)

Acertos: "Isso aí!", "Na mosca!", "Boa leitura do código!", "Exato.", "Mandou bem!".
Erros (sempre gentis): "Quase!", "Boa tentativa.", "Olha só este detalhe.", "Quase lá.", "Vale rever esta parte.".
Botões: Verificar · Continuar · Dica · Pular sessão · Enfrentar o chefe · Tentar de novo · Voltar à trilha.
Estados: "Carregando sua trilha...", "Não consegui falar com o servidor. Tentar de novo", "Nada para revisar hoje. Volte amanhã!".
Bloqueio: "Conclua {módulo} para liberar.", "Acerte 80% dos exercícios deste módulo para liberar o chefe.".
Streak: "{n} dias seguidos" / "Comece hoje a sua sequência". Sem culpa se a sequência quebrar: "Recomeçar é parte do processo."

## 8. Checklist de qualidade visual (a IA confere antes de encerrar F4–F6)

- [ ] Nenhum valor de cor fora dos tokens; nenhum texto menor que 14 px (código) ou 16 px (corpo).
- [ ] 360 px e 1280 px sem rolagem horizontal de página.
- [ ] Todos os estados (carregando, vazio, erro, desabilitado, foco) existem e foram vistos.
- [ ] Teclado: dá para jogar uma sessão inteira sem mouse.
- [ ] Animações desligadas com `prefers-reduced-motion`.
