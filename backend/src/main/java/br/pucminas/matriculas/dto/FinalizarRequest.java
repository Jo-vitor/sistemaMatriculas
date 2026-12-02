package br.pucminas.matriculas.dto;

import jakarta.validation.constraints.NotBlank;

public record FinalizarRequest(@NotBlank String semestre) { }
