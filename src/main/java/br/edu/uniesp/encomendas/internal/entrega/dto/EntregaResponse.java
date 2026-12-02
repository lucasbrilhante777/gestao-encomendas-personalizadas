package br.edu.uniesp.encomendas.internal.entrega.dto;

import br.edu.uniesp.encomendas.internal.entrega.entity.TipoEntrega;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record EntregaResponse(
        Long id,
        String codigoEncomenda,
        TipoEntrega tipo,
        String endereco,
        String recebidoPor,
        String entregador,
        LocalDateTime dataEntrega,
        BigDecimal valorPago
) {
}
