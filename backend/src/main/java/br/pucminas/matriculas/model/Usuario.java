package br.pucminas.matriculas.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/** Usuário do sistema (aluno, professor ou secretaria). cursoId só é usado por alunos. */
@Document("usuarios")
public record Usuario(@Id String id, String nome, @Indexed(unique = true) String login,
                      String senhaHash, Perfil perfil, String cursoId) {
    public enum Perfil { ALUNO, PROFESSOR, SECRETARIA }
}
