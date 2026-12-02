package br.edu.uniesp.encomendas.internal.encomenda.entity;

public enum StatusAlteracao {
    /** Registrada pelo atendimento, mas a produção ainda não confirmou que viu. */
    PENDENTE_CIENCIA,
    /** A produção confirmou que está ciente e vai produzir com a informação nova. */
    CIENTE
}
