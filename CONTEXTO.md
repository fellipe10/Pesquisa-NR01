# Projeto: Plataforma de Pesquisas NR-1 / Analytics de RH

Este arquivo resume o contexto do projeto para retomar em qualquer novo chat, já que o planejamento foi dividido por fases em conversas separadas.

## Cliente e problema
Consultor de RH que aplica pesquisas de riscos psicossociais (tipo NR-1) para várias empresas clientes. Dificuldade atual: extrair gráficos/dashboards segmentados por departamento, quantidade de pessoas etc. Hoje é tudo manual (planilhas).

## Contexto regulatório
NR-1 (Portaria MTE 1.419/2024): desde 26/05/2026 os riscos psicossociais são obrigatórios no PGR de toda empresa com empregados CLT, sem exceção por porte. Fiscalização já em fase punitiva — urgência de mercado real.

## Decisões de escopo já fechadas
- **Multi-tenant**: uma plataforma, vários clientes (empresas), dados isolados por empresa. Consultor é o super admin que enxerga tudo.
- **Identificação do respondente é opcional**: colaborador pode se identificar ou responder anônimo.
- **Construtor de formulários**: sistema próprio (tipo Google Forms), não só um formulário fixo de NR-1. Reutilizável entre empresas.
- **Formulário é público**: colaborador responde via link direto, sem login/conta. Login só existe para Consultor e Admin da Empresa Cliente.
- **Stack definida**:
  - Backend: Java 17 + Spring Boot + Gradle
  - Frontend: React (SPA consumindo API REST)
  - Banco: PostgreSQL
  - Hospedagem: ainda em aberto (nuvem vs. VPS)
  - Autenticação: proposta JWT + Spring Security (só para Consultor/Admin)

## Documento de escopo completo
Ver `00-escopo/Escopo_Projeto_Pesquisa_NR1.docx` — cobre visão geral, personas, arquitetura, todos os módulos funcionais (5.1 a 5.8), fora de escopo, requisitos não funcionais, fases sugeridas e pontos em aberto.

## Fases sugeridas (cada uma pode virar um chat separado)
1. **Fase 0 — Descoberta**: validar este escopo + receber formulário NR-1 definitivo do consultor.
2. **Fase 1 — MVP**: cadastro de empresas/departamentos/colaboradores, construtor de formulários básico, coleta de respostas via link público, dashboard essencial.
3. **Fase 2 — Analytics avançado**: dashboards comparativos, exportação PDF/Excel, notificações e lembretes.
4. **Fase 3 — Hardening e LGPD**: segurança, retenção de dados, testes de carga, ajustes finais.

## Pontos ainda em aberto
- ~~Formulário NR-1 definitivo do consultor~~ **RESOLVIDO em 03/07/2026** — ver seção abaixo.
- Volume esperado (nº de empresas/colaboradores).
- Identidade visual para relatórios exportados.
- Política de retenção de dados (LGPD).
- Necessidade de importação em massa de colaboradores.
- Prazo e orçamento do projeto.
- Ambiente de hospedagem definitivo.
- Mecanismo de proteção do link público contra respostas duplicadas/spam.

## Mockup de dashboard (validado)
Foi gerado e aprovado um mockup visual do dashboard principal, combinando:
- Cartões de KPI: taxa de adesão, nível de risco geral, departamentos em risco alto.
- Gráficos de pizza para proporções: distribuição por nível de risco (baixo/médio/alto) e identificadas vs. anônimas.
- Gráfico de barras horizontais: nível de risco por departamento.
- Gráfico de barras: por categoria psicossocial (carga de trabalho, suporte da liderança, autonomia, assédio).
- Gráfico de linha: evolução do risco geral entre ciclos de pesquisa.
Filtros no topo: empresa, departamento, ciclo. Essa combinação (pizza + barra + linha) é a referência visual aprovada pelo cliente para a Fase 1/2.

## Formulário NR-1 definitivo (recebido em 03/07/2026)
Arquivo original: `01-formulario-nr1/Questionario_NR1_Original_V2.docx`. Estruturado em planilha: `01-formulario-nr1/Modelo_Questionario_NR1.xlsx`.

- **10 dimensões, 34 perguntas fechadas** (Likert 1-4: Nunca/Raramente/Frequentemente/Sempre, ordem invertida conforme a polaridade da pergunta) **+ 3 perguntas abertas**.
- Dimensões: Demandas de Trabalho, Organização do Trabalho, Autonomia, Liderança e Apoio, Relacionamentos Interpessoais, Segurança Psicológica, Assédio e Violência, Equilíbrio Trabalho x Vida, Saúde e Bem-estar, Percepção Institucional.
- Importante para o modelo de dados: as opções de resposta já vêm reordenadas pelo autor do questionário para que o valor numérico seja sempre consistente — **1 = menor risco, 4 = maior risco** — independente de a pergunta ser redigida na positiva ou na negativa. Isso simplifica o cálculo de nível de risco por dimensão (média/soma direta, sem inverter escala em runtime).
- Segmentação de participantes (vira os filtros do dashboard, além de empresa/departamento): Unidade (UN-01 a UN-20, tipo de instalação), GHE — Grupo Homogêneo de Exposição (GHE-01 a GHE-35, função/atividade), Grupo Ocupacional (15 níveis hierárquicos), Tempo de Empresa, Sexo e Faixa Etária (últimos 3 opcionais).
- Este questionário é o "modelo pré-carregado de NR-1" citado no item 5.3 do escopo — serve de seed data tanto para o construtor de formulários quanto para o schema do banco (perguntas, dimensões, opções, tabelas de segmentação).

## Fase 1 — Modelo de dados (iniciado em 03/07/2026)
Migrations Flyway em `02-modelo-dados/migrations/`:
- `V1__schema_inicial.sql` — 20 tabelas (Postgres): empresa (tenant), usuario (Consultor/Admin Empresa, sem login para colaborador), departamento, colaborador, tabelas de domínio (dominio_unidade, dominio_ghe, dominio_grupo_ocupacional, dominio_tempo_empresa, dominio_sexo, dominio_faixa_etaria), construtor de formulários versionado (formulario_modelo → formulario_versao → bloco → pergunta → opcao_resposta), pesquisa (ciclo disparado por empresa, com link_token público via UUID), pesquisa_departamento_alvo, resposta + resposta_item (com snapshot de segmentação mesmo quando anônima, campo de consentimento LGPD e hash de dispositivo p/ evitar duplicidade), log_auditoria.
- `V2__seed_nr1_e_taxonomias.sql` — gerado automaticamente a partir do `Modelo_Questionario_NR1.xlsx` (script `build_seed_sql.py`, não versionado no projeto): popula as 6 tabelas de domínio e cria o formulario_modelo "NR-1 — Riscos Psicossociais" com suas 11 blocos (10 dimensões + 1 de perguntas abertas), 37 perguntas e 136 opções de resposta.

Decisões de modelagem:
- **Versionamento de formulário**: cada publicação gera uma nova `formulario_versao` imutável; pesquisas já disparadas continuam referenciando a versão antiga (não afeta respostas em andamento, conforme item 5.3 do escopo).
- **Reuso entre empresas**: `formulario_modelo`/`formulario_versao` não têm `empresa_id` — são globais, e cada `pesquisa` linka uma empresa a uma versão de formulário.
- **Score de risco já normalizado**: `opcao_resposta.valor` vai de 1 (menor risco) a 4 (maior risco) e `resposta_item.valor_numerico` guarda essa mesma escala de forma desnormalizada, pronta para agregações do dashboard sem precisar inverter polaridade em runtime.
- **Anonimato com segmentação**: `resposta` grava departamento/unidade/GHE/grupo ocupacional/tempo de empresa mesmo quando `colaborador_id` é NULL (resposta anônima), preservando os recortes analíticos exigidos no item 5.5.
- `formulario_modelo.criado_por_usuario_id` fica NULL no seed (a migration roda antes de existir um usuário Consultor real; a aplicação deve preencher esse vínculo depois).

Validação: sem Postgres disponível no ambiente do assistente (sandbox sem root), o schema e o seed foram validados com `pglast` (parser real do Postgres, via `pip install pglast`) — sintaxe OK nos dois arquivos (45 + 18 statements) — e com um checador de integridade referencial próprio em Python que confirma que todas as FKs entre as tabelas seedadas resolvem corretamente (20 tabelas, 11 blocos, 37 perguntas, 136 opções, taxonomias completas). Recomenda-se rodar as migrations num Postgres real (`flyway migrate` ou `docker run postgres` local) antes de seguir para o backend.

## Fase 1 — Scaffold do backend Spring Boot (03/07/2026)
Projeto Gradle em `03-backend/` (Java 17 + Spring Boot 3.3.4 + Gradle):
- `domain/` — 20 entidades JPA (uma por tabela do V1) + enums (`Papel`, `TipoPergunta`, `Polaridade`, `StatusPesquisa`) que espelham os CHECK constraints do schema.
- `repository/` — 20 interfaces Spring Data JPA, com finders escopados por `empresaId` nos agregados multi-tenant (Departamento, Colaborador, Usuario, Pesquisa).
- `src/main/resources/db/migration/` — as mesmas migrations de `02-modelo-dados/`, já no formato Flyway.
- `application.yml` com Flyway habilitado e `ddl-auto: validate` (schema é fonte de verdade, não o Hibernate).
- README no próprio `03-backend/` explica como rodar (`./gradlew bootRun`, contra um Postgres local já rodando) e lista o que falta: controllers REST, Spring Security + JWT, cálculo de risco, testes.

Validação: sandbox do assistente não tem JDK 17 nem acesso ao Maven Central (rede restrita), então não foi possível rodar `./gradlew build`. Em vez disso: sintaxe dos 48 arquivos `.java` validada com `javalang`; todo `@Table`/`@Column`/`@JoinColumn` comparado programaticamente contra `V1__schema_inicial.sql` via `pglast` (zero divergências, as 20 tabelas têm entidade correspondente); imports internos conferidos. **Recomendo rodar `./gradlew build` localmente antes de avançar para os controllers**, para pegar o que só o compilador real deteca.

~~**Gap conhecido**: faltava o Gradle Wrapper completo~~ **RESOLVIDO** — rodou no IntelliJ (compilou e o Spring Boot subiu; 20 repositórios JPA escaneados com sucesso). Único erro encontrado depois foi de conexão com o banco (role inexistente), corrigido recriando o volume do Postgres.

**Nome do banco/usuário**: renomeado de `pesquisa_nr1` para `rh_analytics` (`spring.application.name: rh-analytics-backend`), a pedido do Fellipe — mais alinhado a uma plataforma de analytics de RH do que só NR-1. Ficou restrito a isso: o nome do projeto Gradle (`pesquisa-nr1-backend` em `settings.gradle`) e o pacote Java (`com.pesquisanr1.backend`) foram mantidos como estão, por decisão explícita (mudar o pacote é um rename maior, tocando os arquivos .java).

**Docker removido (03/07/2026, à noite)**: o `docker-compose.yml` (Postgres em container, banco `rh_analytics`) nunca chegou a ser usado de verdade — o Fellipe sempre rodou contra um Postgres local instalado direto na máquina (`localhost:5432/postgres`, user/senha `postgres`, banco `postgres`), configurado assim no `application.yml`. A pedido dele, o arquivo `docker-compose.yml` foi removido do projeto para não confundir (não tem mais a opção "subir Postgres via Docker" documentada). Se algum dia precisar de Docker de novo, é só recriar um `docker-compose.yml` simples com Postgres 16 apontando pras mesmas credenciais do `application.yml`.

## Fase 1 — API REST (03/07/2026, "preciso entregar hoje")
Adicionado em cima do scaffold acima, no mesmo `03-backend/` (agora 93 arquivos `.java`):
- **`security/`** — login JWT completo: `JwtService` (gera/valida token), `JwtAuthenticationFilter`, `SecurityConfig` (`/api/auth/**` e `/api/publico/**` liberados, resto exige token), `UsuarioPrincipal`/`CustomUserDetailsService` sobre a entidade `Usuario`.
- **`V3__seed_usuario_consultor_dev.sql`** — usuário Consultor de desenvolvimento pronto pra logar hoje: `consultor@rhanalytics.dev` / `Admin@123` (senha com hash bcrypt gerado localmente, trocar antes de produção). Também vincula esse usuário como criador do formulário-modelo NR-1 seedado em V2.
- **`controller/` + `web/`** (DTOs por feature): `AuthController` (login), `EmpresaController` (CRUD, só Consultor), `DepartamentoController`/`ColaboradorController` (multi-tenant via `TenantSecurity`), `FormularioController` (lê a estrutura blocos>perguntas>opções de uma `formulario_versao`), `PesquisaController` (dispara pesquisa, gera `link_token` público), `RespostaPublicaController` (`/api/publico/pesquisas/{linkToken}` — GET abre o formulário, POST envia resposta, com ou sem identificação, checando duplicidade e status ATIVA da pesquisa), `DashboardController` (média de risco por dimensão/departamento + taxa de adesão, com classificação baixo/médio/alto por limiares 2.0/3.0 — **assumido, validar com o consultor**).
- **`GlobalExceptionHandler`** padroniza erros (404/403/401/400) em vez de stack trace cru.

Validação (mesmas limitações de ambiente do scaffold original — sem JDK 17/Maven Central no sandbox do assistente): sintaxe dos 93 `.java` validada com `javalang` (identificou e corrigiu 2 problemas reais: uso de `record` e de text blocks `"""`, que a lib de validação não entende mas o Java 17 real aceita — removidos para simplificar e por segurança, já que não dava pra confirmar 100%); imports internos conferidos; migrations V1+V2+V3 revalidadas com `pglast`. Também corrigido durante a revisão: um `Map.of()` no `JwtService` que quebraria em runtime para o Consultor (empresa_id nulo não é permitido em `Map.of`) e uma condição redundante/morta no `RespostaService`.

**Ainda falta** (ver README `03-backend/`): testes automatizados, exportação PDF/Excel, notificações/lembretes (Fase 2), tela de cadastro de usuários (hoje só o seed de dev), importação em massa de colaboradores.

### Bugs encontrados rodando de verdade (03/07/2026, tarde)
Dois problemas só apareceram ao rodar contra um Postgres real (a validação estática do assistente não pega isso):
1. **`application.yml` com bytes nulos no final** (resíduo de uma edição anterior) quebrava o parser YAML ("special characters are not allowed"). Corrigido reescrevendo o arquivo.
2. **`V2__seed_nr1_e_taxonomias.sql` inserindo `formulario_modelo.criado_por_usuario_id = 1`** em vez de `NULL` — violava a FK porque a tabela `usuario` está vazia nesse ponto da migration (só V3, que roda depois, cria o primeiro usuário). Isso já tinha sido "corrigido" na sessão de modelagem de dados, mas a correção não chegou a ser salva nos arquivos entregues; o script gerador (`build_seed_sql.py`, não versionado no projeto) já tinha a versão certa. Regenerado e sincronizado em `02-modelo-dados/migrations/` e `03-backend/src/main/resources/db/migration/`. Se você rodar migrations antigas/cacheadas em algum lugar, apague o schema e rode de novo do zero.
3. **`LazyInitializationException` no link público** (`RespostaPublicaController.abrir`): o método pegava `pesquisa.getFormularioVersao()` (proxy lazy) já com a transação que carregou `pesquisa` fechada, e passava esse proxy para outro serviço — o Hibernate não conseguia mais inicializá-lo. Aparecia no navegador como um 403 genérico. Corrigido buscando a versão do formulário por id (`formularioService.carregarEstrutura(id)`, que abre a própria transação), igual ao endpoint autenticado já fazia.
4. **Link público apontava para o endpoint JSON do backend, não para a página do frontend**: `PesquisaResponse.linkPublico` era montado com `app.public-base-url` (`http://localhost:8080`) + `/api/publico/pesquisas/{token}` — abrir isso no navegador só mostra o JSON cru, não dá pra responder a pesquisa. Adicionada nova propriedade `app.public-frontend-url` (default `http://localhost:5173`, env `PUBLIC_FRONTEND_URL`) e o link agora é montado como `{frontend}/publico/pesquisas/{token}`, que é a rota real do React (`RespostaPublicaPage`). Ajustado em `application.yml`, `PesquisaController` e `PesquisaResponse`.

Próximos passos sugeridos da Fase 1: controllers REST (construtor de formulários, disparo de pesquisa, submissão via link público, endpoints do dashboard), Spring Security + JWT para Consultor/Admin, cálculo de nível de risco por dimensão a partir de `resposta_item.valor_numerico`.

## Fase 1 — Frontend React (03/07/2026, mesma entrega de hoje)
`04-frontend/` — SPA React 18 + Vite 5 + react-router-dom 6, consumindo a API acima:
- `src/api/client.js` — wrapper `fetch` com JWT no header.
- `src/context/AuthContext.jsx` — login/logout, token e usuário em `localStorage`.
- Páginas: `LoginPage`, `EmpresasPage` (lista/cadastro), `RespostaPublicaPage` (**pública**, `/publico/pesquisas/:linkToken`, renderiza o formulário dinamicamente e envia resposta com ou sem identificação), `PesquisaDashboardPage` (risco por dimensão/departamento, barras em CSS puro).
- Login de dev pré-preenchido: mesmo usuário do seed (`consultor@rhanalytics.dev` / `Admin@123`).

**Validação real, não só estática**: diferente do backend (sem JDK/Maven Central no sandbox do assistente), aqui havia acesso ao registro do npm. Rodado de verdade: `npm install` (65 pacotes) + `npm run build` (43 módulos, `dist/` gerado) — sem erros. É a validação mais forte feita nesta sessão.

**Gap de CORS encontrado e corrigido proativamente** (antes de o Fellipe rodar e bater no erro): o frontend em `localhost:5173` chamando o backend em `localhost:8080` é cross-origin, e `SecurityConfig` não tinha nenhuma configuração de CORS. Adicionado:
- `SecurityConfig.java`: bean `corsConfigurationSource()` (origem, métodos GET/POST/PUT/DELETE/OPTIONS, headers Authorization/Content-Type, `allowCredentials(true)`) e `.cors(...)` no filter chain.
- `application.yml`: nova propriedade `app.cors.allowed-origin` (default `http://localhost:5173`, configurável via env `CORS_ALLOWED_ORIGIN`).

Limitações conhecidas do frontend (ver README `04-frontend/`): sem busca de colaborador por nome (usa ID direto), sem listagem de formulários disponíveis ao disparar pesquisa (usa ID direto, form NR-1 seedado é sempre `1`), sem paginação, sem testes, gráficos em CSS puro (trocar por lib de verdade na Fase 2).

## Fase 1 — Filtro por departamento, gráficos de pizza e menu lateral (03/07/2026, mesmo dia)
A pedido do Fellipe, quatro melhorias sobre o que já estava entregue:

1. **Departamento no formulário público**: `PesquisaPublicaResponse` (backend) agora inclui a lista de departamentos ativos da empresa (`departamentoRepository.findByEmpresaIdAndAtivoTrue`); `RespostaPublicaPage` (frontend) ganhou um seletor "Seu departamento" (opcional, mesmo em resposta anônima) que envia `departamentoId` no POST. O backend já suportava esse campo desde a Fase 1 original (`RespostaSubmitRequest.departamentoId`, `RespostaService`, e a agregação `mediaRiscoPorDepartamento` já filtrava por `resposta.departamento`) — só faltava o frontend capturar essa informação, então essa era a peça que faltava para os filtros por departamento funcionarem de verdade.
2. **Quantidade de respondentes vs. total da empresa**: já existia no `DashboardResponse` (`respondentesConcluidos`, `colaboradoresAtivos`, `taxaAdesao`); agora aparece também como gráfico de pizza (ver item 3).
3. **Gráficos de pizza com %**: novo componente `GraficoPizza.jsx` (CSS puro via `conic-gradient`, sem lib externa — mesmo padrão das barras). Usado em `PesquisaDashboardPage` (respondentes vs. pendentes) e no novo dashboard de início da empresa.
4. **Filtro por departamento no dashboard da pesquisa**: dropdown em `PesquisaDashboardPage` que filtra a seção "Risco por departamento" (filtragem client-side sobre os dados já retornados, sem chamada extra à API).
5. **Menu lateral (sanduíche) + dashboard de início**: `EmpresaDetalhePage` (uma página só, tudo junto) foi dividida em `EmpresaLayout.jsx` (busca os dados da empresa uma vez e repassa via Outlet context) + 4 sub-rotas: `EmpresaDashboardPage` (novo, é a rota índice — KPIs de departamentos/colaboradores/pesquisas ativas + pizza da pesquisa mais recente/ativa), `DepartamentosPage`, `ColaboradoresPage`, `PesquisasPage`. O botão ☰ no topo da barra lateral recolhe/expande o menu. Rotas: `/empresas/:id` (dashboard), `/empresas/:id/departamentos`, `/empresas/:id/colaboradores`, `/empresas/:id/pesquisas`.

Arquivo antigo `EmpresaDetalhePage.jsx` ficou órfão (não é mais importado por `App.jsx`) — não foi possível apagá-lo por uma restrição do ambiente do assistente, mas não tem efeito nenhum no app; pode ser apagado manualmente quando conveniente.

Validação: sintaxe dos `.java` alterados confirmada com `javalang` (0 bytes nulos, mesma checagem de corrupção de arquivo de sempre). Frontend validado com build real (`npm install` + `npm run build` numa pasta limpa fora do mount, já que o `node_modules` copiado da vez anterior tinha o binário do `esbuild` corrompido de novo — mesma falha documentada antes; refeito do zero): 48 módulos, sem erros.

## Fase 1 — Bug de sessão no ColaboradorController + Docker removido (03/07/2026, noite)
- **`LazyInitializationException` em `GET /api/colaboradores`**: mesmo padrão de bug já visto duas vezes hoje (`RespostaPublicaController`, `PesquisaResponse`) — `ColaboradorResponse` lê `colaborador.getDepartamento().getNome()` (associação lazy), mas `ColaboradorController.listar()` não tinha `@Transactional`, então a sessão do Hibernate já tinha fechado quando o `.map(ColaboradorResponse::new)` rodava. Aparecia como 403 genérico no navegador (Spring Security também retorna 403 pra exceptions não tratadas nesse ponto do filtro), o que inicialmente parecia erro de token/login. Corrigido com `@Transactional(readOnly = true)` no método `listar()`. Revisados os outros controllers de listagem (`Empresa`, `Departamento`, `Pesquisa`) — nenhum outro acessa campo de associação lazy além do `.getId()`, então não têm esse risco.
- **Docker removido**: `docker-compose.yml` nunca foi usado de verdade (o Fellipe sempre rodou contra um Postgres local direto, fora de container). Removido do projeto a pedido dele; README do backend atualizado para não mencionar mais Docker como opção.

## Fase 1 — Headcount da empresa, risco por pergunta e pizza ao lado das barras (03/07/2026, noite, ajustes pré-demonstração)
Pedido do Fellipe pra deixar o dashboard pronto pra mostrar pro consultor:

1. **Quantidade de pessoas na empresa (`empresa.quantidade_colaboradores`)**: migration `V4__empresa_quantidade_colaboradores.sql` adiciona a coluna (nullable). Sem isso, a taxa de adesão era calculada só sobre `colaborador` cadastrados no sistema — em empresas que não pré-cadastram todo mundo (comum quando a pesquisa é majoritariamente anônima), isso deixava a adesão sempre ~100% (gráfico de pizza sempre verde, sem "quem ainda não respondeu"). Agora `DashboardService` usa esse headcount informado manualmente como denominador quando preenchido (> 0), caindo para a contagem de colaboradores cadastrados como fallback. Editável em `EmpresaDashboardPage` (novo card "Quantidade de pessoas na empresa") e no cadastro de empresa em `EmpresasPage`.
2. **Risco por pergunta**: nova agregação no backend (`RespostaItemRepository.mediaRiscoPorPergunta` e `mediaRiscoPorPerguntaEDepartamento`, novo DTO `PerguntaRiscoResponse`, expostos em `DashboardResponse.porPergunta`/`porPerguntaDepartamento`). Nova seção "Risco por pergunta" em `PesquisaDashboardPage` com **dois filtros combináveis**: departamento e pergunta específica — junto com o filtro já existente em "Risco por departamento", cobre o pedido de "filtrar por departamento e por pergunta".
3. **Gráfico de pizza ao lado das barras**: nas seções "Risco por dimensão", "Risco por departamento" e "Risco por pergunta", a pizza aparece ao lado das barras (mesmo dado, dois formatos), pra o consultor decidir qual visualização prefere manter. A fatia da pizza representa o peso da média de risco (1-4) de cada item — não é uma proporção de pessoas, isso está documentado na própria tela.

Validação: `javalang` em todos os `.java` novos/alterados (0 bytes nulos), `pglast` na migration V4 (2 statements OK), build real do frontend (`npm install` + `npm run build` numa pasta limpa): 48 módulos, sem erros.

## Fase 1 — Feedback do consultor após ver a pizza (03/07/2026, madrugada)
Consultor aprovou o design da pizza. Ajustes pedidos em cima disso:

1. **Casas decimais**: pizza mostrava valores tipo `3.6333333333333333`. Corrigido com `formatarValor()` em `GraficoPizza.jsx` (inteiros sem casas, decimais com 2 casas) e o percentual da legenda também passou de 0 para 2 casas decimais.
2. **"Abre nova guia a cada navegação"**: investigado (busca por `target=`, `window.open`, etc. no frontend, nada encontrado) — resolveu sozinho depois que o Fellipe re-subiu os arquivos, indício de que era artefato de build/cache e não bug de código.
3. **Removidos os gráficos de barras**: a pedido do Fellipe, cada seção do dashboard ("Risco por dimensão", "Risco por departamento", "Risco por pergunta") agora mostra só a pizza (antes tinha pizza + barra lado a lado).
4. **Texto completo da pergunta na seção "Risco por pergunta"**: antes o label da pergunta era truncado em 28 caracteres, cortando o texto. Agora `GraficoPizza` recebe um prop `layout` (`horizontal` padrão ou `vertical`) — nessa seção específica usa `layout="vertical"` (pizza em cima, legenda embaixo ocupando a largura toda) e a truncagem é desativada (`fatiasDeRisco(..., null)`), permitindo ler a pergunta inteira. As outras seções (dimensão, departamento) continuam truncando em 28 caracteres e no layout horizontal, já que os labels lá são curtos.

Validação: build real do frontend numa pasta limpa (`npm install` + `npm run build`): 48 módulos, sem erros. Nota: durante a sincronização, dois arquivos (`PesquisaDashboardPage.jsx` no projeto e depois em `outputs/`) apareceram truncados no meio de uma frase ao ler via shell, mesmo o `Read` mostrando o conteúdo completo — reescritos via heredoc e revalidados (0 bytes nulos, contagem de linhas batendo, build passando) antes de dar como concluído.

## Fase 1 — Formulário público em 2 etapas: perfil NR-1 (5.2 a 5.7) + perguntas (03/07/2026, madrugada)
"Ajuste grande no formulário" mencionado no tópico anterior: dividir o formulário público em 2 etapas, usando `01-formulario-nr1/B1 - Questionario Simples - V2.docx` como referência — itens 5.2 a 5.7 do questionário (Unidade, GHE, Grupo Ocupacional, Tempo de Empresa, Sexo, Faixa Etária) viram a Etapa 1 ("perfil do respondente"), e as perguntas de risco (dimensões 1-10 + abertas) continuam sendo a Etapa 2, que já estava pronta.

Confirmado com o Fellipe antes de implementar: (1) Sexo e Faixa Etária continuam opcionais, como o documento já marca — só Unidade, GHE, Grupo Ocupacional e Tempo de Empresa passam a ser obrigatórios, junto com o que já era obrigatório antes; (2) Unidade é um campo novo e separado do Departamento que já existia (Unidade = local físico tipo Matriz/Filial/CD; Departamento = área organizacional tipo RH/Financeiro); (3) as listas de opções (20 Unidades, 35 GHE, 15 Grupos Ocupacionais) ficam fixas por enquanto, iguais para todas as empresas — customização por empresa (a ideia de "se a empresa quiser modificar ela pode") fica como próximo passo, não implementada agora por causa do prazo da demonstração.

Boa surpresa: o modelo de dados já tinha isso todo desde a Fase 1 inicial (tabelas `dominio_unidade`, `dominio_ghe`, `dominio_grupo_ocupacional`, `dominio_tempo_empresa`, `dominio_sexo`, `dominio_faixa_etaria`, todas já seedadas na V2 com exatamente as opções do questionário; colunas correspondentes em `resposta`; `RespostaSubmitRequest`/`RespostaService` já aceitavam e gravavam esses campos) — só não estava exposto em lugar nenhum da API nem do frontend. O trabalho desta rodada foi:

1. **Backend**: `findAllByOrderByOrdemAsc()` nos 6 repositórios de domínio; novo `DominioOpcaoResponse` (DTO genérico reaproveitado pelas 6 tabelas — id sempre exposto como String, mesmo quando a coluna é SMALLINT) e `DominiosResponse` (agrupa as 6 listas); `PesquisaPublicaResponse` ganhou o campo `dominios`, populado em `RespostaPublicaController.abrir()`. `RespostaSubmitRequest` ganhou `@NotNull` em `unidadeCodigo`, `gheCodigo`, `grupoOcupacionalId` e `tempoEmpresaId` (validação também no servidor, não só no formulário).
2. **Frontend**: `RespostaPublicaPage.jsx` reestruturada em 2 etapas com um indicador ("Etapa 1 de 2" / "Etapa 2 de 2"). Etapa 1 traz Departamento (opcional, já existia), Unidade/GHE/Grupo Ocupacional/Tempo de Empresa (obrigatórios, novos selects), Sexo/Faixa Etária (opcionais, novos selects), identificação opcional e o consentimento LGPD — botão "Próximo" valida os campos obrigatórios e o consentimento antes de liberar a Etapa 2. Etapa 2 é exatamente o que já existia (perguntas por bloco), com botão "Voltar" e o envio final continua sendo uma única chamada `POST` com todos os campos das duas etapas juntos.

Validação: `javalang` em todos os `.java` novos/alterados (0 bytes nulos, parse OK). Durante a sincronização dos 4 repositórios com id `Short` (`GrupoOcupacional`, `TempoEmpresa`, `Sexo`, `FaixaEtaria`), o mesmo bug de truncamento do sandbox apareceu de novo (arquivo cortado no meio, sem erro visível na escrita) — identificado pelo `javalang` reclamando de "Unexpected end of input" e corrigido reescrevendo os 4 via heredoc. Build real do frontend numa pasta limpa: 48 módulos, sem erros. O próprio `CONTEXTO.md` também sofreu o mesmo bug de truncamento nesta rodada (via `Edit`, não bash) — identificado pela mesma checagem de bytes nulos/tamanho e corrigido reescrevendo o arquivo inteiro via heredoc.

Próximo tópico: aguardando o Fellipe revisar esta divisão em 2 etapas antes da demonstração.

## Fase 1 — Autocadastro de colaborador por nome/e-mail (03/07/2026, madrugada)
Pergunta do Fellipe: "quando a pessoa se identifica, cadastra automaticamente no sistema?" Resposta antes desta mudança: não — a identificação exigia digitar um `colaboradorId` (ID interno numérico) que só existia se o Consultor/Admin tivesse cadastrado a pessoa manualmente antes. Na prática isso inviabilizava a identificação espontânea (ninguém sabe seu próprio ID interno).

Escolhido pelo Fellipe entre 3 opções (autocadastro automático / busca sem criar / deixar como está): **autocadastro automático por nome + e-mail**.

1. **Backend**: `ColaboradorRepository.findByEmpresaIdAndEmail` (novo finder). `RespostaSubmitRequest` trocou `colaboradorId` por `nomeColaborador` + `emailColaborador` (`@Email`, ambos opcionais — nulos/vazios = resposta anônima). `RespostaService.registrar()`: identificação agora é `email != null && !email.isBlank()`; busca colaborador existente pelo par (empresa, e-mail) e, se não encontrar, cria um novo automaticamente (`orElseGet`) com o nome informado (ou o próprio e-mail como fallback de nome). O check de "já respondeu esta pesquisa" continua igual, agora em cima do colaborador encontrado/criado.
2. **Frontend**: `RespostaPublicaPage.jsx` trocou o campo único "Seu código de colaborador" por dois campos lado a lado ("Seu nome" + "Seu e-mail", `type="email"`), reaproveitando a mesma grade de 2 colunas da Etapa 1. Também corrigido, de passagem, um bug latente que já existia antes desta mudança: quando a pesquisa **exige** identificação (`permiteRespostaAnonima = false`), o checkbox "quero me identificar" não aparece (some, já que não é opcional) mas os campos de identificação continuam obrigatórios — nesse caso a variável que controlava se os dados eram enviados (`identificarSe`) nunca virava `true`, então o nome/e-mail digitados nunca eram de fato enviados ao backend. Corrigido com uma variável derivada `vaiSeIdentificar = identificarSe || !pesquisa.permiteRespostaAnonima`, usada tanto para exibir os campos quanto para decidir o que enviar no POST.

Validação: `javalang` nos 3 `.java` alterados (0 bytes nulos, parse OK). De novo o bug de truncamento do sandbox apareceu — desta vez em `RespostaPublicaPage.jsx` depois de duas edições pequenas via `Edit` (o `Read` mostrava o arquivo completo com 318 linhas, mas o shell via só 292, cortado no meio de uma tag) — corrigido reescrevendo o arquivo inteiro via heredoc. Build real do frontend numa pasta limpa: 48 módulos, sem erros.

## Fase 1 — Identificação simplificada para só nome (03/07/2026, madrugada)
Ajuste em cima da seção anterior: o Fellipe decidiu que e-mail não deveria ser obrigatório na identificação. Perguntei como tratar a deduplicação sem e-mail como chave, e a escolha dele foi: **só nome, sem tentar evitar duplicidade** — cada resposta identificada cria um colaborador novo com esse nome, mesmo que a mesma pessoa já tenha respondido antes com o mesmo nome.

1. **Backend**: `RespostaSubmitRequest` perdeu `emailColaborador`, ficou só `nomeColaborador`. `RespostaService.registrar()`: identificado = nome preenchido; sempre cria um `Colaborador` novo (sem buscar por e-mail nem checar duplicidade de resposta por colaborador, já que o colaborador é sempre novo). `ColaboradorRepository.findByEmpresaIdAndEmail` ficou no repositório sem uso aqui (pode servir pra outra tela de busca de colaborador no futuro).
2. **Frontend**: `RespostaPublicaPage.jsx` removeu o campo "Seu e-mail", ficou só "Seu nome" na Etapa 1.

Validação: `javalang` nos `.java` alterados (0 bytes nulos, parse OK), build real do frontend numa pasta limpa: 48 módulos, sem erros.

**Nota para o Fellipe levar em conta**: sem deduplicação, nada impede a mesma pessoa (ou qualquer pessoa) de responder a mesma pesquisa várias vezes se digitar um nome diferente (ou até o mesmo) a cada vez — isso é uma troca consciente de simplicidade por robustez contra respostas repetidas, vale mencionar pro consultor se ele perguntar sobre integridade dos dados.

## Fase 1 — Rodada "deixar profissional" (03/07/2026, madrugada)
O Fellipe pediu uma auditoria do que faltava para o sistema parecer profissional antes da
demonstração. Reportei uma lista (anti-spam do link público, responsividade mobile, favicon,
zero testes automatizados, sem tela de gestão de usuários, sem exportação, sem importação em
massa, limiares de risco não validados) e ele pediu para resolver tudo, exceto testes
automatizados. Perguntei sobre notificações por e-mail (dependem de SMTP real, que eu não tenho
como testar) e ele decidiu deixar isso de fora por agora.

1. **Anti-spam/reenvio do link público**: `src/utils/dispositivo.js` (novo) gera um UUID por
   navegador guardado em `localStorage` e reenvia sempre o mesmo valor como `dispositivoHash` a
   cada submissão. Backend: `RespostaRepository.existsByPesquisaIdAndDispositivoHash` +checagem em
   `RespostaService.registrar()` (rejeita antes de gravar qualquer coisa); migration
   `V5__indice_dispositivo_hash.sql` adiciona um índice único parcial `(pesquisa_id,
   dispositivo_hash) WHERE dispositivo_hash IS NOT NULL` como segunda camada de defesa contra
   corrida de concorrência (o check em código sozinho não é atômico). `GlobalExceptionHandler`
   ganhou um handler para `DataIntegrityViolationException` (409, em vez de 500 cru) cobrindo esse
   e outros casos de constraint única (ex: e-mail de usuário). Não é à prova de um usuário técnico
   (limpar o navegador contorna), mas cobre clique duplo/F5/reabrir a aba.
2. **Responsividade mobile**: `styles.css` ganhou dois breakpoints (`768px` e `480px`) cobrindo o
   que mais quebrava em tela estreita — menu lateral da empresa (vira barra horizontal em vez de
   coluna fixa de 220px), KPIs (`flex-wrap`), tabelas (`overflow-x: auto` em vez de espremer
   colunas), card de login/formulário público (largura fluida) e os botões de ação da Etapa 2 do
   formulário público (empilham em vez de ficar lado a lado). Prioridade foi o formulário público,
   já que é a tela mais provável de ser aberta no celular pelo colaborador.
3. **Favicon/branding**: `public/favicon.svg` (novo, ícone simples "RH" em azul/cinza escuro) +
   `<link rel="icon">` em `index.html` (estava usando o ícone padrão do Vite).
4. **Gestão de usuários**: antes só existia o usuário Consultor de desenvolvimento (seed da
   migration V3) — não havia como criar um segundo usuário, dar acesso a um Admin de empresa
   cliente, ou trocar senha pela interface. Backend: `UsuarioController` novo
   (`GET/POST/PUT /api/usuarios`, `PUT /api/usuarios/{id}/senha`, `POST /api/usuarios/{id}/desativar`,
   restrito a `hasRole('CONSULTOR')`), com `UsuarioRequest`/`UsuarioResponse`/`TrocarSenhaRequest`;
   a regra "CONSULTOR nunca tem empresa, ADMIN_EMPRESA sempre tem" (constraint
   `chk_usuario_papel_empresa` do banco) é validada em código antes de chegar no banco, com
   mensagem de erro amigável. Frontend: `UsuariosPage.jsx` nova (listar, criar com nome/e-mail/senha/
   papel/empresa, trocar senha inline, desativar), rota `/usuarios`, link "Usuários" no header
   (visível só para o Consultor).
5. **Importação em massa de colaboradores via CSV**: item que já estava listado como pendência
   desde a Fase 0. Backend: `ColaboradorImportacaoService` novo — parser CSV simples (sem
   biblioteca externa, para não depender de resolução de dependência nova no Maven Central, que é
   restrito neste ambiente), casa `departamento` pelo nome (cria automaticamente se não existir) e
   `unidade`/`ghe`/`grupo_ocupacional`/`tempo_empresa` pela descrição exata dos catálogos fixos
   (sem diferenciar maiúsculas/minúsculas); linha sem correspondência nesses catálogos ainda é
   importada, só fica sem aquele campo (registrado como aviso). Nome é a única coluna obrigatória;
   e-mail duplicado na mesma empresa pula a linha. Endpoint
   `POST /api/colaboradores/importar?empresaId=` (multipart). Frontend: `ColaboradoresPage.jsx`
   ganhou uma seção de upload de CSV com resumo do resultado (criados/pulados/avisos por linha);
   `api/client.js` ganhou um método `upload()` que não força `Content-Type: application/json`
   (deixa o navegador montar o multipart sozinho).
6. **Exportação CSV do dashboard**: outro item pendente desde a Fase 0 (documento de escopo pedia
   "exportação PDF/Excel" — comecei pelo CSV por ser direto e não depender de biblioteca nova de
   PDF/Excel sem conseguir testar a resolução dela neste ambiente sandbox). Backend: novo endpoint
   `GET /api/pesquisas/{id}/dashboard/exportar` em `DashboardController`, reaproveitando o mesmo
   `DashboardService.gerar()` já usado pela tela — monta um CSV com `;` como separador e `,` como
   decimal (formato que o Excel em português abre direto com duplo clique, sem assistente de
   importação), BOM UTF-8 no início (acentos aparecem certos no Excel do Windows), com seções para
   resumo geral, risco por dimensão, por departamento e por pergunta. Frontend: `api/client.js`
   ganhou um método `download()` (baixa como blob porque o endpoint exige `Authorization`, então um
   `<a href>` comum não funcionaria); botão "Exportar CSV" em `PesquisaDashboardPage.jsx`, com um
   estado de erro separado do erro de carregamento inicial (senão uma falha ao exportar apagaria o
   dashboard inteiro da tela, que já tinha carregado com sucesso).

Validação: `javalang` em todos os `.java` novos/alterados desta rodada (16 arquivos, 0 bytes
nulos, parse OK), `pglast` na migration V5 (1 statement OK), build real do frontend numa pasta
limpa: 50 módulos, sem erros. De novo apareceu o bug de truncamento do sandbox em vários arquivos
durante esta rodada (`index.html`, `App.jsx`, `ColaboradoresPage.jsx`, `PesquisaDashboardPage.jsx`)
— sempre pego pela checagem de bytes nulos/tamanho antes de seguir, e corrigido reescrevendo via
heredoc.

Ficou de fora por decisão do Fellipe: testes automatizados. Ficou de fora por falta de infra
(sem SMTP definido): notificações/lembretes por e-mail. Segue em aberto (não é código, é uma
conversa com o consultor): validar os limiares de risco (2.0/3.0) e decidir se as listas de
Unidade/GHE/Grupo Ocupacional devem ser customizáveis por empresa.

## Fase 1 — "Detalhes por pergunta" (distribuição literal, estilo Google Forms) (09/07/2026)
Pedido do Fellipe, com um print do resumo nativo do Google Forms como referência: uma tela
mostrando, pergunta por pergunta, a distribuição das respostas exatamente como o Forms mostra
(pizza colorida por opção literal — "Nunca"/"Raramente"/etc., com "N respostas" — e lista de
textos crus para as perguntas abertas), com filtro por departamento "e tudo mais". Decisões
tomadas com ele antes de implementar: (1) nova seção dentro da própria página do dashboard da
pesquisa, não uma rota separada; (2) filtro combinável por toda a segmentação já existente
(departamento, Unidade, GHE, Grupo Ocupacional, Sexo, Faixa Etária, Tempo de Empresa), não só
departamento.

1. **Backend**: nova query `respostasDetalhadasPorPesquisa` em `RespostaItemRepository` — uma
   linha por `resposta_item` da pesquisa (sem agregação), com `perguntaId`, `opcaoRespostaId`
   (nulo em pergunta `TEXTO_ABERTO`), `textoLivre` e a segmentação completa da resposta.
   **Bug pego antes de rodar**: a primeira versão navegava os campos de segmentação por path
   implícito (ex.: `r.departamento.nome`), que em JPQL/Hibernate vira `INNER JOIN` por padrão —
   como departamento/sexo/faixa etária/etc. são todos opcionais, isso descartaria da consulta
   qualquer resposta com algum desses campos em branco (praticamente todas). Corrigido trocando
   por `left join` explícito em cada associação opcional (`r.departamento`, `r.unidade`, `r.ghe`,
   `r.grupoOcupacional`, `r.sexo`, `r.faixaEtaria`, `r.tempoEmpresa`, `ri.opcaoResposta`) antes de
   navegar os campos não-id de cada uma. Novo endpoint `GET
   /api/pesquisas/{id}/dashboard/respostas-detalhadas` (`DashboardController` +
   `DashboardService.gerarRespostasDetalhadas`, reaproveitando `FormularioService.carregarEstrutura`
   para trazer blocos > perguntas > opções da mesma versão de formulário da pesquisa — importante
   pra pizza mostrar todas as opções de cada pergunta mesmo as com zero respostas, igual ao Forms).
   Novos DTOs `RespostaDetalheProjection`/`RespostaDetalheResponse`/`RespostasDetalhadasResponse`.
2. **Frontend**: novo componente `RespostasPorPergunta.jsx`, renderizado como mais uma seção em
   `PesquisaDashboardPage.jsx` (depois de "Risco por pergunta"). Sete filtros combináveis (AND
   entre os preenchidos), com as opções de cada dropdown extraídas das próprias respostas
   retornadas. Para pergunta fechada, reaproveita o `GraficoPizza` já existente, mas com cor por
   opção literal (paleta fixa, não a paleta de nível de risco baixo/médio/alto usada no resto do
   dashboard) e todas as opções da pergunta representadas mesmo com 0 respostas. Para pergunta
   `TEXTO_ABERTO`, lista os textos crus (sem agregação), igual à seção "Pergunta Aberta" do Forms.
   Estilos novos em `styles.css` (`filtros-segmentacao`, `detalhe-bloco`, `pergunta-detalhe`,
   `lista-texto-livre`), com breakpoint mobile pros 7 filtros empilharem em vez de espremer.

Validação: `javalang` nos 6 arquivos `.java` novos/alterados (0 bytes nulos, parse OK — de novo
apareceu o bug de truncamento do sandbox, desta vez em `RespostaItemRepository.java`, pego pela
mesma checagem de tamanho/bytes e corrigido reescrevendo via heredoc). Build real do frontend numa
pasta limpa (`npm install` + `npm run build`): 51 módulos, sem erros. **Sem Postgres/JDK no
sandbox do assistente**, então a query JPQL nova (a mais complexa já escrita neste projeto, com 8
joins) não pôde ser executada de verdade — só revisada manualmente campo a campo contra as
entidades. Recomendo fortemente rodar e abrir essa seção contra dados reais antes da próxima
demonstração, prestando atenção especial em respostas anônimas e em respostas sem sexo/faixa
etária preenchidos (é exatamente o caso que o bug do `INNER JOIN` implícito, se ainda houver
algum ponto não corrigido, faria desaparecer).

**Ajuste rápido logo depois**: como a seção "Detalhes por pergunta" deixou a página do dashboard
bem mais longa, foi adicionado um botão "Ver detalhes por pergunta" no cabeçalho do dashboard que
rolava a tela até a seção (`scrollIntoView`). Isso foi revisto na rodada seguinte (ver abaixo).

## Fase 1 — "Detalhes por pergunta" virou página própria + removida "Risco por pergunta" (09/07/2026)
Depois de ver a tela rodando (print do Fellipe), dois ajustes: (1) a seção "Risco por pergunta" do
dashboard (pizza única com a média de risco de todas as 34 perguntas misturadas, muitas fatias,
pouco legível) foi **removida** da página — tirados a seção, os filtros de departamento/pergunta e
o estado (`filtroDeptoPergunta`, `filtroPergunta`, `porPerguntaFiltrado`) de
`PesquisaDashboardPage.jsx`; a agregação equivalente no backend (`porPergunta`/
`porPerguntaDepartamento` em `DashboardResponse`) e a mesma seção na exportação CSV **não** foram
mexidas, só pararam de aparecer na tela. (2) "Detalhes por pergunta" deixou de ser uma seção dentro
do dashboard e virou **página própria**: novo componente `DetalhesPorPerguntaPage.jsx`, nova rota
`/pesquisas/:pesquisaId/detalhes-por-pergunta` em `App.jsx`, e o botão do dashboard trocou de
"rolar até a seção" para um link de verdade (`<Link className="btn-secundario btn-link">`, novo
estilo `.btn-link` para o link parecer um botão).

Validação: build real do frontend numa pasta limpa (`npm install` + `npm run build`): 52 módulos,
sem erros. De novo o bug de truncamento do sandbox apareceu (`PesquisaDashboardPage.jsx`,
`RespostasPorPergunta.jsx`, `styles.css`, `App.jsx` vinham truncados/com bytes nulos quando lidos
via shell depois de editados pela ferramenta de edição, mesmo o `Read` mostrando o conteúdo
completo) — pego pela build falhando (`Unexpected end of file` no `App.jsx`) e pela checagem de
bytes nulos, corrigido reescrevendo os arquivos via heredoc antes de rebuildar com sucesso.

## Fase 2 — Relatório Técnico Final automático + prazo de resposta + texto de abertura (16/07/2026)
Consultor mandou o modelo `RELATÓRIO TÉCNICO FINAL - V2.docx` (Instituto DHI, Metodologia DHI®/MDIPO,
14 seções) e o `RASCUNHO.docx` (texto de abertura/consentimento do formulário público). Decisão
explícita do Fellipe, revertendo um plano anterior: **nada de IA/LLM em nenhuma parte do sistema** —
o projeto existe justamente para o consultor parar de colar respostas no GPT, então até a seção 8
(categorização de respostas abertas) precisa ser determinística. Implementado em fases:

**Fase A — dados novos**: migration `V6__empresa_relatorio_e_texto_abertura.sql` adiciona em
`empresa`: `cidade`, `uf`, `responsavel_tecnico_nome`, `responsavel_tecnico_crp` (fica na empresa,
não numa tabela de config global — hoje é o mesmo psicólogo pra várias empresas, mas o campo é por
empresa pra já suportar outro profissional/local no futuro) e `texto_abertura_formulario` (TEXT).
Exposto em `EmpresaRequest`/`EmpresaResponse`/`EmpresaController`, editável numa nova seção "Dados
para o Relatório Técnico e formulário público" em `EmpresaDashboardPage.jsx`. O texto de abertura
aparece na Etapa 1 do formulário público (`RespostaPublicaPage.jsx`, via `PesquisaPublicaResponse`
→ precisou de `PesquisaRepository.findByLinkTokenComEmpresa` com `join fetch empresa`, porque o
controller público lê `pesquisa.getEmpresa()` depois que a transação de `RespostaService` já
fechou — mesmo tipo de cuidado de LazyInitializationException já documentado nesta fase anterior).

**Fase F — prazo de resposta**: `Pesquisa.dataInicio`/`dataFim` já existiam no schema mas nunca
eram expostos nem aplicados. Adicionado `PesquisaRequest.duracaoDias` (dropdown "2/5/7/15/30 dias"
em `PesquisasPage.jsx`, já que é assim que o consultor pensa o prazo) — `PesquisaService` calcula
`dataFim = dataInicio + duracaoDias` quando `dataFim` não vem explícito. `RespostaService` agora
barra resposta também quando `dataFim` já passou (além do status ATIVA). Novo
`PesquisaEncerramentoJob` (`@Scheduled`, roda de hora em hora, `@EnableScheduling` no
`BackendApplication`) encerra sozinho pesquisas vencidas. Botão manual "Encerrar agora" por
pesquisa (`POST /api/pesquisas/{id}/encerrar`).

**Fase B — classificação de 4 níveis**: `ClassificacaoRisco` (pacote novo
`service/report`) — Muito Favorável ≤2.0, Favorável 2.0–2.5, Atenção 2.5–3.0, Preocupante >3.0
(mesmos limiares 2.0/3.0 já usados no dashboard interno, só subdividindo o meio), com prioridade
Baixa/Média/Alta derivada. **Valores propostos por mim, ainda não validados com o consultor.**

**Fase C — geração do relatório (o grosso do trabalho)**: novo endpoint
`GET /api/pesquisas/{id}/relatorio` (`RelatorioController`) baixa o `.docx` completo, montado do
zero via Apache POI (`poi-ooxml` 5.2.5, novo em `build.gradle`) — não é um template Word preenchido
por placeholder, é gerado programaticamente reproduzindo as 14 seções do modelo. Peças:
- `TextoRelatorioEstatico.java`: todo o texto fixo/legal do modelo (apresentação, objetivo,
  fundamentação 3.1–3.5, metodologia 4.1–4.5 incl. as 10 dimensões com base conceitual,
  limitações, encerramento, responsabilidade técnica, referências) transcrito verbatim.
- `GraficoImagemService.java`: gera os gráficos de pizza como PNG via JFreeChart (`jfreechart`
  1.5.4, novo em `build.gradle`) — o relatório é um Word estático, não dá pra "printar" o
  componente React (`GraficoPizza.jsx`, que é CSS puro), então os gráficos do relatório usam a
  mesma paleta mas são desenhados de novo no backend.
- `ClassificadorTextoAberto.java`: substitui a ideia original (IA lendo e categorizando as
  respostas abertas) por um dicionário fixo de palavras-chave PT-BR (positivos:
  reconhecimento/orgulho/bom relacionamento/etc.; atenção: sobrecarga/conflito/assédio/estresse/
  etc.), sem chamada externa nenhuma. Respostas tipo "não"/"n/a" ficam de fora das duas listas.
  É uma aproximação mais simples que leitura humana ou de IA — o consultor deve revisar a Seção 8
  antes de assinar, mesma lógica de revisão humana que ele já faz hoje.
- `TextoRelatorioTemplates.java`: interpretação por pergunta, síntese por dimensão, "Considerações
  Técnicas" (9.1) e "Conclusão" (11) — frases fixas parametrizadas por faixa de risco/percentual e
  pelas dimensões melhor/pior avaliadas, sem geração de linguagem livre.
- `ReportService.java`: coleta e agrega tudo (reaproveita `respostasDetalhadasPorPesquisa` já
  existente da Fase "Detalhes por pergunta"; nova query `RespostaRepository.respostasParaAmostra`
  — com o mesmo cuidado de `left join` explícito nas associações opcionais — para a Seção 5,
  contando por submissão/pessoa, não por resposta de pergunta).
- `DocxRelatorioBuilder.java`: monta o `.docx` via POI (XWPF) seção por seção. Não reproduz a capa/
  identidade visual exata do modelo original (imagem de capa, sumário automático com número de
  página) — gera um Word limpo e completo para o consultor revisar/formatar antes de assinar.

Botão "Gerar Relatório Técnico" no `PesquisaDashboardPage.jsx` (Fase D), baixa o `.docx` via o
helper `api.download` já existente (mesmo usado no "Exportar CSV").

**Limitações conhecidas / pendências**:
- Limiares da classificação de 4 níveis (Fase B) e o dicionário de palavras-chave da Seção 8
  (Fase C) são propostas minhas — validar com o consultor antes de usar em relatório real.
- O `.docx` gerado não é visualmente idêntico ao modelo original (sem capa/sumário automático).
- Campos `cidade`/`uf`/`responsável técnico`/`texto de abertura` ficam `[a preencher]` no relatório
  até o consultor preenchê-los na tela da empresa.
- **Validação neste sandbox foi parcial**: sem acesso à Maven Central/Gradle (rede bloqueada por
  allowlist), não foi possível rodar um build Java real — os ~15 arquivos novos/alterados do
  backend foram checados com `javalang` (parser de sintaxe) e revisados manualmente linha a linha,
  mas isso **não** substitui `./gradlew build` de verdade, especialmente para os usos de
  Apache POI e JFreeChart (bibliotecas novas, API não testada em runtime). Recomendo fortemente
  rodar `./gradlew build` localmente e gerar um relatório de teste antes de mostrar ao consultor.
  No frontend, `npm run build` deu "Bus error" neste sandbox (binário nativo do Rollup incompatível
  com o ambiente) — os arquivos alterados foram validados com o parser do Babel (sintaxe OK), mas
  recomendo rodar `npm run build` de verdade localmente também. De novo apareceu o bug de
  truncamento do sandbox em vários arquivos (`ClassificacaoRisco.java`, `TextoRelatorioTemplates.java`,
  `TextoRelatorioEstatico.java`, `RespostaRepository.java`, `styles.css`) — todos detectados e
  corrigidos reescrevendo via heredoc antes de fechar a sessão.

## Correções pós-implantação (16/07/2026, sessão de troubleshooting real)
Ao rodar o backend pela primeira vez contra o Postgres real, o consultor bateu em dois erros de
`Schema-validation` do Hibernate causados por descuidos meus na Fase 2:
- **`missing column [cidade]`**: a migration V6 só tinha sido criada em `02-modelo-dados/migrations/`,
  não em `03-backend/src/main/resources/db/migration/` (local que o Flyway realmente lê, conforme
  `application.yml`). Corrigido copiando o arquivo para os dois locais (convenção do projeto).
- **`wrong column type [uf]: found bpchar, expecting varchar(2)`**: a V6 criou `uf CHAR(2)`, que o
  Postgres mapeia pro tipo `bpchar`, mas a entidade `Empresa.uf` é um `String` comum sem
  `columnDefinition`, que o Hibernate espera como `varchar`. Como a V6 já tinha rodado no banco do
  consultor (Flyway não permite editar migration já aplicada — quebra checksum), a correção foi uma
  nova migration `V7__empresa_uf_varchar.sql` (`ALTER TABLE empresa ALTER COLUMN uf TYPE VARCHAR(2)
  USING uf::VARCHAR(2)`), criada nos dois locais de novo.

Depois disso, ajuste visual nos gráficos de pizza do relatório (.docx), a pedido do consultor após ver
o primeiro relatório gerado: os rótulos com % estavam sendo desenhados em cima das fatias (callouts
amarelos sobrepostos, difícil de ler em fatias pequenas). Trocado para: fatias só com cor, sem rótulo
em cima (`plot.setLabelGenerator(null)`), e a legenda (nome + contagem + %) movida para embaixo do
gráfico (`legend.setPosition(RectangleEdge.BOTTOM)` + `plot.setLegendLabelGenerator(...)`). Como o
gráfico ficou mais alto por causa da legenda embaixo, o tamanho de geração do PNG subiu de 420x260 pra
420x320 (`GraficoImagemService.gerarPizzaPng`, chamado em `ReportService`), e o tamanho de inserção no
.docx (`DocxRelatorioBuilder.imagem`) foi ajustado de 380x240 pra 380x290 pra manter a proporção e não
esticar/espremer a imagem.

Bug recorrente do mount stale/truncado (documentado em sessões anteriores) apareceu de novo em
`GraficoImagemService.java` durante essa edição — corrigido reescrevendo via heredoc, igual das
outras vezes.

## Fase E — IA (Claude) nas seções 9.1/11 do Relatório Técnico (22/07/2026)
Depois de ver o relatório determinístico da Fase C rodando de verdade, o consultor gostou muito do
sistema, mas pediu para usar IA na geração das conclusões — segundo ele, a análise por IA "acerta
mais" olhando o conjunto de dados de cada empresa. Isso reverte, parcialmente, a decisão anterior
do Fellipe de "zero IA em qualquer parte do sistema" (ver Fase 2). Antes de implementar, alinhei
com o Fellipe três pontos por `AskUserQuestion`: (1) escopo — só as seções 9.1 (Considerações
Técnicas) e 11 (Conclusão), as mais interpretativas/analíticas; a Seção 8 (categorização de
respostas abertas, que lida com texto literal do colaborador) continua 100% determinística; (2)
provedor — depois de eu levantar preço por relatório de Claude Sonnet 5/Haiku 4.5 e GPT-4.1
mini/GPT-4o (todos na faixa de centavos de dólar por relatório), o Fellipe escolheu **Claude Sonnet
5**, pela precisão de raciocínio; (3) fallback — se a chamada de IA falhar por qualquer motivo, o
sistema cai automaticamente para o texto templatado já existente, nunca trava a geração do
relatório.

Implementação, tudo em `03-backend/`:
- **`application.yml`**: novas propriedades `app.ia.anthropic-api-key` (env `ANTHROPIC_API_KEY`,
  vazio por padrão), `app.ia.anthropic-model` (env `ANTHROPIC_MODEL`, padrão `claude-sonnet-5`) e
  `app.ia.timeout-segundos` (env `ANTHROPIC_TIMEOUT_SEGUNDOS`, padrão 30). Chave única no servidor
  (variável de ambiente), não por empresa — decisão do Fellipe para manter simples.
- **`service/report/RelatorioIaService.java`** (novo): monta um prompt com os dados já agregados
  pelo `ReportService` (nome da empresa, participação, média/situação/prioridade por dimensão,
  dimensões destacadas como fatores protetivos/pontos de atenção, temas identificados nas
  respostas abertas pelo `ClassificadorTextoAberto`) e chama a Messages API da Anthropic via
  `java.net.http.HttpClient` (JDK nativo — **sem adicionar SDK novo** no `build.gradle`, já que o
  parse da resposta usa Jackson, que já vem transitivamente com `spring-boot-starter-web`,
  evitando o risco de uma dependência nova não resolver no ambiente do consultor sem eu poder
  testar aqui). O prompt pede ao modelo que responda só com um JSON
  `{"consideracoesTecnicas": "...", "conclusao": "..."}`, sem inventar números, sem citar nomes de
  colaboradores. Qualquer falha (sem chave, sem internet, timeout, status HTTP != 200, JSON mal
  formado, campos vazios) é capturada e cai no texto determinístico de sempre
  (`TextoRelatorioTemplates.consideracoesTecnicas`/`conclusao`), logando um aviso — a geração do
  relatório nunca quebra por causa da IA.
- **`RelatorioDados.java`**: novo campo `boolean textosGeradosPorIa`, propagado desde
  `ReportService.coletarDados` (que agora chama `relatorioIaService.gerar(...)` em vez de chamar
  `TextoRelatorioTemplates` direto para 9.1/11) até o `.docx`.
- **`DocxRelatorioBuilder.java`**: quando `textosGeradosPorIa` é `true`, adiciona uma nota de
  transparência em itálico/cinza logo abaixo das seções 9.1 e 11 ("Texto gerado com auxílio de
  Inteligência Artificial [...]. Revisão e validação pelo responsável técnico são recomendadas
  antes da entrega deste relatório.") — importante para o psicólogo saber exatamente o que revisar
  com mais cuidado antes de assinar.
- **Frontend** (`PesquisaDashboardPage.jsx`): o aviso abaixo do botão "Gerar Relatório Técnico",
  que antes dizia "sem uso de IA", foi atualizado para refletir que 9.1/11 usam IA para maior
  precisão e o restante segue modelo fixo.

**Custo estimado** (levantado via busca antes de implementar, não é garantia de preço futuro):
Claude Sonnet 5 sai a ~$0,024/relatório nesse volume de tokens; mesmo em alto volume (1.000
relatórios/mês) fica na casa de poucos dólares por mês — não é um fator de decisão relevante frente
à precisão.

**Pendência clara para o Fellipe/consultor**: o sistema só usa IA de verdade quando
`ANTHROPIC_API_KEY` estiver configurada no ambiente do backend (variável de ambiente, não em
lugar nenhum da interface) — sem isso, o relatório continua saindo com o texto templatado da Fase
C, sem aviso visível na tela de que a IA "não rodou" (só aparece nos logs do backend). Vale avisar
o consultor que, na primeira geração, ele deve conferir se a nota de transparência apareceu no
`.docx` para confirmar que a chave está ativa.

Validação: sintaxe dos `.java` novos/alterados confirmada com `javalang` (`RelatorioIaService.java`,
`ReportService.java`, `DocxRelatorioBuilder.java` — 0 bytes nulos, parse OK; `RelatorioDados.java`
não foi checado com `javalang` por ser um `record` top-level, limitação já conhecida do parser
nesta sessão, revisado manualmente); `application.yml` revalidado com `pyyaml` (sintaxe OK, chaves
novas presentes). `PesquisaDashboardPage.jsx` validado com o parser do Babel (sintaxe OK). **Sem
Maven Central/Gradle e sem chave de API real neste sandbox**, a chamada HTTP para a API da
Anthropic não pôde ser testada de ponta a ponta — recomendo fortemente configurar
`ANTHROPIC_API_KEY` num ambiente local, gerar um relatório de teste e conferir manualmente o
formato dos textos (JSON bem formado, sem markdown ao redor) antes de usar em produção.

## Fase E-2 — IA também na Síntese por Dimensão e no Plano de Ação (22/07/2026, mesmo dia)
Logo depois da Fase E, o Fellipe pediu para incluir mais duas partes do relatório na geração por
IA: a "Síntese Técnica da Dimensão" (fecho de cada subseção 7.x, uma por dimensão) e o "Plano de
Ação" (Seção 10), que até então era só uma tabela em branco para o consultor preencher à mão (nem
determinística, nem IA).

Decisão de arquitetura: em vez de multiplicar chamadas de API (uma por dimensão sairia caro e
lento — até 10 chamadas extra por relatório), o `RelatorioIaService` passou a pedir **as quatro
peças numa única chamada**: síntese por dimensão (uma por bloco), 9.1, plano de ação e 11. O
`max_tokens` subiu de 1500 para 4000 para caber a resposta maior.

- **`ItemSinteseDimensao.java`** e **`ItemPlanoAcao.java`** (novos, records top-level, mesmo
  padrão dos outros arquivos de dados do pacote `report`): carregam, respectivamente, o texto de
  síntese por nome de dimensão, e um item de plano de ação (dimensão + ação + indicador — sem
  responsável/prazo/status, que ficam sempre em branco no `.docx` para o consultor definir com a
  empresa, já que são decisões organizacionais que a IA não tem como saber).
- **`RelatorioIaService`**: prompt de sistema reescrito pedindo as 4 peças num JSON só
  (`sintesesPorDimensao`, `consideracoesTecnicas`, `planoDeAcao`, `conclusao`). Parsing tolerante
  por item: se a IA não devolver (ou devolver malformada) a síntese de uma dimensão específica, só
  aquela dimensão cai no texto determinístico já calculado antes da chamada — não derruba a
  resposta inteira. O mesmo vale para o plano de ação (lista vazia = usa
  `TextoRelatorioTemplates.planoDeAcaoPadrao`).
- **`TextoRelatorioTemplates.planoDeAcaoPadrao`** (novo): fallback determinístico do plano —
  um item genérico por dimensão de atenção (ou, se nenhuma, por dimensão-fator-protetivo), texto
  fixo parametrizado, mesmo padrão do resto do arquivo.
- **`ReportService`**: constrói `blocosRelatorio` com a síntese determinística de sempre primeiro
  (precisa da média/situação já calculada para montar o prompt da IA), chama
  `relatorioIaService.gerar(...)` uma vez, e então reconstrói a lista de blocos casando a síntese
  de cada um pelo nome (`sinteseIaPorDimensao.getOrDefault(bloco.nome(), bloco.sinteseTecnica())`)
  — média/situação/prioridade/perguntas/gráficos não mudam, só o texto da síntese é substituído.
- **`RelatorioDados`**: novo campo `List<ItemPlanoAcao> planoDeAcao` (16 componentes no record
  agora).
- **`DocxRelatorioBuilder`**: `secao10PlanoDeAcao` passou a receber `dados` e preencher as colunas
  AÇÃO (prefixada com `[Nome da Dimensão]`) e INDICADOR a partir de `dados.planoDeAcao()`,
  garantindo pelo menos 6 linhas na tabela (linhas extras ficam em branco, como antes, para o
  consultor completar manualmente se quiser). RESPONSÁVEL/PRAZO/STATUS continuam sempre em branco.
  A nota de transparência de IA (já usada em 9.1/11) agora também aparece ao final da Seção 7 (uma
  vez, cobrindo todas as sínteses por dimensão) e ao final da Seção 10.

Validação: `javalang` em todos os `.java` parseáveis alterados/novos (`RelatorioIaService.java`,
`ReportService.java`, `DocxRelatorioBuilder.java`, `TextoRelatorioTemplates.java` — 0 bytes nulos,
parse OK); os records top-level novos (`ItemSinteseDimensao.java`, `ItemPlanoAcao.java`) e
`RelatorioDados.java` alterado foram conferidos manualmente (mesma limitação do `javalang` com
`record` já documentada nesta sessão) — conteúdo íntegro, sem truncamento. Contagem de argumentos
do `new RelatorioDados(...)` em `ReportService` conferida manualmente contra a ordem dos 16
componentes do record. Mesma ressalva da Fase E: sem chave de API real neste sandbox, não foi
possível testar a chamada HTTP de ponta a ponta nem o formato exato do JSON de resposta com as 4
peças — recomendo gerar um relatório de teste com `ANTHROPIC_API_KEY` configurada antes de usar em
produção.

## Fase E-3 — Suporte a OpenAI para teste (22/07/2026, mesmo dia)
Para testar a Fase E sem esperar a criação de uma conta paga na Anthropic, o Fellipe pediu para
usar um crédito de $5 que já tinha na conta da OpenAI. `RelatorioIaService` ganhou suporte a dois
provedores por trás da mesma lógica de prompt/parsing/fallback já existente - só a chamada HTTP
muda (`chamarAnthropic`/`chamarOpenAi`), já que os formatos de requisição/resposta das duas APIs
são diferentes (Anthropic usa `x-api-key` + campo `system` separado + resposta em
`content[0].text`; OpenAI usa `Authorization: Bearer` + mensagem `role: system` dentro de
`messages` + `max_completion_tokens` no lugar de `max_tokens` para os modelos de raciocínio GPT-5.x
+ resposta em `choices[0].message.content`).

`application.yml` ganhou `app.ia.provider` (env `IA_PROVIDER`, padrão `anthropic`) e
`app.ia.openai-api-key`/`app.ia.openai-model` (env `OPENAI_API_KEY`/`OPENAI_MODEL`, modelo padrão
`gpt-5.6-terra` - conferido via busca que é o ID real de API do tier "intermediário" do GPT-5.6,
lançado em 09/07/2026; `gpt-5.6-sol` é o tier mais caro/capaz, `gpt-5.6-luna` o mais barato). Para
testar com OpenAI: `IA_PROVIDER=openai` + `OPENAI_API_KEY=sk-...`. **Provider de produção
combinado com o Fellipe continua sendo `anthropic` (Claude Sonnet 5)** - trocar de volta
(`IA_PROVIDER=anthropic` ou simplesmente remover a variável, já que é o padrão) quando for usar de
verdade com os clientes.

Validação: `javalang` no `RelatorioIaService.java` reescrito (0 bytes nulos, parse OK);
`application.yml` revalidado com `pyyaml` (sintaxe OK, chaves novas presentes). Mesma ressalva de
sempre: sem chave de API real neste sandbox (nem Anthropic nem OpenAI), não foi possível testar a
chamada HTTP de nenhum dos dois provedores de ponta a ponta - só a lógica de parsing/extração do
JSON foi validada via uma reimplementação equivalente em Python, cobrindo os casos de resposta
limpa, resposta com cercas de markdown/texto ao redor, item de dimensão ausente/inválido (deve
degradar só aquele item) e JSON ausente ou sem os campos obrigatórios (deve acionar o fallback
determinístico completo) - todos os 5 casos se comportaram como esperado.

## Fase G — "Ótimo/Bom" vs "Regular/Ruim" por dimensão + numeração de perguntas (22/07/2026, com o consultor em reunião)
Pedido feito com o Fellipe e o consultor juntos, olhando o dashboard ao vivo. Motivação do
consultor: se um técnico de segurança ou fiscal olhar o dashboard e ver só uma média favorável por
dimensão (ex.: "Liderança e Apoio: 1.78"), pode parecer que respostas ruins foram "escondidas" atrás
de uma média boa. Levou 3 rodadas de esclarecimento até fechar a definição certa (primeira leitura
minha - pegar as 2 melhores/2 piores perguntas - estava errada; o pedido real é usar TODAS as
perguntas da dimensão, só que separadas em dois grupos).

**Definição final**: para cada dimensão, em vez de uma média única, mostrar dois percentuais reais
que somam ~100% das respostas: "Ótimo/Bom" = % de todas as respostas da dimensão que caíram nas
opções mais favoráveis da escala (valor normalizado 1-2, ex. "Nunca"/"Raramente"); "Regular/Ruim" =
% nas opções menos favoráveis (valor 3-4, ex. "Frequentemente"/"Sempre"). O cuidado com "pergunta
inversamente proporcional" que o consultor levantou **já estava resolvido desde a Fase 1**: o campo
`opcao_resposta.valor` já é normalizado por polaridade desde o seed do questionário (1 = sempre a
opção mais favorável, independente de a pergunta ser redigida na positiva ou na negativa) - só
reaproveitei esse campo, não precisou de lógica nova para tratar polaridade.

- **Backend**: nova query `RespostaItemRepository.favorabilidadePorDimensao` (agregação com `CASE
  WHEN` em JPQL, contando favoráveis/desfavoráveis/total por bloco) + projection
  `FavorabilidadePorDimensaoProjection`. `DimensaoRiscoResponse` ganhou `percentualOtimoBom`/
  `percentualRegularRuim` (mantendo `media`/`nivel` que já existiam, não usados mais nessa tela mas
  preservados para não quebrar nada que dependa deles). `DashboardService.gerar()` cruza os
  resultados das duas queries (`mediaRiscoPorDimensao` + `favorabilidadePorDimensao`) por
  `blocoId`.
- **Frontend**: `PesquisaDashboardPage.jsx` - a seção "Risco por dimensão psicossocial" trocou o
  `GraficoPizza` por um novo componente local `DimensaoFavorabilidade` (grid de cards, um por
  dimensão, com os dois percentuais e uma mini explicação de cada um em texto simples). A seção
  "Risco por departamento" **não mudou** (continua com o `GraficoPizza` de sempre) - só a de
  dimensão foi trocada, por ser onde surgiu a preocupação do consultor. CSS novo em `styles.css`
  (`.lista-dimensao-favorabilidade`, `.dimensao-favorabilidade`, `.favorabilidade-linha`, etc.).
  As mini explicações são texto templatado simples (não IA) - o Fellipe comentou "coloca IA nisso"
  meio de brincadeira, mas como é uma tela carregada com frequência (ao contrário do relatório
  .docx, gerado sob demanda), decidi não pendurar uma chamada de IA síncrona nela por custo/latência;
  se quiserem IA aqui também no futuro, é uma conversa separada.

**Numeração de perguntas** (pedido dentro do mesmo fluxo, "colocar o número de questão na frente de
cada pergunta"): a tela "Detalhes por pergunta" (`RespostasPorPergunta.jsx`) **já numerava** as
perguntas sequencialmente (1, 2, 3...) desde uma fase anterior - nada a fazer lá. Faltava no
Relatório Técnico (.docx), Seção 7: `DocxRelatorioBuilder` mostrava só o texto da pergunta, sem
número. Adicionado numero sequencial batendo exatamente com o da tela (conta TODAS as perguntas,
inclusive as abertas, na ordem bloco > pergunta) - `PerguntaRelatorio` ganhou o campo `numero`,
calculado em `ReportService` (mapa `numeroDaPergunta` construído no mesmo loop que já percorre a
estrutura do formulário) e usado em `DocxRelatorioBuilder.secao7ResultadosPorDimensao` como prefixo
do texto da pergunta ("12. texto da pergunta..."). Importante: como a Seção 7 do relatório só lista
perguntas fechadas (as abertas vão para a Seção 8), a numeração "pula" nos números das perguntas
abertas dentro da sequência exibida - é esperado, e é o mesmo comportamento que já existia na tela
"Detalhes por pergunta".

Validação: `javalang` em todos os `.java` alterados (`RespostaItemRepository.java`,
`DashboardService.java`, `ReportService.java`, `DocxRelatorioBuilder.java` - 0 bytes nulos, parse
OK); `FavorabilidadePorDimensaoProjection.java` (interface simples) e `DimensaoRiscoResponse.java`
(classe, não record) parseiam normalmente com `javalang`, diferente dos records top-level do pacote
`report`; `PerguntaRelatorio.java` (record top-level) conferido manualmente, íntegro. Frontend
(`PesquisaDashboardPage.jsx`) validado com o parser do Babel, sem erros. Confirmados os únicos
pontos de chamada dos construtores alterados (`new DimensaoRiscoResponse` em `DashboardService`,
`new PerguntaRelatorio` em `ReportService`) para garantir que nenhum outro lugar do código ficou
quebrado com a assinatura nova. Mesma ressalva de sempre: sem Postgres real neste sandbox, a query
JPQL nova com `CASE WHEN` não pôde ser executada de verdade - só revisada manualmente. Recomendo
gerar o dashboard e o relatório de teste depois de aplicar isso para conferir os números batendo
(ex.: Ótimo/Bom % + Regular/Ruim % somando ~100% por dimensão).

## Fase G-2 — Ótimo/Bom e Regular/Ruim também na Síntese Técnica do relatório (22/07/2026, mesmo dia)
Pedido de seguimento da Fase G: levar os mesmos dois percentuais (Ótimo/Bom % / Regular/Ruim %) do
dashboard também para o Relatório Técnico (.docx), fazendo a "Síntese Técnica da Dimensão" (Seção
7.x) explicá-los com mais detalhe via IA, em vez de só citar a média.

- **`BlocoRelatorio`**: ganhou `percentualOtimoBom`/`percentualRegularRuim` (mesmos dois campos já
  usados no dashboard). `ReportService` calcula os dois em cima dos dados que **já estavam sendo
  carregados** para computar a média por dimensão (mesma passada sobre `RespostaDetalheResponse`,
  contando favoráveis/desfavoráveis junto com a soma/contagem que já existia) - não precisou de
  query nova nem de bater no banco de novo, diferente da Fase G no dashboard (que usa uma query
  JPQL própria, `RespostaItemRepository.favorabilidadePorDimensao`).
- **Fallback determinístico** (`TextoRelatorioTemplates.sinteseTecnicaDimensao`): ganhou 2
  parâmetros novos e agora sempre acrescenta uma frase citando os dois percentuais (quando
  disponíveis) depois do texto de sempre, mesmo sem IA.
- **`RelatorioIaService`**: o prompt de sistema (item 1 das "quatro peças") passou a instruir a IA
  a comentar os dois percentuais com mais profundidade (ex.: "se Regular/Ruim for alto mesmo com
  média favorável, explicar que isso indica um grupo relevante de colaboradores insatisfeitos que
  a média sozinha não deixaria evidente"), em vez de só repetir os números. `montarPrompt` passou a
  incluir "Ótimo/Bom X%, Regular/Ruim Y%" na linha de cada dimensão.

Validação: `javalang` em `ReportService.java`, `RelatorioIaService.java` e
`TextoRelatorioTemplates.java` (0 bytes nulos, parse OK); `BlocoRelatorio.java` (record top-level,
mesma limitação de sempre do `javalang`) conferido manualmente, íntegro. Confirmado que
`sinteseTecnicaDimensao` e `new BlocoRelatorio` só têm os pontos de chamada já atualizados (sem
call site órfão com assinatura antiga). Mesma ressalva de sempre: sem chave de API real e sem
Postgres neste sandbox, não foi possível ver o texto de verdade que a IA vai gerar com essa
instrução nova - recomendo gerar um relatório de teste e ler a Seção 7 pra conferir se a explicação
ficou clara antes de mostrar ao consultor.

## Como usar isto em um novo chat
Cole este arquivo (ou peça pra ler `CONTEXTO.md` nesta pasta) no início de cada novo chat de fase, para o assistente já entrar sabendo o que foi decidido, sem precisar reexplicar tudo.
