package br.pucminas.matriculas.service;

import static br.pucminas.matriculas.service.Erros.erro;

import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.model.PeriodoMatricula;
import br.pucminas.matriculas.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class PeriodoService {
    private final PeriodoRepository periodos;
    private final DisciplinaRepository disciplinas;
    private final MatriculaRepository matriculas;

    public PeriodoService(PeriodoRepository periodos, DisciplinaRepository disciplinas, MatriculaRepository matriculas) {
        this.periodos = periodos;
        this.disciplinas = disciplinas;
        this.matriculas = matriculas;
    }

    public PeriodoMatricula criar(PeriodoMatricula p) {
        if (p.dataFim().isBefore(p.dataInicio())) throw erro(HttpStatus.BAD_REQUEST, "A data final é anterior à inicial");
        if (periodos.findBySemestre(p.semestre()).isPresent())
            throw erro(HttpStatus.CONFLICT, "Já existe período para o semestre " + p.semestre());
        return periodos.save(new PeriodoMatricula(null, p.semestre(), p.dataInicio(), p.dataFim(), false));
    }

    /** Encerra o período: disciplina com >= 3 alunos fica ATIVA; com menos, é CANCELADA. */
    public PeriodoMatricula encerrar(String id) {
        PeriodoMatricula p = periodos.findById(id).orElseThrow(() -> erro(HttpStatus.NOT_FOUND, "Período não encontrado"));
        if (p.encerrado()) throw erro(HttpStatus.CONFLICT, "Período já encerrado");
        for (Disciplina d : disciplinas.findBySemestre(p.semestre())) {
            long inscritos = matriculas.countByDisciplinaIdAndStatus(d.id(), Matricula.Status.ATIVA);
            disciplinas.save(d.comStatus(inscritos >= Disciplina.MIN_ALUNOS ? Disciplina.Status.ATIVA : Disciplina.Status.CANCELADA));
        }
        return periodos.save(p.encerrar());
    }
}
