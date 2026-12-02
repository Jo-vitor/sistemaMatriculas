package br.pucminas.matriculas.controller;

import static br.pucminas.matriculas.service.Erros.erro;

import br.pucminas.matriculas.dto.UsuarioRequest;
import br.pucminas.matriculas.dto.UsuarioView;
import br.pucminas.matriculas.model.Usuario;
import br.pucminas.matriculas.repository.UsuarioRepository;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

/** Cadastro de alunos, professores e secretaria — exclusivo da secretaria. */
@RestController
@RequestMapping("/api/usuarios")
@PreAuthorize("hasRole('SECRETARIA')")
public class UsuarioController {
    private final UsuarioRepository repo;
    private final PasswordEncoder encoder;

    public UsuarioController(UsuarioRepository repo, PasswordEncoder encoder) {
        this.repo = repo;
        this.encoder = encoder;
    }

    @GetMapping
    public List<UsuarioView> listar(@RequestParam(required = false) Usuario.Perfil perfil) {
        List<Usuario> lista = perfil == null ? repo.findAll() : repo.findByPerfil(perfil);
        return lista.stream().map(UsuarioView::de).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioView criar(@Valid @RequestBody UsuarioRequest r) {
        if (repo.findByLogin(r.login()).isPresent()) throw erro(HttpStatus.CONFLICT, "Login já utilizado");
        if (r.perfil() == Usuario.Perfil.ALUNO && (r.cursoId() == null || r.cursoId().isBlank()))
            throw erro(HttpStatus.BAD_REQUEST, "O aluno precisa de um curso");
        return UsuarioView.de(repo.save(new Usuario(null, r.nome(), r.login(), encoder.encode(r.senha()), r.perfil(), r.cursoId())));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable String id) {
        repo.deleteById(id);
    }
}
