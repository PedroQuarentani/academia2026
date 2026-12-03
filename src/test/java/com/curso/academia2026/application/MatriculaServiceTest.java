package com.curso.academia2026.application;

import com.curso.academia2026.domain.*;
import com.curso.academia2026.repository.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class MatriculaServiceTest {
    @Autowired MatriculaService matriculaService;
    @Autowired PessoaRepository pessoaRepository;
    @Autowired AlunoRepository alunoRepository;
    @Autowired InstrutorRepository instrutorRepository;
    @Autowired ModalidadeRepository modalidadeRepository;
    @Autowired PlanoRepository planoRepository;
    @Autowired JdbcTemplate jdbcTemplate;

    @AfterEach
    void limparDadosDoCenario() {
        jdbcTemplate.update("DELETE FROM item_matricula");
        jdbcTemplate.update("DELETE FROM matricula");
        jdbcTemplate.update("DELETE FROM aluno");
        jdbcTemplate.update("DELETE FROM instrutor");
        jdbcTemplate.update("DELETE FROM sessao_refresh_token");
        jdbcTemplate.update("DELETE FROM evento_seguranca");
        jdbcTemplate.update("DELETE FROM conta_acesso_perfil");
        jdbcTemplate.update("DELETE FROM conta_acesso");
        jdbcTemplate.update("DELETE FROM pessoa");
        jdbcTemplate.update("DELETE FROM plano WHERE codigo LIKE 'VENDA-%'");
        jdbcTemplate.update("DELETE FROM modalidade WHERE nome LIKE 'Grupo VENDA-%'");
    }

    @Test
    void deveFinalizarMatriculaEBaixarEstoque() {
        Participantes participantes = criarParticipantes();
        Plano plano = criarPlano("VENDA-OK-" + System.nanoTime(), "5.000");
        Matricula matricula = matriculaService.cadastrar(participantes.aluno().getId(), participantes.instrutor().getId());
        matriculaService.adicionarItem(matricula.getId(), plano.getId(), new BigDecimal("2.000"));

        Matricula finalizada = matriculaService.finalizar(matricula.getId());

        assertEquals(StatusMatricula.FINALIZADA, finalizada.getStatus());
        assertEquals(new BigDecimal("3.000"), planoRepository.findById(plano.getId()).orElseThrow().getDuracaoMeses());
    }

    @Test
    void deveDesfazerTodasAsBaixasQuandoUmItemNaoTemEstoque() {
        Participantes participantes = criarParticipantes();
        Plano primeiro = criarPlano("VENDA-ROLLBACK-A-" + System.nanoTime(), "5.000");
        Plano segundo = criarPlano("VENDA-ROLLBACK-B-" + System.nanoTime(), "1.000");
        Matricula matricula = matriculaService.cadastrar(participantes.aluno().getId(), participantes.instrutor().getId());
        matriculaService.adicionarItem(matricula.getId(), primeiro.getId(), new BigDecimal("2.000"));
        matriculaService.adicionarItem(matricula.getId(), segundo.getId(), new BigDecimal("2.000"));

        assertThrows(IllegalArgumentException.class, () -> matriculaService.finalizar(matricula.getId()));

        assertEquals(new BigDecimal("5.000"), planoRepository.findById(primeiro.getId()).orElseThrow().getDuracaoMeses());
        assertEquals(StatusMatricula.ABERTA, matriculaService.buscarPorId(matricula.getId()).getStatus());
    }

    @Test
    void deveImpedirMatriculaAcimaDoSaldoEmFinalizacoesConcorrentes() throws Exception {
        Participantes participantes = criarParticipantes();
        Plano plano = criarPlano("VENDA-CONCORRENTE-" + System.nanoTime(), "5.000");
        Matricula primeira = criarMatriculaComItem(participantes, plano, "4.000");
        Matricula segunda = criarMatriculaComItem(participantes, plano, "4.000");

        CountDownLatch inicioSimultaneo = new CountDownLatch(1);

        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
            Future<ResultadoFinalizacao> primeiroResultado = executor.submit(
                    () -> finalizarAposSinal(primeira.getId(), inicioSimultaneo));
            Future<ResultadoFinalizacao> segundoResultado = executor.submit(
                    () -> finalizarAposSinal(segunda.getId(), inicioSimultaneo));

            inicioSimultaneo.countDown();

            List<ResultadoFinalizacao> resultados = List.of(
                    primeiroResultado.get(10, TimeUnit.SECONDS),
                    segundoResultado.get(10, TimeUnit.SECONDS));

            assertEquals(1, resultados.stream().filter(ResultadoFinalizacao::sucesso).count());
            assertEquals(1, resultados.stream().filter(resultado -> !resultado.sucesso()).count());
            assertTrue(resultados.stream()
                    .filter(resultado -> !resultado.sucesso())
                    .allMatch(resultado -> "Saldo de estoque insuficiente".equals(resultado.mensagem())));
        }

        assertEquals(new BigDecimal("1.000"),
                planoRepository.findById(plano.getId()).orElseThrow().getDuracaoMeses());

        List<StatusMatricula> estados = List.of(
                matriculaService.buscarPorId(primeira.getId()).getStatus(),
                matriculaService.buscarPorId(segunda.getId()).getStatus());
        assertEquals(1, estados.stream().filter(StatusMatricula.FINALIZADA::equals).count());
        assertEquals(1, estados.stream().filter(StatusMatricula.ABERTA::equals).count());
    }

    private Matricula criarMatriculaComItem(
            Participantes participantes,
            Plano plano,
            String quantidade) {
        Matricula matricula = matriculaService.cadastrar(
                participantes.aluno().getId(),
                participantes.instrutor().getId());
        matriculaService.adicionarItem(
                matricula.getId(),
                plano.getId(),
                new BigDecimal(quantidade));
        return matricula;
    }

    private ResultadoFinalizacao finalizarAposSinal(
            Long matriculaId,
            CountDownLatch inicioSimultaneo) throws InterruptedException {
        inicioSimultaneo.await();
        try {
            matriculaService.finalizar(matriculaId);
            return new ResultadoFinalizacao(true, null);
        } catch (IllegalArgumentException exception) {
            return new ResultadoFinalizacao(false, exception.getMessage());
        }
    }

    private Participantes criarParticipantes() {
        long semente = System.nanoTime();
        String sufixo = String.valueOf(semente);
        String cpfAluno = gerarCpf(semente);
        String cpfVendedor = gerarCpf(semente + 7919);
        Pessoa pc = pessoaRepository.save(new Pessoa("Aluno", "aluno" + sufixo + "@example.com", cpfAluno, LocalDate.now()));
        Pessoa pv = pessoaRepository.save(new Pessoa("Vendedor", "instrutor" + sufixo + "@example.com", cpfVendedor, LocalDate.now()));
        Aluno aluno = alunoRepository.save(new Aluno(pc, null));
        Instrutor instrutor = instrutorRepository.save(new Instrutor(pv, "M-" + sufixo,
                FuncaoInstrutor.VENDEDOR, LocalDate.now()));
        return new Participantes(aluno, instrutor);
    }

    private String gerarCpf(long semente) {
        String base = "%09d".formatted(Math.floorMod(semente, 1_000_000_000L));
        if (digitosRepetidos(base)) base = "123456789";
        int primeiro = digitoCpf(base, 10);
        return base + primeiro + digitoCpf(base + primeiro, 11);
    }

    private int digitoCpf(String base, int peso) {
        int soma = 0;
        for (char c : base.toCharArray()) soma += Character.getNumericValue(c) * peso--;
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }

    private boolean digitosRepetidos(String valor) {
        for (int i = 1; i < valor.length(); i++)
            if (valor.charAt(i) != valor.charAt(0)) return false;
        return true;
    }

    private Plano criarPlano(String codigo, String saldo) {
        Modalidade modalidade = modalidadeRepository.save(new Modalidade("Grupo " + codigo));
        Plano plano = new Plano(codigo, "Plano de teste", new BigDecimal(saldo),
                new BigDecimal("10.00"), LocalDate.now());
        modalidade.adicionarPlano(plano);
        return planoRepository.save(plano);
    }

    private record Participantes(Aluno aluno, Instrutor instrutor) { }

    private record ResultadoFinalizacao(boolean sucesso, String mensagem) { }
}
