package br.edu.uniesp.encomendas.internal.produto.service;

import br.edu.uniesp.encomendas.internal.material.entity.MaterialEntity;
import br.edu.uniesp.encomendas.internal.material.service.MaterialService;
import br.edu.uniesp.encomendas.internal.produto.dto.*;
import br.edu.uniesp.encomendas.internal.produto.entity.ProdutoEntity;
import br.edu.uniesp.encomendas.internal.produto.mapper.ProdutoMapper;
import br.edu.uniesp.encomendas.internal.produto.repository.ProdutoRepository;
import br.edu.uniesp.encomendas.shared.exception.RecursoNaoEncontradoException;
import br.edu.uniesp.encomendas.shared.exception.RegraNegocioException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProdutoService {

    private final ProdutoRepository produtoRepository;
    private final MaterialService materialService;

    @Transactional
    public CriarProdutoResponse criarProduto(CriarProdutoRequest request) {
        if (produtoRepository.existsByNomeIgnoreCase(request.nome())) {
            throw new RegraNegocioException("Já existe um produto com este nome.");
        }
        ProdutoEntity produto = ProdutoMapper.paraEntidade(request);
        produtoRepository.save(produto);
        return ProdutoMapper.paraResposta(produto);
    }

    @Transactional(readOnly = true)
    public ProdutoResumoResponse buscarProdutoPorId(Long id) {
        return ProdutoMapper.paraResumoResposta(buscarEntidadePorId(id));
    }

    @Transactional(readOnly = true)
    public Page<ProdutoResumoResponse> listarTodos(Pageable pageable) {
        return produtoRepository.findAll(pageable).map(ProdutoMapper::paraResumoResposta);
    }

    @Transactional
    public ProdutoResumoResponse atualizarProduto(Long id, AtualizarProdutoRequest request) {
        ProdutoEntity produto = buscarEntidadePorId(id);
        produto.alterarDescricao(request.nome(), request.descricao());
        produto.alterarPrecoBase(request.precoBase());
        produto.alterarTempoProducao(request.tempoProducaoMinutos());
        return ProdutoMapper.paraResumoResposta(produto);
    }

    @Transactional
    public ProdutoResumoResponse definirMaterial(Long produtoId, DefinirMaterialProdutoRequest request) {
        ProdutoEntity produto = buscarEntidadePorId(produtoId);
        MaterialEntity material = materialService.buscarEntidadePorId(request.materialId());
        if (!material.isAtivo()) {
            throw new RegraNegocioException("O material " + material.getNome() + " está inativo.");
        }
        produto.definirMaterial(material, request.quantidade());
        return ProdutoMapper.paraResumoResposta(produto);
    }

    @Transactional
    public ProdutoResumoResponse removerMaterial(Long produtoId, Long materialId) {
        ProdutoEntity produto = buscarEntidadePorId(produtoId);
        produto.removerMaterial(materialId);
        return ProdutoMapper.paraResumoResposta(produto);
    }

    @Transactional
    public void inativarProduto(Long id) {
        buscarEntidadePorId(id).inativar();
    }

    @Transactional
    public void ativarProduto(Long id) {
        buscarEntidadePorId(id).ativar();
    }

    @Transactional(readOnly = true)
    public ProdutoEntity buscarEntidadePorId(Long id) {
        return produtoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Produto", id));
    }
}
