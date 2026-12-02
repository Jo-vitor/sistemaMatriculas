package br.pucminas.matriculas.model;

import java.time.Instant;
import java.util.List;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/** Registro da notificação enviada ao sistema de cobranças quando o aluno finaliza a matrícula do semestre. */
@Document("cobrancas")
public record Cobranca(@Id String id, String alunoId, String semestre,
                       List<String> disciplinaIds, int totalCreditos, Instant geradaEm) { }
