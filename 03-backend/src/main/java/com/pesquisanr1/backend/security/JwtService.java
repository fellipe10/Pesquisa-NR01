package com.pesquisanr1.backend.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Geracao/validacao de JWT para login de Consultor/Admin da Empresa.
 * O Colaborador (respondente) nao loga - ver escopo item 5.4 - entao nao
 * existe token para ele; o link publico da pesquisa usa o UUID de Pesquisa.linkToken.
 */
@Service
public class JwtService {

    private final SecretKey key;
    private final long expirationMinutes;

    public JwtService(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.expiration-minutes}") long expirationMinutes) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes());
        this.expirationMinutes = expirationMinutes;
    }

    public String gerarToken(UsuarioPrincipal principal) {
        Date agora = new Date();
        Date expiracao = new Date(agora.getTime() + expirationMinutes * 60_000);
        // HashMap (nao Map.of) porque empresaId e null para o Consultor (super admin).
        Map<String, Object> claims = new HashMap<>();
        claims.put("uid", principal.getId());
        claims.put("empresaId", principal.getEmpresaId());
        claims.put("papel", principal.getPapel());
        return Jwts.builder()
                .claims(claims)
                .subject(principal.getEmail())
                .issuedAt(agora)
                .expiration(expiracao)
                .signWith(key)
                .compact();
    }

    public String extrairEmail(String token) {
        return extrairClaim(token, Claims::getSubject);
    }

    public boolean tokenValido(String token, UsuarioPrincipal principal) {
        String email = extrairEmail(token);
        return email.equals(principal.getEmail()) && !tokenExpirado(token);
    }

    private boolean tokenExpirado(String token) {
        return extrairClaim(token, Claims::getExpiration).before(new Date());
    }

    private <T> T extrairClaim(String token, Function<Claims, T> resolver) {
        Claims claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
        return resolver.apply(claims);
    }
}
