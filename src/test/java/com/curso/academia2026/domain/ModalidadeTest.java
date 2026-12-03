package com.curso.academia2026.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ModalidadeTest {

    @Test
    void deveAdicionarPlanoEManejarOsDoisLadosDaAssociacao() {
        Modalidade modalidade = new Modalidade("Papelaria");
        Plano plano = novoPlano("7890000000001");

        modalidade.adicionarPlano(plano);

        assertEquals(1, modalidade.getPlanos().size());
        assertSame(plano, modalidade.getPlanos().getFirst());
        assertSame(modalidade, plano.getModalidade());
    }

    @Test
    void naoDeveAdicionarPlanoNulo() {
        Modalidade modalidade = new Modalidade("Papelaria");

        assertThrows(NullPointerException.class, () -> modalidade.adicionarPlano(null));
    }

    @Test
    void naoDeveAdicionarDoisPlanosComOMesmoCodigo() {
        Modalidade modalidade = new Modalidade("Papelaria");
        modalidade.adicionarPlano(novoPlano("7890000000001"));

        IllegalArgumentException excecao = assertThrows(
                IllegalArgumentException.class,
                () -> modalidade.adicionarPlano(novoPlano("7890000000001")));

        assertEquals("Código já utilizado na modalidade", excecao.getMessage());
    }

    @Test
    void naoDevePermitirQuePlanoPertençaADoisGrupos() {
        Modalidade papelaria = new Modalidade("Papelaria");
        Modalidade materialEscolar = new Modalidade("Material escolar");
        Plano plano = novoPlano("7890000000001");
        papelaria.adicionarPlano(plano);

        IllegalStateException excecao = assertThrows(
                IllegalStateException.class,
                () -> materialEscolar.adicionarPlano(plano));

        assertEquals("Plano já pertence a outra modalidade", excecao.getMessage());
    }

    @Test
    void naoDeveExporUmaListaInternaModificavel() {
        Modalidade modalidade = new Modalidade("Papelaria");
        Plano plano = novoPlano("7890000000001");
        modalidade.adicionarPlano(plano);

        assertThrows(
                UnsupportedOperationException.class,
                () -> modalidade.getPlanos().add(novoPlano("7890000000002")));
    }

    @Test
    void deveAlterarNomeRemovendoEspacosExternos() {
        Modalidade modalidade = new Modalidade("Papelaria");

        modalidade.alterarNome("  Material escolar  ");

        assertEquals("Material escolar", modalidade.getNome());
    }

    private Plano novoPlano(String codigo) {
        return new Plano(
                codigo,
                "Caderno",
                new BigDecimal("3.000"),
                new BigDecimal("12.90"),
                LocalDate.of(2026, 8, 20));
    }
}
