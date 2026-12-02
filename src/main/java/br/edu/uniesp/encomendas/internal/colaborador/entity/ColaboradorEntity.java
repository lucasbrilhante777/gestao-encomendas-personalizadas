package br.edu.uniesp.encomendas.internal.colaborador.entity;

import br.edu.uniesp.encomendas.internal.encomenda.entity.EncomendaEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "colaboradores")
public class ColaboradorEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nome;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private FuncaoColaborador funcao;

    @Column(length = 20)
    private String telefone;

    @Column(nullable = false)
    private boolean ativo = true;

    @ManyToMany(mappedBy = "responsaveis")
    private Set<EncomendaEntity> encomendas = new HashSet<>();

    public ColaboradorEntity(String nome, FuncaoColaborador funcao, String telefone) {
        this.nome = nome;
        this.funcao = funcao;
        this.telefone = telefone;
        this.ativo = true;
    }

    public void alterarNome(String nome) {
        this.nome = nome;
    }

    public void alterarTelefone(String telefone) {
        this.telefone = telefone;
    }

    public void alterarFuncao(FuncaoColaborador funcao) {
        this.funcao = funcao;
    }

    public boolean atuaNaProducao() {
        return this.funcao == FuncaoColaborador.PRODUCAO || this.funcao == FuncaoColaborador.ADMINISTRACAO;
    }

    public void ativar() {
        this.ativo = true;
    }

    public void inativar() {
        this.ativo = false;
    }
}
