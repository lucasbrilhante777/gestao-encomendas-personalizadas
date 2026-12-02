package br.edu.uniesp.encomendas.internal.encomenda.entity;

import java.util.EnumSet;
import java.util.Set;

public enum StatusEncomenda {
    RECEBIDA,
    CONFIRMADA,
    AGUARDANDO_MATERIAL,
    EM_PRODUCAO,
    PRONTA,
    ENTREGUE,
    CANCELADA;

    public static final Set<StatusEncomenda> OCUPAM_PRODUCAO =
            EnumSet.of(CONFIRMADA, AGUARDANDO_MATERIAL, EM_PRODUCAO);

    public static final Set<StatusEncomenda> EM_ANDAMENTO =
            EnumSet.of(RECEBIDA, CONFIRMADA, AGUARDANDO_MATERIAL, EM_PRODUCAO, PRONTA);

    public boolean isFinalizada() {
        return this == ENTREGUE || this == CANCELADA;
    }
}
