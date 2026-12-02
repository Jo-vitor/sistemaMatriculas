package br.pucminas.matriculas.dto;

import br.pucminas.matriculas.model.Usuario;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UsuarioRequest(@NotBlank String nome, @NotBlank String login,
                             @NotBlank @Size(min = 6) String senha,
                             @NotNull Usuario.Perfil perfil, String cursoId) { }
