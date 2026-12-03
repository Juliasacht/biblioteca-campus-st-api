package br.edu.campus.biblioteca.repository;

import br.edu.campus.biblioteca.model.Leitor;
import org.springframework.data.jpa.repository.JpaRepository;
import br.edu.campus.biblioteca.model.TipoLeitor;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LeitorRepository extends JpaRepository<Leitor, Long> {
    Optional<Leitor> findByIdAndRemovidoFalse(Long id);
    Page<Leitor> findByRemovidoFalse(Pageable pageable);

    boolean existsByEmail(String email);
    boolean existsByEmailAndIdNot(String email, Long id);

    Page<Leitor> findByNomeContainingIgnoreCaseAndRemovidoFalse(String nome, Pageable pageable);
    Page<Leitor> findByTipoAndRemovidoFalse(TipoLeitor tipo, Pageable pageable);
    Page<Leitor> findByNomeContainingIgnoreCaseAndTipoAndRemovidoFalse(String nome, TipoLeitor tipo, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select l from Leitor l where l.id = :id and l.removido = false")
    Optional<Leitor> buscarParaAlteracao(@Param("id") Long id);
}
