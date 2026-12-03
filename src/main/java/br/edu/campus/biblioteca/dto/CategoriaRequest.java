package br.edu.campus.biblioteca.dto;

import jakarta.validation.constraints.*;

public record CategoriaRequest(
        @NotBlank @Size(max = 60) String nome,
        @Size(max = 255) String descricao) {
}
