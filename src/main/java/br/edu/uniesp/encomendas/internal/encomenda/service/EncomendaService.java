package br.edu.uniesp.encomendas.internal.encomenda.service;

import br.edu.uniesp.encomendas.config.EncomendasProperties;
import br.edu.uniesp.encomendas.internal.agenda.service.AgendaService;
import br.edu.uniesp.encomendas.internal.cliente.entity.ClienteEntity;
import br.edu.uniesp.encomendas.internal.cliente.service.ClienteService;
import br.edu.uniesp.encomendas.internal.colaborador.entity.ColaboradorEntity;
import br.edu.uniesp.encomendas.internal.colaborador.service.ColaboradorService;
import br.edu.uniesp.encomendas.internal.encomenda.dto.*;
import br.edu.uniesp.encomendas.internal.encomenda.entity.EncomendaEntity;
import br.edu.uniesp.encomendas.internal.encomenda.entity.StatusEncomenda;
import br.edu.uniesp.encomendas.internal.encomenda.mapper.EncomendaMapper;
import br.edu.uniesp.encomendas.internal.encomenda.repository.EncomendaRepository;
import br.edu.uniesp.encomendas.internal.encomenda.repository.EncomendaSpecifications;
import br.edu.uniesp.encomendas.internal.material.entity.MaterialEntity;
import br.edu.uniesp.encomendas.internal.produto.entity.ProdutoEntity;
import br.edu.uniesp.encomendas.internal.produto.service.ProdutoService;
import br.edu.uniesp.encomendas.shared.exception.RecursoNaoEncontradoException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EncomendaService {

    private final EncomendaRepository encomendaRepository;
    private final ClienteService clienteService;
    private final ColaboradorService colaboradorService;
    private final ProdutoService produtoService;
    private final AgendaService agendaService;
    private final EncomendasProperties properties;

    // ------------------------------------------------------------- cadastro

    @Transactional
    public CriarEncomendaResponse criarEncomenda(CriarEncomendaRequest request) {
        ClienteEntity cliente = clienteService.buscarEntidadePorId(request.clienteId());
        ColaboradorEntity colaborador = colaboradorService.buscarAtivoPorId(request.colaboradorId());

        EncomendaEntity encomenda = EncomendaMapper.paraEntidade(request, gerarCodigo(), cliente, colaborador);
        request.itens().forEach(item -> adicionarItem(encomenda, item));
        encomenda.atribuirResponsavel(colaborador);

        encomendaRepository.save(encomenda);
        return EncomendaMapper.paraResposta(encomenda);
    }

    @Transactional
    public EncomendaDetalheResponse incluirItem(Long id, ItemEncomendaRequest request) {
        EncomendaEntity encomenda = buscarEntidadePorId(id);
        adicionarItem(encomenda, request);
        if (encomenda.getStatus() == StatusEncomenda.CONFIRMADA) {
            agendaService.validarCapacidade(encomenda, encomenda.getDataEntregaPrevista());
        }
        encomendaRepository.flush();
        return EncomendaMapper.paraDetalheResposta(encomenda);
    }

    @Transactional
    public EncomendaDetalheResponse removerItem(Long id, Long itemId) {
        EncomendaEntity encomenda = buscarEntidadePorId(id);
        encomenda.removerItem(itemId);
        return EncomendaMapper.paraDetalheResposta(encomenda);
    }

    // ------------------------------------------------------------- consultas

    @Transactional(readOnly = true)
    public Page<EncomendaResumoResponse> pesquisar(StatusEncomenda status, Long clienteId,
                                                   LocalDate dataInicio, LocalDate dataFim, Pageable pageable) {
        return encomendaRepository
                .findAll(EncomendaSpecifications.filtrar(status, clienteId, dataInicio, dataFim), pageable)
                .map(EncomendaMapper::paraResumoResposta);
    }

    @Transactional(readOnly = true)
    public EncomendaDetalheResponse buscarEncomendaPorId(Long id) {
        return EncomendaMapper.paraDetalheResposta(buscarEntidadePorId(id));
    }

    @Transactional(readOnly = true)
    public SituacaoEncomendaResponse consultarSituacao(Long id) {
        return EncomendaMapper.paraSituacao(buscarEntidadePorId(id), properties.diasAlertaPrazo());
    }

    @Transactional(readOnly = true)
    public SituacaoEncomendaResponse consultarSituacaoPorCodigo(String codigo) {
        EncomendaEntity encomenda = encomendaRepository.findByCodigo(codigo)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Encomenda", codigo));
        return EncomendaMapper.paraSituacao(encomenda, properties.diasAlertaPrazo());
    }

    /** Encomendas não prontas com entrega vencida ou dentro do prazo de alerta. */
    @Transactional(readOnly = true)
    public List<SituacaoEncomendaResponse> listarEmRisco() {
        LocalDate limite = LocalDate.now().plusDays(properties.diasAlertaPrazo());
        Set<StatusEncomenda> naoProntas = EnumSet.of(StatusEncomenda.RECEBIDA, StatusEncomenda.CONFIRMADA,
                StatusEncomenda.AGUARDANDO_MATERIAL, StatusEncomenda.EM_PRODUCAO);
        return encomendaRepository
                .findByStatusInAndDataEntregaPrevistaLessThanEqualOrderByDataEntregaPrevistaAsc(naoProntas, limite)
                .stream()
                .map(e -> EncomendaMapper.paraSituacao(e, properties.diasAlertaPrazo()))
                .toList();
    }

    /** Mural da produção: tudo que o atendimento alterou e a produção ainda não viu. */
    @Transactional(readOnly = true)
    public List<AlteracaoPendenteResponse> listarAlteracoesPendentes() {
        return encomendaRepository.findByStatusIn(StatusEncomenda.EM_ANDAMENTO).stream()
                .filter(EncomendaEntity::possuiAlteracaoPendente)
                .flatMap(e -> EncomendaMapper.paraAlteracoesPendentes(e).stream())
                .sorted(Comparator.comparing(AlteracaoPendenteResponse::dataEntregaPrevista))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<RentabilidadeResponse> relatorioRentabilidade(LocalDate inicio, LocalDate fim) {
        return encomendaRepository
                .findByStatusAndDataEntregaPrevistaBetweenOrderByDataEntregaPrevistaAsc(StatusEncomenda.ENTREGUE, inicio, fim)
                .stream()
                .map(EncomendaMapper::paraRentabilidade)
                .toList();
    }

    // -------------------------------------------------------- fluxo/status

    @Transactional
    public EncomendaDetalheResponse confirmar(Long id, AcaoEncomendaRequest request) {
        EncomendaEntity encomenda = buscarEntidadePorId(id);
        ColaboradorEntity colaborador = colaboradorService.buscarAtivoPorId(request.colaboradorId());
        agendaService.validarCapacidade(encomenda, encomenda.getDataEntregaPrevista());
        encomenda.confirmar(colaborador.getNome());
        return EncomendaMapper.paraDetalheResposta(encomenda);
    }

    /**
     * Verifica se há material para todos os itens. Se houver, baixa o estoque, apura o custo e inicia
     * a produção; se não houver, a encomenda fica AGUARDANDO_MATERIAL com a lista do que falta.
     */
    @Transactional
    public ResultadoProducaoResponse iniciarProducao(Long id, AcaoEncomendaRequest request) {
        EncomendaEntity encomenda = buscarEntidadePorId(id);
        ColaboradorEntity colaborador = colaboradorService.buscarAtivoPorId(request.colaboradorId());
        encomenda.validarInicioProducao();
        Map<MaterialEntity, BigDecimal> necessidade = encomenda.calcularNecessidadeMateriais();

        List<ResultadoProducaoResponse.MaterialFaltante> faltantes = necessidade.entrySet().stream()
                .filter(n -> !n.getKey().possuiQuantidade(n.getValue()))
                .map(n -> new ResultadoProducaoResponse.MaterialFaltante(
                        n.getKey().getId(),
                        n.getKey().getNome(),
                        n.getValue(),
                        n.getKey().getQuantidadeEstoque(),
                        n.getValue().subtract(n.getKey().getQuantidadeEstoque())))
                .toList();

        if (!faltantes.isEmpty()) {
            String descricao = faltantes.stream()
                    .map(f -> f.material() + " (faltam " + f.faltante().stripTrailingZeros().toPlainString() + ")")
                    .collect(Collectors.joining(", "));
            encomenda.aguardarMaterial(descricao, colaborador.getNome());
            return new ResultadoProducaoResponse(encomenda.getCodigo(), encomenda.getStatus(), false,
                    BigDecimal.ZERO, faltantes);
        }

        BigDecimal custo = BigDecimal.ZERO;
        for (Map.Entry<MaterialEntity, BigDecimal> n : necessidade.entrySet()) {
            n.getKey().consumir(n.getValue());
            custo = custo.add(n.getValue().multiply(n.getKey().getCustoUnitario()));
        }
        custo = custo.setScale(2, RoundingMode.HALF_UP);
        encomenda.iniciarProducao(custo, colaborador.getNome());
        encomenda.atribuirResponsavel(colaborador);
        return new ResultadoProducaoResponse(encomenda.getCodigo(), encomenda.getStatus(), true, custo, List.of());
    }

    @Transactional
    public EncomendaDetalheResponse marcarComoPronta(Long id, AcaoEncomendaRequest request) {
        EncomendaEntity encomenda = buscarEntidadePorId(id);
        ColaboradorEntity colaborador = colaboradorService.buscarAtivoPorId(request.colaboradorId());
        encomenda.marcarComoPronta(colaborador.getNome());
        return EncomendaMapper.paraDetalheResposta(encomenda);
    }

    @Transactional
    public EncomendaDetalheResponse cancelar(Long id, CancelarEncomendaRequest request) {
        EncomendaEntity encomenda = buscarEntidadePorId(id);
        ColaboradorEntity colaborador = colaboradorService.buscarAtivoPorId(request.colaboradorId());
        encomenda.cancelar(request.motivo(), colaborador.getNome());
        return EncomendaMapper.paraDetalheResposta(encomenda);
    }

    @Transactional
    public EncomendaDetalheResponse alterarDataEntrega(Long id, AlterarDataEntregaRequest request) {
        EncomendaEntity encomenda = buscarEntidadePorId(id);
        ColaboradorEntity colaborador = colaboradorService.buscarAtivoPorId(request.colaboradorId());
        if (StatusEncomenda.OCUPAM_PRODUCAO.contains(encomenda.getStatus())) {
            agendaService.validarCapacidade(encomenda, request.novaData());
        }
        encomenda.alterarDataEntrega(request.novaData(), colaborador.getNome());
        return EncomendaMapper.paraDetalheResposta(encomenda);
    }

    @Transactional
    public EncomendaDetalheResponse aplicarDesconto(Long id, AplicarDescontoRequest request) {
        EncomendaEntity encomenda = buscarEntidadePorId(id);
        ColaboradorEntity colaborador = colaboradorService.buscarAtivoPorId(request.colaboradorId());
        encomenda.aplicarDesconto(request.valor(), request.motivo(), colaborador.getNome());
        return EncomendaMapper.paraDetalheResposta(encomenda);
    }

    // ----------------------------------------------------------- alterações

    @Transactional
    public EncomendaDetalheResponse solicitarAlteracao(Long id, SolicitarAlteracaoRequest request) {
        EncomendaEntity encomenda = buscarEntidadePorId(id);
        ColaboradorEntity colaborador = colaboradorService.buscarAtivoPorId(request.colaboradorId());
        encomenda.solicitarAlteracao(request.descricao(), request.itemId(), request.novaPersonalizacao(), colaborador);
        encomendaRepository.flush();
        return EncomendaMapper.paraDetalheResposta(encomenda);
    }

    @Transactional
    public EncomendaDetalheResponse confirmarCienciaAlteracao(Long id, Long alteracaoId, AcaoEncomendaRequest request) {
        EncomendaEntity encomenda = buscarEntidadePorId(id);
        ColaboradorEntity colaborador = colaboradorService.buscarAtivoPorId(request.colaboradorId());
        encomenda.confirmarCienciaAlteracao(alteracaoId, colaborador);
        return EncomendaMapper.paraDetalheResposta(encomenda);
    }

    // --------------------------------------------------------- responsáveis

    @Transactional
    public EncomendaDetalheResponse atribuirResponsavel(Long id, Long colaboradorId) {
        EncomendaEntity encomenda = buscarEntidadePorId(id);
        encomenda.atribuirResponsavel(colaboradorService.buscarAtivoPorId(colaboradorId));
        return EncomendaMapper.paraDetalheResposta(encomenda);
    }

    @Transactional
    public EncomendaDetalheResponse removerResponsavel(Long id, Long colaboradorId) {
        EncomendaEntity encomenda = buscarEntidadePorId(id);
        encomenda.removerResponsavel(colaboradorService.buscarEntidadePorId(colaboradorId));
        return EncomendaMapper.paraDetalheResposta(encomenda);
    }

    // -------------------------------------------------------------- apoio

    @Transactional(readOnly = true)
    public EncomendaEntity buscarEntidadePorId(Long id) {
        return encomendaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Encomenda", id));
    }

    private void adicionarItem(EncomendaEntity encomenda, ItemEncomendaRequest item) {
        ProdutoEntity produto = produtoService.buscarEntidadePorId(item.produtoId());
        BigDecimal preco = item.precoUnitario() != null ? item.precoUnitario() : produto.getPrecoBase();
        encomenda.adicionarItem(produto, item.quantidade(), preco, item.personalizacao());
    }

    private String gerarCodigo() {
        String data = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String sufixo = UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        return "ENC-" + data + "-" + sufixo;
    }
}
