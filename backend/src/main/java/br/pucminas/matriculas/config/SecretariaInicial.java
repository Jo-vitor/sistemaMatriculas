package br.pucminas.matriculas.config;

import br.pucminas.matriculas.model.Usuario;
import br.pucminas.matriculas.model.Usuario.Perfil;
import br.pucminas.matriculas.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Na primeira execução (quando ainda não existe nenhuma secretaria no banco) cria a
 * secretaria inicial, que depois cadastra cursos, professores, alunos, disciplinas e períodos.
 * Nas execuções seguintes não faz nada. Os dados vêm de app.secretaria.* no application.properties.
 */
@Component
public class SecretariaInicial implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(SecretariaInicial.class);

    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final String nome;
    private final String login;
    private final String senha;

    public SecretariaInicial(UsuarioRepository usuarios, PasswordEncoder encoder,
                             @Value("${app.secretaria.nome:Secretaria}") String nome,
                             @Value("${app.secretaria.login:secretaria}") String login,
                             @Value("${app.secretaria.senha:123456}") String senha) {
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.nome = nome;
        this.login = login;
        this.senha = senha;
    }

    @Override
    public void run(String... args) {
        if (!usuarios.findByPerfil(Perfil.SECRETARIA).isEmpty()) return;
        if (usuarios.findByLogin(login).isPresent()) {
            log.warn("Nenhuma secretaria cadastrada, mas o login '{}' já existe.", login);
            return;
        }
        usuarios.save(new Usuario(null, nome, login, encoder.encode(senha), Perfil.SECRETARIA, null));
        log.info("Secretaria inicial criada. Login: '{}'.", login);
    }
}
