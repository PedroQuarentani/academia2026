package com.curso.academia2026.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PlanoTest {

    @Test
    void deveCriarPlanoAtivoComDadosValidos() {
        Plano plano = novoPlano("3.000", "12.90");

        assertEquals("7890000000001", plano.getCodigo());
        assertEquals("Caderno", plano.getDescricao());
        assertEquals(Status.ATIVO, plano.getStatus());
        assertEquals(LocalDate.of(2026, 8, 20), plano.getDataCadastro());
    }

    @Test
    void deveCalcularValorDoEstoque() {
        Plano plano = novoPlano("3.000", "12.90");

        BigDecimal valorTotal = plano.calcularValorTotal();

        assertEquals(0, new BigDecimal("38.70").compareTo(valorTotal));
    }

    @Test
    void deveReceberEReduzirDuracao() {
        Plano plano = novoPlano("3.000", "12.90");

        plano.aumentarDuracao(new BigDecimal("2.500"));
        plano.reduzirDuracao(new BigDecimal("1.000"));

        assertEquals(0, new BigDecimal("4.500").compareTo(plano.getDuracaoMeses()));
    }

    @Test
    void naoDeveRetirarQuantidadeMaiorQueOSaldo() {
        Plano plano = novoPlano("3.000", "12.90");

        IllegalArgumentException excecao = assertThrows(
                IllegalArgumentException.class,
                () -> plano.reduzirDuracao(new BigDecimal("3.001")));

        assertEquals("Saldo de estoque insuficiente", excecao.getMessage());
    }

    @Test
    void naoDeveCriarPlanoComCodigoEmBranco() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Plano(
                        "  ",
                        "Caderno",
                        BigDecimal.ZERO,
                        new BigDecimal("12.90"),
                        LocalDate.of(2026, 8, 20)));
    }

    @Test
    void naoDeveCriarPlanoComSaldoNegativo() {
        assertThrows(
                IllegalArgumentException.class,
                () -> novoPlano("-0.001", "12.90"));
    }

    @Test
    void deveAlterarOStatusPorComportamentoExplicito() {
        Plano plano = novoPlano("3.000", "12.90");

        plano.inativar();
        assertEquals(Status.INATIVO, plano.getStatus());

        plano.ativar();
        assertEquals(Status.ATIVO, plano.getStatus());
    }

    @Test
    void deveAlterarDadosEditaveis() {
        Plano plano = novoPlano("3.000", "12.90");
        Modalidade grupoOriginal = new Modalidade("Papelaria");
        Modalidade modalidade = new Modalidade("Material escolar");
        Fornecedor fornecedor = new Fornecedor("Fornecedor escolar", "12345678000195");
        grupoOriginal.adicionarPlano(plano);

        plano.alterarDescricao("Caderno universitário");
        plano.alterarMensalidade(new BigDecimal("19.90"));
        plano.alterarDuracaoMinima(new BigDecimal("2.000"));
        plano.alterarModalidade(modalidade);
        plano.alterarFornecedor(fornecedor);

        assertEquals("Caderno universitário", plano.getDescricao());
        assertEquals(0, new BigDecimal("19.90").compareTo(plano.getMensalidade()));
        assertEquals(0, new BigDecimal("2.000").compareTo(plano.getDuracaoMinima()));
        assertEquals(modalidade, plano.getModalidade());
        assertEquals(fornecedor, plano.getFornecedor());
        assertEquals(0, grupoOriginal.getPlanos().size());
        assertEquals(1, modalidade.getPlanos().size());
    }

    private Plano novoPlano(String saldo, String mensalidade) {
        return new Plano(
                "7890000000001",
                "Caderno",
                new BigDecimal(saldo),
                new BigDecimal(mensalidade),
                LocalDate.of(2026, 8, 20));
    }
}
