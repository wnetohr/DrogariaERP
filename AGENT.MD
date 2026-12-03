### Regras
**1. Só implemente funcionalidades que forem explicitamente pedidas e não altere uma funcionalidade sem pedir confirmação
**2. Design System: o projeto deve ter um design system próprio (ver `design-system/drogaria-erp/MASTER.md`). Os componentes devem seguir a mesma identidade visual e ser reutilizados sempre que possível. Tema claro (canvas branco) com vermelho farmacêutico dessaturado como único acento, alta densidade de dados.

### 🎯 Funcionalidades Necessárias

**1. Cadastro de Produtos**
- Nome, código de barras, fabricante, preço de venda.
- **Campos essenciais**: `controlado` (boolean) e `principio_ativo`.
- Não precisa de integração com ANVISA nem PMC para estudo.

**2. Entrada de Estoque (Recebimento)**
- Registrar chegada de produto com **lote** e **data de validade** obrigatórios.
- Cada entrada cria um registro de lote com quantidade inicial.
- Se o mesmo produto chegar em lotes diferentes, são registros separados.

**3. Saída de Estoque (Venda/Dispensação)**
- Buscar produto por nome ou código de barras.
- Sistema sugere o lote que **vence primeiro** (FEFO).
- Se produto for `controlado = true`, exigir preenchimento de:
  - Nome do paciente
  - Nome do prescritor
  - CRM do prescritor
- Baixa no lote específico.

**4. Consulta de Estoque**
- Listar produtos com quantidade total disponível (soma dos lotes).
- Detalhar por lote: quantidade, validade, localização (opcional).

**5. Alertas de Validade**
- Listar lotes vencidos e a vencer nos próximos 30/60/90 dias.
- Destaque visual para vencidos.

**6. Histórico de Movimentações**
- Registro de todas as entradas e saídas com data, quantidade, lote e usuário (se houver login).
- Para controlados, vincular ao registro da dispensa (paciente/prescritor).

### 🔄 Fluxo de Uso

**Fluxo 1 — Cadastrar Produto**
1. Usuário acessa "Produtos" → "Novo Produto".
2. Preenche nome, código de barras, fabricante, preço.
3. Marca se é controlado.
4. Salva. Produto aparece na lista, mas com estoque zero.

**Fluxo 2 — Registrar Entrada**
1. Usuário acessa "Entradas" → "Nova Entrada".
2. Busca o produto cadastrado.
3. Informa número do lote, data de validade e quantidade.
4. Confirma. Sistema cria o lote e soma ao estoque.

**Fluxo 3 — Registrar Saída (Venda)**
1. Usuário acessa "Saídas" → "Nova Saída".
2. Busca produto por nome ou código de barras.
3. Sistema mostra lotes disponíveis, ordenados por validade (o que vence primeiro no topo).
4. Usuário seleciona quantidade.
5. **Se controlado**: sistema abre campo obrigatório para paciente, prescritor e CRM.
6. Confirma. Sistema dá baixa no lote selecionado e registra movimentação.

**Fluxo 4 — Consultar Estoque**
1. Usuário acessa "Estoque".
2. Vê lista de produtos com quantidade total.
3. Clica em um produto → vê detalhamento por lote (validade, quantidade).

**Fluxo 5 — Verificar Validade**
1. Usuário acessa "Alertas de Validade".
2. Filtra por período (30/60/90 dias).
3. Vê lista de lotes com produto, lote, validade e quantidade.
4. Pode tomar ação (ex.: marcar como descartado — funcionalidade opcional no MVP).

### 🗃️ Modelo de Dados Simplificado

```
produto
  id, nome, codigo_barras, fabricante, preco, controlado, principio_ativo

lote
  id, produto_id, numero_lote, data_validade, quantidade_atual

movimentacao
  id, lote_id, tipo (entrada/saida), quantidade, data_hora, usuario

dispensacao_controlada
  id, movimentacao_id, paciente, prescritor, crm
```

### ⚠️ O que NÃO incluir no estudo

- Autenticação complexa (pode ser um login simples ou até nenhum).
- Emissão fiscal.
- Integração com SNGPC.
- Relatórios avançados (basta um filtro por período).
- Multiusuário com permissões.

### 💡 Dica para o estudo

Comece pelo **modelo de dados** e pelo **fluxo de saída com FEFO**. É a parte mais interessante tecnicamente e a que mais difere um sistema de farmácia de um estoque genérico. Depois adicione a trava de controlados e os alertas de validade.

---

### 🚀 Plano de Implementação

> **Observação:** conforme cada etapa for concluída, marque-a ao lado do título trocando `[ ]` por `[x]`.

**Arquitetura**
- **React (Vite + TS)** → **Backend Java 25 (Spring Boot + Maven)** → **Supabase (PostgreSQL via JDBC)**
- Sem login no MVP: campo `usuario` nas movimentações fica nulo/fixo.
- Regras de negócio (FEFO, controlados, alertas) centralizadas no backend Java.

**- [x] Etapa 1 — Configuração e Infraestrutura (Foundation)**
- Criar projeto no Supabase e coletar credenciais (Project URL, database password, anon/service_role key).
- Backend Java: projeto `backend/` com Spring Boot + Maven (Java 25), dependências web/JPA/postgresql/validation, `application.yml` com datasource do Supabase via variáveis de ambiente, CORS, health check `GET /api/health`.
- Frontend React: projeto `frontend/` com Vite + TypeScript, `.env` com `VITE_API_URL`, cliente HTTP base, tela inicial chamando `/api/health`.
- Raiz: `.gitignore`, `.env`/`.env.example`, `README.md` de setup.
- Critério: subir backend e frontend e a home mostrar "API conectada" (React → Java → Supabase).

**- [x] Etapa 2 — Modelo de Dados e Migrations**
- Migrations SQL no Supabase para `produto`, `lote`, `movimentacao`, `dispensacao_controlada`.
- Constraints: FKs, `CHECK` (quantidade >= 0, tipo in entrada/saida), índice único em `codigo_barras`, índices por `produto_id` e `data_validade`.
- Entidades JPA correspondentes no backend.

**- [x] Etapa 3 — Produtos (backend + frontend)**
- Backend: CRUD `/api/produtos` + busca por nome/código de barras.
- Frontend: tela "Produtos" com listagem e formulário "Novo Produto".

**- [x] Etapa 4 — Entrada de Estoque (backend + frontend)**
- Backend: `POST /api/entradas` → cria `lote` + `movimentacao` tipo entrada.
- Frontend: tela "Entradas" (busca produto → lote, validade, quantidade → confirma).

**- [x] Etapa 5 — Saída de Estoque com FEFO + Controlados (backend + frontend)**
- Backend: `POST /api/saidas` com sugestão FEFO, validação de controlados (paciente/prescritor/CRM) e baixa transacional no lote.
- Frontend: tela "Saídas" com o fluxo do AGENT.MD.

**- [x] Etapa 6 — Consulta de Estoque (backend + frontend)**
- Backend: `GET /api/estoque` (total por produto) e `GET /api/produtos/{id}/lotes` (detalhe por lote).
- Frontend: tela "Estoque" com drill-down por lote.

**- [x] Etapa 7 — Alertas de Validade (backend + frontend)**
- Backend: `GET /api/alertas?dias=30|60|90` → lotes vencidos e a vencer.
- Frontend: tela "Alertas" com filtro de período e destaque visual para vencidos.

**- [x] Etapa 8 — Histórico de Movimentações (backend + frontend)**
- Backend: `GET /api/movimentacoes` com filtro por período/produto.
- Frontend: tela "Movimentações" com vínculo à dispensa controlada.

**- [x] Etapa 9 — Refinamento e Testes**
- Testes do backend (foco em FEFO e validação de controlados), tratamento de erros e polimento de UI.

**Observações técnicas**
- Java 25 exige Spring Boot recente (3.5+/4.x); confirmar versão na Etapa 1.
- Conexão Java→Supabase usa JDBC com o password do banco (não a `anon key`), com `sslmode=require`.