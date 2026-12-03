package com.curso.academia2026.application;

import com.curso.academia2026.domain.Aluno;
import com.curso.academia2026.domain.Instrutor;
import com.curso.academia2026.domain.FuncaoInstrutor;
import com.curso.academia2026.domain.ItemMatricula;
import com.curso.academia2026.domain.Plano;
import com.curso.academia2026.domain.Status;
import com.curso.academia2026.domain.StatusMatricula;
import com.curso.academia2026.domain.Matricula;
import com.curso.academia2026.repository.AlunoRepository;
import com.curso.academia2026.repository.InstrutorRepository;
import com.curso.academia2026.repository.PlanoRepository;
import com.curso.academia2026.repository.MatriculaRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

@Service
public class MatriculaService {
    private final MatriculaRepository repository;
    private final AlunoRepository alunoRepository;
    private final InstrutorRepository instrutorRepository;
    private final PlanoRepository planoRepository;
    private final EntityManager entityManager;

    public MatriculaService(MatriculaRepository repository, AlunoRepository alunoRepository,
                        InstrutorRepository instrutorRepository, PlanoRepository planoRepository,
                        EntityManager entityManager) {
        this.repository = repository;
        this.alunoRepository = alunoRepository;
        this.instrutorRepository = instrutorRepository;
        this.planoRepository = planoRepository;
        this.entityManager = entityManager;
    }

    @Transactional
    public Matricula cadastrar(Long alunoId, Long instrutorId) {
        Aluno aluno = buscarAluno(alunoId);
        Instrutor instrutor = buscarVendedor(instrutorId);
        validarParticipantes(aluno, instrutor);
        return repository.save(new Matricula(aluno, instrutor, LocalDateTime.now()));
    }

    @Transactional(readOnly = true)
    public Matricula buscarPorId(Long id) { return buscarEntidade(id); }

    @Transactional
    public Matricula adicionarItem(Long matriculaId, Long planoId, BigDecimal quantidade) {
        Matricula matricula = buscarEntidade(matriculaId);
        Plano plano = planoRepository.buscarPorIdComRelacionamentos(planoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Plano não encontrado"));
        if (plano.getStatus() != Status.ATIVO) throw new IllegalArgumentException("Plano deve estar ativo");
        matricula.adicionarItem(plano, quantidade);
        return matricula;
    }

    @Transactional
    public Matricula removerItem(Long matriculaId, Long itemId) {
        Matricula matricula = buscarEntidade(matriculaId);
        matricula.removerItem(itemId);
        return matricula;
    }

    @Transactional
    public Matricula finalizar(Long id) {
        Matricula matricula = buscarEntidade(id);
        validarParticipantes(matricula.getAluno(), matricula.getVendedor());

        List<ItemMatricula> itensOrdenados = matricula.getItens().stream()
                .sorted(Comparator.comparing(item -> item.getPlano().getId()))
                .toList();

        for (ItemMatricula item : itensOrdenados) {
            Plano plano = item.getPlano();
            entityManager.refresh(plano, LockModeType.PESSIMISTIC_WRITE);

            if (plano.getStatus() != Status.ATIVO)
                throw new IllegalArgumentException("Todos os planos da matricula devem estar ativos");
            plano.reduzirDuracao(item.getQuantidade());
        }
        matricula.finalizar();
        return matricula;
    }

    @Transactional
    public Matricula cancelar(Long id) {
        Matricula matricula = buscarEntidade(id);
        matricula.cancelar();
        return matricula;
    }

    @Transactional(readOnly = true)
    public Page<Matricula> pesquisar(StatusMatricula status, Long alunoId, Long instrutorId,
                                  LocalDate dataInicial, LocalDate dataFinal, Pageable pageable) {
        validarOrdenacao(pageable, Set.of("id", "dataMatricula", "status"));
        if (dataInicial != null && dataFinal != null && dataInicial.isAfter(dataFinal))
            throw new IllegalArgumentException("Data inicial não pode ser posterior à data final");
        Specification<Matricula> filtros = (root, query, cb) -> cb.conjunction();
        if (status != null) filtros = filtros.and((root, query, cb) -> cb.equal(root.get("status"), status));
        if (alunoId != null) filtros = filtros.and((root, query, cb) -> cb.equal(root.get("aluno").get("id"), alunoId));
        if (instrutorId != null) filtros = filtros.and((root, query, cb) -> cb.equal(root.get("instrutor").get("id"), instrutorId));
        if (dataInicial != null) filtros = filtros.and((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("dataMatricula"), dataInicial.atStartOfDay()));
        if (dataFinal != null) filtros = filtros.and((root, query, cb) -> cb.lessThan(root.get("dataMatricula"), dataFinal.plusDays(1).atStartOfDay()));
        return repository.findAll(filtros, pageable);
    }

    private void validarParticipantes(Aluno aluno, Instrutor instrutor) {
        if (aluno.getPessoa().getStatus() != Status.ATIVO) throw new IllegalArgumentException("Aluno deve estar ativo");
        if (instrutor.getPessoa().getStatus() != Status.ATIVO) throw new IllegalArgumentException("Vendedor deve estar ativo");
        if (instrutor.getFuncao() != FuncaoInstrutor.VENDEDOR && instrutor.getFuncao() != FuncaoInstrutor.GERENTE)
            throw new IllegalArgumentException("Instrutor não possui função habilitada para vender");
    }

    private Aluno buscarAluno(Long id) {
        return alunoRepository.findOneById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aluno não encontrado"));
    }

    private Instrutor buscarVendedor(Long id) {
        return instrutorRepository.findOneById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Instrutor não encontrado"));
    }

    private Matricula buscarEntidade(Long id) {
        return repository.findOneById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Matricula não encontrada"));
    }

    private void validarOrdenacao(Pageable pageable, Set<String> permitidos) {
        pageable.getSort().forEach(o -> {
            if (!permitidos.contains(o.getProperty())) throw new IllegalArgumentException("Campo de ordenação inválido: " + o.getProperty());
        });
    }
}
