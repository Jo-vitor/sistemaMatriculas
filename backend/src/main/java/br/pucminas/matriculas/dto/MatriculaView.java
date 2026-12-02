package br.pucminas.matriculas.dto;

import br.pucminas.matriculas.model.Matricula;

public record MatriculaView(String id, String disciplinaId, String disciplinaNome, int creditos,
                            Matricula.Tipo tipo, String semestre) { }
