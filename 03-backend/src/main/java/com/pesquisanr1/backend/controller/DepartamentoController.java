package com.pesquisanr1.backend.controller;

import com.pesquisanr1.backend.domain.departamento.Departamento;
import com.pesquisanr1.backend.domain.empresa.Empresa;
import com.pesquisanr1.backend.repository.DepartamentoRepository;
import com.pesquisanr1.backend.repository.EmpresaRepository;
import com.pesquisanr1.backend.security.UsuarioPrincipal;
import com.pesquisanr1.backend.web.common.RecursoNaoEncontradoException;
import com.pesquisanr1.backend.web.common.TenantSecurity;
import com.pesquisanr1.backend.web.departamento.DepartamentoRequest;
import com.pesquisanr1.backend.web.departamento.DepartamentoResponse;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Departamentos de uma empresa cliente (escopo 5.1). Consultor acessa
 * qualquer empresa; Admin da Empresa Cliente so a propria (TenantSecurity).
 */
@RestController
@RequestMapping("/api/departamentos")
@RequiredArgsConstructor
public class DepartamentoController {

    private final DepartamentoRepository departamentoRepository;
    private final EmpresaRepository empresaRepository;
    private final TenantSecurity tenantSecurity;

    @GetMapping
    public List<DepartamentoResponse> listar(
            @RequestParam Long empresaId,
            @AuthenticationPrincipal UsuarioPrincipal principal) {
        tenantSecurity.exigirAcessoEmpresa(principal, empresaId);
        return departamentoRepository.findByEmpresaId(empresaId).stream()
                .map(DepartamentoResponse::new)
                .toList();
    }

    @PostMapping
    public ResponseEntity<DepartamentoResponse> criar(
            @Valid @RequestBody DepartamentoRequest request,
            @AuthenticationPrincipal UsuarioPrincipal principal) {
        tenantSecurity.exigirAcessoEmpresa(principal, request.getEmpresaId());
        Empresa empresa = empresaRepository.findById(request.getEmpresaId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Empresa " + request.getEmpresaId() + " nao encontrada"));

        Departamento departamento = new Departamento();
        departamento.setEmpresa(empresa);
        departamento.setNome(request.getNome());
        departamento = departamentoRepository.save(departamento);
        return ResponseEntity.status(HttpStatus.CREATED).body(new DepartamentoResponse(departamento));
    }

    @PostMapping("/{id}/desativar")
    public ResponseEntity<Void> desativar(
            @PathVariable Long id,
            @AuthenticationPrincipal UsuarioPrincipal principal) {
        Departamento departamento = departamentoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Departamento " + id + " nao encontrado"));
        tenantSecurity.exigirAcessoEmpresa(principal, departamento.getEmpresa().getId());
        departamento.setAtivo(false);
        departamentoRepository.save(departamento);
        return ResponseEntity.noContent().build();
    }
}
