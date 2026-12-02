CREATE TABLE historico_status_encomenda
(
    id              BIGSERIAL     NOT NULL,
    encomenda_id    BIGINT        NOT NULL,
    status_anterior VARCHAR(30),
    status_novo     VARCHAR(30)   NOT NULL,
    responsavel     VARCHAR(150)  NOT NULL,
    observacao      VARCHAR(1000),
    data_alteracao  TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_historico_status_encomenda PRIMARY KEY (id),
    CONSTRAINT fk_historico_status_encomenda FOREIGN KEY (encomenda_id) REFERENCES encomendas (id)
);
