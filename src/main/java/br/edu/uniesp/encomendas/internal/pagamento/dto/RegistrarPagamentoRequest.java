package br.edu.uniesp.encomendas.internal.pagamento.dto;

import br.edu.uniesp.encomendas.internal.pagamento.entity.FormaPagamento;
import br.edu.uniesp.encomendas.internal.pagamento.entity.TipoPagamento;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record RegistrarPagamentoRequest(
        @NotNull(message = "O valor é obrigatório")
        @Positive(message = "O valor deve ser maior que zero")
        BigDecimal valor,

        @NotNull(message = "O tipo do pagamento é obrigatório (SINAL, PARCIAL ou QUITACAO)")
        TipoPagamento tipo,

        @NotNull(message = "A forma de pagamento é obrigatória")
        FormaPagamento forma,

        @NotNull(message = "Informe o colaborador que recebeu o pagamento")
        Long colaboradorId,

        @Size(max = 255, message = "A observação deve possuir no máximo 255 caracteres")
        String observacao
) {
}
