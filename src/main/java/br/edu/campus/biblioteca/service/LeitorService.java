package br.edu.campus.biblioteca.service;

import br.edu.campus.biblioteca.dto.*;
import br.edu.campus.biblioteca.exception.*;
import br.edu.campus.biblioteca.model.*;
import br.edu.campus.biblioteca.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import br.edu.campus.biblioteca.service.politica.PoliticaEmprestimo;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class LeitorService {
    private final LeitorRepository leitores;
    private final EmprestimoRepository emprestimos;
    private final Map<TipoLeitor, PoliticaEmprestimo> politicas;

    public LeitorService(LeitorRepository leitores, EmprestimoRepository emprestimos,
            List<PoliticaEmprestimo> politicas) {
        this.leitores = leitores;
        this.emprestimos = emprestimos;
        this.politicas = politicas.stream()
                .collect(Collectors.toUnmodifiableMap(PoliticaEmprestimo::tipo, Function.identity()));
    }

    @Transactional
    public LeitorResponse criar(LeitorRequest entrada) {
        String email = normalizarEmail(entrada.email());
        if (leitores.existsByEmail(email)) {
            throw new RegraNegocioException("Já existe um leitor com esse e-mail.");
        }
        Leitor leitor = new Leitor();
        preencher(leitor, entrada, email);
        return resposta(leitores.save(leitor));
    }

    public Page<LeitorResponse> listar(String nome, TipoLeitor tipo, Pageable pageable) {
        if (nome != null && tipo != null) {
            return leitores.findByNomeContainingIgnoreCaseAndTipoAndRemovidoFalse(nome.strip(), tipo, pageable).map(this::resposta);
        }
        if (nome != null) {
            return leitores.findByNomeContainingIgnoreCaseAndRemovidoFalse(nome.strip(), pageable).map(this::resposta);
        }
        if (tipo != null) {
            return leitores.findByTipoAndRemovidoFalse(tipo, pageable).map(this::resposta);
        }
        return leitores.findByRemovidoFalse(pageable).map(this::resposta);
    }

    public LeitorResponse buscar(Long id) {
        return resposta(leitores.findByIdAndRemovidoFalse(id).orElseThrow(() -> leitorAusente(id)));
    }

    @Transactional
    public LeitorResponse atualizar(Long id, LeitorRequest entrada) {
        Leitor leitor = leitores.buscarParaAlteracao(id).orElseThrow(() -> leitorAusente(id));
        String email = normalizarEmail(entrada.email());
        if (leitores.existsByEmailAndIdNot(email, id)) {
            throw new RegraNegocioException("Já existe um leitor com esse e-mail.");
        }
        long ativos = emprestimos.countByLeitorIdAndStatus(id, StatusEmprestimo.ATIVO);
        if (ativos > politicas.get(entrada.tipo()).limiteEmprestimos()) {
            throw new RegraNegocioException("Os empréstimos ativos excedem o limite do tipo informado.");
        }
        preencher(leitor, entrada, email);
        return resposta(leitor);
    }

    @Transactional
    public void remover(Long id) {
        Leitor leitor = leitores.buscarParaAlteracao(id).orElseThrow(() -> leitorAusente(id));
        if (emprestimos.existsByLeitorIdAndStatus(id, StatusEmprestimo.ATIVO)) {
            throw new RegraNegocioException("Leitor com empréstimo ativo não pode ser removido.");
        }
        if (emprestimos.existsByLeitorId(id)) {
            leitor.setRemovido(true);
        } else {
            leitores.delete(leitor);
        }
    }

    private void preencher(Leitor leitor, LeitorRequest entrada, String email) {
        Endereco endereco = new Endereco();
        endereco.setLogradouro(entrada.endereco().logradouro().strip());
        endereco.setCidade(entrada.endereco().cidade().strip());
        endereco.setUf(entrada.endereco().uf().toUpperCase(Locale.ROOT));
        endereco.setCep(entrada.endereco().cep());
        leitor.setNome(entrada.nome().strip());
        leitor.setEmail(email);
        leitor.setTipo(entrada.tipo());
        leitor.setEndereco(endereco);
    }

    private String normalizarEmail(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }

    private RecursoNaoEncontradoException leitorAusente(Long id) {
        return new RecursoNaoEncontradoException("Leitor " + id + " não encontrado.");
    }

    private LeitorResponse resposta(Leitor leitor) {
        Endereco e = leitor.getEndereco();
        return new LeitorResponse(leitor.getId(), leitor.getNome(), leitor.getEmail(), leitor.getTipo(),
                new EnderecoResponse(e.getLogradouro(), e.getCidade(), e.getUf(), e.getCep()), leitor.getCriadoEm());
    }
}
