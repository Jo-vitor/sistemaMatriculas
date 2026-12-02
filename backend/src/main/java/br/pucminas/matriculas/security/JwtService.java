package br.pucminas.matriculas.security;

import br.pucminas.matriculas.model.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {
    private final SecretKey chave;
    private final long expiracaoMs;

    public JwtService(@Value("${app.jwt.secret}") String segredo,
                      @Value("${app.jwt.expiracao-minutos}") long minutos) {
        this.chave = Keys.hmacShaKeyFor(segredo.getBytes(StandardCharsets.UTF_8));
        this.expiracaoMs = minutos * 60_000;
    }

    public String gerar(Usuario u) {
        long agora = System.currentTimeMillis();
        return Jwts.builder().subject(u.id()).claim("perfil", u.perfil().name())
                .issuedAt(new Date(agora)).expiration(new Date(agora + expiracaoMs))
                .signWith(chave).compact();
    }

    public Claims validar(String token) {
        return Jwts.parser().verifyWith(chave).build().parseSignedClaims(token).getPayload();
    }
}
