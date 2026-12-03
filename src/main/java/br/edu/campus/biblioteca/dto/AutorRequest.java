package br.edu.campus.biblioteca.dto;

import jakarta.validation.constraints.*;

public record AutorRequest(
        @NotBlank @Size(max = 100) String nome,
        @Size(max = 100) String nacionalidade) {
}
