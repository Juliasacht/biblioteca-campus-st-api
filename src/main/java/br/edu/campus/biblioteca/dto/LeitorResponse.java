package br.edu.campus.biblioteca.dto;

import br.edu.campus.biblioteca.model.TipoLeitor;
import java.time.Instant;

public record LeitorResponse(
        Long id, String nome, String email, TipoLeitor tipo, EnderecoResponse endereco, Instant criadoEm) {
}
