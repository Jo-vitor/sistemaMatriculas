package br.pucminas.matriculas.controller;

import br.pucminas.matriculas.model.PeriodoMatricula;
import br.pucminas.matriculas.repository.PeriodoRepository;
import br.pucminas.matriculas.service.PeriodoService;
import jakarta.validation.Valid;
import java.util.Comparator;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/periodos")
public class PeriodoController {
    private final PeriodoRepository repo;
    private final PeriodoService service;

    public PeriodoController(PeriodoRepository repo, PeriodoService service) {
        this.repo = repo;
        this.service = service;
    }

    @GetMapping
    public List<PeriodoMatricula> listar() {
        return repo.findAll().stream().sorted(Comparator.comparing(PeriodoMatricula::dataInicio)).toList();
    }

    @PostMapping
    @PreAuthorize("hasRole('SECRETARIA')")
    @ResponseStatus(HttpStatus.CREATED)
    public PeriodoMatricula criar(@Valid @RequestBody PeriodoMatricula p) {
        return service.criar(p);
    }

    @PostMapping("/{id}/encerrar")
    @PreAuthorize("hasRole('SECRETARIA')")
    public PeriodoMatricula encerrar(@PathVariable String id) {
        return service.encerrar(id);
    }
}
