-- =====================================================================
-- PrecoPerto - Esquema do banco de dados
-- Modelo: Supermercado (1:N) Produto, com preço como campo de Produto
-- =====================================================================

-- Extensões necessárias
CREATE EXTENSION IF NOT EXISTS postgis;      -- dados geoespaciais
CREATE EXTENSION IF NOT EXISTS pg_trgm;      -- busca por similaridade de nome

-- =========================
-- TABELA: usuarios
-- =========================
CREATE TABLE usuarios (
    id          BIGSERIAL PRIMARY KEY,
    nome        VARCHAR(100) NOT NULL,
    email       VARCHAR(150) NOT NULL UNIQUE,
    senha_hash  VARCHAR(255) NOT NULL,
    ativo       BOOLEAN NOT NULL DEFAULT TRUE,
    criado_em   TIMESTAMP NOT NULL DEFAULT NOW()
);

-- =========================
-- TABELA: supermercados
-- Populada pelo administrador do sistema.
-- =========================
CREATE TABLE supermercados (
    id           BIGSERIAL PRIMARY KEY,
    nome         VARCHAR(100) NOT NULL,
    endereco     VARCHAR(255),
    localizacao  GEOMETRY(Point, 4326) NOT NULL,
    criado_em    TIMESTAMP NOT NULL DEFAULT NOW()
);

-- Índice espacial GIST para consultas de proximidade (ST_DWithin, ST_Distance)
CREATE INDEX idx_supermercados_localizacao ON supermercados USING GIST (localizacao);

-- =========================
-- TABELA: produtos
-- Cada produto pertence a um supermercado (1:N) e tem o preço como campo.
-- =========================
CREATE TABLE produtos (
    id               BIGSERIAL PRIMARY KEY,
    nome             VARCHAR(150) NOT NULL,
    marca            VARCHAR(100),
    cod_barras       VARCHAR(30),
    foto_url         VARCHAR(500),
    -- Campos de embalagem / forma de venda
    tipo_venda       VARCHAR(20) NOT NULL DEFAULT 'UNIDADE',   -- UNIDADE | PESO | PACOTE
    quantidade       NUMERIC(10,3) NOT NULL DEFAULT 1,         -- ex: 400 (g), 1 (un), 1 (kg)
    unidade_medida   VARCHAR(5) NOT NULL DEFAULT 'UN',         -- UN | G | KG | ML | L
    -- Preço (substitui a antiga tabela precos)
    preco            NUMERIC(10,2) NOT NULL,
    -- Relacionamentos
    supermercado_id  BIGINT NOT NULL REFERENCES supermercados(id),
    usuario_id       BIGINT NOT NULL REFERENCES usuarios(id),
    atualizado_em    TIMESTAMP NOT NULL DEFAULT NOW()
);

-- Índice de similaridade de nome (busca textual por nome parecido, sem depender de cod_barras)
CREATE INDEX idx_produtos_nome_trgm ON produtos USING GIN (nome gin_trgm_ops);

-- Índice B-Tree para busca por código de barras (quando informado)
CREATE INDEX idx_produtos_cod_barras ON produtos (cod_barras);

-- Índice para acelerar o relacionamento com supermercado
CREATE INDEX idx_produtos_supermercado ON produtos (supermercado_id);

-- Unicidade que sustenta a política de upsert: cada código de barras é único
-- dentro de um mesmo supermercado (índice parcial, pois cod_barras é opcional).
-- Produtos sem código de barras têm sua duplicidade tratada pelo nome na camada
-- de aplicação, no momento do registro.
CREATE UNIQUE INDEX idx_produtos_supermercado_codbarras
    ON produtos (supermercado_id, cod_barras)
    WHERE cod_barras IS NOT NULL;

-- =====================================================================
-- SEED: supermercados cadastrados pelo administrador
-- Coordenadas de exemplo na região da Serra/Vitória - ES
-- =====================================================================
INSERT INTO supermercados (nome, endereco, localizacao) VALUES
    ('Extra',          'Av. Central, 1000 - Serra, ES',    ST_SetSRID(ST_MakePoint(-40.305, -20.125), 4326)),
    ('Carrefour',      'Rod. ES-010, 2500 - Serra, ES',    ST_SetSRID(ST_MakePoint(-40.312, -20.131), 4326)),
    ('Pão de Açúcar',  'Av. Litorânea, 500 - Serra, ES',   ST_SetSRID(ST_MakePoint(-40.310, -20.133), 4326)),
    ('Assaí',          'Av. Industrial, 800 - Serra, ES',  ST_SetSRID(ST_MakePoint(-40.308, -20.128), 4326)),
    ('Atacadão',       'BR-101, Km 250 - Serra, ES',       ST_SetSRID(ST_MakePoint(-40.320, -20.140), 4326));
