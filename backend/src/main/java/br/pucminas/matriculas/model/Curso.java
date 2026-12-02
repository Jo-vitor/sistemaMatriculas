package br.pucminas.matriculas.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("cursos")
public record Curso(@Id String id, @NotBlank String nome, @Min(1) int creditos) { }
