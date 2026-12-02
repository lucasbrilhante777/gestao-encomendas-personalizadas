package br.edu.uniesp.encomendas.internal.material.controller;

import br.edu.uniesp.encomendas.internal.material.dto.*;
import br.edu.uniesp.encomendas.internal.material.service.MaterialService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("materiais")
@RequiredArgsConstructor
public class MaterialController {

    private final MaterialService materialService;

    @PostMapping
    public ResponseEntity<CriarMaterialResponse> criar(@Valid @RequestBody CriarMaterialRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(materialService.criarMaterial(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MaterialResumoResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(materialService.buscarMaterialPorId(id));
    }

    @GetMapping
    public ResponseEntity<Page<MaterialResumoResponse>> listarTodos(@PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(materialService.listarTodos(pageable));
    }

    @GetMapping("/abaixo-do-minimo")
    public ResponseEntity<List<MaterialResumoResponse>> listarAbaixoDoMinimo() {
        return ResponseEntity.ok(materialService.listarAbaixoDoMinimo());
    }

    @GetMapping("/necessidade-compra")
    public ResponseEntity<List<NecessidadeCompraResponse>> necessidadeCompra() {
        return ResponseEntity.ok(materialService.calcularNecessidadeCompra());
    }

    @PatchMapping("/{id}")
    public ResponseEntity<MaterialResumoResponse> atualizar(@PathVariable Long id,
                                                            @Valid @RequestBody AtualizarMaterialRequest request) {
        return ResponseEntity.ok(materialService.atualizarMaterial(id, request));
    }

    @PostMapping("/{id}/entradas")
    public ResponseEntity<MaterialResumoResponse> registrarEntrada(@PathVariable Long id,
                                                                   @Valid @RequestBody EntradaMaterialRequest request) {
        return ResponseEntity.ok(materialService.registrarEntrada(id, request));
    }

    @PatchMapping("/{id}/ajuste-estoque")
    public ResponseEntity<MaterialResumoResponse> ajustarEstoque(@PathVariable Long id,
                                                                 @Valid @RequestBody AjusteEstoqueRequest request) {
        return ResponseEntity.ok(materialService.ajustarEstoque(id, request));
    }

    @PatchMapping("/{id}/inativar")
    public ResponseEntity<Void> inativar(@PathVariable Long id) {
        materialService.inativarMaterial(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/ativar")
    public ResponseEntity<Void> ativar(@PathVariable Long id) {
        materialService.ativarMaterial(id);
        return ResponseEntity.noContent().build();
    }
}
