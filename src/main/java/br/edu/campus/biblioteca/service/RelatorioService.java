package br.edu.campus.biblioteca.service;

import br.edu.campus.biblioteca.dto.LivroRanking;
import br.edu.campus.biblioteca.repository.EmprestimoRepository;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class RelatorioService {
    private final EmprestimoRepository emprestimos;

    public RelatorioService(EmprestimoRepository emprestimos) {
        this.emprestimos = emprestimos;
    }

    public List<LivroRanking> livrosMaisEmprestados(int limite) {
        return emprestimos.buscarMaisEmprestados(PageRequest.of(0, limite));
    }
}
