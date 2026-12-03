package br.edu.campus.biblioteca.controller;

import br.edu.campus.biblioteca.dto.LivroRanking;
import br.edu.campus.biblioteca.service.RelatorioService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/relatorios")
public class RelatorioController {
    private final RelatorioService service;

    public RelatorioController(RelatorioService service) {
        this.service = service;
    }

    @GetMapping("/livros-mais-emprestados")
    public List<LivroRanking> livrosMaisEmprestados(
            @RequestParam(defaultValue = "5") @Min(1) @Max(100) int limite) {
        return service.livrosMaisEmprestados(limite);
    }
}
