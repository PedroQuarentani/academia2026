package com.curso.academia2026.application;

import com.curso.academia2026.domain.Modalidade;
import com.curso.academia2026.domain.Plano;
import com.curso.academia2026.repository.FornecedorRepository;
import com.curso.academia2026.repository.ModalidadeRepository;
import com.curso.academia2026.repository.PlanoRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PlanoServiceUnitTest {

    @Mock
    private PlanoRepository planoRepository;

    @Mock
    private ModalidadeRepository modalidadeRepository;

    @Mock
    private FornecedorRepository fornecedorRepository;

    @Mock
    private EntityManager entityManager;

    @InjectMocks
    private PlanoService service;

    @Test
    void deveAlterarDadosEGrupoDoPlano() {
        Modalidade grupoOriginal = new Modalidade("Grupo original");
        Modalidade novoGrupo = new Modalidade("Novo grupo");
        Plano plano = novoPlano();
        grupoOriginal.adicionarPlano(plano);
        when(planoRepository.buscarPorIdComRelacionamentos(1L))
                .thenReturn(Optional.of(plano));
        when(modalidadeRepository.findById(2L)).thenReturn(Optional.of(novoGrupo));

        Plano alterado = service.alterar(
                1L,
                "Descrição alterada",
                new BigDecimal("75.90"),
                new BigDecimal("3.000"),
                2L,
                null);

        assertEquals("Descrição alterada", alterado.getDescricao());
        assertEquals(novoGrupo, alterado.getModalidade());
        assertEquals(0, grupoOriginal.getPlanos().size());
        assertEquals(1, novoGrupo.getPlanos().size());
    }

    @Test
    void naoDeveRetirarQuantidadeMaiorQueOSaldo() {
        Plano plano = novoPlano();
        when(planoRepository.buscarPorIdComRelacionamentos(1L))
                .thenReturn(Optional.of(plano));

        assertThrows(
                IllegalArgumentException.class,
                () -> service.reduzirDuracao(1L, new BigDecimal("10.001")));
        assertEquals(0, new BigDecimal("10.000").compareTo(plano.getDuracaoMeses()));
    }

    @Test
    void deveRejeitarOrdenacaoNaoPermitida() {
        PageRequest pagina = PageRequest.of(
                0,
                20,
                Sort.by("fornecedor.razaoSocial"));

        assertThrows(
                IllegalArgumentException.class,
                () -> service.pesquisar(null, null, null, null, null, pagina));
    }

    private Plano novoPlano() {
        return new Plano(
                "UNIT-001",
                "Plano unitário",
                new BigDecimal("10.000"),
                new BigDecimal("49.90"),
                new BigDecimal("2.000"),
                LocalDate.of(2026, 9, 29));
    }
}
