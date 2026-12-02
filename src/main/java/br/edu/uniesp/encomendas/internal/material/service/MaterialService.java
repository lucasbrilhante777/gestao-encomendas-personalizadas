package br.edu.uniesp.encomendas.internal.material.service;

import br.edu.uniesp.encomendas.internal.encomenda.entity.EncomendaEntity;
import br.edu.uniesp.encomendas.internal.encomenda.entity.StatusEncomenda;
import br.edu.uniesp.encomendas.internal.encomenda.repository.EncomendaRepository;
import br.edu.uniesp.encomendas.internal.material.dto.*;
import br.edu.uniesp.encomendas.internal.material.entity.MaterialEntity;
import br.edu.uniesp.encomendas.internal.material.mapper.MaterialMapper;
import br.edu.uniesp.encomendas.internal.material.repository.MaterialRepository;
import br.edu.uniesp.encomendas.shared.exception.RecursoNaoEncontradoException;
import br.edu.uniesp.encomendas.shared.exception.RegraNegocioException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Service
@RequiredArgsConstructor
public class MaterialService {

    /** Encomendas confirmadas que ainda vão consumir material. */
    private static final Set<StatusEncomenda> AGUARDANDO_CONSUMO =
            EnumSet.of(StatusEncomenda.CONFIRMADA, StatusEncomenda.AGUARDANDO_MATERIAL);

    private final MaterialRepository materialRepository;
    private final EncomendaRepository encomendaRepository;

    @Transactional
    public CriarMaterialResponse criarMaterial(CriarMaterialRequest request) {
        if (materialRepository.existsByNomeIgnoreCase(request.nome())) {
            throw new RegraNegocioException("Já existe um material com este nome.");
        }
        MaterialEntity material = MaterialMapper.paraEntidade(request);
        materialRepository.save(material);
        return MaterialMapper.paraResposta(material);
    }

    @Transactional(readOnly = true)
    public MaterialResumoResponse buscarMaterialPorId(Long id) {
        return MaterialMapper.paraResumoResposta(buscarEntidadePorId(id));
    }

    @Transactional(readOnly = true)
    public Page<MaterialResumoResponse> listarTodos(Pageable pageable) {
        return materialRepository.findAll(pageable).map(MaterialMapper::paraResumoResposta);
    }

    @Transactional(readOnly = true)
    public List<MaterialResumoResponse> listarAbaixoDoMinimo() {
        return materialRepository.findByAtivoTrueOrderByNomeAsc().stream()
                .filter(MaterialEntity::estaAbaixoDoMinimo)
                .map(MaterialMapper::paraResumoResposta)
                .toList();
    }

    @Transactional
    public MaterialResumoResponse atualizarMaterial(Long id, AtualizarMaterialRequest request) {
        MaterialEntity material = buscarEntidadePorId(id);
        material.alterarNome(request.nome());
        material.alterarEstoqueMinimo(request.estoqueMinimo());
        return MaterialMapper.paraResumoResposta(material);
    }

    @Transactional
    public MaterialResumoResponse registrarEntrada(Long id, EntradaMaterialRequest request) {
        MaterialEntity material = buscarEntidadePorId(id);
        material.registrarEntrada(request.quantidade(), request.custoUnitario());
        return MaterialMapper.paraResumoResposta(material);
    }

    @Transactional
    public MaterialResumoResponse ajustarEstoque(Long id, AjusteEstoqueRequest request) {
        MaterialEntity material = buscarEntidadePorId(id);
        material.ajustarEstoque(request.quantidadeContada());
        return MaterialMapper.paraResumoResposta(material);
    }

    @Transactional
    public void inativarMaterial(Long id) {
        buscarEntidadePorId(id).inativar();
    }

    @Transactional
    public void ativarMaterial(Long id) {
        buscarEntidadePorId(id).ativar();
    }

    /**
     * Soma o que todas as encomendas confirmadas (ainda não produzidas) vão consumir e compara
     * com o estoque atual. Retorna apenas os materiais que precisam ser comprados.
     */
    @Transactional(readOnly = true)
    public List<NecessidadeCompraResponse> calcularNecessidadeCompra() {
        Map<MaterialEntity, BigDecimal> necessidadeTotal = new LinkedHashMap<>();
        Map<MaterialEntity, Long> encomendasPorMaterial = new HashMap<>();

        for (EncomendaEntity encomenda : encomendaRepository.findByStatusIn(AGUARDANDO_CONSUMO)) {
            encomenda.calcularNecessidadeMateriais().forEach((material, quantidade) -> {
                necessidadeTotal.merge(material, quantidade, BigDecimal::add);
                encomendasPorMaterial.merge(material, 1L, Long::sum);
            });
        }

        List<NecessidadeCompraResponse> resultado = new ArrayList<>();
        necessidadeTotal.forEach((material, necessaria) -> {
            BigDecimal aComprar = necessaria.subtract(material.getQuantidadeEstoque()).max(BigDecimal.ZERO);
            if (aComprar.signum() > 0) {
                resultado.add(new NecessidadeCompraResponse(
                        material.getId(),
                        material.getNome(),
                        material.getUnidadeMedida(),
                        material.getQuantidadeEstoque(),
                        necessaria,
                        aComprar,
                        aComprar.multiply(material.getCustoUnitario()).setScale(2, RoundingMode.HALF_UP),
                        encomendasPorMaterial.get(material)));
            }
        });
        resultado.sort(Comparator.comparing(NecessidadeCompraResponse::nome));
        return resultado;
    }

    @Transactional(readOnly = true)
    public MaterialEntity buscarEntidadePorId(Long id) {
        return materialRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Material", id));
    }
}
