# Backend — Plataforma de Pesquisas NR-1 / Analytics de RH

Scaffold da Fase 1 (MVP), gerado a partir do modelo de dados em
`02-modelo-dados/migrations/` do projeto. Java 17 + Spring Boot + Gradle +
PostgreSQL, conforme decidido em `CONTEXTO.md`.

## O que já está aqui

- Entidades JPA para as 20 tabelas do schema (`domain/`).
- Repositórios Spring Data JPA para cada entidade (`repository/`), incluindo
  projeções de agregação para o dashboard.
- Migrations Flyway (`src/main/resources/db/migration/`): `V1` (schema), `V2`
  (seed do questionário NR-1), `V3` (usuário Consultor de desenvolvimento),
  `V4` (`empresa.quantidade_colaboradores`, headcount usado na taxa de adesão)
  e `V5` (índice único parcial que impede duas respostas do mesmo dispositivo
  na mesma pesquisa — proteção anti-spam do link público).
- **Segurança JWT** (`security/`): login de Consultor/Admin da Empresa,
  filtro de autenticação, `UserDetailsService` sobre `Usuario`. O Colaborador
  (respondente) não loga — fluxo público liberado em `/api/publico/**`.
- **Controllers REST** (`controller/`, DTOs em `web/`):
  - `POST /api/auth/login` — login, retorna JWT.
  - `GET/POST/PUT/DELETE /api/empresas` — cadastro de empresas clientes (só Consultor).
  - `GET/POST /api/departamentos?empresaId=` — departamentos por empresa.
  - `GET/POST /api/colaboradores?empresaId=` — colaboradores por empresa.
  - `POST /api/colaboradores/importar?empresaId=` (multipart, campo `arquivo`) —
    importação em massa via CSV (`nome` obrigatório; `email`, `departamento`,
    `unidade`, `ghe`, `grupo_ocupacional`, `tempo_empresa` opcionais — ver
    `ColaboradorImportacaoService` para o formato exato). Retorna um resumo
    com criados/pulados/avisos por linha; nenhuma linha ruim derruba o lote inteiro.
  - `GET/POST/PUT /api/usuarios`, `PUT /api/usuarios/{id}/senha`,
    `POST /api/usuarios/{id}/desativar` — gestão de usuários com login
    (Consultor ou Admin da Empresa Cliente), restrito ao Consultor.
  - `GET /api/formulario-versoes/{id}` — estrutura completa do formulário (blocos > perguntas > opções).
  - `POST /api/pesquisas` — dispara uma pesquisa (empresa + versão de formulário), gera o link público.
  - `GET /api/pesquisas?empresaId=` / `GET /api/pesquisas/{id}` — consulta.
  - `GET /api/publico/pesquisas/{linkToken}` — **público**, abre o formulário
    pelo link (inclui os catálogos de Unidade/GHE/Grupo Ocupacional/Tempo de
    Empresa/Sexo/Faixa Etária usados na Etapa 1 do formulário).
  - `POST /api/publico/pesquisas/{linkToken}/respostas` — **público**, envia
    respostas (com ou sem identificação por nome; protegido contra reenvio do
    mesmo dispositivo via `dispositivoHash`).
  - `GET /api/pesquisas/{id}/dashboard` — média de risco por dimensão, por
    departamento e por pergunta (geral e cruzada com departamento), taxa de
    adesão (limiares baixo/médio/alto documentados no `DashboardService`, a
    validar com o consultor). Taxa de adesão usa `empresa.quantidade_colaboradores`
    como denominador quando preenchido, senão cai para a contagem de
    colaboradores cadastrados.
  - `GET /api/pesquisas/{id}/dashboard/exportar` — exportação do dashboard em
    CSV (`;` como separador, `,` como decimal — formato que o Excel em
    português abre direto com duplo clique).
  - Todas as rotas não-públicas exigem `Authorization: Bearer <token>` e
    respeitam o isolamento multi-tenant (`TenantSecurity`): Consultor vê
    tudo, Admin da Empresa só a própria empresa.

### Login de desenvolvimento (migration V3)

```
email: consultor@rhanalytics.dev
senha: Admin@123
```

Troque/remova esse usuário antes de produção — está documentado como DEV-ONLY na própria migration.
Use `POST /api/usuarios` (como esse usuário Consultor) para criar outras contas.

## O que falta (próximos passos da Fase 1/2)

- Testes automatizados (unitários e de integração com Testcontainers).
- Exportação em PDF do dashboard (CSV já existe; PDF formatado com
  gráficos fica para quando houver tempo/lib definida — evitar depender de
  bibliotecas novas de PDF/Excel sem conseguir testar a resolução delas neste
  ambiente).
- Notificações/lembretes por e-mail (depende de um provedor SMTP real, ainda
  não definido).
- Comparação histórica entre ciclos de pesquisa (a estrutura de dados já suporta, falta o endpoint).
- Customização por empresa das listas de Unidade/GHE/Grupo Ocupacional (hoje
  são catálogos fixos, iguais para todas as empresas).
- Rate limiting mais robusto no link público (hoje só há a proteção por
  dispositivo/localStorage — um usuário técnico consegue contornar limpando
  o navegador).

## Como rodar localmente

Pré-requisitos: JDK 17 e um PostgreSQL rodando localmente (sem Docker — ver
`application.yml`: por padrão aponta para `localhost:5432/postgres`, usuário
e senha `postgres`; ajuste se o seu Postgres local usar outras credenciais).

**Falta o Gradle Wrapper (`gradlew`/`gradlew.bat` + o jar em `gradle/wrapper/`)** —
não incluído porque foi gerado num ambiente sem acesso à internet para baixar
o binário do Gradle. Sem isso, `./gradlew ...` não existe e o projeto não
compila/importa direito. Antes de tudo, gere o wrapper (só precisa fazer isso
uma vez):

```bash
# Se você já tem Gradle instalado (gradle -v funciona):
cd 03-backend
gradle wrapper --gradle-version 8.10
```

Se não tiver Gradle instalado, no IntelliJ: abra a pasta `03-backend` como
projeto Gradle (File > Open, selecione a pasta com o `build.gradle`) e deixe o
IntelliJ importar usando o Gradle embutido dele — não precisa do wrapper para
isso. Depois, no painel Gradle (elefantinho), rode a task `build > wrapper`
para gerar os arquivos do wrapper de uma vez por todas.

Depois de ter o wrapper (com o Postgres local já rodando):

```bash
./gradlew bootRun             # aplica as migrations (Flyway) e sobe a API em :8080
```

Conexão com o banco está fixa em `application.yml` (`localhost:5432/postgres`,
usuário/senha `postgres`) — edite direto ali se o seu Postgres local for
diferente. Variáveis de ambiente configuráveis (com default de desenvolvimento):
`APP_PUBLIC_BASE_URL`, `PUBLIC_FRONTEND_URL`, `CORS_ALLOWED_ORIGIN`, `JWT_SECRET`,
`JWT_EXPIRATION_MINUTES`, `SQL_LOG_LEVEL`.

## Troubleshooting no IntelliJ

- **"Choose Spring Boot Class" ao criar a Run Configuration manualmente**: normalmente
  o IntelliJ cria essa run configuration sozinho depois de importar o projeto
  como Gradle. Se você caiu direto nessa tela manual (`+` > Spring Boot >
  Unnamed), o mais provável é que o projeto ainda não foi importado como
  projeto Gradle de verdade (por falta do wrapper — ver acima). Resolva o
  wrapper primeiro e reabra/reimporte o projeto.
- **Erros "cannot find symbol" em getters/setters**: confirme que o plugin
  Lombok está instalado no IntelliJ e que "Annotation Processing" está
  habilitado (Settings > Build, Execution, Deployment > Compiler > Annotation
  Processors > Enable annotation processing). Só é necessário se o IntelliJ
  estiver configurado para compilar com o próprio compilador dele em vez de
  delegar para o Gradle.
- **Project SDK**: confirme que o projeto está usando JDK 17 (File > Project
  Structure > Project SDK).

## Nota sobre validação deste scaffold

Este código foi gerado num ambiente sem acesso ao Maven Central e apenas com
Java 11 instalado — não foi possível rodar `./gradlew build` para compilar de
verdade. Em vez disso, foram feitas checagens automatizadas antes da entrega:

1. Sintaxe de todos os arquivos `.java` validada com `javalang` (parser
   Java independente de classpath) — inclui os controllers/services/DTOs
   novos, não só as entidades.
2. Todo `@Table`/`@Column`/`@JoinColumn` das entidades comparado
   programaticamente contra as tabelas/colunas reais de
   `V1__schema_inicial.sql` (parseado com `pglast`, o parser real do
   Postgres) — sem divergências.
3. Todos os imports internos (`com.pesquisanr1.backend.*`) resolvidos contra
   as classes existentes — nenhum import quebrado.
4. Todas as migrations (`V1` a `V5`) validadas com `pglast`.

O que essas checagens NÃO pegam (só o compilador real pega): erros de tipo em
chamadas de método, assinaturas incompatíveis de bibliotecas (JJWT, Spring
Security), versões de dependência incompatíveis entre si. Recomendado rodar
`./gradlew build` localmente antes de considerar isso pronto para produção —
mas pelo que você já rodou hoje (Spring Boot subiu, repositórios escaneados
com sucesso), o projeto compila normalmente no seu ambiente.
