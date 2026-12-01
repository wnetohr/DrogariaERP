# Drogaria ERP — Controle de Estoque de Drogarias

Sistema de controle de estoque para drogarias, com sugestão de lote por validade (FEFO), trava de medicamentos controlados e alertas de validade.

## Stack
- **React** (Vite + TypeScript) — frontend
- **Java 25** (Spring Boot + Maven) — backend (API)
- **Supabase** (PostgreSQL) — banco de dados

## Arquitetura
```
React (Vite)  →  API Java (Spring Boot)  →  Supabase (PostgreSQL via JDBC)
```

## Pré-requisitos
- JDK 25 (ex.: Eclipse Temurin 25)
- Maven 3.9+
- Node.js 20+ e npm
- Conta no Supabase com um projeto criado

## Configuração

### 1. Supabase
Crie um projeto no [Supabase](https://supabase.com) e anote:
- Project URL (`https://<ref>.supabase.co`)
- Database password (em Project Settings → Database)

A connection string JDBC fica:
```
jdbc:postgresql://db.<ref>.supabase.co:5432/postgres?sslmode=require
```

### 2. Backend (Java)
1. Copie `backend/.env.example` para `backend/.env` e preencha a senha do banco:
   ```
   DB_PASSWORD=sua_senha
   ```
2. Rode com o JDK 25:
   ```powershell
   cd backend
   $env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-25.0.5.10002-hotspot"
   mvn spring-boot:run
   ```
   A API sobe em `http://localhost:8080` (health check em `GET /api/health`).

### 3. Frontend (React)
```powershell
cd frontend
npm install
npm run dev
```
O frontend sobe em `http://localhost:5173` e faz proxy de `/api` para `http://localhost:8080`.

## Verificação ponta a ponta
Com backend e frontend rodando, a home deve exibir `API: ok — Banco: connected`, provando a integração React → Java → Supabase.

## Estrutura
```
backend/   API Java (Spring Boot + Maven)
frontend/  SPA React (Vite + TypeScript)
```
