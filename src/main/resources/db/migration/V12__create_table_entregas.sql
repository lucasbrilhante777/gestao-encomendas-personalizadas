CREATE TABLE entregas
(
    id            BIGSERIAL     NOT NULL,
    encomenda_id  BIGINT        NOT NULL,
    tipo          VARCHAR(20)   NOT NULL,
    endereco      VARCHAR(255),
    recebido_por  VARCHAR(150)  NOT NULL,
    data_entrega  TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    entregador_id BIGINT        NOT NULL,

    CONSTRAINT pk_entregas PRIMARY KEY (id),
    CONSTRAINT uk_entregas_encomenda UNIQUE (encomenda_id),
    CONSTRAINT fk_entregas_encomenda FOREIGN KEY (encomenda_id) REFERENCES encomendas (id),
    CONSTRAINT fk_entregas_entregador FOREIGN KEY (entregador_id) REFERENCES colaboradores (id)
);
