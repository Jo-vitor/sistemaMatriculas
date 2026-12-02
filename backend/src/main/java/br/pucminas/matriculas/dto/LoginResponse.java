package br.pucminas.matriculas.dto;

import br.pucminas.matriculas.model.Usuario;

public record LoginResponse(String token, String id, String nome, Usuario.Perfil perfil, String cursoId) { }
