-- Toda mudança pedida pelo cliente fica registrada aqui e só é liberada
-- para a produção depois que alguém da produção confirma ciência.
CREATE TABLE alteracoes_encomenda
(
    id                      BIGSERIAL     NOT NULL,
    encomenda_id            BIGINT        NOT NULL,
    item_id                 BIGINT,
    descricao               VARCHAR(1000) NOT NULL,
    personalizacao_anterior VARCHAR(1000),
    personalizacao_nova     VARCHAR(1000),
    status                  VARCHAR(30)   NOT NULL DEFAULT 'PENDENTE_CIENCIA',
    gera_retrabalho         BOOLEAN       NOT NULL DEFAULT FALSE,
    registrada_por_id       BIGINT        NOT NULL,
    data_solicitacao        TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ciencia_por_id          BIGINT,
    data_ciencia            TIMESTAMP,

    CONSTRAINT pk_alteracoes_encomenda PRIMARY KEY (id),
    CONSTRAINT fk_alteracoes_encomenda FOREIGN KEY (encomenda_id) REFERENCES encomendas (id),
    CONSTRAINT fk_alteracoes_item FOREIGN KEY (item_id) REFERENCES itens_encomenda (id),
    CONSTRAINT fk_alteracoes_registrada_por FOREIGN KEY (registrada_por_id) REFERENCES colaboradores (id),
    CONSTRAINT fk_alteracoes_ciencia_por FOREIGN KEY (ciencia_por_id) REFERENCES colaboradores (id)
);
