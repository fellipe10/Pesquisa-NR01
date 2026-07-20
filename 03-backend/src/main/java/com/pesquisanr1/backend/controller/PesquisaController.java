package com.pesquisanr1.backend.controller;

import com.pesquisanr1.backend.domain.pesquisa.Pesquisa;
import com.pesquisanr1.backend.security.UsuarioPrincipal;
import com.pesquisanr1.backend.service.PesquisaService;
import com.pesquisanr1.backend.web.common.TenantSecurity;
import com.pesquisanr1.backend.web.pesquisa.PesquisaRequest;
import com.pesquisanr1.backend.web.pesquisa.PesquisaResponse;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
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

/** Disparo de pesquisas para uma empresa cliente (escopo 5.4). */
@RestController
@RequestMapping("/api/pesquisas")
@RequiredArgsConstructor
public class PesquisaController {

    private final PesquisaService pesquisaService;
    private final TenantSecurity tenantSecurity;

    @Value("${app.public-frontend-url}")
    private String baseUrlFrontend;

    @PostMapping
    public ResponseEntity<PesquisaResponse> criar(
            @Valid @RequestBody PesquisaRequest request,
            @AuthenticationPrincipal UsuarioPrincipal principal) {
        tenantSecurity.exigirAcessoEmpresa(principal, request.getEmpresaId());
        Pesquisa pesquisa = pesquisaService.criarEDisparar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(new PesquisaResponse(pesquisa, baseUrlFrontend));
    }

    @GetMapping
    public List<PesquisaResponse> listar(
            @RequestParam Long empresaId,
            @AuthenticationPrincipal UsuarioPrincipal principal) {
        tenantSecurity.exigirAcessoEmpresa(principal, empresaId);
        return pesquisaService.listarPorEmpresa(empresaId).stream()
                .map(p -> new PesquisaResponse(p, baseUrlFrontend))
                .toList();
    }

    @GetMapping("/{id}")
    public PesquisaResponse buscar(@PathVariable Long id, @AuthenticationPrincipal UsuarioPrincipal principal) {
        Pesquisa pesquisa = pesquisaService.buscar(id);
        tenantSecurity.exigirAcessoEmpresa(principal, pesquisa.getEmpresa().getId());
        return new PesquisaResponse(pesquisa, baseUrlFrontend);
    }

    /** Encerramento manual - o consultor pode cortar o prazo antes do fim programado (Fase F). */
    @PostMapping("/{id}/encerrar")
    public PesquisaResponse encerrar(@PathVariable Long id, @AuthenticationPrincipal UsuarioPrincipal principal) {
        Pesquisa pesquisa = pesquisaService.buscar(id);
        tenantSecurity.exigirAcessoEmpresa(principal, pesquisa.getEmpresa().getId());
        return new PesquisaResponse(pesquisaService.encerrar(id), baseUrlFrontend);
    }
}
