CREATE TABLE colaboradores
(
    id       BIGSERIAL     NOT NULL,
    nome     VARCHAR(150)  NOT NULL,
    funcao   VARCHAR(20)   NOT NULL,
    telefone VARCHAR(20),
    ativo    BOOLEAN       NOT NULL DEFAULT TRUE,

    CONSTRAINT pk_colaboradores PRIMARY KEY (id)
);
