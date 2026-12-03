# Drogaria ERP — Design System "Balcão"

> Fonte da verdade visual. Implementação: `frontend/src/index.css` (tokens) e `frontend/src/components/ui/*`.
> Gerado com a skill ui-ux-pro-max (estilo **Minimalism & Swiss Style**, dials variance 2 / motion 1 / density 9) e ajustado às restrições do produto.

**Princípio:** precisão operacional e confiança silenciosa. Canvas branco, neutros frios, e **um** vermelho farmacêutico que funciona como sinal, nunca como fundo.

---

## 1. Tokens

### 1.1 Cores — primitivos

| Token | OKLCH | HEX | Contraste vs branco |
|---|---|---|---|
| `--neutral-0` | `oklch(1 0 0)` | `#FFFFFF` | — |
| `--neutral-50` | `oklch(0.985 0.003 250)` | `#F9FAFC` | 1.04 |
| `--neutral-100` | `oklch(0.967 0.004 250)` | `#F2F4F7` | 1.10 |
| `--neutral-150` | `oklch(0.945 0.005 250)` | `#EAEDF0` | 1.17 |
| `--neutral-200` | `oklch(0.920 0.006 250)` | `#E2E5E8` | 1.27 |
| `--neutral-300` | `oklch(0.870 0.007 250)` | `#D1D5D9` | 1.48 |
| `--neutral-400` | `oklch(0.720 0.008 250)` | `#A1A5A9` | 2.48 |
| `--neutral-500` | `oklch(0.560 0.009 250)` | `#71757A` | 4.65 (AA) |
| `--neutral-600` | `oklch(0.470 0.009 250)` | `#575B60` | 6.82 |
| `--neutral-700` | `oklch(0.380 0.009 250)` | `#3F4347` | 10.0 |
| `--neutral-900` | `oklch(0.220 0.008 250)` | `#181B1E` | 17.3 |
| `--brand-50` | `oklch(0.970 0.012 27)` | `#FDF2F1` | — |
| `--brand-100` | `oklch(0.935 0.025 27)` | `#FAE4E1` | — |
| **`--brand-600`** | **`oklch(0.505 0.165 27)`** | **`#AF302B`** | **6.39** |
| `--brand-700` | `oklch(0.445 0.150 27)` | `#952421` | 8.21 |
| `--amber-50` | `oklch(0.975 0.020 85)` | `#FDF6E8` | — |
| `--amber-600` | `oklch(0.680 0.115 75)` | `#C18D3D` | 2.93 (só barras/pontos) |
| `--amber-700` | `oklch(0.500 0.090 70)` | `#845922` | 6.12 |
| `--green-50` | `oklch(0.970 0.015 160)` | `#EDF8F2` | — |
| `--green-700` | `oklch(0.470 0.080 160)` | `#2B684B` | 6.55 |
| `--berry-50` | `oklch(0.970 0.014 350)` | `#FDF1F6` | — |
| `--berry-600` | `oklch(0.500 0.150 350)` | `#9E366F` | 6.53 |
| `--slate-700` | `oklch(0.460 0.060 250)` | `#3E5B79` | 7.10 |

Todos os neutros têm chroma ≤ 0.009 (hue 250, frio). O vermelho de marca fica em chroma 0.165 — bem abaixo do `#FF0000` (≈0.26) — e luminosidade 0.50: profundo e sóbrio.

### 1.2 Cores — semânticos (os componentes usam só estes)

| Papel | Token | Valor |
|---|---|---|
| Canvas / superfície | `--color-bg`, `--color-surface` | neutral-0 |
| Superfície de apoio (cabeçalho de tabela, card selecionado) | `--color-surface-subtle` | neutral-50 |
| Hover | `--color-surface-hover` | neutral-100 |
| Borda / borda forte | `--color-border` / `--color-border-strong` | neutral-200 / neutral-300 |
| Texto / secundário / atenuado | `--color-text` / `-secondary` / `-muted` | neutral-900 / 600 / 500 |
| **Ação primária** | `--color-primary` (+`-hover`) | brand-600 (brand-700) |
| **Alerta crítico** (vencido, controlado) | `--color-critical`, `--color-critical-bg` | brand-600, brand-50 |
| **Navegação ativa** | (usa `--color-primary`) | brand-600 |
| Aviso (a vencer) | `--color-warning`, `-bar`, `-bg` | amber-700, amber-600, amber-50 |
| Sucesso | `--color-success`, `-bg` | green-700, green-50 |
| Erro de sistema / destrutivo | `--color-danger`, `-bg` | berry-600, berry-50 |
| Informativo | `--color-info`, `-bg` | slate-700, neutral-100 |

**Regra do vermelho:** `--brand-*` só aparece em (1) botão primário, (2) alerta crítico, (3) indicador de navegação ativa e no foco do teclado. Nunca em áreas maiores que um botão; fundos críticos usam `brand-50`, quase branco.

**Erro ≠ marca:** erros de formulário/sistema e o botão "Excluir" usam **berry** (hue 350) para não serem confundidos com "lote vencido" (vermelho de marca, hue 27). Aviso usa âmbar dessaturado.

### 1.3 Tipografia

| Token | Valor |
|---|---|
| `--font-sans` | **Fira Sans** 400/500/600 → system-ui |
| `--font-mono` | **Fira Mono** 400/500 → Cascadia Mono / Consolas |
| Escala | 11 / 12 / **13 (base)** / 14 / 16 / 20 px |
| Altura de linha | 1.45 (interface densa) |
| Numerais | `font-variant-numeric: tabular-nums` global, com reforço em `.table__num` |

Fira Sans foi desenhada para legibilidade em telas pequenas (Firefox OS) e se mantém legível a 12–13px. Fira Mono é usada **só** para lote e código de barras, que se leem caractere a caractere.

### 1.4 Espaçamento (grid de 4px)

`--space-1` 4 · `--space-2` 8 · `--space-3` 12 · `--space-4` 16 · `--space-5` 24 · `--space-6` 32

### 1.5 Forma, elevação e movimento

- Raio: `--radius-sm` 4px (botões, inputs, badges) · `--radius-md` 6px · `--radius-lg` 8px (cards, modais). **Máximo 8px.**
- Sombra: `--shadow-sm` `0 1px 2px` / `--shadow-md` `0 4px 12px` com opacidade de 6–10%, e só em camadas flutuantes (dropdown, modal). Cards são planos, com borda de 1px.
- Movimento: `--duration-fast` 100ms, só em cor/borda no hover. Sem animação de entrada ou de scroll. `prefers-reduced-motion` desliga tudo.
- Foco: `outline: 2px solid --color-focus` com offset de 1px em todo elemento focável.

---

## 2. Componentes principais

### 2.1 Tabela de estoque (`.table` dentro de `Card.table-card`)
- Cabeçalho: fundo `surface-subtle`, 11px, MAIÚSCULAS, tracking 0.05em, `text-secondary`, padding 8×12, fixo no topo (sticky).
- Linhas: altura de 36px, padding 4×12, só divisória horizontal em `neutral-150`. Sem zebrado; o hover usa `surface-subtle`.
- Colunas numéricas (preço, quantidade, datas): classe `table__num`, alinhadas à direita e com algarismos tabulares, sem quebra de linha.
- Lote e código de barras: classe `mono`.
- Nome com princípio ativo abaixo (`table__sub`, 12px, atenuado).
- Linha vencida: fundo `critical-bg`, filete de 2px `critical` na primeira célula e badge "Vencido há N dias".

### 2.2 Card de produto (`.picker__selected`)
- Superfície `surface-subtle`, borda de 1px, raio de 4px, padding 8×12.
- Conteúdo previsto: **nome** (600), linha meta de 12px atenuada (princípio ativo · código · estoque atual) e badge "Controlado" (crítico) quando se aplica.
- Hoje o card mostra nome + código + "Controlado/Livre" em texto. Exibir princípio ativo, estoque e o badge depende de confirmação (regra 1 do AGENT.MD).
- Ação "Trocar" como botão ghost `sm`. Sem ícone, sem imagem e sem sombra.

### 2.3 Badge de validade/status (`<Badge>`)
- Rótulo de texto + ponto de 6px; padding 1×6; raio de 4px; 11px/500; sem quebra de linha.
- Variantes: `danger` → **crítico** (vencido, controlado) com vermelho de marca · `warning` → a vencer (âmbar, ponto `amber-600`, texto `amber-700`) · `success` · `info` (sugestão FEFO, saída) · `neutral` (livre).
- O significado nunca depende só da cor: o texto sempre diz o estado ("Vence em 12 dias").

### 2.4 Botão primário (`<Button variant="primary">`)
- Altura de 32px (`md`) ou 28px (`sm`), padding horizontal de 12/8px, raio de 4px, 13px/500.
- Fundo `brand-600` com texto branco (6.39:1); hover em `brand-700`; desabilitado com opacidade de 0.45 e cursor not-allowed.
- **Um por tela.** Ações secundárias usam `secondary` (borda neutra) ou `ghost`. O destrutivo usa texto berry.

### 2.5 Campo de busca (`<Input>`, usado no ProductPicker e na toolbar)
- Altura de 32px, borda `border-strong`, raio de 4px, label visível de 12px/500 acima do campo (nunca só placeholder).
- Foco: a borda escurece para `text-secondary`, com anel de 2px em `neutral-150`. Não fica vermelho, para que o foco não seja confundido com alerta.
- Erro: borda e mensagem em berry abaixo do campo.
- Dropdown de resultados: borda de 1px, `shadow-md`, itens com nome à esquerda e meta (código, badge "Controlado") à direita.

---

## 3. Por que branco + vermelho não vira "farmácia de rua"

O clichê de drogaria é o vermelho ou verde **como superfície**: fachada, cruz, faixa promocional e gradiente. Aqui é o oposto. O branco ocupa quase 100% da tela e o vermelho aparece só onde existe uma decisão ou um risco: o botão que confirma uma dispensação, o lote vencido e a aba em que o usuário está. Usado com essa escassez, o vermelho deixa de ser decoração e passa a ser **sinal**, que é como cor funciona em instrumentos clínicos e em receituário. O tom profundo e dessaturado (`#AF302B`) lembra tinta de carimbo e tarja de controlado, uma identidade que o farmacêutico reconhece do próprio trabalho, sem precisar de cruz, pílula ou azul hospitalar. Os neutros frios e a tipografia técnica dão o resto: parece ferramenta de precisão, não vitrine.

---

## 4. Sugestões da skill descartadas

| Sugestão da ui-ux-pro-max | Motivo do descarte |
|---|---|
| Paleta primária azul `#1E40AF` / `#3B82F6`, borda `#DBEAFE` | Viola "sem azul-clínico" e o acento único vermelho; a borda azulada também tem chroma > 0.01. |
| Acento/CTA âmbar `#D97706` | O CTA tem que ser vermelho de marca; âmbar fica reservado para "a vencer". |
| Destructive `#DC2626` | Saturado demais e igual ao alerta crítico; trocado por berry para não haver ambiguidade. |
| Fira **Code** nos títulos | Tem personalidade demais (ligaduras de código) para títulos. Fica só a família Fira: Sans para tudo e Mono só para lote/código. |
| Pattern "Enterprise Gateway" (hero, logos, contact sales) | É padrão de landing page, não de ERP operacional. |
| Motion "Scroll Reveal" (GSAP, 300–400ms) | Atrasa a leitura dos dados; proibido pelas restrições. |
| Hover de 200–250ms | Reduzido para 100ms. |
