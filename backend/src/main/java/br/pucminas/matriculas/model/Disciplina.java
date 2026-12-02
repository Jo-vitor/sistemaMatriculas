package br.pucminas.matriculas.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/** Disciplina ofertada em um semestre. ABERTA = período em andamento; ATIVA/CANCELADA = resultado do encerramento. */
@Document("disciplinas")
public record Disciplina(@Id String id, @NotBlank String nome, @Min(1) int creditos,
                         @NotBlank String cursoId, @NotBlank String professorId,
                         @NotBlank String semestre, Status status) {
    public static final int MAX_ALUNOS = 60;
    public static final int MIN_ALUNOS = 3;

    public enum Status { ABERTA, ATIVA, CANCELADA }

    public Disciplina comStatus(Status novo) {
        return new Disciplina(id, nome, creditos, cursoId, professorId, semestre, novo);
    }
}
