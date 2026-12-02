package br.pucminas.matriculas.repository;

import br.pucminas.matriculas.model.Matricula;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface MatriculaRepository extends MongoRepository<Matricula, String> {
    List<Matricula> findByAlunoIdAndSemestreAndStatus(String alunoId, String semestre, Matricula.Status status);
    List<Matricula> findByDisciplinaIdAndStatus(String disciplinaId, Matricula.Status status);
    long countByDisciplinaIdAndStatus(String disciplinaId, Matricula.Status status);
    long countByAlunoIdAndSemestreAndTipoAndStatus(String alunoId, String semestre, Matricula.Tipo tipo, Matricula.Status status);
    boolean existsByAlunoIdAndDisciplinaIdAndStatus(String alunoId, String disciplinaId, Matricula.Status status);
}
