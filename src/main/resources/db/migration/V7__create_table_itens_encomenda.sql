CREATE TABLE itens_encomenda
(
    id                    BIGSERIAL      NOT NULL,
    encomenda_id          BIGINT         NOT NULL,
    produto_id            BIGINT         NOT NULL,
    quantidade            INTEGER        NOT NULL,
    preco_unitario        NUMERIC(10, 2) NOT NULL,
    personalizacao        VARCHAR(1000)  NOT NULL,
    versao_personalizacao INTEGER        NOT NULL DEFAULT 1,

    CONSTRAINT pk_itens_encomenda PRIMARY KEY (id),
    CONSTRAINT fk_itens_encomenda_encomenda FOREIGN KEY (encomenda_id) REFERENCES encomendas (id),
    CONSTRAINT fk_itens_encomenda_produto FOREIGN KEY (produto_id) REFERENCES produtos (id)
);
