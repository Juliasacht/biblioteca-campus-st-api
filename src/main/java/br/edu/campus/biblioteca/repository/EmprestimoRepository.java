package br.edu.campus.biblioteca.repository;

import br.edu.campus.biblioteca.dto.LivroRanking;
import br.edu.campus.biblioteca.model.Emprestimo;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import br.edu.campus.biblioteca.model.StatusEmprestimo;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;

public interface EmprestimoRepository extends JpaRepository<Emprestimo, Long> {
    @Override
    @EntityGraph(attributePaths = {"livro", "leitor"})
    Optional<Emprestimo> findById(Long id);

    boolean existsByLivroId(Long livroId);
    boolean existsByLeitorId(Long leitorId);

    long countByLeitorIdAndStatus(Long leitorId, StatusEmprestimo status);

    boolean existsByLeitorIdAndStatusAndDataPrevistaDevolucaoBefore(
            Long leitorId, StatusEmprestimo status, LocalDate data);
    boolean existsByLeitorIdAndStatus(Long leitorId, StatusEmprestimo status);
    boolean existsByLivroIdAndStatus(Long livroId, StatusEmprestimo status);

    @EntityGraph(attributePaths = {"livro", "leitor"})
    Page<Emprestimo> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"livro", "leitor"})
    Page<Emprestimo> findByLeitorId(Long leitorId, Pageable pageable);

    @EntityGraph(attributePaths = {"livro", "leitor"})
    Page<Emprestimo> findByStatus(StatusEmprestimo status, Pageable pageable);

    @EntityGraph(attributePaths = {"livro", "leitor"})
    Page<Emprestimo> findByLeitorIdAndStatus(Long leitorId, StatusEmprestimo status, Pageable pageable);

    @EntityGraph(attributePaths = {"livro", "leitor"})
    Page<Emprestimo> findByStatusAndDataPrevistaDevolucaoBefore(
            StatusEmprestimo status, LocalDate data, Pageable pageable);

    @Query("""
            select new br.edu.campus.biblioteca.dto.LivroRanking(l.id, l.titulo, count(e))
            from Emprestimo e join e.livro l
            group by l.id, l.titulo
            order by count(e) desc, l.id asc
            """)
    List<LivroRanking> buscarMaisEmprestados(Pageable limite);
}
