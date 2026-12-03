package br.edu.uniesp.encomendas.internal.entrega.controller;

import br.edu.uniesp.encomendas.internal.entrega.dto.EntregaResponse;
import br.edu.uniesp.encomendas.internal.entrega.dto.RegistrarEntregaRequest;
import br.edu.uniesp.encomendas.internal.entrega.service.EntregaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("encomendas/{encomendaId}/entrega")
@RequiredArgsConstructor
public class EntregaController {

    private final EntregaService entregaService;

    @PostMapping
    public ResponseEntity<EntregaResponse> registrar(@PathVariable Long encomendaId,
                                                     @Valid @RequestBody RegistrarEntregaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(entregaService.registrarEntrega(encomendaId, request));
    }

    @GetMapping
    public ResponseEntity<EntregaResponse> buscar(@PathVariable Long encomendaId) {
        return ResponseEntity.ok(entregaService.buscarPorEncomenda(encomendaId));
    }
}
