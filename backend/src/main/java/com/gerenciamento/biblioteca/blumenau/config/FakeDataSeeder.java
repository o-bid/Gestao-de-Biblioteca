package com.gerenciamento.biblioteca.blumenau.config;

import com.gerenciamento.biblioteca.blumenau.model.BibliotecaModel;
import com.gerenciamento.biblioteca.blumenau.model.EmprestimoModel;
import com.gerenciamento.biblioteca.blumenau.model.LeitorModel;
import com.gerenciamento.biblioteca.blumenau.model.MultaModel;
import com.gerenciamento.biblioteca.blumenau.model.StatusEmprestimo;
import com.gerenciamento.biblioteca.blumenau.model.StatusMulta;
import com.gerenciamento.biblioteca.blumenau.repository.BibliotecaRepository;
import com.gerenciamento.biblioteca.blumenau.repository.EmprestimoRepository;
import com.gerenciamento.biblioteca.blumenau.repository.LeitorRepository;
import com.gerenciamento.biblioteca.blumenau.repository.MultaRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Popula o banco com dados de demonstração quando SEED_FAKE_DATA=true.
 * É idempotente: usa um leitor marcador e não repete a carga.
 */
@Component
@Order(2)
public class FakeDataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(FakeDataSeeder.class);
    private static final String MARCADOR_EMAIL = "ana.seed@biblioteca.local";

    private final BibliotecaRepository bibliotecaRepository;
    private final LeitorRepository leitorRepository;
    private final EmprestimoRepository emprestimoRepository;
    private final MultaRepository multaRepository;
    private final boolean enabled;
    private final BigDecimal valorDiaria;

    public FakeDataSeeder(
            BibliotecaRepository bibliotecaRepository,
            LeitorRepository leitorRepository,
            EmprestimoRepository emprestimoRepository,
            MultaRepository multaRepository,
            @Value("${app.seed.enabled:false}") boolean enabled,
            @Value("${app.multa.valor-diaria:2.00}") BigDecimal valorDiaria) {
        this.bibliotecaRepository = bibliotecaRepository;
        this.leitorRepository = leitorRepository;
        this.emprestimoRepository = emprestimoRepository;
        this.multaRepository = multaRepository;
        this.enabled = enabled;
        this.valorDiaria = valorDiaria;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!enabled) {
            return;
        }
        if (leitorRepository.existsByEmail(MARCADOR_EMAIL)) {
            log.info("Dados de demonstração já existem; carga ignorada.");
            return;
        }

        LocalDate hoje = LocalDate.now();

        BibliotecaModel domCasmurro = livro(
                "Dom Casmurro", "Machado de Assis", "9780000000001", "Companhia das Letras", 1899,
                "Literatura", 3);
        BibliotecaModel capitaes = livro(
                "Capitães da Areia", "Jorge Amado", "9780000000002", "Companhia das Letras", 1937,
                "Literatura", 2);
        BibliotecaModel hobbit = livro(
                "O Hobbit", "J. R. R. Tolkien", "9780000000003", "HarperCollins", 1937, "Fantasia", 2);
        BibliotecaModel sapiens = livro(
                "Sapiens", "Yuval Noah Harari", "9780000000004", "L&PM", 2011, "História", 2);
        BibliotecaModel cleanCode = livro(
                "Clean Code", "Robert C. Martin", "9780000000005", "Prentice Hall", 2008,
                "Tecnologia", 3);
        BibliotecaModel algoritmos = livro(
                "Entendendo Algoritmos", "Aditya Bhargava", "9780000000006", "Novatec", 2016,
                "Tecnologia", 2);
        BibliotecaModel menina = livro(
                "A Menina que Roubava Livros", "Markus Zusak", "9780000000007", "Intrínseca", 2005,
                "Literatura", 2);
        BibliotecaModel milNovecentos = livro(
                "1984", "George Orwell", "9780000000008", "Companhia das Letras", 1949, "Ficção", 2);
        BibliotecaModel principe = livro(
                "O Pequeno Príncipe", "Antoine de Saint-Exupéry", "9780000000009", "Agir", 1943,
                "Infantil", 3);
        BibliotecaModel hawking = livro(
                "Breves Respostas para Grandes Questões", "Stephen Hawking", "9780000000010",
                "Intrínseca", 2018, "Ciência", 1);

        LeitorModel ana = leitor("Ana Beatriz Souza", MARCADOR_EMAIL, "(47) 99111-1001", "SEED0001",
                true);
        LeitorModel bruno = leitor("Bruno Carvalho", "bruno.seed@biblioteca.local",
                "(47) 99111-1002", "SEED0002", true);
        LeitorModel carla = leitor("Carla Mendes", "carla.seed@biblioteca.local",
                "(47) 99111-1003", "SEED0003", true);
        LeitorModel diego = leitor("Diego Ferreira", "diego.seed@biblioteca.local",
                "(47) 99111-1004", "SEED0004", true);
        LeitorModel elisa = leitor("Elisa Rocha", "elisa.seed@biblioteca.local",
                "(47) 99111-1005", "SEED0005", true);
        leitor("Felipe Almeida", "felipe.seed@biblioteca.local", "(47) 99111-1006", "SEED0006",
                false);

        // Empréstimos ativos: dois deles em atraso.
        emprestimo(domCasmurro, ana, hoje.minusDays(5), hoje.plusDays(2), null,
                StatusEmprestimo.ATIVO);
        emprestimo(cleanCode, bruno, hoje.minusDays(20), hoje.minusDays(6), null,
                StatusEmprestimo.ATIVO);
        emprestimo(capitaes, carla, hoje.minusDays(3), hoje.plusDays(4), null,
                StatusEmprestimo.ATIVO);
        emprestimo(hobbit, diego, hoje.minusDays(15), hoje.minusDays(2), null,
                StatusEmprestimo.ATIVO);
        emprestimo(algoritmos, elisa, hoje.minusDays(1), hoje.plusDays(6), null,
                StatusEmprestimo.ATIVO);

        // Devoluções: duas com atraso e multa pendente, uma com multa paga.
        emprestimo(sapiens, ana, hoje.minusDays(40), hoje.minusDays(30), hoje.minusDays(31),
                StatusEmprestimo.DEVOLVIDO);
        EmprestimoModel atrasado1 = emprestimo(
                menina, bruno, hoje.minusDays(60), hoje.minusDays(30), hoje.minusDays(22),
                StatusEmprestimo.DEVOLVIDO);
        EmprestimoModel atrasado2 = emprestimo(
                milNovecentos, carla, hoje.minusDays(45), hoje.minusDays(20), hoje.minusDays(17),
                StatusEmprestimo.DEVOLVIDO);
        EmprestimoModel atrasadoPago = emprestimo(
                principe, diego, hoje.minusDays(50), hoje.minusDays(25), hoje.minusDays(20),
                StatusEmprestimo.DEVOLVIDO);
        emprestimo(hawking, elisa, hoje.minusDays(35), hoje.minusDays(25), hoje.minusDays(26),
                StatusEmprestimo.DEVOLVIDO);

        multa(atrasado1, StatusMulta.PENDENTE);
        multa(atrasado2, StatusMulta.PENDENTE);
        multa(atrasadoPago, StatusMulta.PAGA);

        log.info(
                "Dados de demonstração criados: 10 livros, 6 leitores, 10 empréstimos e 3 multas.");
    }

    private BibliotecaModel livro(
            String titulo,
            String autor,
            String isbn,
            String editora,
            int ano,
            String categoria,
            int total) {
        return bibliotecaRepository.findByIsbn(isbn).orElseGet(() -> {
            BibliotecaModel livro = new BibliotecaModel();
            livro.setTitulo(titulo);
            livro.setAutor(autor);
            livro.setIsbn(isbn);
            livro.setEditora(editora);
            livro.setAnoPublicacao(ano);
            livro.setCategoria(categoria);
            livro.setQuantidadeTotal(total);
            livro.setQuantidadeDisponivel(total);
            return bibliotecaRepository.save(livro);
        });
    }

    private LeitorModel leitor(
            String nome, String email, String telefone, String documento, boolean ativo) {
        return leitorRepository.findByEmail(email).orElseGet(() -> {
            LeitorModel leitor = new LeitorModel();
            leitor.setNome(nome);
            leitor.setEmail(email);
            leitor.setTelefone(telefone);
            leitor.setDocumento(documento);
            leitor.setAtivo(ativo);
            return leitorRepository.save(leitor);
        });
    }

    private EmprestimoModel emprestimo(
            BibliotecaModel livro,
            LeitorModel leitor,
            LocalDate dataEmprestimo,
            LocalDate dataPrevista,
            LocalDate dataDevolucao,
            StatusEmprestimo status) {
        EmprestimoModel emprestimo = new EmprestimoModel();
        emprestimo.setLivro(livro);
        emprestimo.setLeitor(leitor);
        emprestimo.setDataEmprestimo(dataEmprestimo);
        emprestimo.setDataPrevistaDevolucao(dataPrevista);
        emprestimo.setDataDevolucao(dataDevolucao);
        emprestimo.setStatus(status);

        if (status == StatusEmprestimo.ATIVO) {
            livro.setQuantidadeDisponivel(Math.max(0, livro.getQuantidadeDisponivel() - 1));
            bibliotecaRepository.save(livro);
        }
        return emprestimoRepository.save(emprestimo);
    }

    private void multa(EmprestimoModel emprestimo, StatusMulta status) {
        long dias = Math.max(
                1L,
                ChronoUnit.DAYS.between(
                        emprestimo.getDataPrevistaDevolucao(),
                        emprestimo.getDataDevolucao()));

        MultaModel multa = new MultaModel();
        multa.setEmprestimo(emprestimo);
        multa.setLeitor(emprestimo.getLeitor());
        multa.setDiasAtraso((int) dias);
        multa.setValor(valorDiaria.multiply(BigDecimal.valueOf(dias)));
        multa.setStatus(status);
        if (status == StatusMulta.PAGA) {
            multa.setDataPagamento(emprestimo.getDataDevolucao().plusDays(1));
        }
        multaRepository.save(multa);
    }
}
