package com.curso.academia2026.domain;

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
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Objects;

@Entity
@Table(
        name = "plano",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_plano_codigo",
                columnNames = "codigo"))
public class Plano {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "codigo", nullable = false, length = 50)
    private String codigo;

    @Column(nullable = false, length = 150)
    private String descricao;

    @Column(name = "duracao_meses", nullable = false, precision = 18, scale = 3)
    private BigDecimal duracaoMeses;

    @Column(name = "mensalidade", nullable = false, precision = 18, scale = 2)
    private BigDecimal mensalidade;

    @Column(name = "duracao_minima", nullable = false, precision = 18, scale = 3)
    private BigDecimal duracaoMinima;

    @Column(name = "data_cadastro", nullable = false)
    private LocalDate dataCadastro;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "modalidade_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_plano_modalidade"))
    private Modalidade modalidade;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "fornecedor_id",
            foreignKey = @ForeignKey(name = "fk_plano_fornecedor"))
    private Fornecedor fornecedor;

    protected Plano() {
    }

    public Plano(
            String codigo,
            String descricao,
            BigDecimal duracaoMeses,
            BigDecimal mensalidade,
            LocalDate dataCadastro) {
        this(
                codigo,
                descricao,
                duracaoMeses,
                mensalidade,
                BigDecimal.ZERO,
                dataCadastro);
    }

    public Plano(
            String codigo,
            String descricao,
            BigDecimal duracaoMeses,
            BigDecimal mensalidade,
            BigDecimal duracaoMinima,
            LocalDate dataCadastro) {
        this.codigo = validarTextoObrigatorio(
                codigo,
                "Código de barras é obrigatório");
        this.descricao = validarTextoObrigatorio(
                descricao,
                "Descrição é obrigatória");
        this.duracaoMeses = validarNaoNegativo(
                duracaoMeses,
                "Saldo de estoque não pode ser negativo");
        this.mensalidade = validarNaoNegativo(
                mensalidade,
                "Valor unitário não pode ser negativo");
        this.duracaoMinima = validarNaoNegativo(
                duracaoMinima,
                "Estoque mínimo não pode ser negativo");
        this.dataCadastro = Objects.requireNonNull(
                dataCadastro,
                "Data de cadastro é obrigatória");
        this.status = Status.ATIVO;
    }

    public BigDecimal calcularValorTotal() {
        return duracaoMeses
                .multiply(mensalidade)
                .setScale(2, RoundingMode.HALF_UP);
    }

    public void aumentarDuracao(BigDecimal quantidade) {
        validarPositivo(quantidade, "Quantidade recebida deve ser maior que zero");
        this.duracaoMeses = duracaoMeses.add(quantidade);
    }

    public void reduzirDuracao(BigDecimal quantidade) {
        validarPositivo(quantidade, "Quantidade retirada deve ser maior que zero");

        if (duracaoMeses.compareTo(quantidade) < 0) {
            throw new IllegalArgumentException("Saldo de estoque insuficiente");
        }

        this.duracaoMeses = duracaoMeses.subtract(quantidade);
    }

    public void alterarDescricao(String novaDescricao) {
        this.descricao = validarTextoObrigatorio(
                novaDescricao,
                "Descrição é obrigatória");
    }

    public void alterarMensalidade(BigDecimal novoValor) {
        this.mensalidade = validarNaoNegativo(
                novoValor,
                "Valor unitário não pode ser negativo");
    }

    public void alterarDuracaoMinima(BigDecimal novoDuracaoMinima) {
        this.duracaoMinima = validarNaoNegativo(
                novoDuracaoMinima,
                "Estoque mínimo não pode ser negativo");
    }

    public void alterarModalidade(Modalidade novaModalidade) {
        Objects.requireNonNull(
                novaModalidade,
                "Modalidade é obrigatória");
        if (this.modalidade == novaModalidade) {
            return;
        }

        novaModalidade.validarInclusao(this);
        if (this.modalidade != null) {
            this.modalidade.removerInternamente(this);
        }
        this.modalidade = novaModalidade;
        novaModalidade.adicionarInternamente(this);
    }

    public void ativar() {
        this.status = Status.ATIVO;
    }

    public void inativar() {
        this.status = Status.INATIVO;
    }

    void associarAo(Modalidade modalidade) {
        Objects.requireNonNull(modalidade, "Modalidade é obrigatória");

        if (this.modalidade != null && this.modalidade != modalidade) {
            throw new IllegalStateException("Plano já pertence a outra modalidade");
        }

        this.modalidade = modalidade;
    }

    public void associarFornecedor(Fornecedor fornecedor) {
        this.fornecedor = Objects.requireNonNull(
                fornecedor,
                "Fornecedor é obrigatório");
    }

    public void alterarFornecedor(Fornecedor fornecedor) {
        this.fornecedor = fornecedor;
    }

    public String getCodigo() {
        return codigo;
    }

    public Long getId() {
        return id;
    }

    public String getDescricao() {
        return descricao;
    }

    public BigDecimal getDuracaoMeses() {
        return duracaoMeses;
    }

    public BigDecimal getMensalidade() {
        return mensalidade;
    }

    public BigDecimal getDuracaoMinima() {
        return duracaoMinima;
    }

    public LocalDate getDataCadastro() {
        return dataCadastro;
    }

    public Status getStatus() {
        return status;
    }

    public Modalidade getModalidade() {
        return modalidade;
    }

    public Fornecedor getFornecedor() {
        return fornecedor;
    }

    private static String validarTextoObrigatorio(String texto, String mensagem) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException(mensagem);
        }
        return texto.trim();
    }

    private static BigDecimal validarNaoNegativo(BigDecimal valor, String mensagem) {
        Objects.requireNonNull(valor, mensagem);
        if (valor.signum() < 0) {
            throw new IllegalArgumentException(mensagem);
        }
        return valor;
    }

    private static void validarPositivo(BigDecimal valor, String mensagem) {
        Objects.requireNonNull(valor, mensagem);
        if (valor.signum() <= 0) {
            throw new IllegalArgumentException(mensagem);
        }
    }
}
