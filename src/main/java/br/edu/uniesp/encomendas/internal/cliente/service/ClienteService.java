package br.edu.uniesp.encomendas.internal.cliente.service;

import br.edu.uniesp.encomendas.internal.cliente.dto.AtualizarClienteRequest;
import br.edu.uniesp.encomendas.internal.cliente.dto.ClienteResumoResponse;
import br.edu.uniesp.encomendas.internal.cliente.dto.CriarClienteRequest;
import br.edu.uniesp.encomendas.internal.cliente.dto.CriarClienteResponse;
import br.edu.uniesp.encomendas.internal.cliente.entity.ClienteEntity;
import br.edu.uniesp.encomendas.internal.cliente.mapper.ClienteMapper;
import br.edu.uniesp.encomendas.internal.cliente.repository.ClienteRepository;
import br.edu.uniesp.encomendas.shared.exception.RecursoNaoEncontradoException;
import br.edu.uniesp.encomendas.shared.exception.RegraNegocioException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ClienteService {

    private final ClienteRepository clienteRepository;

    @Transactional
    public CriarClienteResponse criarCliente(CriarClienteRequest request) {
        if (clienteRepository.existsByTelefone(request.telefone())) {
            throw new RegraNegocioException("Já existe um cliente cadastrado com este telefone.");
        }
        ClienteEntity cliente = ClienteMapper.paraEntidade(request);
        clienteRepository.save(cliente);
        return ClienteMapper.paraResposta(cliente);
    }

    @Transactional(readOnly = true)
    public ClienteResumoResponse buscarClientePorId(Long id) {
        return ClienteMapper.paraResumoResposta(buscarEntidadePorId(id));
    }

    @Transactional(readOnly = true)
    public Page<ClienteResumoResponse> listarTodos(Pageable pageable) {
        return clienteRepository.findAll(pageable).map(ClienteMapper::paraResumoResposta);
    }

    @Transactional
    public ClienteResumoResponse atualizarCliente(Long id, AtualizarClienteRequest request) {
        ClienteEntity cliente = buscarEntidadePorId(id);
        if (clienteRepository.existsByTelefoneAndIdNot(request.telefone(), id)) {
            throw new RegraNegocioException("Já existe outro cliente cadastrado com este telefone.");
        }
        cliente.alterarNome(request.nome());
        cliente.alterarContato(request.telefone(), request.email());
        cliente.alterarObservacoes(request.observacoes());
        return ClienteMapper.paraResumoResposta(cliente);
    }

    @Transactional
    public void inativarCliente(Long id) {
        buscarEntidadePorId(id).inativar();
    }

    @Transactional
    public void ativarCliente(Long id) {
        buscarEntidadePorId(id).ativar();
    }

    @Transactional(readOnly = true)
    public ClienteEntity buscarEntidadePorId(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente", id));
    }
}
