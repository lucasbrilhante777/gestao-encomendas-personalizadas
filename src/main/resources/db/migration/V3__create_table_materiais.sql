CREATE TABLE materiais
(
    id                 BIGSERIAL      NOT NULL,
    nome               VARCHAR(150)   NOT NULL,
    unidade_medida     VARCHAR(20)    NOT NULL,
    quantidade_estoque NUMERIC(12, 3) NOT NULL DEFAULT 0,
    estoque_minimo     NUMERIC(12, 3) NOT NULL DEFAULT 0,
    custo_unitario     NUMERIC(10, 2) NOT NULL DEFAULT 0,
    ativo              BOOLEAN        NOT NULL DEFAULT TRUE,

    CONSTRAINT pk_materiais PRIMARY KEY (id),
    CONSTRAINT uk_materiais_nome UNIQUE (nome)
);
