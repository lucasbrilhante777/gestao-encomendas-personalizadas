CREATE TABLE clientes
(
    id            BIGSERIAL     NOT NULL,
    nome          VARCHAR(150)  NOT NULL,
    telefone      VARCHAR(20)   NOT NULL,
    email         VARCHAR(150),
    observacoes   VARCHAR(500),
    ativo         BOOLEAN       NOT NULL DEFAULT TRUE,
    data_cadastro TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_clientes PRIMARY KEY (id),
    CONSTRAINT uk_clientes_telefone UNIQUE (telefone)
);
