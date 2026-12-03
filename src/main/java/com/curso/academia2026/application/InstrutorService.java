package com.curso.academia2026.application;

import com.curso.academia2026.domain.Instrutor;
import com.curso.academia2026.domain.FuncaoInstrutor;
import com.curso.academia2026.domain.Pessoa;
import com.curso.academia2026.domain.Status;
import com.curso.academia2026.repository.InstrutorRepository;
import com.curso.academia2026.repository.PessoaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Locale;
import java.util.Set;

@Service
public class InstrutorService {
    private final InstrutorRepository repository;
    private final PessoaRepository pessoaRepository;

    public InstrutorService(InstrutorRepository repository, PessoaRepository pessoaRepository) {
        this.repository = repository;
        this.pessoaRepository = pessoaRepository;
    }

    @Transactional
    public Instrutor cadastrar(Long pessoaId, String matricula, FuncaoInstrutor funcao, LocalDate dataAdmissao) {
        Pessoa pessoa = pessoaRepository.findById(pessoaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pessoa não encontrada"));
        if (pessoa.getStatus() != Status.ATIVO) throw new IllegalArgumentException("Pessoa deve estar ativa");
        if (repository.existsByPessoaId(pessoaId)) throw new RecursoDuplicadoException("Pessoa já possui cadastro de instrutor");
        if (repository.existsByMatricula(matricula)) throw new RecursoDuplicadoException("Matrícula já cadastrada");
        return repository.save(new Instrutor(pessoa, matricula, funcao, dataAdmissao));
    }

    @Transactional(readOnly = true)
    public Instrutor buscarPorId(Long id) { return buscarEntidade(id); }

    @Transactional
    public Instrutor alterar(Long id, String matricula, FuncaoInstrutor funcao) {
        Instrutor instrutor = buscarEntidade(id);
        if (repository.existsByMatriculaAndIdNot(matricula, id)) throw new RecursoDuplicadoException("Matrícula já cadastrada");
        instrutor.alterarDados(matricula, funcao);
        return instrutor;
    }

    @Transactional(readOnly = true)
    public Page<Instrutor> pesquisar(String nome, FuncaoInstrutor funcao, Status status, Pageable pageable) {
        validarOrdenacao(pageable, Set.of("id", "matricula", "funcao", "dataAdmissao", "pessoa.nome", "pessoa.status"));
        Specification<Instrutor> filtros = (root, query, cb) -> cb.conjunction();
        if (nome != null && !nome.isBlank()) {
            String trecho = "%" + nome.trim().toLowerCase(Locale.ROOT) + "%";
            filtros = filtros.and((root, query, cb) -> cb.like(cb.lower(root.get("pessoa").get("nome")), trecho));
        }
        if (funcao != null) filtros = filtros.and((root, query, cb) -> cb.equal(root.get("funcao"), funcao));
        if (status != null) filtros = filtros.and((root, query, cb) -> cb.equal(root.get("pessoa").get("status"), status));
        return repository.findAll(filtros, pageable);
    }

    private Instrutor buscarEntidade(Long id) {
        return repository.findOneById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Instrutor não encontrado"));
    }

    private void validarOrdenacao(Pageable pageable, Set<String> permitidos) {
        pageable.getSort().forEach(o -> {
            if (!permitidos.contains(o.getProperty())) throw new IllegalArgumentException("Campo de ordenação inválido: " + o.getProperty());
        });
    }
}
