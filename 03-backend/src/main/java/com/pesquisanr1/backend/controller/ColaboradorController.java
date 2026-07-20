package com.pesquisanr1.backend.controller;

import com.pesquisanr1.backend.domain.colaborador.Colaborador;
import com.pesquisanr1.backend.domain.departamento.Departamento;
import com.pesquisanr1.backend.domain.empresa.Empresa;
import com.pesquisanr1.backend.repository.ColaboradorRepository;
import com.pesquisanr1.backend.repository.DepartamentoRepository;
import com.pesquisanr1.backend.repository.DominioGheRepository;
import com.pesquisanr1.backend.repository.DominioGrupoOcupacionalRepository;
import com.pesquisanr1.backend.repository.DominioTempoEmpresaRepository;
import com.pesquisanr1.backend.repository.DominioUnidadeRepository;
import com.pesquisanr1.backend.repository.EmpresaRepository;
import com.pesquisanr1.backend.security.UsuarioPrincipal;
import com.pesquisanr1.backend.service.ColaboradorImportacaoService;
import com.pesquisanr1.backend.web.colaborador.ColaboradorRequest;
import com.pesquisanr1.backend.web.colaborador.ColaboradorResponse;
import com.pesquisanr1.backend.web.colaborador.ImportacaoColaboradoresResponse;
import com.pesquisanr1.backend.web.common.RecursoNaoEncontradoException;
import com.pesquisanr1.backend.web.common.TenantSecurity;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/** Cadastro de colaboradores por empresa/departamento (escopo 5.1). */
@RestController
@RequestMapping("/api/colaboradores")
@RequiredArgsConstructor
public class ColaboradorController {

    private final ColaboradorRepository colaboradorRepository;
    private final EmpresaRepository empresaRepository;
    private final DepartamentoRepository departamentoRepository;
    private final DominioUnidadeRepository dominioUnidadeRepository;
    private final DominioGheRepository dominioGheRepository;
    private final DominioGrupoOcupacionalRepository dominioGrupoOcupacionalRepository;
    private final DominioTempoEmpresaRepository dominioTempoEmpresaRepository;
    private final ColaboradorImportacaoService colaboradorImportacaoService;
    private final TenantSecurity tenantSecurity;

    // @Transactional aqui porque ColaboradorResponse le colaborador.getDepartamento().getNome()
    // (associacao lazy) - sem uma transacao ativa durante o mapeamento, o Hibernate
    // fecha a sessao assim que o findByEmpresaId retorna e o getNome() explode com
    // LazyInitializationException (open-in-view esta desligado de proposito).
    @GetMapping
    @Transactional(readOnly = true)
    public List<ColaboradorResponse> listar(
            @RequestParam Long empresaId,
            @AuthenticationPrincipal UsuarioPrincipal principal) {
        tenantSecurity.exigirAcessoEmpresa(principal, empresaId);
        return colaboradorRepository.findByEmpresaId(empresaId).stream()
                .map(ColaboradorResponse::new)
                .toList();
    }

    @PostMapping
    public ResponseEntity<ColaboradorResponse> criar(
            @Valid @RequestBody ColaboradorRequest request,
            @AuthenticationPrincipal UsuarioPrincipal principal) {
        tenantSecurity.exigirAcessoEmpresa(principal, request.getEmpresaId());

        Empresa empresa = empresaRepository.findById(request.getEmpresaId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Empresa " + request.getEmpresaId() + " nao encontrada"));

        Colaborador colaborador = new Colaborador();
        colaborador.setEmpresa(empresa);
        colaborador.setNome(request.getNome());
        colaborador.setEmail(request.getEmail());

        if (request.getDepartamentoId() != null) {
            Departamento departamento = departamentoRepository.findById(request.getDepartamentoId())
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Departamento " + request.getDepartamentoId() + " nao encontrado"));
            colaborador.setDepartamento(departamento);
        }
        if (request.getUnidadeCodigo() != null) {
            colaborador.setUnidade(dominioUnidadeRepository.findById(request.getUnidadeCodigo())
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Unidade " + request.getUnidadeCodigo() + " invalida")));
        }
        if (request.getGheCodigo() != null) {
            colaborador.setGhe(dominioGheRepository.findById(request.getGheCodigo())
                    .orElseThrow(() -> new RecursoNaoEncontradoException("GHE " + request.getGheCodigo() + " invalido")));
        }
        if (request.getGrupoOcupacionalId() != null) {
            colaborador.setGrupoOcupacional(dominioGrupoOcupacionalRepository.findById(request.getGrupoOcupacionalId())
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Grupo ocupacional " + request.getGrupoOcupacionalId() + " invalido")));
        }
        if (request.getTempoEmpresaId() != null) {
            colaborador.setTempoEmpresa(dominioTempoEmpresaRepository.findById(request.getTempoEmpresaId())
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Tempo de empresa " + request.getTempoEmpresaId() + " invalido")));
        }

        colaborador = colaboradorRepository.save(colaborador);
        return ResponseEntity.status(HttpStatus.CREATED).body(new ColaboradorResponse(colaborador));
    }

    /**
     * Importacao em massa via CSV (nome obrigatorio; email, departamento,
     * unidade, ghe, grupo_ocupacional, tempo_empresa opcionais - ver
     * ColaboradorImportacaoService para o formato esperado).
     */
    @PostMapping(value = "/importar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ImportacaoColaboradoresResponse importar(
            @RequestParam Long empresaId,
            @RequestParam("arquivo") MultipartFile arquivo,
            @AuthenticationPrincipal UsuarioPrincipal principal) {
        tenantSecurity.exigirAcessoEmpresa(principal, empresaId);
        return colaboradorImportacaoService.importar(empresaId, arquivo);
    }
}
