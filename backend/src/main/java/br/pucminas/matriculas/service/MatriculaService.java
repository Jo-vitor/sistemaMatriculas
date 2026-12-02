package br.pucminas.matriculas.service;

import static br.pucminas.matriculas.service.Erros.erro;

import br.pucminas.matriculas.dto.MatriculaView;
import br.pucminas.matriculas.model.*;
import br.pucminas.matriculas.model.Matricula.Status;
import br.pucminas.matriculas.model.Matricula.Tipo;
import br.pucminas.matriculas.repository.*;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class MatriculaService {
    private final MatriculaRepository matriculas;
    private final DisciplinaRepository disciplinas;
    private final UsuarioRepository usuarios;
    private final PeriodoRepository periodos;
    private final SistemaCobrancas cobrancas;

    public MatriculaService(MatriculaRepository matriculas, DisciplinaRepository disciplinas,
                            UsuarioRepository usuarios, PeriodoRepository periodos, SistemaCobrancas cobrancas) {
        this.matriculas = matriculas;
        this.disciplinas = disciplinas;
        this.usuarios = usuarios;
        this.periodos = periodos;
        this.cobrancas = cobrancas;
    }

    public Matricula matricular(String alunoId, String disciplinaId, Tipo tipo) {
        Disciplina d = disciplinas.findById(disciplinaId)
                .orElseThrow(() -> erro(HttpStatus.NOT_FOUND, "Disciplina não encontrada"));
        Usuario aluno = usuarios.findById(alunoId)
                .orElseThrow(() -> erro(HttpStatus.NOT_FOUND, "Aluno não encontrado"));
        exigirPeriodoAberto(d.semestre());

        if (!d.cursoId().equals(aluno.cursoId()))
            throw erro(HttpStatus.BAD_REQUEST, "A disciplina não pertence ao curso do aluno");
        if (matriculas.existsByAlunoIdAndDisciplinaIdAndStatus(alunoId, disciplinaId, Status.ATIVA))
            throw erro(HttpStatus.CONFLICT, "Você já está matriculado nesta disciplina");
        if (matriculas.countByDisciplinaIdAndStatus(disciplinaId, Status.ATIVA) >= Disciplina.MAX_ALUNOS)
            throw erro(HttpStatus.CONFLICT, "Inscrições encerradas: a disciplina atingiu " + Disciplina.MAX_ALUNOS + " alunos");

        boolean obrigatoria = tipo == Tipo.OBRIGATORIA;
        int limite = obrigatoria ? Matricula.MAX_OBRIGATORIAS : Matricula.MAX_OPTATIVAS;
        long atuais = matriculas.countByAlunoIdAndSemestreAndTipoAndStatus(alunoId, d.semestre(), tipo, Status.ATIVA);
        if (atuais >= limite)
            throw erro(HttpStatus.BAD_REQUEST, "Limite de " + limite + (obrigatoria ? " disciplinas obrigatórias" : " disciplinas optativas") + " atingido");

        return matriculas.save(new Matricula(null, alunoId, disciplinaId, d.semestre(), tipo, Status.ATIVA, Instant.now()));
    }

    public void cancelar(String alunoId, String matriculaId) {
        Matricula m = matriculas.findById(matriculaId)
                .orElseThrow(() -> erro(HttpStatus.NOT_FOUND, "Matrícula não encontrada"));
        if (!m.alunoId().equals(alunoId)) throw erro(HttpStatus.FORBIDDEN, "Matrícula de outro aluno");
        if (m.status() == Status.CANCELADA) throw erro(HttpStatus.BAD_REQUEST, "Matrícula já cancelada");
        exigirPeriodoAberto(m.semestre());
        matriculas.save(m.cancelada());
    }

    public List<MatriculaView> minhas(String alunoId, String semestre) {
        List<Matricula> ativas = matriculas.findByAlunoIdAndSemestreAndStatus(alunoId, semestre, Status.ATIVA);
        Map<String, Disciplina> porId = disciplinas.findAllById(ativas.stream().map(Matricula::disciplinaId).toList())
                .stream().collect(Collectors.toMap(Disciplina::id, Function.identity()));
        return ativas.stream().map(m -> {
            Disciplina d = porId.get(m.disciplinaId());
            return new MatriculaView(m.id(), m.disciplinaId(), d.nome(), d.creditos(), m.tipo(), m.semestre());
        }).toList();
    }

    /** Finaliza a matrícula do semestre e notifica o sistema de cobranças. */
    public Cobranca finalizar(String alunoId, String semestre) {
        exigirPeriodoAberto(semestre);
        List<Matricula> ativas = matriculas.findByAlunoIdAndSemestreAndStatus(alunoId, semestre, Status.ATIVA);
        if (ativas.isEmpty()) throw erro(HttpStatus.BAD_REQUEST, "Nenhuma matrícula ativa para finalizar");
        List<String> ids = ativas.stream().map(Matricula::disciplinaId).toList();
        int creditos = disciplinas.findAllById(ids).stream().mapToInt(Disciplina::creditos).sum();
        return cobrancas.notificar(new Cobranca(null, alunoId, semestre, ids, creditos, Instant.now()));
    }

    private void exigirPeriodoAberto(String semestre) {
        PeriodoMatricula p = periodos.findBySemestre(semestre).orElseThrow(() ->
                erro(HttpStatus.BAD_REQUEST, "Não há período de matrículas para o semestre " + semestre));
        if (!p.aberto(LocalDate.now()))
            throw erro(HttpStatus.BAD_REQUEST, "O período de matrículas de " + semestre + " está fechado");
    }
}
