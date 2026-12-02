package br.edu.uniesp.encomendas.internal.encomenda.controller;

import br.edu.uniesp.encomendas.internal.encomenda.dto.*;
import br.edu.uniesp.encomendas.internal.encomenda.entity.StatusEncomenda;
import br.edu.uniesp.encomendas.internal.encomenda.service.EncomendaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("encomendas")
@RequiredArgsConstructor
public class EncomendaController {

    private final EncomendaService encomendaService;

    // ------------------------------------------- feature/cadastro-encomendas

    @PostMapping
    public ResponseEntity<CriarEncomendaResponse> criar(@Valid @RequestBody CriarEncomendaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(encomendaService.criarEncomenda(request));
    }

    @PostMapping("/{id}/itens")
    public ResponseEntity<EncomendaDetalheResponse> incluirItem(@PathVariable Long id,
                                                                @Valid @RequestBody ItemEncomendaRequest request) {
        return ResponseEntity.ok(encomendaService.incluirItem(id, request));
    }

    @DeleteMapping("/{id}/itens/{itemId}")
    public ResponseEntity<EncomendaDetalheResponse> removerItem(@PathVariable Long id, @PathVariable Long itemId) {
        return ResponseEntity.ok(encomendaService.removerItem(id, itemId));
    }

    @PatchMapping("/{id}/confirmar")
    public ResponseEntity<EncomendaDetalheResponse> confirmar(@PathVariable Long id,
                                                              @Valid @RequestBody AcaoEncomendaRequest request) {
        return ResponseEntity.ok(encomendaService.confirmar(id, request));
    }

    @PatchMapping("/{id}/data-entrega")
    public ResponseEntity<EncomendaDetalheResponse> alterarDataEntrega(@PathVariable Long id,
                                                                       @Valid @RequestBody AlterarDataEntregaRequest request) {
        return ResponseEntity.ok(encomendaService.alterarDataEntrega(id, request));
    }

    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<EncomendaDetalheResponse> cancelar(@PathVariable Long id,
                                                             @Valid @RequestBody CancelarEncomendaRequest request) {
        return ResponseEntity.ok(encomendaService.cancelar(id, request));
    }

    @PutMapping("/{id}/responsaveis/{colaboradorId}")
    public ResponseEntity<EncomendaDetalheResponse> atribuirResponsavel(@PathVariable Long id,
                                                                        @PathVariable Long colaboradorId) {
        return ResponseEntity.ok(encomendaService.atribuirResponsavel(id, colaboradorId));
    }

    @DeleteMapping("/{id}/responsaveis/{colaboradorId}")
    public ResponseEntity<EncomendaDetalheResponse> removerResponsavel(@PathVariable Long id,
                                                                       @PathVariable Long colaboradorId) {
        return ResponseEntity.ok(encomendaService.removerResponsavel(id, colaboradorId));
    }

    // ---------------------------------------------- feature/alteracoes-producao

    @PostMapping("/{id}/alteracoes")
    public ResponseEntity<EncomendaDetalheResponse> solicitarAlteracao(@PathVariable Long id,
                                                                       @Valid @RequestBody SolicitarAlteracaoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(encomendaService.solicitarAlteracao(id, request));
    }

    @PatchMapping("/{id}/alteracoes/{alteracaoId}/ciencia")
    public ResponseEntity<EncomendaDetalheResponse> confirmarCiencia(@PathVariable Long id,
                                                                     @PathVariable Long alteracaoId,
                                                                     @Valid @RequestBody AcaoEncomendaRequest request) {
        return ResponseEntity.ok(encomendaService.confirmarCienciaAlteracao(id, alteracaoId, request));
    }

    @GetMapping("/alteracoes-pendentes")
    public ResponseEntity<List<AlteracaoPendenteResponse>> listarAlteracoesPendentes() {
        return ResponseEntity.ok(encomendaService.listarAlteracoesPendentes());
    }

    @PatchMapping("/{id}/iniciar-producao")
    public ResponseEntity<ResultadoProducaoResponse> iniciarProducao(@PathVariable Long id,
                                                                     @Valid @RequestBody AcaoEncomendaRequest request) {
        return ResponseEntity.ok(encomendaService.iniciarProducao(id, request));
    }

    @PatchMapping("/{id}/pronta")
    public ResponseEntity<EncomendaDetalheResponse> marcarComoPronta(@PathVariable Long id,
                                                                     @Valid @RequestBody AcaoEncomendaRequest request) {
        return ResponseEntity.ok(encomendaService.marcarComoPronta(id, request));
    }

    // ---------------------------------------------- feature/consulta-pedidos

    @GetMapping
    public ResponseEntity<Page<EncomendaResumoResponse>> pesquisar(
            @RequestParam(required = false) StatusEncomenda status,
            @RequestParam(required = false) Long clienteId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim,
            @PageableDefault(size = 10, sort = "dataEntregaPrevista", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok(encomendaService.pesquisar(status, clienteId, dataInicio, dataFim, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<EncomendaDetalheResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(encomendaService.buscarEncomendaPorId(id));
    }

    @GetMapping("/{id}/situacao")
    public ResponseEntity<SituacaoEncomendaResponse> consultarSituacao(@PathVariable Long id) {
        return ResponseEntity.ok(encomendaService.consultarSituacao(id));
    }

    @GetMapping("/codigo/{codigo}/situacao")
    public ResponseEntity<SituacaoEncomendaResponse> consultarSituacaoPorCodigo(@PathVariable String codigo) {
        return ResponseEntity.ok(encomendaService.consultarSituacaoPorCodigo(codigo));
    }

    @GetMapping("/em-risco")
    public ResponseEntity<List<SituacaoEncomendaResponse>> listarEmRisco() {
        return ResponseEntity.ok(encomendaService.listarEmRisco());
    }

    // ---------------------------------------------- feature/controle-pagamentos (financeiro)

    @PatchMapping("/{id}/desconto")
    public ResponseEntity<EncomendaDetalheResponse> aplicarDesconto(@PathVariable Long id,
                                                                    @Valid @RequestBody AplicarDescontoRequest request) {
        return ResponseEntity.ok(encomendaService.aplicarDesconto(id, request));
    }

    @GetMapping("/rentabilidade")
    public ResponseEntity<List<RentabilidadeResponse>> relatorioRentabilidade(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        return ResponseEntity.ok(encomendaService.relatorioRentabilidade(inicio, fim));
    }
}
