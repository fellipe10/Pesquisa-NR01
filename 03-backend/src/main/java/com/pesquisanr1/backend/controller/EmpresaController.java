package com.pesquisanr1.backend.controller;

import com.pesquisanr1.backend.domain.empresa.Empresa;
import com.pesquisanr1.backend.repository.EmpresaRepository;
import com.pesquisanr1.backend.web.common.RecursoNaoEncontradoException;
import com.pesquisanr1.backend.web.empresa.EmpresaRequest;
import com.pesquisanr1.backend.web.empresa.EmpresaResponse;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Cadastro de empresas clientes (escopo 5.1). Somente o Consultor (super
 * admin) gerencia a carteira de clientes.
 */
@RestController
@RequestMapping("/api/empresas")
@RequiredArgsConstructor
@PreAuthorize("hasRole('CONSULTOR')")
public class EmpresaController {

    private final EmpresaRepository empresaRepository;

    @GetMapping
    public List<EmpresaResponse> listar() {
        return empresaRepository.findAll().stream().map(EmpresaResponse::new).toList();
    }

    @GetMapping("/{id}")
    public EmpresaResponse buscar(@PathVariable Long id) {
        return new EmpresaResponse(buscarOuFalhar(id));
    }

    @PostMapping
    public ResponseEntity<EmpresaResponse> criar(@Valid @RequestBody EmpresaRequest request) {
        Empresa empresa = new Empresa();
        aplicar(request, empresa);
        empresa = empresaRepository.save(empresa);
        return ResponseEntity.status(HttpStatus.CREATED).body(new EmpresaResponse(empresa));
    }

    @PutMapping("/{id}")
    public EmpresaResponse atualizar(@PathVariable Long id, @Valid @RequestBody EmpresaRequest request) {
        Empresa empresa = buscarOuFalhar(id);
        aplicar(request, empresa);
        return new EmpresaResponse(empresaRepository.save(empresa));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> desativar(@PathVariable Long id) {
        Empresa empresa = buscarOuFalhar(id);
        empresa.setAtivo(false);
        empresaRepository.save(empresa);
        return ResponseEntity.noContent().build();
    }

    private Empresa buscarOuFalhar(Long id) {
        return empresaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Empresa " + id + " nao encontrada"));
    }

    private void aplicar(EmpresaRequest request, Empresa empresa) {
        empresa.setRazaoSocial(request.getRazaoSocial());
        empresa.setNomeFantasia(request.getNomeFantasia());
        empresa.setCnpj(request.getCnpj());
        empresa.setContatoNome(request.getContatoNome());
        empresa.setContatoEmail(request.getContatoEmail());
        empresa.setContatoTelefone(request.getContatoTelefone());
        empresa.setQuantidadeColaboradores(request.getQuantidadeColaboradores());
        empresa.setCidade(request.getCidade());
        empresa.setUf(request.getUf());
        empresa.setResponsavelTecnicoNome(request.getResponsavelTecnicoNome());
        empresa.setResponsavelTecnicoCrp(request.getResponsavelTecnicoCrp());
        empresa.setTextoAberturaFormulario(request.getTextoAberturaFormulario());
    }
}
