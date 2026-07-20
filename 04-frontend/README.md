# Frontend — Plataforma de Pesquisas NR-1 / Analytics de RH

SPA em React + Vite consumindo a API do `03-backend/`. Cobre o fluxo essencial
da Fase 1: login, cadastro de empresas/departamentos/colaboradores, disparo
de pesquisa, formulário público de resposta e dashboard básico de risco.

## Rodando localmente

Pré-requisitos: Node 18+ e o backend (`03-backend/`) rodando em `http://localhost:8080`.

```bash
npm install
cp .env.example .env   # ajuste VITE_API_BASE_URL se o backend não estiver em localhost:8080
npm run dev            # abre em http://localhost:5173
```

Build de produção: `npm run build` (gera `dist/`). **Este build já foi testado
de verdade** (`npm install` + `npm run build` rodaram com sucesso, 43 módulos,
sem erros) — diferente do backend Java, aqui o ambiente do assistente tinha
acesso ao registro do npm.

## CORS

O backend precisa liberar a origem do frontend. Isso já está configurado em
`03-backend` (`SecurityConfig` + `app.cors.allowed-origin` em `application.yml`,
default `http://localhost:5173`). Se o frontend rodar em outra porta/domínio,
ajuste essa propriedade (ou a variável de ambiente `CORS_ALLOWED_ORIGIN`).

## Estrutura

- `src/api/client.js` — wrapper de `fetch` com header `Authorization: Bearer` automático.
- `src/context/AuthContext.jsx` — login/logout, guarda o token e os dados do usuário no `localStorage`.
- `src/pages/LoginPage.jsx` — login de Consultor/Admin (já vem preenchido com o email do usuário de dev).
- `src/pages/EmpresasPage.jsx` — lista/cadastro de empresas (Consultor) ou visão da própria empresa (Admin).
- `src/components/EmpresaLayout.jsx` — layout com **menu lateral (sanduíche, botão ☰)** para as telas de uma empresa; busca os dados uma vez e repassa para as sub-rotas abaixo via `Outlet context`.
  - `src/pages/EmpresaDashboardPage.jsx` — rota índice (`/empresas/:id`), dashboard de início: KPIs (departamentos, colaboradores, pesquisas ativas), campo editável de "quantidade de pessoas na empresa" (headcount, usado na taxa de adesão) e gráfico de pizza de respondentes vs. total da pesquisa mais recente/ativa.
  - `src/pages/DepartamentosPage.jsx` — `/empresas/:id/departamentos`.
  - `src/pages/ColaboradoresPage.jsx` — `/empresas/:id/colaboradores`.
  - `src/pages/PesquisasPage.jsx` — `/empresas/:id/pesquisas`, disparo de pesquisa.
- `src/pages/RespostaPublicaPage.jsx` — **rota pública** (`/publico/pesquisas/:linkToken`), sem login, renderiza o formulário dinamicamente a partir da API, inclui seletor opcional de departamento, e envia a resposta.
- `src/pages/PesquisaDashboardPage.jsx` — risco por dimensão, por departamento (filtrável) e por pergunta (filtrável por departamento + pergunta), taxa de adesão e gráfico de pizza de respondentes vs. pendentes. Cada seção mostra barras e pizza lado a lado (mesmo dado, dois formatos).
- `src/components/GraficoPizza.jsx` — gráfico de pizza reutilizável, CSS puro (`conic-gradient`), sem lib externa.

## Login de desenvolvimento

Mesmo usuário do seed do backend (migration `V3`):
```
email: consultor@rhanalytics.dev
senha: Admin@123
```

## Limitações conhecidas (simplificações para a entrega de hoje)

- **Identificação na resposta pública**: o campo "código de colaborador" pede o
  ID numérico do colaborador diretamente — não existe (ainda) uma tela de
  busca/autocomplete de colaborador pelo nome. Funciona, mas não é a melhor UX.
- **Seleção de formulário ao disparar pesquisa**: é um campo numérico com o ID
  da versão do formulário (o modelo NR-1 seedado é sempre `1`). Falta uma tela
  de listagem de formulários disponíveis (o backend também não tem esse
  endpoint de listagem ainda, só busca por ID).
- Sem paginação nas listagens (ok para o volume inicial, ajustar conforme cresce).
- Sem testes automatizados (Vitest/Testing Library) ainda.
- Sem gráficos de verdade (linha/pizza como no mockup aprovado) — o dashboard
  usa barras simples em CSS. Trocar por uma lib de charts (ex.: Recharts) fica
  para a Fase 2.
