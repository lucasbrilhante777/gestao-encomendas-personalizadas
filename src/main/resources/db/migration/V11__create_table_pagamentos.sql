CREATE TABLE pagamentos
(
    id              BIGSERIAL      NOT NULL,
    encomenda_id    BIGINT         NOT NULL,
    valor           NUMERIC(10, 2) NOT NULL,
    tipo            VARCHAR(20)    NOT NULL,
    forma           VARCHAR(20)    NOT NULL,
    data_pagamento  TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    recebido_por_id BIGINT         NOT NULL,
    observacao      VARCHAR(255),

    CONSTRAINT pk_pagamentos PRIMARY KEY (id),
    CONSTRAINT fk_pagamentos_encomenda FOREIGN KEY (encomenda_id) REFERENCES encomendas (id),
    CONSTRAINT fk_pagamentos_recebido_por FOREIGN KEY (recebido_por_id) REFERENCES colaboradores (id)
);
