package com.curso.academia2026.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "modalidade")
public class Modalidade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nome;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status;

    @OneToMany(mappedBy = "modalidade", fetch = FetchType.LAZY)
    private List<Plano> planos = new ArrayList<>();

    protected Modalidade() {
    }

    public Modalidade(String nome) {
        this.nome = validarTextoObrigatorio(nome, "Nome da modalidade é obrigatório");
        this.status = Status.ATIVO;
    }

    public void adicionarPlano(Plano plano) {
        Objects.requireNonNull(plano, "Plano é obrigatório");
        validarInclusao(plano);
        plano.associarAo(this);
        adicionarInternamente(plano);
    }

    public void alterarNome(String novoNome) {
        this.nome = validarTextoObrigatorio(novoNome, "Nome da modalidade é obrigatório");
    }

    public void ativar() {
        this.status = Status.ATIVO;
    }

    public void inativar() {
        this.status = Status.INATIVO;
    }

    public String getNome() {
        return nome;
    }

    public Long getId() {
        return id;
    }

    public Status getStatus() {
        return status;
    }

    public List<Plano> getPlanos() {
        return List.copyOf(planos);
    }

    void validarInclusao(Plano plano) {
        boolean codigoJaUtilizado = planos.stream()
                .anyMatch(item -> item != plano
                        && item.getCodigo().equals(plano.getCodigo()));

        if (codigoJaUtilizado) {
            throw new IllegalArgumentException("Código já utilizado na modalidade");
        }
    }

    void adicionarInternamente(Plano plano) {
        if (!planos.contains(plano)) {
            planos.add(plano);
        }
    }

    void removerInternamente(Plano plano) {
        planos.remove(plano);
    }

    private static String validarTextoObrigatorio(String texto, String mensagem) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException(mensagem);
        }
        return texto.trim();
    }
}
