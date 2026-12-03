package br.edu.campus.biblioteca.repository;

import br.edu.campus.biblioteca.model.Livro;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface LivroRepository extends JpaRepository<Livro, Long>, JpaSpecificationExecutor<Livro> {
    Optional<Livro> findByIdAndRemovidoFalse(Long id);

    boolean existsByIsbn(String isbn);
    boolean existsByIsbnAndIdNot(String isbn, Long id);
    boolean existsByCategoriaId(Long categoriaId);
}
