package br.edu.uniesp.encomendas.internal.encomenda.dto;

import br.edu.uniesp.encomendas.internal.encomenda.entity.CanalAtendimento;
import br.edu.uniesp.encomendas.internal.encomenda.entity.StatusEncomenda;

import java.math.BigDecimal;
import java.time.LocalDate;

public record EncomendaResumoResponse(
        Long id,
        String codigo,
        String cliente,
        CanalAtendimento canalOrigem,
        StatusEncomenda status,
        LocalDate dataEntregaPrevista,
        BigDecimal valorFinal,
        BigDecimal saldoDevedor,
        boolean possuiAlteracaoPendente
) {
}
