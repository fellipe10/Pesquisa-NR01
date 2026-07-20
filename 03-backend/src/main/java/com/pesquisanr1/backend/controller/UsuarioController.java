package com.pesquisanr1.backend.controller;

import com.pesquisanr1.backend.domain.empresa.Empresa;
import com.pesquisanr1.backend.domain.usuario.Papel;
import com.pesquisanr1.backend.domain.usuario.Usuario;
import com.pesquisanr1.backend.repository.EmpresaRepository;
import com.pesquisanr1.backend.repository.UsuarioRepository;
import com.pesquisanr1.backend.web.common.RecursoNaoEncontradoException;
import com.pesquisanr1.backend.web.usuario.TrocarSenhaRequest;
import com.pesquisanr1.backend.web.usuario.UsuarioRequest;
import com.pesquisanr1.backend.web.usuario.UsuarioResponse;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Gestao de usuarios com login (Consultor / Admin da Empresa Cliente).
 * Antes desta tela, o unico usuario existente no sistema era o seed de
 * desenvolvimento (V3__seed_usuario_consultor_dev.sql) - nao havia como
 * criar um segundo usuario, trocar senha ou dar acesso a um Admin de
 * empresa cliente pela interface. Somente o Consultor (super admin)
 * gerencia usuarios.
 */
@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
@PreAuthorize("hasRole('CONSULTOR')")
public class UsuarioController {

    private final UsuarioRepository usuarioRepository;
    private final EmpresaRepository empresaRepository;
    private final PasswordEncoder passwordEncoder;

    @GetMapping
    public List<UsuarioResponse> listar(@RequestParam(required = false) Long empresaId) {
        List<Usuario> usuarios = empresaId != null
                ? usuarioRepository.findByEmpresaId(empresaId)
                : usuarioRepository.findAll();
        return usuarios.stream().map(UsuarioResponse::new).toList();
    }

    @PostMapping
    public ResponseEntity<UsuarioResponse> criar(@Valid @RequestBody UsuarioRequest request) {
        if (request.getSenha() == null || request.getSenha().isBlank()) {
            throw new IllegalArgumentException("Senha e obrigatoria ao criar um usuario");
        }
        if (request.getSenha().length() < 8) {
            throw new IllegalArgumentException("A senha deve ter pelo menos 8 caracteres");
        }
        Usuario usuario = new Usuario();
        usuario.setNome(request.getNome());
        usuario.setEmail(request.getEmail());
        usuario.setSenhaHash(passwordEncoder.encode(request.getSenha()));
        aplicarPapelEEmpresa(request, usuario);
        usuario = usuarioRepository.save(usuario);
        return ResponseEntity.status(HttpStatus.CREATED).body(new UsuarioResponse(usuario));
    }

    @PutMapping("/{id}")
    public UsuarioResponse atualizar(@PathVariable Long id, @Valid @RequestBody UsuarioRequest request) {
        Usuario usuario = buscarOuFalhar(id);
        usuario.setNome(request.getNome());
        usuario.setEmail(request.getEmail());
        aplicarPapelEEmpresa(request, usuario);
        return new UsuarioResponse(usuarioRepository.save(usuario));
    }

    @PutMapping("/{id}/senha")
    public ResponseEntity<Void> trocarSenha(@PathVariable Long id, @Valid @RequestBody TrocarSenhaRequest request) {
        Usuario usuario = buscarOuFalhar(id);
        usuario.setSenhaHash(passwordEncoder.encode(request.getNovaSenha()));
        usuarioRepository.save(usuario);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/desativar")
    public ResponseEntity<Void> desativar(@PathVariable Long id) {
        Usuario usuario = buscarOuFalhar(id);
        usuario.setAtivo(false);
        usuarioRepository.save(usuario);
        return ResponseEntity.noContent().build();
    }

    /** Espelha a constraint chk_usuario_papel_empresa (V1__schema_inicial.sql). */
    private void aplicarPapelEEmpresa(UsuarioRequest request, Usuario usuario) {
        Papel papel = request.getPapel();
        if (papel == Papel.CONSULTOR) {
            if (request.getEmpresaId() != null) {
                throw new IllegalArgumentException("Usuario CONSULTOR nao deve ter empresa vinculada");
            }
            usuario.setPapel(Papel.CONSULTOR);
            usuario.setEmpresa(null);
        } else {
            if (request.getEmpresaId() == null) {
                throw new IllegalArgumentException("Usuario ADMIN_EMPRESA precisa de uma empresa vinculada");
            }
            Empresa empresa = empresaRepository.findById(request.getEmpresaId())
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Empresa " + request.getEmpresaId() + " nao encontrada"));
            usuario.setPapel(Papel.ADMIN_EMPRESA);
            usuario.setEmpresa(empresa);
        }
    }

    private Usuario buscarOuFalhar(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuario " + id + " nao encontrado"));
    }
}
