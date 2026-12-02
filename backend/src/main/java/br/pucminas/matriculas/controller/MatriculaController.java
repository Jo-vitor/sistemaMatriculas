package br.pucminas.matriculas.controller;

import br.pucminas.matriculas.dto.FinalizarRequest;
import br.pucminas.matriculas.dto.MatriculaRequest;
import br.pucminas.matriculas.dto.MatriculaView;
import br.pucminas.matriculas.model.Cobranca;
import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.service.MatriculaService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/** Operações do aluno autenticado sobre as próprias matrículas. */
@RestController
@RequestMapping("/api/matriculas")
@PreAuthorize("hasRole('ALUNO')")
public class MatriculaController {
    private final MatriculaService service;

    public MatriculaController(MatriculaService service) {
        this.service = service;
    }

    @GetMapping("/minhas")
    public List<MatriculaView> minhas(@RequestParam String semestre, Authentication auth) {
        return service.minhas(auth.getName(), semestre);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Matricula matricular(@Valid @RequestBody MatriculaRequest r, Authentication auth) {
        return service.matricular(auth.getName(), r.disciplinaId(), r.tipo());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelar(@PathVariable String id, Authentication auth) {
        service.cancelar(auth.getName(), id);
    }

    @PostMapping("/finalizar")
    public Cobranca finalizar(@Valid @RequestBody FinalizarRequest r, Authentication auth) {
        return service.finalizar(auth.getName(), r.semestre());
    }
}
