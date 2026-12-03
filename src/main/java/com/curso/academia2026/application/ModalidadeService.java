package com.curso.academia2026.application;

import com.curso.academia2026.domain.Modalidade;
import com.curso.academia2026.domain.Status;
import com.curso.academia2026.repository.ModalidadeRepository;
import com.curso.academia2026.repository.PlanoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class ModalidadeService {

    private final ModalidadeRepository repository;
    private final PlanoRepository planoRepository;

    public ModalidadeService(
            ModalidadeRepository repository,
            PlanoRepository planoRepository) {
        this.repository = repository;
        this.planoRepository = planoRepository;
    }

    @Transactional
    public Modalidade cadastrar(String nome) {
        String nomeNormalizado = normalizarNome(nome);
        if (repository.existsByNomeIgnoreCase(nomeNormalizado)) {
            throw new RecursoDuplicadoException("Nome da modalidade já cadastrado");
        }
        return repository.save(new Modalidade(nomeNormalizado));
    }

    @Transactional
    public Modalidade alterar(Long id, String nome) {
        String nomeNormalizado = normalizarNome(nome);
        if (repository.existsByNomeIgnoreCaseAndIdNot(nomeNormalizado, id)) {
            throw new RecursoDuplicadoException("Nome da modalidade já cadastrado");
        }

        Modalidade modalidade = buscarEntidade(id);
        modalidade.alterarNome(nomeNormalizado);
        return modalidade;
    }

    @Transactional
    public Modalidade alterarStatus(Long id, Status status) {
        if (status == null) {
            throw new IllegalArgumentException("Status é obrigatório");
        }
        Modalidade modalidade = buscarEntidade(id);
        if (status == Status.ATIVO) {
            modalidade.ativar();
        } else {
            modalidade.inativar();
        }
        return modalidade;
    }

    @Transactional
    public void excluir(Long id) {
        Modalidade modalidade = buscarEntidade(id);
        if (planoRepository.existsByModalidadeId(id)) {
            throw new RecursoEmUsoException(
                    "Modalidade não pode ser excluída porque possui planos");
        }
        repository.delete(modalidade);
        repository.flush();
    }

    @Transactional(readOnly = true)
    public Modalidade buscarPorId(Long id) {
        return buscarEntidade(id);
    }

    @Transactional(readOnly = true)
    public List<Modalidade> listar() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Page<Modalidade> pesquisar(
            String nome,
            Status status,
            Pageable pageable) {
        validarOrdenacao(pageable, Set.of("id", "nome", "status"));
        Specification<Modalidade> filtros = (root, query, cb) -> cb.conjunction();

        if (nome != null && !nome.isBlank()) {
            String trecho = "%" + nome.trim().toLowerCase(Locale.ROOT) + "%";
            filtros = filtros.and((root, query, cb) ->
                    cb.like(cb.lower(root.get("nome")), trecho));
        }
        if (status != null) {
            filtros = filtros.and((root, query, cb) ->
                    cb.equal(root.get("status"), status));
        }

        return repository.findAll(filtros, pageable);
    }

    private Modalidade buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Modalidade não encontrado"));
    }

    private String normalizarNome(String nome) {
        return nome == null ? null : nome.trim();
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
