package br.edu.campus.biblioteca.dto;

import java.time.Instant;
import java.util.List;

public record LivroResponse(
        Long id, String titulo, String isbn, int anoPublicacao,
        String categoria, Long categoriaId, List<String> autores, List<Long> autoresIds,
        int quantidadeTotal, int quantidadeDisponivel, Instant criadoEm) {
}
