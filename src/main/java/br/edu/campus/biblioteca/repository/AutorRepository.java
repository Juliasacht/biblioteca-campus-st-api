package br.edu.campus.biblioteca.repository;

import br.edu.campus.biblioteca.model.Autor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AutorRepository extends JpaRepository<Autor, Long> {
    Page<Autor> findByNomeContainingIgnoreCase(String nome, Pageable pageable);
}
