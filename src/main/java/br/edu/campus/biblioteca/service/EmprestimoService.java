package br.edu.campus.biblioteca.service;

import br.edu.campus.biblioteca.dto.*;
import br.edu.campus.biblioteca.exception.*;
import br.edu.campus.biblioteca.model.*;
import br.edu.campus.biblioteca.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import br.edu.campus.biblioteca.service.politica.PoliticaEmprestimo;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static br.edu.campus.biblioteca.model.StatusEmprestimo.ATIVO;
import static br.edu.campus.biblioteca.model.StatusEmprestimo.DEVOLVIDO;

@Service
@Transactional(readOnly = true)
public class EmprestimoService {
    private final EmprestimoRepository emprestimos;
    private final LivroRepository livros;
    private final LeitorRepository leitores;
    private final Clock clock;
    private final Map<TipoLeitor, PoliticaEmprestimo> politicas;

    public EmprestimoService(EmprestimoRepository emprestimos, LivroRepository livros,
            LeitorRepository leitores, Clock clock, List<PoliticaEmprestimo> politicas) {
        this.emprestimos = emprestimos;
        this.livros = livros;
        this.leitores = leitores;
        this.clock = clock;
        this.politicas = politicas.stream()
                .collect(Collectors.toUnmodifiableMap(PoliticaEmprestimo::tipo, Function.identity()));
        if (this.politicas.size() != TipoLeitor.values().length) {
            throw new IllegalArgumentException("É necessária uma política para cada tipo de leitor.");
        }
    }

    @Transactional
    public EmprestimoResponse criar(EmprestimoRequest entrada) {
        Livro livro = livros.findByIdAndRemovidoFalse(entrada.livroId()).orElseThrow(() ->
                new RecursoNaoEncontradoException("Livro " + entrada.livroId() + " não encontrado."));
        Leitor leitor = leitores.buscarParaAlteracao(entrada.leitorId()).orElseThrow(() ->
                new RecursoNaoEncontradoException("Leitor " + entrada.leitorId() + " não encontrado."));
        LocalDate hoje = LocalDate.now(clock);
        PoliticaEmprestimo politica = politicas.get(leitor.getTipo());

        if (livro.getQuantidadeDisponivel() == 0) {
            throw new RegraNegocioException("Livro sem exemplar disponível.");
        }
        if (emprestimos.countByLeitorIdAndStatus(leitor.getId(), ATIVO) >= politica.limiteEmprestimos()) {
            throw new RegraNegocioException("O leitor atingiu o limite de empréstimos ativos.");
        }
        if (emprestimos.existsByLeitorIdAndStatusAndDataPrevistaDevolucaoBefore(leitor.getId(), ATIVO, hoje)) {
            throw new RegraNegocioException("Leitor com empréstimo atrasado não pode fazer novo empréstimo.");
        }

        livro.setQuantidadeDisponivel(livro.getQuantidadeDisponivel() - 1);
        livros.flush();

        Emprestimo novo = new Emprestimo();
        novo.setLivro(livro);
        novo.setLeitor(leitor);
        novo.setTipoLeitorNaContratacao(leitor.getTipo());
        novo.setDataEmprestimo(hoje);
        novo.setDataPrevistaDevolucao(hoje.plusDays(politica.prazoEmDias()));
        novo.setMulta(BigDecimal.ZERO.setScale(2));
        novo.setStatus(ATIVO);
        return resposta(emprestimos.save(novo), hoje);
    }

    public Page<EmprestimoResponse> listar(Long leitorId, StatusEmprestimo status, Pageable pageable) {
        LocalDate hoje = LocalDate.now(clock);
        if (leitorId != null && status != null) {
            return emprestimos.findByLeitorIdAndStatus(leitorId, status, pageable).map(e -> resposta(e, hoje));
        }
        if (leitorId != null) {
            return emprestimos.findByLeitorId(leitorId, pageable).map(e -> resposta(e, hoje));
        }
        if (status != null) {
            return emprestimos.findByStatus(status, pageable).map(e -> resposta(e, hoje));
        }
        return emprestimos.findAll(pageable).map(e -> resposta(e, hoje));
    }

    public EmprestimoResponse buscar(Long id) {
        return resposta(encontrar(id), LocalDate.now(clock));
    }

    @Transactional
    public EmprestimoResponse devolver(Long id) {
        Emprestimo emprestimo = encontrar(id);
        Livro livro = emprestimo.getLivro();
        int disponiveis = livro.getQuantidadeDisponivel();
        if (emprestimo.getStatus() == DEVOLVIDO) {
            throw new RegraNegocioException("Empréstimo já devolvido.");
        }

        LocalDate hoje = LocalDate.now(clock);
        long dias = ChronoUnit.DAYS.between(emprestimo.getDataPrevistaDevolucao(), hoje);
        livro.setQuantidadeDisponivel(disponiveis + 1);
        livros.flush();

        emprestimo.setDataDevolucao(hoje);
        emprestimo.setMulta(politicas.get(emprestimo.getTipoLeitorNaContratacao()).calcularMulta(dias));
        emprestimo.setStatus(DEVOLVIDO);
        return resposta(emprestimo, hoje);
    }

    public Page<EmprestimoResponse> atrasados(Pageable pageable) {
        LocalDate hoje = LocalDate.now(clock);
        return emprestimos.findByStatusAndDataPrevistaDevolucaoBefore(ATIVO, hoje, pageable)
                .map(e -> resposta(e, hoje));
    }

    private Emprestimo encontrar(Long id) {
        return emprestimos.findById(id).orElseThrow(() ->
                new RecursoNaoEncontradoException("Empréstimo " + id + " não encontrado."));
    }

    private EmprestimoResponse resposta(Emprestimo e, LocalDate hoje) {
        return new EmprestimoResponse(e.getId(), e.getLivro().getId(), e.getLivro().getTitulo(),
                e.getLeitor().getId(), e.getLeitor().getNome(), e.getDataEmprestimo(),
                e.getDataPrevistaDevolucao(), e.getDataDevolucao(), e.getMulta(), e.getStatus(),
                e.getStatus() == ATIVO && e.getDataPrevistaDevolucao().isBefore(hoje));
    }
}
