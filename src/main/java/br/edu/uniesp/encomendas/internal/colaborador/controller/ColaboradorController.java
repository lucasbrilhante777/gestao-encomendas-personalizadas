package br.edu.uniesp.encomendas.internal.colaborador.controller;

import br.edu.uniesp.encomendas.internal.colaborador.dto.AtualizarColaboradorRequest;
import br.edu.uniesp.encomendas.internal.colaborador.dto.ColaboradorResumoResponse;
import br.edu.uniesp.encomendas.internal.colaborador.dto.CriarColaboradorRequest;
import br.edu.uniesp.encomendas.internal.colaborador.dto.CriarColaboradorResponse;
import br.edu.uniesp.encomendas.internal.colaborador.service.ColaboradorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("colaboradores")
@RequiredArgsConstructor
public class ColaboradorController {

    private final ColaboradorService colaboradorService;

    @PostMapping
    public ResponseEntity<CriarColaboradorResponse> criar(@Valid @RequestBody CriarColaboradorRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(colaboradorService.criarColaborador(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ColaboradorResumoResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(colaboradorService.buscarColaboradorPorId(id));
    }

    @GetMapping
    public ResponseEntity<Page<ColaboradorResumoResponse>> listarTodos(@PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(colaboradorService.listarTodos(pageable));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ColaboradorResumoResponse> atualizar(@PathVariable Long id,
                                                               @Valid @RequestBody AtualizarColaboradorRequest request) {
        return ResponseEntity.ok(colaboradorService.atualizarColaborador(id, request));
    }

    @PatchMapping("/{id}/inativar")
    public ResponseEntity<Void> inativar(@PathVariable Long id) {
        colaboradorService.inativarColaborador(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/ativar")
    public ResponseEntity<Void> ativar(@PathVariable Long id) {
        colaboradorService.ativarColaborador(id);
        return ResponseEntity.noContent().build();
    }
}
