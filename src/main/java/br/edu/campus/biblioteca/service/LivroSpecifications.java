package br.edu.campus.biblioteca.service;

import br.edu.campus.biblioteca.model.Autor;
import br.edu.campus.biblioteca.model.Livro;
import java.util.Locale;
import org.springframework.data.jpa.domain.Specification;

final class LivroSpecifications {
    private LivroSpecifications() {
    }

    static Specification<Livro> tituloContem(String titulo) {
        return (livro, consulta, cb) -> cb.like(cb.lower(livro.get("titulo")), padrao(titulo), '!');
    }

    static Specification<Livro> autorContem(String nome) {
        return (livro, consulta, cb) -> {
            var subconsulta = consulta.subquery(Integer.class);
            var vinculo = subconsulta.correlate(livro);
            var autor = vinculo.<Livro, Autor>join("autores");
            subconsulta.select(cb.literal(1))
                    .where(cb.like(cb.lower(autor.get("nome")), padrao(nome), '!'));
            return cb.exists(subconsulta);
        };
    }

    static Specification<Livro> categoriaIgual(Long id) {
        return (livro, consulta, cb) -> cb.equal(livro.get("categoria").get("id"), id);
    }

    static Specification<Livro> disponibilidade(boolean disponivel) {
        return (livro, consulta, cb) -> disponivel
                ? cb.gt(livro.get("quantidadeDisponivel"), 0)
                : cb.equal(livro.get("quantidadeDisponivel"), 0);
    }

    private static String padrao(String valor) {
        return "%" + valor.toLowerCase(Locale.ROOT).replace("!", "!!")
                .replace("%", "!%").replace("_", "!_") + "%";
    }
}
