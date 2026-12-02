CREATE TABLE encomendas
(
    id                    BIGSERIAL      NOT NULL,
    codigo                VARCHAR(30)    NOT NULL,
    cliente_id            BIGINT         NOT NULL,
    canal_origem          VARCHAR(20)    NOT NULL,
    ocasiao               VARCHAR(100),
    status                VARCHAR(30)    NOT NULL DEFAULT 'RECEBIDA',
    data_pedido           TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    data_entrega_prevista DATE           NOT NULL,
    valor_desconto        NUMERIC(10, 2) NOT NULL DEFAULT 0,
    motivo_desconto       VARCHAR(255),
    custo_materiais       NUMERIC(10, 2) NOT NULL DEFAULT 0,
    observacoes           VARCHAR(1000),

    CONSTRAINT pk_encomendas PRIMARY KEY (id),
    CONSTRAINT uk_encomendas_codigo UNIQUE (codigo),
    CONSTRAINT fk_encomendas_cliente FOREIGN KEY (cliente_id) REFERENCES clientes (id)
);

CREATE INDEX idx_encomendas_data_entrega ON encomendas (data_entrega_prevista);
CREATE INDEX idx_encomendas_status ON encomendas (status);
