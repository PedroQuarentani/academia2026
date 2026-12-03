package com.curso.academia2026.application;

import com.curso.academia2026.domain.Fornecedor;
import com.curso.academia2026.domain.Modalidade;
import com.curso.academia2026.domain.Plano;
import com.curso.academia2026.repository.FornecedorRepository;
import com.curso.academia2026.repository.ModalidadeRepository;
import com.curso.academia2026.repository.PlanoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class PlanoServiceTest {

    @Autowired
    private PlanoService planoService;

    @Autowired
    private ModalidadeRepository modalidadeRepository;

    @Autowired
    private FornecedorRepository fornecedorRepository;

    @Autowired
    private PlanoRepository planoRepository;

    @Test
    void deveCadastrarPlanoComGrupoEFornecedor() {
        Modalidade modalidade = modalidadeRepository.save(new Modalidade("Periféricos de teste"));
        Fornecedor fornecedor = fornecedorRepository.save(new Fornecedor(
                "Fornecedor de teste",
                "11222333000181"));

        Plano cadastrado = planoService.cadastrar(
                novoPlano("TESTE-SERVICE-001"),
                modalidade.getId(),
                fornecedor.getId());

        assertNotNull(cadastrado.getId());
        assertEquals(modalidade.getId(), cadastrado.getModalidade().getId());
        assertEquals(fornecedor.getId(), cadastrado.getFornecedor().getId());
    }

    @Test
    void deveImpedirCodigoDeBarrasDuplicado() {
        Modalidade modalidade = modalidadeRepository.save(new Modalidade("Grupo duplicidade"));
        planoService.cadastrar(novoPlano("TESTE-DUPLICADO"), modalidade.getId(), null);

        assertThrows(
                RecursoDuplicadoException.class,
                () -> planoService.cadastrar(
                        novoPlano("TESTE-DUPLICADO"),
                        modalidade.getId(),
                        null));
    }

    @Test
    void deveInformarGrupoInexistenteSemSalvarPlano() {
        Plano plano = novoPlano("TESTE-SEM-GRUPO");

        assertThrows(
                RecursoNaoEncontradoException.class,
                () -> planoService.cadastrar(plano, Long.MAX_VALUE, null));
        assertEquals(false, planoRepository.existsByCodigo("TESTE-SEM-GRUPO"));
    }

    @Test
    void deveAtualizarSaldoPorDirtyChecking() {
        Modalidade modalidade = modalidadeRepository.save(new Modalidade("Grupo dirty checking"));
        Plano plano = planoService.cadastrar(
                novoPlano("TESTE-DIRTY-CHECKING"),
                modalidade.getId(),
                null);

        planoService.aumentarDuracao(plano.getId(), new BigDecimal("5.000"));

        Plano atualizado = planoRepository.findById(plano.getId()).orElseThrow();
        assertEquals(0, new BigDecimal("15.000").compareTo(atualizado.getDuracaoMeses()));
    }

    private Plano novoPlano(String codigo) {
        return new Plano(
                codigo,
                "Plano de teste",
                new BigDecimal("10.000"),
                new BigDecimal("25.90"),
                new BigDecimal("2.000"),
                LocalDate.of(2026, 8, 27));
    }
}
