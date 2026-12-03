package br.edu.uniesp.encomendas.internal.produto.controller;

import br.edu.uniesp.encomendas.internal.produto.dto.*;
import br.edu.uniesp.encomendas.internal.produto.service.ProdutoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("produtos")
@RequiredArgsConstructor
public class ProdutoController {

    private final ProdutoService produtoService;

    @PostMapping
    public ResponseEntity<CriarProdutoResponse> criar(@Valid @RequestBody CriarProdutoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(produtoService.criarProduto(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProdutoResumoResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(produtoService.buscarProdutoPorId(id));
    }

    @GetMapping
    public ResponseEntity<Page<ProdutoResumoResponse>> listarTodos(@PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(produtoService.listarTodos(pageable));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ProdutoResumoResponse> atualizar(@PathVariable Long id,
                                                           @Valid @RequestBody AtualizarProdutoRequest request) {
        return ResponseEntity.ok(produtoService.atualizarProduto(id, request));
    }

    @PutMapping("/{id}/materiais")
    public ResponseEntity<ProdutoResumoResponse> definirMaterial(@PathVariable Long id,
                                                                 @Valid @RequestBody DefinirMaterialProdutoRequest request) {
        return ResponseEntity.ok(produtoService.definirMaterial(id, request));
    }

    @DeleteMapping("/{id}/materiais/{materialId}")
    public ResponseEntity<ProdutoResumoResponse> removerMaterial(@PathVariable Long id, @PathVariable Long materialId) {
        return ResponseEntity.ok(produtoService.removerMaterial(id, materialId));
    }

    @PatchMapping("/{id}/inativar")
    public ResponseEntity<Void> inativar(@PathVariable Long id) {
        produtoService.inativarProduto(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/ativar")
    public ResponseEntity<Void> ativar(@PathVariable Long id) {
        produtoService.ativarProduto(id);
        return ResponseEntity.noContent().build();
    }
}
