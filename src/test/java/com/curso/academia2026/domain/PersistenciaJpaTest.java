package com.curso.academia2026.domain;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@ActiveProfiles("test")
class PersistenciaJpaTest {

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    @Transactional
    void devePersistirERelerGrupoEPlano() {
        Modalidade modalidade = new Modalidade("Periféricos");
        Plano plano = new Plano(
                "7891000000019",
                "Mouse sem fio",
                new BigDecimal("10.000"),
                new BigDecimal("89.90"),
                LocalDate.of(2026, 3, 10));

        modalidade.adicionarPlano(plano);

        entityManager.persist(modalidade);
        entityManager.persist(plano);
        entityManager.flush();

        Long planoId = plano.getId();
        entityManager.clear();

        Plano planoRecuperado = entityManager.find(Plano.class, planoId);

        assertNotNull(planoRecuperado);
        assertEquals("Mouse sem fio", planoRecuperado.getDescricao());
        assertEquals("Periféricos", planoRecuperado.getModalidade().getNome());
        assertEquals(Status.ATIVO, planoRecuperado.getStatus());
    }

    @Test
    void deveRegistrarTodosOsChangeSetsDoCurso() {
        Integer quantidade = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM databasechangelog",
                Integer.class);

        assertEquals(39, quantidade);
    }

    @Test
    @Transactional
    void bancoDeveImpedirNomeDeGrupoDuplicadoIgnorandoMaiusculas() {
        inserirGrupoDiretamente("Papelaria");

        assertThrows(
                DataIntegrityViolationException.class,
                () -> inserirGrupoDiretamente("PAPELARIA"));
    }

    @Test
    @Transactional
    void bancoDeveImpedirCodigoDeBarrasDuplicado() {
        Long modalidadeId = inserirGrupoDiretamente("Grupo para unicidade");

        inserirPlanoDiretamente(modalidadeId, "CODIGO-REPETIDO", "Primeiro plano", "1.000", "10.00");

        assertThrows(
                DataIntegrityViolationException.class,
                () -> inserirPlanoDiretamente(
                        modalidadeId,
                        "CODIGO-REPETIDO",
                        "Segundo plano",
                        "1.000",
                        "20.00"));
    }

    @Test
    @Transactional
    void bancoDeveImpedirSaldoNegativo() {
        Long modalidadeId = inserirGrupoDiretamente("Grupo para saldo");

        assertThrows(
                DataIntegrityViolationException.class,
                () -> inserirPlanoDiretamente(
                        modalidadeId,
                        "CODIGO-SALDO-NEGATIVO",
                        "Plano inválido",
                        "-1.000",
                        "10.00"));
    }

    private Long inserirGrupoDiretamente(String nome) {
        return jdbcTemplate.queryForObject(
                """
                INSERT INTO modalidade (nome, status)
                VALUES (?, 'ATIVO')
                RETURNING id
                """,
                Long.class,
                nome);
    }

    private void inserirPlanoDiretamente(
            Long modalidadeId,
            String codigo,
            String descricao,
            String saldo,
            String valor) {
        jdbcTemplate.update(
                """
                INSERT INTO plano (
                    codigo,
                    descricao,
                    duracao_meses,
                    mensalidade,
                    duracao_minima,
                    data_cadastro,
                    status,
                    modalidade_id
                )
                VALUES (?, ?, CAST(? AS NUMERIC), CAST(? AS NUMERIC), 0, DATE '2026-03-10', 'ATIVO', ?)
                """,
                codigo,
                descricao,
                saldo,
                valor,
                modalidadeId);
    }
}
