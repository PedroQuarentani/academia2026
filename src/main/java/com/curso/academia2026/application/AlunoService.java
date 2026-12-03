package com.curso.academia2026.application;

import com.curso.academia2026.domain.Aluno;
import com.curso.academia2026.domain.Pessoa;
import com.curso.academia2026.domain.Status;
import com.curso.academia2026.repository.AlunoRepository;
import com.curso.academia2026.repository.PessoaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Set;

@Service
public class AlunoService {
    private final AlunoRepository repository;
    private final PessoaRepository pessoaRepository;

    public AlunoService(AlunoRepository repository, PessoaRepository pessoaRepository) {
        this.repository = repository;
        this.pessoaRepository = pessoaRepository;
    }

    @Transactional
    public Aluno cadastrar(Long pessoaId, String telefone) {
        Pessoa pessoa = pessoaRepository.findById(pessoaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pessoa não encontrada"));
        if (pessoa.getStatus() != Status.ATIVO) throw new IllegalArgumentException("Pessoa deve estar ativa");
        if (repository.existsByPessoaId(pessoaId)) throw new RecursoDuplicadoException("Pessoa já possui cadastro de aluno");
        return repository.save(new Aluno(pessoa, telefone));
    }

    @Transactional(readOnly = true)
    public Aluno buscarPorId(Long id) { return buscarEntidade(id); }

    @Transactional
    public Aluno alterar(Long id, String telefone) {
        Aluno aluno = buscarEntidade(id);
        aluno.alterarDados(telefone);
        return aluno;
    }

    @Transactional(readOnly = true)
    public Page<Aluno> pesquisar(String nome, String cpf, Status status, Pageable pageable) {
        validarOrdenacao(pageable, Set.of("id", "telefone", "pessoa.nome", "pessoa.cpf", "pessoa.status"));
        Specification<Aluno> filtros = (root, query, cb) -> cb.conjunction();
        if (nome != null && !nome.isBlank()) {
            String trecho = "%" + nome.trim().toLowerCase(Locale.ROOT) + "%";
            filtros = filtros.and((root, query, cb) -> cb.like(cb.lower(root.get("pessoa").get("nome")), trecho));
        }
        if (cpf != null && !cpf.isBlank()) filtros = filtros.and((root, query, cb) -> cb.equal(root.get("pessoa").get("cpf"), cpf.trim()));
        if (status != null) filtros = filtros.and((root, query, cb) -> cb.equal(root.get("pessoa").get("status"), status));
        return repository.findAll(filtros, pageable);
    }

    private Aluno buscarEntidade(Long id) {
        return repository.findOneById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aluno não encontrado"));
    }

    private void validarOrdenacao(Pageable pageable, Set<String> permitidos) {
        pageable.getSort().forEach(o -> {
            if (!permitidos.contains(o.getProperty())) throw new IllegalArgumentException("Campo de ordenação inválido: " + o.getProperty());
        });
    }
}
