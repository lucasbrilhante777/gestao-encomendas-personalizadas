package br.edu.uniesp.encomendas.internal.colaborador.service;

import br.edu.uniesp.encomendas.internal.colaborador.dto.AtualizarColaboradorRequest;
import br.edu.uniesp.encomendas.internal.colaborador.dto.ColaboradorResumoResponse;
import br.edu.uniesp.encomendas.internal.colaborador.dto.CriarColaboradorRequest;
import br.edu.uniesp.encomendas.internal.colaborador.dto.CriarColaboradorResponse;
import br.edu.uniesp.encomendas.internal.colaborador.entity.ColaboradorEntity;
import br.edu.uniesp.encomendas.internal.colaborador.mapper.ColaboradorMapper;
import br.edu.uniesp.encomendas.internal.colaborador.repository.ColaboradorRepository;
import br.edu.uniesp.encomendas.shared.exception.RecursoNaoEncontradoException;
import br.edu.uniesp.encomendas.shared.exception.RegraNegocioException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ColaboradorService {

    private final ColaboradorRepository colaboradorRepository;

    @Transactional
    public CriarColaboradorResponse criarColaborador(CriarColaboradorRequest request) {
        ColaboradorEntity colaborador = ColaboradorMapper.paraEntidade(request);
        colaboradorRepository.save(colaborador);
        return ColaboradorMapper.paraResposta(colaborador);
    }

    @Transactional(readOnly = true)
    public ColaboradorResumoResponse buscarColaboradorPorId(Long id) {
        return ColaboradorMapper.paraResumoResposta(buscarEntidadePorId(id));
    }

    @Transactional(readOnly = true)
    public Page<ColaboradorResumoResponse> listarTodos(Pageable pageable) {
        return colaboradorRepository.findAll(pageable).map(ColaboradorMapper::paraResumoResposta);
    }

    @Transactional
    public ColaboradorResumoResponse atualizarColaborador(Long id, AtualizarColaboradorRequest request) {
        ColaboradorEntity colaborador = buscarEntidadePorId(id);
        colaborador.alterarNome(request.nome());
        colaborador.alterarFuncao(request.funcao());
        colaborador.alterarTelefone(request.telefone());
        return ColaboradorMapper.paraResumoResposta(colaborador);
    }

    @Transactional
    public void inativarColaborador(Long id) {
        buscarEntidadePorId(id).inativar();
    }

    @Transactional
    public void ativarColaborador(Long id) {
        buscarEntidadePorId(id).ativar();
    }

    @Transactional(readOnly = true)
    public ColaboradorEntity buscarEntidadePorId(Long id) {
        return colaboradorRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Colaborador", id));
    }

    /** Usado pelos outros módulos: toda ação registrada precisa de um colaborador ativo identificado. */
    @Transactional(readOnly = true)
    public ColaboradorEntity buscarAtivoPorId(Long id) {
        ColaboradorEntity colaborador = buscarEntidadePorId(id);
        if (!colaborador.isAtivo()) {
            throw new RegraNegocioException("O colaborador " + colaborador.getNome() + " está inativo.");
        }
        return colaborador;
    }
}
