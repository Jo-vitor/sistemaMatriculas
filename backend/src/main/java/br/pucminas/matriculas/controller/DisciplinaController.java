package br.pucminas.matriculas.controller;

import static br.pucminas.matriculas.service.Erros.erro;

import br.pucminas.matriculas.dto.DisciplinaView;
import br.pucminas.matriculas.dto.UsuarioView;
import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.repository.DisciplinaRepository;
import br.pucminas.matriculas.service.DisciplinaService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/disciplinas")
public class DisciplinaController {
    private final DisciplinaRepository repo;
    private final DisciplinaService service;

    public DisciplinaController(DisciplinaRepository repo, DisciplinaService service) {
        this.repo = repo;
        this.service = service;
    }

    @GetMapping
    public List<DisciplinaView> listar(@RequestParam(required = false) String semestre) {
        return service.listar(semestre, null);
    }

    /** Disciplinas lecionadas pelo professor autenticado. */
    @GetMapping("/minhas")
    @PreAuthorize("hasRole('PROFESSOR')")
    public List<DisciplinaView> minhas(Authentication auth) {
        return service.listar(null, auth.getName());
    }

    /** Alunos matriculados na disciplina (professor da disciplina ou secretaria). */
    @GetMapping("/{id}/alunos")
    @PreAuthorize("hasAnyRole('PROFESSOR','SECRETARIA')")
    public List<UsuarioView> alunos(@PathVariable String id, Authentication auth) {
        boolean professor = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_PROFESSOR"));
        return service.alunos(id, auth.getName(), professor);
    }

    @PostMapping
    @PreAuthorize("hasRole('SECRETARIA')")
    @ResponseStatus(HttpStatus.CREATED)
    public Disciplina criar(@Valid @RequestBody Disciplina d) {
        return repo.save(new Disciplina(null, d.nome(), d.creditos(), d.cursoId(), d.professorId(), d.semestre(), Disciplina.Status.ABERTA));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SECRETARIA')")
    public Disciplina atualizar(@PathVariable String id, @Valid @RequestBody Disciplina d) {
        Disciplina atual = repo.findById(id).orElseThrow(() -> erro(HttpStatus.NOT_FOUND, "Disciplina não encontrada"));
        return repo.save(new Disciplina(id, d.nome(), d.creditos(), d.cursoId(), d.professorId(), d.semestre(), atual.status()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SECRETARIA')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable String id) {
        repo.deleteById(id);
    }
}
