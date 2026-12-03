package br.edu.uniesp.encomendas.internal.pagamento.controller;

import br.edu.uniesp.encomendas.internal.pagamento.dto.ExtratoPagamentoResponse;
import br.edu.uniesp.encomendas.internal.pagamento.dto.RegistrarPagamentoRequest;
import br.edu.uniesp.encomendas.internal.pagamento.service.PagamentoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class PagamentoController {

    private final PagamentoService pagamentoService;

    @PostMapping("encomendas/{encomendaId}/pagamentos")
    public ResponseEntity<ExtratoPagamentoResponse> registrar(@PathVariable Long encomendaId,
                                                              @Valid @RequestBody RegistrarPagamentoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pagamentoService.registrarPagamento(encomendaId, request));
    }

    @GetMapping("encomendas/{encomendaId}/pagamentos")
    public ResponseEntity<ExtratoPagamentoResponse> extrato(@PathVariable Long encomendaId) {
        return ResponseEntity.ok(pagamentoService.consultarExtrato(encomendaId));
    }

    @GetMapping("pagamentos/pendentes")
    public ResponseEntity<List<ExtratoPagamentoResponse>> pendentes() {
        return ResponseEntity.ok(pagamentoService.listarPendentesDeRecebimento());
    }
}
