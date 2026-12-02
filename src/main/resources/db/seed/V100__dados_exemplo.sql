-- Dados de exemplo carregados apenas no perfil "local" (H2) para facilitar a demonstração.
INSERT INTO colaboradores (nome, funcao, telefone) VALUES
    ('Ana Atendimento', 'ATENDIMENTO', '83999990001'),
    ('Bruno Producao', 'PRODUCAO', '83999990002'),
    ('Carla Producao', 'PRODUCAO', '83999990003'),
    ('Diego Entregas', 'ENTREGA', '83999990004'),
    ('Eduardo Proprietario', 'ADMINISTRACAO', '83999990005');

INSERT INTO clientes (nome, telefone, email) VALUES
    ('Maria Souza', '83988880001', 'maria@exemplo.com'),
    ('Empresa XPTO Ltda', '83988880002', 'eventos@xpto.com');

INSERT INTO materiais (nome, unidade_medida, quantidade_estoque, estoque_minimo, custo_unitario) VALUES
    ('Caneca de porcelana branca', 'UNIDADE', 40, 20, 8.50),
    ('Papel sublimatico A4', 'FOLHA', 100, 50, 0.60),
    ('Camiseta algodao branca', 'UNIDADE', 15, 10, 14.00),
    ('Caixa kraft para presente', 'UNIDADE', 30, 20, 3.20),
    ('Fita de cetim', 'METRO', 50, 20, 0.80);

INSERT INTO produtos (nome, descricao, preco_base, tempo_producao_minutos) VALUES
    ('Caneca personalizada', 'Caneca de porcelana com arte sublimada', 35.00, 20),
    ('Camiseta personalizada', 'Camiseta de algodao com estampa sublimada', 49.90, 30),
    ('Kit presente caneca', 'Caneca personalizada em caixa kraft com laco', 55.00, 35);

INSERT INTO produto_materiais (produto_id, material_id, quantidade) VALUES
    (1, 1, 1), (1, 2, 1),
    (2, 3, 1), (2, 2, 2),
    (3, 1, 1), (3, 2, 1), (3, 4, 1), (3, 5, 1.5);
