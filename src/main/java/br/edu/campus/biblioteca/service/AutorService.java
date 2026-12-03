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
public class AutorService {
    private final AutorRepository autores;

    public AutorService(AutorRepository autores) {
        this.autores = autores;
    }

    @Transactional
    public AutorResponse criar(AutorRequest entrada) {
        Autor autor = new Autor();
        autor.setNome(entrada.nome().strip());
        autor.setNacionalidade(entrada.nacionalidade());
        return resposta(autores.save(autor));
    }

    public Page<AutorResponse> listar(String nome, Pageable pageable) {
        Page<Autor> pagina = nome == null ? autores.findAll(pageable)
                : autores.findByNomeContainingIgnoreCase(nome.strip(), pageable);
        return pagina.map(this::resposta);
    }

    private AutorResponse resposta(Autor autor) {
        return new AutorResponse(autor.getId(), autor.getNome(), autor.getNacionalidade());
    }
}
