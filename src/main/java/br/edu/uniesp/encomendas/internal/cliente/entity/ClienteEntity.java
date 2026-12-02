package br.edu.uniesp.encomendas.internal.cliente.entity;

import br.edu.uniesp.encomendas.internal.encomenda.entity.EncomendaEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "clientes")
public class ClienteEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nome;

    @Column(nullable = false, length = 20, unique = true)
    private String telefone;

    @Column(length = 150)
    private String email;

    @Column(length = 500)
    private String observacoes;

    @Column(nullable = false)
    private boolean ativo = true;

    @Column(name = "data_cadastro", nullable = false, updatable = false)
    private LocalDateTime dataCadastro;

    @OneToMany(mappedBy = "cliente")
    private List<EncomendaEntity> encomendas = new ArrayList<>();

    public ClienteEntity(String nome, String telefone, String email, String observacoes) {
        this.nome = nome;
        this.telefone = telefone;
        this.email = email;
        this.observacoes = observacoes;
        this.ativo = true;
        this.dataCadastro = LocalDateTime.now();
    }

    public void alterarNome(String nome) {
        this.nome = nome;
    }

    public void alterarContato(String telefone, String email) {
        this.telefone = telefone;
        this.email = email;
    }

    public void alterarObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }

    public void ativar() {
        this.ativo = true;
    }

    public void inativar() {
        this.ativo = false;
    }
}
