package com.curso.academia2026.application;

import com.curso.academia2026.domain.Fornecedor;
import com.curso.academia2026.domain.Modalidade;
import com.curso.academia2026.domain.Plano;
import com.curso.academia2026.domain.Status;
import com.curso.academia2026.repository.FornecedorRepository;
import com.curso.academia2026.repository.ModalidadeRepository;
import com.curso.academia2026.repository.PlanoRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class PlanoService {

    private final PlanoRepository planoRepository;
    private final ModalidadeRepository modalidadeRepository;
    private final FornecedorRepository fornecedorRepository;
    private final EntityManager entityManager;

    public PlanoService(
            PlanoRepository planoRepository,
            ModalidadeRepository modalidadeRepository,
            FornecedorRepository fornecedorRepository,
            EntityManager entityManager) {
        this.planoRepository = planoRepository;
        this.modalidadeRepository = modalidadeRepository;
        this.fornecedorRepository = fornecedorRepository;
        this.entityManager = entityManager;
    }

    @Transactional
    public Plano cadastrar(Plano plano, Long modalidadeId, Long fornecedorId) {
        if (planoRepository.existsByCodigo(plano.getCodigo())) {
            throw new RecursoDuplicadoException("Código de barras já cadastrado");
        }

        Modalidade modalidade = modalidadeRepository.findById(modalidadeId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Modalidade não encontrada"));
        modalidade.adicionarPlano(plano);

        if (fornecedorId != null) {
            Fornecedor fornecedor = fornecedorRepository.findById(fornecedorId)
                    .orElseThrow(() -> new RecursoNaoEncontradoException(
                            "Fornecedor não encontrado"));
            plano.associarFornecedor(fornecedor);
        }

        return planoRepository.save(plano);
    }

    @Transactional(readOnly = true)
    public Plano buscarPorId(Long id) {
        return buscarEntidade(id);
    }

    @Transactional(readOnly = true)
    public List<Plano> listar() {
        return planoRepository.buscarTodosComRelacionamentos();
    }

    @Transactional
    public Plano aumentarDuracao(Long id, BigDecimal quantidade) {
        Plano plano = buscarEntidade(id);
        entityManager.refresh(plano, LockModeType.PESSIMISTIC_WRITE);
        plano.aumentarDuracao(quantidade);
        return plano;
    }

    @Transactional
    public Plano reduzirDuracao(Long id, BigDecimal quantidade) {
        Plano plano = buscarEntidade(id);
        entityManager.refresh(plano, LockModeType.PESSIMISTIC_WRITE);
        plano.reduzirDuracao(quantidade);
        return plano;
    }

    @Transactional
    public Plano alterar(
            Long id,
            String descricao,
            BigDecimal mensalidade,
            BigDecimal duracaoMinima,
            Long modalidadeId,
            Long fornecedorId) {
        Plano plano = buscarEntidade(id);
        Modalidade modalidade = buscarModalidade(modalidadeId);
        Fornecedor fornecedor = fornecedorId == null
                ? null
                : buscarFornecedor(fornecedorId);

        plano.alterarDescricao(descricao);
        plano.alterarMensalidade(mensalidade);
        plano.alterarDuracaoMinima(duracaoMinima);
        plano.alterarModalidade(modalidade);
        plano.alterarFornecedor(fornecedor);
        return plano;
    }

    @Transactional
    public Plano alterarStatus(Long id, Status status) {
        if (status == null) {
            throw new IllegalArgumentException("Status é obrigatório");
        }
        Plano plano = buscarEntidade(id);
        if (status == Status.ATIVO) {
            plano.ativar();
        } else {
            plano.inativar();
        }
        return plano;
    }

    @Transactional
    public void excluir(Long id) {
        Plano plano = buscarEntidade(id);
        planoRepository.delete(plano);
        planoRepository.flush();
    }

    @Transactional(readOnly = true)
    public Page<Plano> pesquisar(
            String descricao,
            Status status,
            Long modalidadeId,
            Long fornecedorId,
            Boolean abaixoDuracaoMinima,
            Pageable pageable) {
        validarOrdenacao(
                pageable,
                Set.of("id", "codigo", "descricao", "duracaoMeses",
                        "mensalidade", "duracaoMinima", "dataCadastro", "status"));
        Specification<Plano> filtros = (root, query, cb) -> cb.conjunction();

        if (descricao != null && !descricao.isBlank()) {
            String trecho = "%" + descricao.trim().toLowerCase(Locale.ROOT) + "%";
            filtros = filtros.and((root, query, cb) ->
                    cb.like(cb.lower(root.get("descricao")), trecho));
        }
        if (status != null) {
            filtros = filtros.and((root, query, cb) ->
                    cb.equal(root.get("status"), status));
        }
        if (modalidadeId != null) {
            filtros = filtros.and((root, query, cb) ->
                    cb.equal(root.get("modalidade").get("id"), modalidadeId));
        }
        if (fornecedorId != null) {
            filtros = filtros.and((root, query, cb) ->
                    cb.equal(root.get("fornecedor").get("id"), fornecedorId));
        }
        if (Boolean.TRUE.equals(abaixoDuracaoMinima)) {
            filtros = filtros.and((root, query, cb) ->
                    cb.lessThan(root.get("duracaoMeses"), root.get("duracaoMinima")));
        }

        return planoRepository.findAll(filtros, pageable);
    }

    private Plano buscarEntidade(Long id) {
        return planoRepository.buscarPorIdComRelacionamentos(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Plano não encontrado"));
    }

    private Modalidade buscarModalidade(Long id) {
        return modalidadeRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Modalidade não encontrada"));
    }

    private Fornecedor buscarFornecedor(Long id) {
        return fornecedorRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Fornecedor não encontrado"));
    }

    private void validarOrdenacao(Pageable pageable, Set<String> camposPermitidos) {
        pageable.getSort().forEach(ordem -> {
            if (!camposPermitidos.contains(ordem.getProperty())) {
                throw new IllegalArgumentException(
                        "Campo de ordenação inválido: " + ordem.getProperty());
            }
        });
    }
}
