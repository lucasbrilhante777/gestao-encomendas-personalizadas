-- Ficha técnica: quanto de cada material é consumido para produzir UMA unidade do produto
CREATE TABLE produto_materiais
(
    id          BIGSERIAL      NOT NULL,
    produto_id  BIGINT         NOT NULL,
    material_id BIGINT         NOT NULL,
    quantidade  NUMERIC(12, 3) NOT NULL,

    CONSTRAINT pk_produto_materiais PRIMARY KEY (id),
    CONSTRAINT uk_produto_materiais UNIQUE (produto_id, material_id),
    CONSTRAINT fk_produto_materiais_produto FOREIGN KEY (produto_id) REFERENCES produtos (id),
    CONSTRAINT fk_produto_materiais_material FOREIGN KEY (material_id) REFERENCES materiais (id)
);
