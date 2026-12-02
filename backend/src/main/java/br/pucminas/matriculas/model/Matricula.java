package br.pucminas.matriculas.model;

import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("matriculas")
public record Matricula(@Id String id, String alunoId, String disciplinaId, String semestre,
                        Tipo tipo, Status status, Instant criadaEm) {
    public static final int MAX_OBRIGATORIAS = 4;
    public static final int MAX_OPTATIVAS = 2;

    public enum Tipo { OBRIGATORIA, OPTATIVA }
    public enum Status { ATIVA, CANCELADA }

    public Matricula cancelada() {
        return new Matricula(id, alunoId, disciplinaId, semestre, tipo, Status.CANCELADA, criadaEm);
    }
}
