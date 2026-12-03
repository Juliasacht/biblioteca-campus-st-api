package br.edu.campus.biblioteca.service;

import br.edu.campus.biblioteca.dto.*;
import br.edu.campus.biblioteca.exception.*;
import br.edu.campus.biblioteca.model.*;
import br.edu.campus.biblioteca.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import org.springframework.data.jpa.domain.Specification;

@Service
@Transactional(readOnly = true)
public class LivroService {
    private final LivroRepository livros;
    private final CategoriaRepository categorias;
    private final AutorRepository autores;
    private final EmprestimoRepository emprestimos;

    public LivroService(LivroRepository livros, CategoriaRepository categorias,
            AutorRepository autores, EmprestimoRepository emprestimos) {
        this.livros = livros;
        this.categorias = categorias;
        this.autores = autores;
        this.emprestimos = emprestimos;
    }

    @Transactional
    public LivroResponse criar(LivroRequest entrada) {
        if (livros.existsByIsbn(entrada.isbn())) {
            throw new RegraNegocioException("Já existe um livro com esse ISBN.");
        }
        Livro livro = new Livro();
        preencher(livro, entrada, 0);
        return resposta(livros.save(livro));
    }

    public Page<LivroResponse> listar(String titulo, String autor, Long categoriaId,
            Boolean disponivel, Pageable pageable) {
        List<Specification<Livro>> filtros = new ArrayList<>();
        filtros.add((livro, consulta, cb) -> cb.isFalse(livro.get("removido")));
        if (titulo != null && !titulo.isBlank()) {
            filtros.add(LivroSpecifications.tituloContem(titulo.strip()));
        }
        if (autor != null && !autor.isBlank()) {
            filtros.add(LivroSpecifications.autorContem(autor.strip()));
        }
        if (categoriaId != null) {
            filtros.add(LivroSpecifications.categoriaIgual(categoriaId));
        }
        if (disponivel != null) {
            filtros.add(LivroSpecifications.disponibilidade(disponivel));
        }
        return livros.findAll(Specification.allOf(filtros), pageable).map(this::resposta);
    }

    public LivroResponse buscar(Long id) {
        return resposta(encontrar(id));
    }

    @Transactional
    public LivroResponse atualizar(Long id, LivroRequest entrada) {
        Livro livro = encontrar(id);
        if (livros.existsByIsbnAndIdNot(entrada.isbn(), id)) {
            throw new RegraNegocioException("Já existe um livro com esse ISBN.");
        }
        int emprestados = livro.getQuantidadeTotal() - livro.getQuantidadeDisponivel();
        if (entrada.quantidadeTotal() < emprestados) {
            throw new RegraNegocioException("A quantidade total não pode ser menor que os empréstimos ativos.");
        }
        preencher(livro, entrada, emprestados);
        return resposta(livro);
    }

    @Transactional
    public void remover(Long id) {
        Livro livro = encontrar(id);
        if (emprestimos.existsByLivroIdAndStatus(id, StatusEmprestimo.ATIVO)) {
            throw new RegraNegocioException("Livro com empréstimo ativo não pode ser removido.");
        }
        if (emprestimos.existsByLivroId(id)) {
            livro.setRemovido(true);
        } else {
            livros.delete(livro);
        }
    }

    private Livro encontrar(Long id) {
        return livros.findByIdAndRemovidoFalse(id).orElseThrow(() ->
                new RecursoNaoEncontradoException("Livro " + id + " não encontrado."));
    }

    private void preencher(Livro livro, LivroRequest entrada, int emprestados) {
        Categoria categoria = categorias.findById(entrada.categoriaId()).orElseThrow(() ->
                new RecursoNaoEncontradoException("Categoria " + entrada.categoriaId() + " não encontrada."));
        var ids = new LinkedHashSet<>(entrada.autoresIds());
        List<Autor> vinculados = autores.findAllById(ids);
        if (vinculados.size() != ids.size()) {
            throw new RecursoNaoEncontradoException("Um ou mais autores não foram encontrados.");
        }
        livro.setTitulo(entrada.titulo().strip());
        livro.setIsbn(entrada.isbn());
        livro.setAnoPublicacao(entrada.anoPublicacao());
        livro.setQuantidadeTotal(entrada.quantidadeTotal());
        livro.setQuantidadeDisponivel(entrada.quantidadeTotal() - emprestados);
        livro.setCategoria(categoria);
        livro.getAutores().clear();
        livro.getAutores().addAll(vinculados);
    }

    private LivroResponse resposta(Livro livro) {
        var autoresOrdenados = livro.getAutores().stream()
                .sorted(Comparator.comparing(Autor::getNome).thenComparing(Autor::getId))
                .toList();
        return new LivroResponse(livro.getId(), livro.getTitulo(), livro.getIsbn(), livro.getAnoPublicacao(),
                livro.getCategoria().getNome(), livro.getCategoria().getId(),
                autoresOrdenados.stream().map(Autor::getNome).toList(),
                autoresOrdenados.stream().map(Autor::getId).toList(),
                livro.getQuantidadeTotal(), livro.getQuantidadeDisponivel(), livro.getCriadoEm());
    }
}
