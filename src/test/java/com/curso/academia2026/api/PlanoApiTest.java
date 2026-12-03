package com.curso.academia2026.api;

import com.curso.academia2026.domain.Fornecedor;
import com.curso.academia2026.domain.Modalidade;
import com.curso.academia2026.domain.Plano;
import com.curso.academia2026.repository.FornecedorRepository;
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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
@Transactional
class PlanoApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ModalidadeRepository modalidadeRepository;

    @Autowired
    private FornecedorRepository fornecedorRepository;

    @Autowired
    private PlanoRepository planoRepository;

    @Test
    void deveCadastrarPlanoERetornar201() throws Exception {
        Modalidade modalidade = modalidadeRepository.save(new Modalidade("Grupo API"));
        Fornecedor fornecedor = fornecedorRepository.save(new Fornecedor(
                "Fornecedor API",
                "11222333000181"));

        String json = """
                {
                  "codigo": "API-001",
                  "descricao": "Plano criado pela API",
                  "duracaoMeses": 10.000,
                  "mensalidade": 49.90,
                  "duracaoMinima": 2.000,
                  "modalidadeId": %d,
                  "fornecedorId": %d
                }
                """.formatted(modalidade.getId(), fornecedor.getId());

        mockMvc.perform(post("/api/planos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.codigo").value("API-001"))
                .andExpect(jsonPath("$.modalidadeNome").value("Grupo API"))
                .andExpect(jsonPath("$.fornecedorRazaoSocial").value("Fornecedor API"));
    }

    @Test
    void deveRetornar400ComErrosPorCampo() throws Exception {
        mockMvc.perform(post("/api/planos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Um ou mais campos são inválidos"))
                .andExpect(jsonPath("$.fields.codigo").exists())
                .andExpect(jsonPath("$.fields.modalidadeId").exists());
    }

    @Test
    void deveRetornar404ParaPlanoInexistente() throws Exception {
        mockMvc.perform(get("/api/planos/{id}", Long.MAX_VALUE))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Plano não encontrado"))
                .andExpect(jsonPath("$.path").value("/api/planos/" + Long.MAX_VALUE));
    }

    @Test
    void deveBuscarPlanoPorIdParaPreencherTelaDeAlteracao() throws Exception {
        Modalidade modalidade = modalidadeRepository.save(new Modalidade("Grupo formulário"));
        Fornecedor fornecedor = fornecedorRepository.save(new Fornecedor(
                "Fornecedor formulário",
                "11444777000161"));
        Plano plano = new Plano(
                "API-FORMULARIO-001",
                "Plano para alteração",
                new BigDecimal("10.000"),
                new BigDecimal("49.90"),
                new BigDecimal("2.000"),
                LocalDate.of(2026, 9, 29));
        modalidade.adicionarPlano(plano);
        plano.associarFornecedor(fornecedor);
        planoRepository.save(plano);

        mockMvc.perform(get("/api/planos/{id}", plano.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(plano.getId()))
                .andExpect(jsonPath("$.codigo").value("API-FORMULARIO-001"))
                .andExpect(jsonPath("$.descricao").value("Plano para alteração"))
                .andExpect(jsonPath("$.duracaoMeses").value(10.0))
                .andExpect(jsonPath("$.mensalidade").value(49.9))
                .andExpect(jsonPath("$.duracaoMinima").value(2.0))
                .andExpect(jsonPath("$.status").value("ATIVO"))
                .andExpect(jsonPath("$.modalidadeId").value(modalidade.getId()))
                .andExpect(jsonPath("$.modalidadeNome").value("Grupo formulário"))
                .andExpect(jsonPath("$.fornecedorId").value(fornecedor.getId()))
                .andExpect(jsonPath("$.fornecedorRazaoSocial")
                        .value("Fornecedor formulário"));
    }

    @Test
    void deveAlterarStatusEMovimentarEstoque() throws Exception {
        Modalidade modalidade = modalidadeRepository.save(new Modalidade("Grupo operações"));
        Plano plano = salvarPlano(modalidade, "API-OPERACOES-001", "Plano original");

        String alteracao = """
                {
                  "descricao": "Plano alterado",
                  "mensalidade": 59.90,
                  "duracaoMinima": 4.000,
                  "modalidadeId": %d,
                  "fornecedorId": null
                }
                """.formatted(modalidade.getId());

        mockMvc.perform(put("/api/planos/{id}", plano.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(alteracao))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.descricao").value("Plano alterado"));

        mockMvc.perform(put("/api/planos/{id}/status", plano.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"INATIVO\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("INATIVO"));

        mockMvc.perform(post("/api/planos/{id}/duracao/aumentos", plano.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantidade\":3.000}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duracaoMeses").value(13.0));

        mockMvc.perform(post("/api/planos/{id}/duracao/reducoes", plano.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantidade\":2.000}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duracaoMeses").value(11.0));
    }

    @Test
    void devePesquisarPlanosComFiltrosEPaginacao() throws Exception {
        Modalidade modalidade = modalidadeRepository.save(new Modalidade("Grupo pesquisa"));
        salvarPlano(modalidade, "API-PESQUISA-001", "Mouse ergonômico");
        salvarPlano(modalidade, "API-PESQUISA-002", "Teclado mecânico");

        mockMvc.perform(get("/api/planos")
                        .param("descricao", "mouse")
                        .param("modalidadeId", modalidade.getId().toString())
                        .param("page", "0")
                        .param("size", "5")
                        .param("sort", "descricao,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conteudo.length()").value(1))
                .andExpect(jsonPath("$.conteudo[0].descricao").value("Mouse ergonômico"))
                .andExpect(jsonPath("$.totalElementos").value(1));
    }

    @Test
    void deveExcluirPlano() throws Exception {
        Modalidade modalidade = modalidadeRepository.save(new Modalidade("Grupo exclusão"));
        Plano plano = salvarPlano(modalidade, "API-EXCLUSAO-001", "Plano descartável");

        mockMvc.perform(delete("/api/planos/{id}", plano.getId()))
                .andExpect(status().isNoContent());
    }

    @Test
    void naoDeveRetirarQuantidadeMaiorQueOSaldo() throws Exception {
        Modalidade modalidade = modalidadeRepository.save(new Modalidade("Grupo saldo insuficiente"));
        Plano plano = salvarPlano(
                modalidade,
                "API-SALDO-INSUFICIENTE-001",
                "Plano com saldo limitado");

        mockMvc.perform(post("/api/planos/{id}/duracao/reducoes", plano.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantidade\":10.001}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Saldo de estoque insuficiente"));
    }

    @Test
    void deveRejeitarCampoDeOrdenacaoNaoPermitido() throws Exception {
        mockMvc.perform(get("/api/planos")
                        .param("sort", "fornecedor.razaoSocial,asc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        "Campo de ordenação inválido: fornecedor.razaoSocial"));
    }

    private Plano salvarPlano(Modalidade modalidade, String codigo, String descricao) {
        Plano plano = new Plano(
                codigo,
                descricao,
                new BigDecimal("10.000"),
                new BigDecimal("49.90"),
                new BigDecimal("2.000"),
                LocalDate.of(2026, 9, 29));
        modalidade.adicionarPlano(plano);
        return planoRepository.save(plano);
    }
}
