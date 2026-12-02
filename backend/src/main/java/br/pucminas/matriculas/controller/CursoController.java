package br.pucminas.matriculas.controller;

import static br.pucminas.matriculas.service.Erros.erro;

import br.pucminas.matriculas.model.Curso;
import br.pucminas.matriculas.repository.CursoRepository;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cursos")
public class CursoController {
    private final CursoRepository repo;

    public CursoController(CursoRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public List<Curso> listar() {
        return repo.findAll();
    }

    @PostMapping
    @PreAuthorize("hasRole('SECRETARIA')")
    @ResponseStatus(HttpStatus.CREATED)
    public Curso criar(@Valid @RequestBody Curso c) {
        return repo.save(new Curso(null, c.nome(), c.creditos()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SECRETARIA')")
    public Curso atualizar(@PathVariable String id, @Valid @RequestBody Curso c) {
        if (!repo.existsById(id)) throw erro(HttpStatus.NOT_FOUND, "Curso não encontrado");
        return repo.save(new Curso(id, c.nome(), c.creditos()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SECRETARIA')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable String id) {
        repo.deleteById(id);
    }
}
