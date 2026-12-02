package br.pucminas.matriculas.dto;

import br.pucminas.matriculas.model.Disciplina;

public record DisciplinaView(String id, String nome, int creditos, String cursoId, String professorId,
                             String professorNome, String semestre, Disciplina.Status status,
                             long inscritos, int maxAlunos) { }
