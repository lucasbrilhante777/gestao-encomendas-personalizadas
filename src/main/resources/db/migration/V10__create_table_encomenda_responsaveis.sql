-- Relacionamento N:N entre encomendas e colaboradores responsáveis
CREATE TABLE encomenda_responsaveis
(
    encomenda_id   BIGINT NOT NULL,
    colaborador_id BIGINT NOT NULL,

    CONSTRAINT pk_encomenda_responsaveis PRIMARY KEY (encomenda_id, colaborador_id),
    CONSTRAINT fk_encomenda_responsaveis_encomenda FOREIGN KEY (encomenda_id) REFERENCES encomendas (id),
    CONSTRAINT fk_encomenda_responsaveis_colaborador FOREIGN KEY (colaborador_id) REFERENCES colaboradores (id)
);
