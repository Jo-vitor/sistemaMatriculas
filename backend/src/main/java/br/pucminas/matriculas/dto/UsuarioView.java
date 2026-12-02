package br.pucminas.matriculas.dto;

import br.pucminas.matriculas.model.Usuario;

/** Visão do usuário sem o hash da senha. */
public record UsuarioView(String id, String nome, String login, Usuario.Perfil perfil, String cursoId) {
    public static UsuarioView de(Usuario u) {
        return new UsuarioView(u.id(), u.nome(), u.login(), u.perfil(), u.cursoId());
    }
}
