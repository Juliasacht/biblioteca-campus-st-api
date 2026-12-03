package br.edu.campus.biblioteca.dto;

import br.edu.campus.biblioteca.model.TipoLeitor;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

public record LeitorRequest(
        @NotBlank @Size(max = 100) String nome,
        @NotBlank @Email @Size(max = 254) String email,
        @NotNull TipoLeitor tipo,
        @NotNull @Valid EnderecoRequest endereco) {
}
