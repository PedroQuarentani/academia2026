package com.curso.academia2026.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "matricula")
public class Matricula {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "aluno_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_matricula_aluno"))
    private Aluno aluno;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "instrutor_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_matricula_instrutor"))
    private Instrutor instrutor;

    @Column(name = "data_matricula", nullable = false)
    private LocalDateTime dataMatricula;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusMatricula status;

    @OneToMany(
            mappedBy = "matricula",
            cascade = CascadeType.ALL,
            orphanRemoval = true)
    @OrderBy("id ASC")
    private List<ItemMatricula> itens = new ArrayList<>();

    protected Matricula() {
    }

    public Matricula(Aluno aluno, Instrutor instrutor, LocalDateTime dataMatricula) {
        this.aluno = Objects.requireNonNull(aluno, "Aluno é obrigatório");
        this.instrutor = Objects.requireNonNull(instrutor, "Vendedor é obrigatório");
        this.dataMatricula = Objects.requireNonNull(dataMatricula, "Data da matricula é obrigatória");
        this.status = StatusMatricula.ABERTA;
    }

    public ItemMatricula adicionarItem(Plano plano, BigDecimal quantidade) {
        validarAberta();
        Objects.requireNonNull(plano, "Plano é obrigatório");
        boolean planoRepetido = itens.stream()
                .anyMatch(item -> Objects.equals(
                        item.getPlano().getId(),
                        plano.getId()));
        if (planoRepetido) {
            throw new IllegalArgumentException("Plano já incluído na matricula");
        }

        ItemMatricula item = new ItemMatricula(
                this,
                plano,
                quantidade,
                plano.getMensalidade());
        itens.add(item);
        return item;
    }

    public void removerItem(Long itemId) {
        validarAberta();
        boolean removido = itens.removeIf(item -> Objects.equals(item.getId(), itemId));
        if (!removido) {
            throw new IllegalArgumentException("Item não pertence à matricula");
        }
    }

    public void finalizar() {
        validarAberta();
        if (itens.isEmpty()) {
            throw new IllegalArgumentException("Matricula deve possuir ao menos um item");
        }
        this.status = StatusMatricula.FINALIZADA;
    }

    public void cancelar() {
        validarAberta();
        this.status = StatusMatricula.CANCELADA;
    }

    public BigDecimal calcularTotal() {
        return itens.stream()
                .map(ItemMatricula::calcularSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    public Long getId() {
        return id;
    }

    public Aluno getAluno() {
        return aluno;
    }

    public Instrutor getVendedor() {
        return instrutor;
    }

    public LocalDateTime getDataMatricula() {
        return dataMatricula;
    }

    public StatusMatricula getStatus() {
        return status;
    }

    public List<ItemMatricula> getItens() {
        return List.copyOf(itens);
    }

    private void validarAberta() {
        if (status != StatusMatricula.ABERTA) {
            throw new IllegalStateException("Somente matriculas abertas podem ser alteradas");
        }
    }
}
