package br.edu.campus.biblioteca.controller;

import br.edu.campus.biblioteca.dto.EmprestimoRequest;
import br.edu.campus.biblioteca.dto.EmprestimoResponse;
import br.edu.campus.biblioteca.model.StatusEmprestimo;
import br.edu.campus.biblioteca.service.EmprestimoService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/emprestimos")
public class EmprestimoController {
    private final EmprestimoService service;

    public EmprestimoController(EmprestimoService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<EmprestimoResponse> criar(@Valid @RequestBody EmprestimoRequest entrada) {
        var resposta = service.criar(entrada);
        var location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(resposta.id()).toUri();
        return ResponseEntity.created(location).body(resposta);
    }

    @GetMapping
    public PagedModel<EmprestimoResponse> listar(@RequestParam(required = false) Long leitorId,
            @RequestParam(required = false) StatusEmprestimo status,
            @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return new PagedModel<>(service.listar(leitorId, status, pageable));
    }

    @GetMapping("/{id}")
    public EmprestimoResponse buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @GetMapping("/atrasados")
    public PagedModel<EmprestimoResponse> atrasados(@PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return new PagedModel<>(service.atrasados(pageable));
    }

    @PostMapping("/{id}/devolucao")
    public EmprestimoResponse devolver(@PathVariable Long id) {
        return service.devolver(id);
    }
}
