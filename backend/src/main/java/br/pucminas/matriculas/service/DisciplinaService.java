package br.pucminas.matriculas.service;

import static br.pucminas.matriculas.service.Erros.erro;

import br.pucminas.matriculas.dto.DisciplinaView;
import br.pucminas.matriculas.dto.UsuarioView;
import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.model.Usuario;
import br.pucminas.matriculas.repository.*;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class DisciplinaService {
    private final DisciplinaRepository disciplinas;
    private final MatriculaRepository matriculas;
    private final UsuarioRepository usuarios;

    public DisciplinaService(DisciplinaRepository disciplinas, MatriculaRepository matriculas, UsuarioRepository usuarios) {
        this.disciplinas = disciplinas;
        this.matriculas = matriculas;
        this.usuarios = usuarios;
    }

    /** Lista disciplinas por professor, por semestre ou todas, já com o número de inscritos. */
    public List<DisciplinaView> listar(String semestre, String professorId) {
        List<Disciplina> lista = professorId != null ? disciplinas.findByProfessorId(professorId)
                : semestre != null ? disciplinas.findBySemestre(semestre) : disciplinas.findAll();
        Map<String, String> nomes = usuarios.findByPerfil(Usuario.Perfil.PROFESSOR).stream()
                .collect(Collectors.toMap(Usuario::id, Usuario::nome));
        return lista.stream().map(d -> new DisciplinaView(d.id(), d.nome(), d.creditos(), d.cursoId(), d.professorId(),
                nomes.getOrDefault(d.professorId(), "—"), d.semestre(), d.status(),
                matriculas.countByDisciplinaIdAndStatus(d.id(), Matricula.Status.ATIVA), Disciplina.MAX_ALUNOS)).toList();
    }

    /** Alunos matriculados; o professor só enxerga as disciplinas que leciona. */
    public List<UsuarioView> alunos(String disciplinaId, String solicitanteId, boolean ehProfessor) {
        Disciplina d = disciplinas.findById(disciplinaId)
                .orElseThrow(() -> erro(HttpStatus.NOT_FOUND, "Disciplina não encontrada"));
        if (ehProfessor && !d.professorId().equals(solicitanteId))
            throw erro(HttpStatus.FORBIDDEN, "Você não leciona esta disciplina");
        List<String> ids = matriculas.findByDisciplinaIdAndStatus(disciplinaId, Matricula.Status.ATIVA)
                .stream().map(Matricula::alunoId).toList();
        return usuarios.findAllById(ids).stream().map(UsuarioView::de).toList();
    }
}
