package br.edu.campus.biblioteca.service;

import br.edu.campus.biblioteca.dto.*;
import br.edu.campus.biblioteca.exception.*;
import br.edu.campus.biblioteca.model.*;
import br.edu.campus.biblioteca.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CategoriaService {
    private final CategoriaRepository categorias;
    private final LivroRepository livros;

    public CategoriaService(CategoriaRepository categorias, LivroRepository livros) {
        this.categorias = categorias;
        this.livros = livros;
    }

    @Transactional
    public CategoriaResponse criar(CategoriaRequest entrada) {
        String nome = entrada.nome().strip();
        if (categorias.existsByNomeIgnoreCase(nome)) {
            throw new RegraNegocioException("Já existe uma categoria com esse nome.");
        }
        Categoria categoria = new Categoria();
        categoria.setNome(nome);
        categoria.setDescricao(entrada.descricao());
        return resposta(categorias.save(categoria));
    }

    public Page<CategoriaResponse> listar(Pageable pageable) {
        return categorias.findAll(pageable).map(this::resposta);
    }

    @Transactional
    public void remover(Long id) {
        Categoria categoria = categorias.findById(id).orElseThrow(() ->
                new RecursoNaoEncontradoException("Categoria " + id + " não encontrada."));
        if (livros.existsByCategoriaId(id)) {
            throw new RegraNegocioException("Categoria com livros não pode ser removida.");
        }
        categorias.delete(categoria);
    }

    private CategoriaResponse resposta(Categoria categoria) {
        return new CategoriaResponse(categoria.getId(), categoria.getNome(), categoria.getDescricao());
    }
}
