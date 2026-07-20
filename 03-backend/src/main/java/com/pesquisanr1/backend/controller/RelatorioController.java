package com.pesquisanr1.backend.controller;

import com.pesquisanr1.backend.domain.pesquisa.Pesquisa;
import com.pesquisanr1.backend.security.UsuarioPrincipal;
import com.pesquisanr1.backend.service.PesquisaService;
import com.pesquisanr1.backend.service.report.ReportService;
import com.pesquisanr1.backend.web.common.TenantSecurity;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/**
 * Geracao automatica do Relatorio Tecnico Final (.docx) - Fase C. Sem
 * IA/LLM em nenhum ponto: tudo calculado/templatado (ver ReportService).
 * Documento gerado deve passar por revisao do consultor antes de assinar e
 * enviar ao cliente - mesmo fluxo de revisao humana que ele ja faz hoje.
 */
@RestController
@RequestMapping("/api/pesquisas/{pesquisaId}")
@RequiredArgsConstructor
public class RelatorioController {

    private final ReportService reportService;
    private final PesquisaService pesquisaService;
    private final TenantSecurity tenantSecurity;

    @GetMapping("/relatorio")
    public ResponseEntity<byte[]> gerarRelatorio(
            @PathVariable Long pesquisaId, @AuthenticationPrincipal UsuarioPrincipal principal) {
        Pesquisa pesquisa = pesquisaService.buscar(pesquisaId);
        tenantSecurity.exigirAcessoEmpresa(principal, pesquisa.getEmpresa().getId());

        byte[] docx;
        try {
            docx = reportService.gerarRelatorio(pesquisaId);
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Falha ao gerar o relatório", e);
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document"));
        headers.setContentDisposition(
                ContentDisposition.attachment().filename("relatorio-tecnico-pesquisa-" + pesquisaId + ".docx").build());
        return new ResponseEntity<>(docx, headers, HttpStatus.OK);
    }
}
