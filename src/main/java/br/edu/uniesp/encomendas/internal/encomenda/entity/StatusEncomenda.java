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

    /**
     * Status em que a encomenda é um compromisso assumido que ainda ocupa capacidade de produção.
     * Encomendas apenas RECEBIDAS ainda não foram confirmadas e por isso não reservam agenda.
     */
    public static final Set<StatusEncomenda> OCUPAM_PRODUCAO =
            EnumSet.of(CONFIRMADA, AGUARDANDO_MATERIAL, EM_PRODUCAO);

    /** Status em que a encomenda ainda está em andamento (não finalizada). */
    public static final Set<StatusEncomenda> EM_ANDAMENTO =
            EnumSet.of(RECEBIDA, CONFIRMADA, AGUARDANDO_MATERIAL, EM_PRODUCAO, PRONTA);

    public boolean isFinalizada() {
        return this == ENTREGUE || this == CANCELADA;
    }
}
