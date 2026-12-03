package com.curso.academia2026.api;

import com.curso.academia2026.domain.Modalidade;
import com.curso.academia2026.domain.Plano;
import com.curso.academia2026.repository.ModalidadeRepository;
import com.curso.academia2026.repository.PlanoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
@Transactional
class ModalidadeApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ModalidadeRepository repository;

    @Autowired
    private PlanoRepository planoRepository;

    @Test
    void deveAlterarEInativarGrupo() throws Exception {
        Modalidade modalidade = repository.save(new Modalidade("Grupo original"));

        mockMvc.perform(put("/api/modalidades/{id}", modalidade.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Grupo alterado\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Grupo alterado"));

        mockMvc.perform(put("/api/modalidades/{id}/status", modalidade.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"INATIVO\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("INATIVO"));
    }

    @Test
    void deveBuscarGrupoPorIdParaPreencherTelaDeAlteracao() throws Exception {
        Modalidade modalidade = repository.save(new Modalidade("Grupo para alteração"));

        mockMvc.perform(get("/api/modalidades/{id}", modalidade.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(modalidade.getId()))
                .andExpect(jsonPath("$.nome").value("Grupo para alteração"))
                .andExpect(jsonPath("$.status").value("ATIVO"));
    }

    @Test
    void devePesquisarGruposComPaginacao() throws Exception {
        repository.save(new Modalidade("Material escolar"));
        repository.save(new Modalidade("Equipamentos"));

        mockMvc.perform(get("/api/modalidades")
                        .param("nome", "material")
                        .param("page", "0")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conteudo.length()").value(1))
                .andExpect(jsonPath("$.conteudo[0].nome").value("Material escolar"))
                .andExpect(jsonPath("$.pagina").value(0))
                .andExpect(jsonPath("$.tamanho").value(5));
    }

    @Test
    void deveExcluirGrupoSemPlanos() throws Exception {
        Modalidade modalidade = repository.save(new Modalidade("Grupo descartável"));

        mockMvc.perform(delete("/api/modalidades/{id}", modalidade.getId()))
                .andExpect(status().isNoContent());
    }

    @Test
    void naoDeveExcluirGrupoQuePossuiPlanos() throws Exception {
        Modalidade modalidade = repository.save(new Modalidade("Grupo em uso"));
        Plano plano = new Plano(
                "GRUPO-EM-USO-001",
                "Plano relacionado",
                BigDecimal.ONE,
                BigDecimal.TEN,
                LocalDate.of(2026, 9, 29));
        modalidade.adicionarPlano(plano);
        planoRepository.saveAndFlush(plano);

        mockMvc.perform(delete("/api/modalidades/{id}", modalidade.getId()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(
                        "Modalidade não pode ser excluída porque possui planos"));
    }
}
