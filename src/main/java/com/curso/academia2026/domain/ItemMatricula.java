package com.curso.academia2026.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

@Entity
@Table(
        name = "item_matricula",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_item_matricula_plano",
                columnNames = {"matricula_id", "plano_id"}))
public class ItemMatricula {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "matricula_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_item_matricula_matricula"))
    private Matricula matricula;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "plano_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_item_matricula_plano"))
    private Plano plano;

    @Column(nullable = false, precision = 18, scale = 3)
    private BigDecimal quantidade;

    @Column(name = "mensalidade", nullable = false, precision = 18, scale = 2)
    private BigDecimal mensalidade;

    protected ItemMatricula() {
    }

    ItemMatricula(
            Matricula matricula,
            Plano plano,
            BigDecimal quantidade,
            BigDecimal mensalidade) {
        this.matricula = Objects.requireNonNull(matricula, "Matricula é obrigatória");
        this.plano = Objects.requireNonNull(plano, "Plano é obrigatório");
        this.quantidade = validarPositivo(quantidade, "Quantidade deve ser maior que zero");
        this.mensalidade = validarNaoNegativo(
                mensalidade,
                "Valor unitário não pode ser negativo");
    }

    public BigDecimal calcularSubtotal() {
        return quantidade
                .multiply(mensalidade)
                .setScale(2, RoundingMode.HALF_UP);
    }

    public Long getId() {
        return id;
    }

    public Matricula getMatricula() {
        return matricula;
    }

    public Plano getPlano() {
        return plano;
    }

    public BigDecimal getQuantidade() {
        return quantidade;
    }

    public BigDecimal getMensalidade() {
        return mensalidade;
    }

    private static BigDecimal validarPositivo(BigDecimal valor, String mensagem) {
        Objects.requireNonNull(valor, mensagem);
        if (valor.signum() <= 0) {
            throw new IllegalArgumentException(mensagem);
        }
        return valor;
    }

    private static BigDecimal validarNaoNegativo(BigDecimal valor, String mensagem) {
        Objects.requireNonNull(valor, mensagem);
        if (valor.signum() < 0) {
            throw new IllegalArgumentException(mensagem);
        }
        return valor;
    }
}
