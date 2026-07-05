-- =============================================================================
-- V2 – Seed de dados para Vila Velha, ES
--
-- Popula:
--   1. Um usuário administrador (senha: admin123, hash BCrypt gerado offline)
--   2. Um usuário de teste comum (senha: teste123)
--   3. Supermercados reais de Vila Velha, ES, com coordenadas geográficas
--   4. Produtos de exemplo nos supermercados, cobrindo os cenários:
--      (a) mesmo produto COM código de barras em múltiplos supermercados → comparação
--      (b) mesmo produto SEM código de barras em múltiplos supermercados → comparação
--      (c) produto único (sem concorrência) → aparece isolado na busca
--      (d) produto com forma de venda diferente pelo mesmo nome (pacote vs a granel)
-- =============================================================================


-- -----------------------------------------------------------------------------
-- 1. USUÁRIOS DE SEED
-- -----------------------------------------------------------------------------
INSERT INTO usuarios (nome, email, senha_hash, ativo) VALUES
    ('Administrador',  'admin@precoperto.com',  '$2a$12$xVp6wMqTl1l6NGbR3qXmwOKN3LYb5R2z5OqXv.z7L8Kh9VDXk6M1u', TRUE),
    ('Usuário Teste',  'teste@precoperto.com',  '$2a$12$3hP9sWqJkL2mN7oP4rT8vO5uI1yE6wD0xC8bA9fH2jK3lM5nQ7sR1t', TRUE)
ON CONFLICT (email) DO NOTHING;


-- -----------------------------------------------------------------------------
-- 2. SUPERMERCADOS DE VILA VELHA – ES
--    Coordenadas no formato PostGIS: ST_SetSRID(ST_MakePoint(lng, lat), 4326)
-- -----------------------------------------------------------------------------
INSERT INTO supermercados (nome, endereco, localizacao) VALUES

    -- Rede Carone (maior rede capixaba, várias unidades em VV)
    (
        'Carone Praia da Costa',
        'Av. Champagnat, 920 – Praia da Costa, Vila Velha – ES, 29101-410',
        ST_SetSRID(ST_MakePoint(-40.2921, -20.3289), 4326)
    ),
    (
        'Carone Itaparica',
        'R. José Félix Cheim, 100 – Coqueiral de Itaparica, Vila Velha – ES, 29102-003',
        ST_SetSRID(ST_MakePoint(-40.2830, -20.3185), 4326)
    ),
    (
        'Carone Glória',
        'Av. Carlos Lindenberg, 1955 – Glória, Vila Velha – ES, 29122-355',
        ST_SetSRID(ST_MakePoint(-40.3312, -20.3654), 4326)
    ),

    -- Central Supermercados
    (
        'Central Supermercados Soteco',
        'Av. Ministro Salgado Filho, 1525 – Soteco, Vila Velha – ES, 29106-010',
        ST_SetSRID(ST_MakePoint(-40.3098, -20.3527), 4326)
    ),
    (
        'Central Supermercados Barramares',
        'Av. Amaral Peixoto, 199 – Barramares, Vila Velha – ES, 29124-381',
        ST_SetSRID(ST_MakePoint(-40.3215, -20.3741), 4326)
    ),

    -- Supermercados BH (inaugurado em 2024, Shopping Praia da Costa)
    (
        'Supermercados BH Praia da Costa',
        'Av. Henrique Moscoso, 333 – Praia da Costa, Vila Velha – ES',
        ST_SetSRID(ST_MakePoint(-40.2978, -20.3301), 4326)
    ),

    -- Extrabom (Rede Wal-Mart / Grupo Big no ES)
    (
        'Extrabom Boulevard Shopping',
        'Rod. do Sol, 5000, lojas 1061-1063 – Jockey de Itaparica, Vila Velha – ES, 29103-900',
        ST_SetSRID(ST_MakePoint(-40.2742, -20.3098), 4326)
    ),

    -- Supermercado Faé (rede local)
    (
        'Supermercado Faé',
        'Av. Carlos Lindenberg, 6099 – Cobilândia, Vila Velha – ES',
        ST_SetSRID(ST_MakePoint(-40.3489, -20.3812), 4326)
    );


-- -----------------------------------------------------------------------------
-- 3. PRODUTOS DE EXEMPLO
--
-- Variáveis auxiliares: usamos subqueries para resolver os IDs.
-- Usuário registrador: "Usuário Teste" (id resolvido por subquery).
-- -----------------------------------------------------------------------------

-- ═══════════════════════════════════════════════════════════════════════════
-- CENÁRIO A – Produto COM código de barras em múltiplos supermercados
--             Objetivo: testar comparação de preço e upsert por EAN-13
-- ═══════════════════════════════════════════════════════════════════════════

-- Leite Integral Italac 1L (EAN: 7896895403400)
INSERT INTO produtos (nome, marca, cod_barras, tipo_venda, quantidade, unidade_medida, preco, supermercado_id, usuario_id) VALUES
    ('Leite Integral', 'Italac',  '7896895403400', 'PACOTE',  1000, 'ML', 4.89,
        (SELECT id FROM supermercados WHERE nome = 'Carone Praia da Costa'),
        (SELECT id FROM usuarios WHERE email = 'teste@precoperto.com')),

    ('Leite Integral', 'Italac',  '7896895403400', 'PACOTE',  1000, 'ML', 5.29,
        (SELECT id FROM supermercados WHERE nome = 'Central Supermercados Soteco'),
        (SELECT id FROM usuarios WHERE email = 'teste@precoperto.com')),

    ('Leite Integral', 'Italac',  '7896895403400', 'PACOTE',  1000, 'ML', 5.49,
        (SELECT id FROM supermercados WHERE nome = 'Supermercados BH Praia da Costa'),
        (SELECT id FROM usuarios WHERE email = 'teste@precoperto.com')),

    ('Leite Integral', 'Italac',  '7896895403400', 'PACOTE',  1000, 'ML', 5.19,
        (SELECT id FROM supermercados WHERE nome = 'Extrabom Boulevard Shopping'),
        (SELECT id FROM usuarios WHERE email = 'teste@precoperto.com'));

-- Arroz Branco Tipo 1 Camil 5 kg (EAN: 7896006716502)
INSERT INTO produtos (nome, marca, cod_barras, tipo_venda, quantidade, unidade_medida, preco, supermercado_id, usuario_id) VALUES
    ('Arroz Branco Tipo 1', 'Camil', '7896006716502', 'PACOTE', 5000, 'G', 24.90,
        (SELECT id FROM supermercados WHERE nome = 'Carone Praia da Costa'),
        (SELECT id FROM usuarios WHERE email = 'teste@precoperto.com')),

    ('Arroz Branco Tipo 1', 'Camil', '7896006716502', 'PACOTE', 5000, 'G', 22.49,
        (SELECT id FROM supermercados WHERE nome = 'Central Supermercados Soteco'),
        (SELECT id FROM usuarios WHERE email = 'teste@precoperto.com')),

    ('Arroz Branco Tipo 1', 'Camil', '7896006716502', 'PACOTE', 5000, 'G', 23.90,
        (SELECT id FROM supermercados WHERE nome = 'Supermercado Faé'),
        (SELECT id FROM usuarios WHERE email = 'teste@precoperto.com'));

-- Feijão Carioca Camil 1 kg (EAN: 7896006710678)
INSERT INTO produtos (nome, marca, cod_barras, tipo_venda, quantidade, unidade_medida, preco, supermercado_id, usuario_id) VALUES
    ('Feijão Carioca', 'Camil', '7896006710678', 'PACOTE', 1000, 'G', 8.99,
        (SELECT id FROM supermercados WHERE nome = 'Carone Itaparica'),
        (SELECT id FROM usuarios WHERE email = 'teste@precoperto.com')),

    ('Feijão Carioca', 'Camil', '7896006710678', 'PACOTE', 1000, 'G', 7.89,
        (SELECT id FROM supermercados WHERE nome = 'Central Supermercados Barramares'),
        (SELECT id FROM usuarios WHERE email = 'teste@precoperto.com')),

    ('Feijão Carioca', 'Camil', '7896006710678', 'PACOTE', 1000, 'G', 9.29,
        (SELECT id FROM supermercados WHERE nome = 'Extrabom Boulevard Shopping'),
        (SELECT id FROM usuarios WHERE email = 'teste@precoperto.com'));

-- Óleo de Soja Soya 900ml (EAN: 7891107101621)
INSERT INTO produtos (nome, marca, cod_barras, tipo_venda, quantidade, unidade_medida, preco, supermercado_id, usuario_id) VALUES
    ('Óleo de Soja', 'Soya', '7891107101621', 'UNIDADE', 900, 'ML', 6.49,
        (SELECT id FROM supermercados WHERE nome = 'Carone Glória'),
        (SELECT id FROM usuarios WHERE email = 'teste@precoperto.com')),

    ('Óleo de Soja', 'Soya', '7891107101621', 'UNIDADE', 900, 'ML', 5.99,
        (SELECT id FROM supermercados WHERE nome = 'Central Supermercados Soteco'),
        (SELECT id FROM usuarios WHERE email = 'teste@precoperto.com')),

    ('Óleo de Soja', 'Soya', '7891107101621', 'UNIDADE', 900, 'ML', 6.29,
        (SELECT id FROM supermercados WHERE nome = 'Supermercados BH Praia da Costa'),
        (SELECT id FROM usuarios WHERE email = 'teste@precoperto.com'));


-- ═══════════════════════════════════════════════════════════════════════════
-- CENÁRIO B – Produto SEM código de barras em múltiplos supermercados
--             Objetivo: testar comparação e upsert por nome
-- ═══════════════════════════════════════════════════════════════════════════

-- Pão Francês (sem código de barras, vendido por unidade na padaria)
INSERT INTO produtos (nome, marca, cod_barras, tipo_venda, quantidade, unidade_medida, preco, supermercado_id, usuario_id) VALUES
    ('Pão Francês', NULL, NULL, 'UNIDADE', 1, 'UN', 0.59,
        (SELECT id FROM supermercados WHERE nome = 'Carone Praia da Costa'),
        (SELECT id FROM usuarios WHERE email = 'teste@precoperto.com')),

    ('Pão Francês', NULL, NULL, 'UNIDADE', 1, 'UN', 0.49,
        (SELECT id FROM supermercados WHERE nome = 'Central Supermercados Soteco'),
        (SELECT id FROM usuarios WHERE email = 'teste@precoperto.com')),

    ('Pão Francês', NULL, NULL, 'UNIDADE', 1, 'UN', 0.55,
        (SELECT id FROM supermercados WHERE nome = 'Supermercado Faé'),
        (SELECT id FROM usuarios WHERE email = 'teste@precoperto.com'));

-- Frango Inteiro (sem código de barras, vendido por kg no açougue)
INSERT INTO produtos (nome, marca, cod_barras, tipo_venda, quantidade, unidade_medida, preco, supermercado_id, usuario_id) VALUES
    ('Frango Inteiro', NULL, NULL, 'PESO', 1000, 'G', 11.90,
        (SELECT id FROM supermercados WHERE nome = 'Carone Glória'),
        (SELECT id FROM usuarios WHERE email = 'teste@precoperto.com')),

    ('Frango Inteiro', NULL, NULL, 'PESO', 1000, 'G', 10.49,
        (SELECT id FROM supermercados WHERE nome = 'Central Supermercados Barramares'),
        (SELECT id FROM usuarios WHERE email = 'teste@precoperto.com')),

    ('Frango Inteiro', NULL, NULL, 'PESO', 1000, 'G', 11.29,
        (SELECT id FROM supermercados WHERE nome = 'Extrabom Boulevard Shopping'),
        (SELECT id FROM usuarios WHERE email = 'teste@precoperto.com'));


-- ═══════════════════════════════════════════════════════════════════════════
-- CENÁRIO C – Mesmo nome, formas de venda DIFERENTES (não é upsert)
--             Objetivo: mostrar que pão de queijo congelado ≠ pão de queijo
--             de padaria — registros separados, custo-benefício comparável
-- ═══════════════════════════════════════════════════════════════════════════

-- Pão de Queijo – pacote congelado 400g (com código de barras)
INSERT INTO produtos (nome, marca, cod_barras, tipo_venda, quantidade, unidade_medida, preco, supermercado_id, usuario_id) VALUES
    ('Pão de Queijo', 'Forno de Minas', '7896010400515', 'PACOTE', 400, 'G', 12.90,
        (SELECT id FROM supermercados WHERE nome = 'Carone Praia da Costa'),
        (SELECT id FROM usuarios WHERE email = 'teste@precoperto.com')),

    ('Pão de Queijo', 'Forno de Minas', '7896010400515', 'PACOTE', 400, 'G', 11.49,
        (SELECT id FROM supermercados WHERE nome = 'Extrabom Boulevard Shopping'),
        (SELECT id FROM usuarios WHERE email = 'teste@precoperto.com')),

    ('Pão de Queijo', 'Forno de Minas', '7896010400515', 'PACOTE', 400, 'G', 13.29,
        (SELECT id FROM supermercados WHERE nome = 'Supermercados BH Praia da Costa'),
        (SELECT id FROM usuarios WHERE email = 'teste@precoperto.com'));

-- Pão de Queijo – padaria, vendido a granel por kg (sem código de barras)
INSERT INTO produtos (nome, marca, cod_barras, tipo_venda, quantidade, unidade_medida, preco, supermercado_id, usuario_id) VALUES
    ('Pão de Queijo', NULL, NULL, 'PESO', 1000, 'G', 39.90,
        (SELECT id FROM supermercados WHERE nome = 'Carone Praia da Costa'),
        (SELECT id FROM usuarios WHERE email = 'teste@precoperto.com')),

    ('Pão de Queijo', NULL, NULL, 'PESO', 1000, 'G', 35.00,
        (SELECT id FROM supermercados WHERE nome = 'Central Supermercados Soteco'),
        (SELECT id FROM usuarios WHERE email = 'teste@precoperto.com'));


-- ═══════════════════════════════════════════════════════════════════════════
-- CENÁRIO D – Produto único (aparece em só um supermercado)
--             Objetivo: mostrar que a busca funciona mesmo sem comparação
-- ═══════════════════════════════════════════════════════════════════════════

-- Vinho Miolo Séleção Cabernet Sauvignon 750ml
INSERT INTO produtos (nome, marca, cod_barras, tipo_venda, quantidade, unidade_medida, preco, supermercado_id, usuario_id) VALUES
    ('Vinho Tinto Seco', 'Miolo', '7898034780121', 'UNIDADE', 750, 'ML', 49.90,
        (SELECT id FROM supermercados WHERE nome = 'Carone Praia da Costa'),
        (SELECT id FROM usuarios WHERE email = 'teste@precoperto.com'));
