package com.pesquisanr1.backend.controller;

import com.pesquisanr1.backend.security.JwtService;
import com.pesquisanr1.backend.security.UsuarioPrincipal;
import com.pesquisanr1.backend.web.auth.LoginRequest;
import com.pesquisanr1.backend.web.auth.LoginResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Login de Consultor / Admin da Empresa Cliente. O Colaborador nao loga aqui (ver escopo 5.4). */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        var authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getSenha()));
        UsuarioPrincipal principal = (UsuarioPrincipal) authentication.getPrincipal();
        String token = jwtService.gerarToken(principal);
        return ResponseEntity.ok(new LoginResponse(token, principal.getEmail(), principal.getPapel(), principal.getEmpresaId()));
    }
}
