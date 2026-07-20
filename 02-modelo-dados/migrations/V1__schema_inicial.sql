-- =====================================================================
-- V1__schema_inicial.sql
-- Plataforma de Pesquisas NR-1 / Analytics de RH — Fase 1 (MVP)
-- Multi-tenant: cada empresa cliente é isolada por empresa_id.
-- Convenção: snake_case, chaves BIGSERIAL, timestamps TIMESTAMPTZ.
-- =====================================================================

CREATE EXTENSION IF NOT EXISTS pgcrypto; -- necessário para gen_random_uuid()

-- ---------------------------------------------------------------------
-- Função utilitária: mantém atualizado_em em UPDATE
-- ---------------------------------------------------------------------
CREATE OR REPLACE FUNCTION set_atualizado_em()
RETURNS TRIGGER AS $$
BEGIN
  NEW.atualizado_em = now();
  RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- =====================================================================
-- 1. EMPRESA (tenant)
-- =====================================================================
CREATE TABLE empresa (
    id              BIGSERIAL PRIMARY KEY,
    razao_social    VARCHAR(255) NOT NULL,
    nome_fantasia   VARCHAR(255),
    cnpj            VARCHAR(14) NOT NULL UNIQUE,
    contato_nome    VARCHAR(150),
    contato_email   VARCHAR(150),
    contato_telefone VARCHAR(20),
    ativo           BOOLEAN NOT NULL DEFAULT TRUE,
    criado_em       TIMESTAMPTZ NOT NULL DEFAULT now(),
    atualizado_em   TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE TRIGGER trg_empresa_atualizado_em
    BEFORE UPDATE ON empresa
    FOR EACH ROW EXECUTE FUNCTION set_atualizado_em();

-- =====================================================================
-- 2. USUARIO (login — apenas Consultor e Admin da Empresa Cliente;
--    o Colaborador/respondente NÃO possui login, conforme item 5.4 do escopo)
-- =====================================================================
CREATE TABLE usuario (
    id              BIGSERIAL PRIMARY KEY,
    empresa_id      BIGINT REFERENCES empresa(id), -- NULL = Consultor (super admin)
    nome            VARCHAR(150) NOT NULL,
    email           VARCHAR(150) NOT NULL UNIQUE,
    senha_hash      VARCHAR(255) NOT NULL,
    papel           VARCHAR(20) NOT NULL CHECK (papel IN ('CONSULTOR','ADMIN_EMPRESA')),
    ativo           BOOLEAN NOT NULL DEFAULT TRUE,
    criado_em       TIMESTAMPTZ NOT NULL DEFAULT now(),
    atualizado_em   TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT chk_usuario_papel_empresa CHECK (
        (papel = 'CONSULTOR' AND empresa_id IS NULL) OR
        (papel = 'ADMIN_EMPRESA' AND empresa_id IS NOT NULL)
    )
);
CREATE INDEX idx_usuario_empresa ON usuario(empresa_id);
CREATE TRIGGER trg_usuario_atualizado_em
    BEFORE UPDATE ON usuario
    FOR EACH ROW EXECUTE FUNCTION set_atualizado_em();

-- =====================================================================
-- 3. DEPARTAMENTO (por empresa)
-- =====================================================================
CREATE TABLE departamento (
    id              BIGSERIAL PRIMARY KEY,
    empresa_id      BIGINT NOT NULL REFERENCES empresa(id) ON DELETE CASCADE,
    nome            VARCHAR(150) NOT NULL,
    ativo           BOOLEAN NOT NULL DEFAULT TRUE,
    criado_em       TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (empresa_id, nome)
);
CREATE INDEX idx_departamento_empresa ON departamento(empresa_id);

-- =====================================================================
-- 4. TABELAS DE DOMÍNIO (globais, compartilhadas entre todas as empresas)
--    Origem: segmentação do questionário NR-1 (01-formulario-nr1)
-- =====================================================================
CREATE TABLE dominio_unidade (
    codigo      VARCHAR(10) PRIMARY KEY,   -- ex: UN-01
    descricao   VARCHAR(100) NOT NULL,
    ordem       SMALLINT NOT NULL
);

CREATE TABLE dominio_ghe (
    codigo      VARCHAR(10) PRIMARY KEY,   -- ex: GHE-01 (Grupo Homogêneo de Exposição)
    descricao   VARCHAR(100) NOT NULL,
    ordem       SMALLINT NOT NULL
);

CREATE TABLE dominio_grupo_ocupacional (
    id          SMALLINT PRIMARY KEY,
    descricao   VARCHAR(100) NOT NULL,
    ordem       SMALLINT NOT NULL
);

CREATE TABLE dominio_tempo_empresa (
    id          SMALLINT PRIMARY KEY,
    descricao   VARCHAR(50) NOT NULL,
    ordem       SMALLINT NOT NULL
);

CREATE TABLE dominio_sexo (
    id          SMALLINT PRIMARY KEY,
    descricao   VARCHAR(50) NOT NULL,
    ordem       SMALLINT NOT NULL
);

CREATE TABLE dominio_faixa_etaria (
    id          SMALLINT PRIMARY KEY,
    descricao   VARCHAR(50) NOT NULL,
    ordem       SMALLINT NOT NULL
);

-- =====================================================================
-- 5. COLABORADOR (cadastro prévio, usado p/ convite e p/ enriquecer
--    métricas de adesão; resposta em si pode ser anônima — ver RESPOSTA)
-- =====================================================================
CREATE TABLE colaborador (
    id                      BIGSERIAL PRIMARY KEY,
    empresa_id              BIGINT NOT NULL REFERENCES empresa(id) ON DELETE CASCADE,
    departamento_id         BIGINT REFERENCES departamento(id),
    nome                    VARCHAR(150) NOT NULL,
    email                   VARCHAR(150),
    unidade_codigo          VARCHAR(10) REFERENCES dominio_unidade(codigo),
    ghe_codigo              VARCHAR(10) REFERENCES dominio_ghe(codigo),
    grupo_ocupacional_id    SMALLINT REFERENCES dominio_grupo_ocupacional(id),
    tempo_empresa_id        SMALLINT REFERENCES dominio_tempo_empresa(id),
    ativo                   BOOLEAN NOT NULL DEFAULT TRUE,
    criado_em               TIMESTAMPTZ NOT NULL DEFAULT now(),
    atualizado_em           TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_colaborador_empresa ON colaborador(empresa_id);
CREATE INDEX idx_colaborador_departamento ON colaborador(departamento_id);
CREATE UNIQUE INDEX uq_colaborador_empresa_email ON colaborador(empresa_id, email) WHERE email IS NOT NULL;
CREATE TRIGGER trg_colaborador_atualizado_em
    BEFORE UPDATE ON colaborador
    FOR EACH ROW EXECUTE FUNCTION set_atualizado_em();

-- =====================================================================
-- 6. CONSTRUTOR DE FORMULÁRIOS (reutilizável entre empresas; versionado)
-- =====================================================================
CREATE TABLE formulario_modelo (
    id                      BIGSERIAL PRIMARY KEY,
    nome                    VARCHAR(150) NOT NULL,
    descricao               TEXT,
    criado_por_usuario_id   BIGINT REFERENCES usuario(id),
    criado_em               TIMESTAMPTZ NOT NULL DEFAULT now(),
    atualizado_em           TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE TRIGGER trg_formulario_modelo_atualizado_em
    BEFORE UPDATE ON formulario_modelo
    FOR EACH ROW EXECUTE FUNCTION set_atualizado_em();

-- Cada edição publicada gera uma nova versão imutável (pesquisas já
-- disparadas continuam referenciando a versão antiga — item 5.3 do escopo)
CREATE TABLE formulario_versao (
    id                      BIGSERIAL PRIMARY KEY,
    formulario_modelo_id    BIGINT NOT NULL REFERENCES formulario_modelo(id) ON DELETE CASCADE,
    numero_versao           INT NOT NULL,
    publicada               BOOLEAN NOT NULL DEFAULT FALSE,
    criado_em               TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (formulario_modelo_id, numero_versao)
);
CREATE INDEX idx_formulario_versao_modelo ON formulario_versao(formulario_modelo_id);

-- Bloco = dimensão/categoria (ex.: "Demandas de Trabalho")
CREATE TABLE bloco (
    id                      BIGSERIAL PRIMARY KEY,
    formulario_versao_id    BIGINT NOT NULL REFERENCES formulario_versao(id) ON DELETE CASCADE,
    nome                    VARCHAR(150) NOT NULL,
    ordem                   SMALLINT NOT NULL
);
CREATE INDEX idx_bloco_versao ON bloco(formulario_versao_id);

CREATE TABLE pergunta (
    id              BIGSERIAL PRIMARY KEY,
    bloco_id        BIGINT NOT NULL REFERENCES bloco(id) ON DELETE CASCADE,
    texto           TEXT NOT NULL,
    tipo            VARCHAR(20) NOT NULL CHECK (tipo IN ('LIKERT','MULTIPLA_ESCOLHA','SIM_NAO','TEXTO_ABERTO')),
    polaridade      VARCHAR(10) CHECK (polaridade IN ('POSITIVA','NEGATIVA')), -- NULL para TEXTO_ABERTO
    ordem           SMALLINT NOT NULL,
    obrigatoria     BOOLEAN NOT NULL DEFAULT TRUE
);
CREATE INDEX idx_pergunta_bloco ON pergunta(bloco_id);

-- Opções na ordem de valor 1→4 já normalizada por risco (1=menor, 4=maior),
-- conforme decisão registrada em CONTEXTO.md ao importar o questionário NR-1.
CREATE TABLE opcao_resposta (
    id              BIGSERIAL PRIMARY KEY,
    pergunta_id     BIGINT NOT NULL REFERENCES pergunta(id) ON DELETE CASCADE,
    texto           VARCHAR(100) NOT NULL,
    valor           SMALLINT, -- 1-4 para LIKERT; NULL não se aplica a TEXTO_ABERTO (sem linhas aqui)
    ordem           SMALLINT NOT NULL
);
CREATE INDEX idx_opcao_pergunta ON opcao_resposta(pergunta_id);

-- =====================================================================
-- 7. PESQUISA (ciclo/disparo de um formulário para uma empresa)
-- =====================================================================
CREATE TABLE pesquisa (
    id                          BIGSERIAL PRIMARY KEY,
    empresa_id                  BIGINT NOT NULL REFERENCES empresa(id) ON DELETE CASCADE,
    formulario_versao_id        BIGINT NOT NULL REFERENCES formulario_versao(id),
    nome_ciclo                  VARCHAR(150) NOT NULL, -- ex: "NR-1 2026 — Ciclo 1"
    status                      VARCHAR(20) NOT NULL DEFAULT 'RASCUNHO'
                                    CHECK (status IN ('RASCUNHO','ATIVA','ENCERRADA')),
    permite_resposta_anonima    BOOLEAN NOT NULL DEFAULT TRUE,
    link_token                  UUID NOT NULL DEFAULT gen_random_uuid() UNIQUE, -- base do link público
    data_inicio                 TIMESTAMPTZ,
    data_fim                    TIMESTAMPTZ,
    criado_por_usuario_id       BIGINT REFERENCES usuario(id),
    criado_em                   TIMESTAMPTZ NOT NULL DEFAULT now(),
    atualizado_em               TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_pesquisa_empresa ON pesquisa(empresa_id);
CREATE INDEX idx_pesquisa_formulario_versao ON pesquisa(formulario_versao_id);
CREATE TRIGGER trg_pesquisa_atualizado_em
    BEFORE UPDATE ON pesquisa
    FOR EACH ROW EXECUTE FUNCTION set_atualizado_em();

-- Filtro opcional por departamento-alvo (se vazio = pesquisa vale p/ toda a empresa)
CREATE TABLE pesquisa_departamento_alvo (
    pesquisa_id     BIGINT NOT NULL REFERENCES pesquisa(id) ON DELETE CASCADE,
    departamento_id BIGINT NOT NULL REFERENCES departamento(id) ON DELETE CASCADE,
    PRIMARY KEY (pesquisa_id, departamento_id)
);

-- =====================================================================
-- 8. RESPOSTA (submissão do colaborador via link público)
--    Metadados de segmentação são sempre gravados, mesmo quando anônima
--    (item 5.4 do escopo — necessário para os recortes analíticos).
-- =====================================================================
CREATE TABLE resposta (
    id                          BIGSERIAL PRIMARY KEY,
    pesquisa_id                 BIGINT NOT NULL REFERENCES pesquisa(id) ON DELETE CASCADE,
    colaborador_id              BIGINT REFERENCES colaborador(id), -- NULL se anônima
    identificado                BOOLEAN NOT NULL DEFAULT FALSE,
    departamento_id             BIGINT REFERENCES departamento(id),
    unidade_codigo               VARCHAR(10) REFERENCES dominio_unidade(codigo),
    ghe_codigo                   VARCHAR(10) REFERENCES dominio_ghe(codigo),
    grupo_ocupacional_id         SMALLINT REFERENCES dominio_grupo_ocupacional(id),
    tempo_empresa_id             SMALLINT REFERENCES dominio_tempo_empresa(id),
    sexo_id                      SMALLINT REFERENCES dominio_sexo(id),
    faixa_etaria_id              SMALLINT REFERENCES dominio_faixa_etaria(id),
    consentimento_aceito_em      TIMESTAMPTZ, -- LGPD (item 5.7)
    dispositivo_hash             VARCHAR(64), -- proteção contra respostas duplicadas (item 5.4)
    iniciado_em                  TIMESTAMPTZ NOT NULL DEFAULT now(),
    concluido_em                 TIMESTAMPTZ
);
CREATE INDEX idx_resposta_pesquisa ON resposta(pesquisa_id);
CREATE INDEX idx_resposta_departamento ON resposta(departamento_id);
-- Evita 2 respostas do mesmo colaborador identificado na mesma pesquisa
CREATE UNIQUE INDEX uq_resposta_pesquisa_colaborador ON resposta(pesquisa_id, colaborador_id) WHERE colaborador_id IS NOT NULL;

CREATE TABLE resposta_item (
    id                  BIGSERIAL PRIMARY KEY,
    resposta_id         BIGINT NOT NULL REFERENCES resposta(id) ON DELETE CASCADE,
    pergunta_id         BIGINT NOT NULL REFERENCES pergunta(id),
    opcao_resposta_id   BIGINT REFERENCES opcao_resposta(id), -- NULL para TEXTO_ABERTO
    valor_numerico      SMALLINT,  -- desnormalizado (1-4) p/ agregações rápidas do dashboard
    texto_livre         TEXT,      -- usado apenas nas perguntas abertas
    UNIQUE (resposta_id, pergunta_id)
);
CREATE INDEX idx_resposta_item_resposta ON resposta_item(resposta_id);
CREATE INDEX idx_resposta_item_pergunta ON resposta_item(pergunta_id);

-- =====================================================================
-- 9. AUDITORIA (rastreio de quem criou/alterou formulários e disparou
--    pesquisas — requisito de auditabilidade do escopo, seção 7)
-- =====================================================================
CREATE TABLE log_auditoria (
    id              BIGSERIAL PRIMARY KEY,
    usuario_id      BIGINT REFERENCES usuario(id),
    acao            VARCHAR(50) NOT NULL,   -- ex: CRIACAO, EDICAO, PUBLICACAO, DISPARO_PESQUISA
    entidade        VARCHAR(50) NOT NULL,   -- ex: FORMULARIO_MODELO, PESQUISA, EMPRESA
    entidade_id     BIGINT,
    detalhes        JSONB,
    criado_em       TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_log_auditoria_usuario ON log_auditoria(usuario_id);
CREATE INDEX idx_log_auditoria_entidade ON log_auditoria(entidade, entidade_id);

-- =====================================================================
-- Observações / fora do escopo desta migration (ver Fase 2):
-- - Tabela de convite/lembrete por e-mail (item 5.8) — Fase 2.
-- - Exportação PDF/Excel não requer novas tabelas, apenas leitura.
-- - Comparação histórica entre ciclos usa as tabelas já criadas
--   (várias linhas em `pesquisa` para a mesma empresa ao longo do tempo).
-- =====================================================================
