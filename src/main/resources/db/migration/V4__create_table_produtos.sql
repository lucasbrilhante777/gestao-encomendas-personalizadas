CREATE TABLE produtos
(
    id                     BIGSERIAL      NOT NULL,
    nome                   VARCHAR(150)   NOT NULL,
    descricao              VARCHAR(500),
    preco_base             NUMERIC(10, 2) NOT NULL,
    tempo_producao_minutos INTEGER        NOT NULL,
    ativo                  BOOLEAN        NOT NULL DEFAULT TRUE,

    CONSTRAINT pk_produtos PRIMARY KEY (id),
    CONSTRAINT uk_produtos_nome UNIQUE (nome)
);
