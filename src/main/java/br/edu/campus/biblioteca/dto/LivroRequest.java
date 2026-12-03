package br.edu.campus.biblioteca.dto;

import jakarta.validation.constraints.*;
import java.util.List;

public record LivroRequest(
        @NotBlank @Size(max = 150) String titulo,
        @NotBlank @Pattern(regexp = "[0-9]{13}") String isbn,
        @NotNull @Min(1450) Integer anoPublicacao,
        @NotNull @Positive Integer quantidadeTotal,
        @NotNull @Positive Long categoriaId,
        @NotEmpty List<@NotNull @Positive Long> autoresIds) {
}
