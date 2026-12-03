package com.curso.academia2026.application;

import com.curso.academia2026.domain.Modalidade;
import com.curso.academia2026.repository.ModalidadeRepository;
import com.curso.academia2026.repository.PlanoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ModalidadeServiceUnitTest {

    @Mock
    private ModalidadeRepository repository;

    @Mock
    private PlanoRepository planoRepository;

    @InjectMocks
    private ModalidadeService service;

    @Test
    void deveNormalizarNomeAoAlterar() {
        Modalidade modalidade = new Modalidade("Nome original");
        when(repository.existsByNomeIgnoreCaseAndIdNot("Nome alterado", 1L))
                .thenReturn(false);
        when(repository.findById(1L)).thenReturn(Optional.of(modalidade));

        Modalidade alterado = service.alterar(1L, "  Nome alterado  ");

        assertEquals("Nome alterado", alterado.getNome());
        verify(repository).existsByNomeIgnoreCaseAndIdNot("Nome alterado", 1L);
    }

    @Test
    void naoDeveExcluirGrupoQuePossuiPlanos() {
        Modalidade modalidade = new Modalidade("Grupo em uso");
        when(repository.findById(1L)).thenReturn(Optional.of(modalidade));
        when(planoRepository.existsByModalidadeId(1L)).thenReturn(true);

        assertThrows(RecursoEmUsoException.class, () -> service.excluir(1L));
    }

    @Test
    void deveRejeitarOrdenacaoNaoPermitida() {
        PageRequest pagina = PageRequest.of(0, 20).withSort(
                org.springframework.data.domain.Sort.by("planos.descricao"));

        assertThrows(
                IllegalArgumentException.class,
                () -> service.pesquisar(null, null, pagina));
    }
}
