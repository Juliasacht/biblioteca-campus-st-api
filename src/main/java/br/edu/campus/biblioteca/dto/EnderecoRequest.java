package br.edu.campus.biblioteca.dto;

import jakarta.validation.constraints.*;

public record EnderecoRequest(
        @NotBlank @Size(max = 160) String logradouro,
        @NotBlank @Size(max = 100) String cidade,
        @NotBlank @Pattern(regexp = "[A-Za-z]{2}") String uf,
        @NotBlank @Pattern(regexp = "[0-9]{5}-?[0-9]{3}") String cep) {
}
