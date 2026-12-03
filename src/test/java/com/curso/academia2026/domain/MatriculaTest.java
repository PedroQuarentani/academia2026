package com.curso.academia2026.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class MatriculaTest {
    @Test
    void deveCalcularTotalComPrecoCapturadoNoMomentoDaInclusao() {
        Matricula matricula = novaMatricula();
        Plano plano = novoPlano();
        matricula.adicionarItem(plano, new BigDecimal("2.000"));

        plano.alterarMensalidade(new BigDecimal("15.00"));

        assertEquals(new BigDecimal("20.00"), matricula.calcularTotal());
        matricula.finalizar();
        assertEquals(StatusMatricula.FINALIZADA, matricula.getStatus());
    }

    @Test
    void naoDeveAlterarMatriculaFinalizada() {
        Matricula matricula = novaMatricula();
        matricula.adicionarItem(novoPlano(), BigDecimal.ONE);
        matricula.finalizar();
        assertThrows(IllegalStateException.class, matricula::cancelar);
    }

    private Matricula novaMatricula() {
        Pessoa pessoaAluno = new Pessoa("Aluno", "aluno@example.com", "52998224725", LocalDate.now());
        Pessoa pessoaVendedor = new Pessoa("Vendedor", "instrutor@example.com", "11144477735", LocalDate.now());
        return new Matricula(new Aluno(pessoaAluno, null),
                new Instrutor(pessoaVendedor, "VEN-1", FuncaoInstrutor.VENDEDOR, LocalDate.now()),
                LocalDateTime.of(2026, 9, 29, 10, 0));
    }

    private Plano novoPlano() {
        return new Plano("P-1", "Plano", new BigDecimal("10.000"), new BigDecimal("10.00"), LocalDate.now());
    }
}
