package com.pesquisanr1.backend.controller;

import com.pesquisanr1.backend.domain.pesquisa.Pesquisa;
import com.pesquisanr1.backend.security.UsuarioPrincipal;
import com.pesquisanr1.backend.service.DashboardService;
import com.pesquisanr1.backend.service.PesquisaService;
import com.pesquisanr1.backend.web.common.TenantSecurity;
import com.pesquisanr1.backend.web.dashboard.DashboardResponse;
import com.pesquisanr1.backend.web.dashboard.DepartamentoRiscoResponse;
import com.pesquisanr1.backend.web.dashboard.DimensaoRiscoResponse;
import com.pesquisanr1.backend.web.dashboard.PerguntaRiscoResponse;
import com.pesquisanr1.backend.web.dashboard.RespostasDetalhadasResponse;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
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

/** Dashboard basico de risco por pesquisa (escopo 5.5). */
@RestController
@RequestMapping("/api/pesquisas/{pesquisaId}/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private static final String QUEBRA_LINHA = "\r\n";

    private final DashboardService dashboardService;
    private final PesquisaService pesquisaService;
    private final TenantSecurity tenantSecurity;

    @GetMapping
    public DashboardResponse gerar(@PathVariable Long pesquisaId, @AuthenticationPrincipal UsuarioPrincipal principal) {
        Pesquisa pesquisa = pesquisaService.buscar(pesquisaId);
        tenantSecurity.exigirAcessoEmpresa(principal, pesquisa.getEmpresa().getId());
        return dashboardService.gerar(pesquisaId);
    }

    /**
     * Dados para a tela "Detalhes por pergunta" (distribuicao literal das
     * respostas por pergunta, estilo Google Forms, com filtro combinavel por
     * toda a segmentacao - montado no frontend em cima desta lista bruta).
     */
    @GetMapping("/respostas-detalhadas")
    public RespostasDetalhadasResponse respostasDetalhadas(
            @PathVariable Long pesquisaId, @AuthenticationPrincipal UsuarioPrincipal principal) {
        Pesquisa pesquisa = pesquisaService.buscar(pesquisaId);
        tenantSecurity.exigirAcessoEmpresa(principal, pesquisa.getEmpresa().getId());
        return dashboardService.gerarRespostasDetalhadas(pesquisaId);
    }

    /**
     * Exportacao do dashboard em CSV (item ja listado em CONTEXTO.md como
     * pendencia desde a Fase 0 - "exportacao PDF/Excel"). Usa ";" como
     * separador e "," como separador decimal porque e o formato que o Excel
     * em portugues (pt-BR) reconhece automaticamente ao abrir o arquivo com
     * duplo clique, sem precisar do assistente de importacao. Inclui BOM UTF-8
     * no inicio para os acentos aparecerem certos no Excel do Windows.
     */
    @GetMapping(value = "/exportar", produces = "text/csv")
    public ResponseEntity<byte[]> exportarCsv(@PathVariable Long pesquisaId, @AuthenticationPrincipal UsuarioPrincipal principal) {
        Pesquisa pesquisa = pesquisaService.buscar(pesquisaId);
        tenantSecurity.exigirAcessoEmpresa(principal, pesquisa.getEmpresa().getId());
        DashboardResponse dados = dashboardService.gerar(pesquisaId);

        String csv = montarCsv(dados);
        byte[] bom = { (byte) 0xEF, (byte) 0xBB, (byte) 0xBF };
        byte[] corpo = csv.getBytes(StandardCharsets.UTF_8);
        byte[] bytes = new byte[bom.length + corpo.length];
        System.arraycopy(bom, 0, bytes, 0, bom.length);
        System.arraycopy(corpo, 0, bytes, bom.length, corpo.length);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("text/csv; charset=UTF-8"));
        headers.setContentDisposition(
                ContentDisposition.attachment().filename("dashboard-pesquisa-" + pesquisaId + ".csv").build());
        return new ResponseEntity<>(bytes, headers, HttpStatus.OK);
    }

    private String montarCsv(DashboardResponse d) {
        StringBuilder sb = new StringBuilder();
        sb.append("Resumo da pesquisa").append(QUEBRA_LINHA);
        sb.append("Pesquisa ID;").append(d.getPesquisaId()).append(QUEBRA_LINHA);
        sb.append("Respondentes concluidos;").append(d.getRespondentesConcluidos()).append(QUEBRA_LINHA);
        sb.append("Colaboradores ativos;").append(d.getColaboradoresAtivos()).append(QUEBRA_LINHA);
        sb.append("Taxa de adesao (%);")
                .append(d.getTaxaAdesao() != null ? formatarNumero(d.getTaxaAdesao() * 100) : "")
                .append(QUEBRA_LINHA);
        sb.append("Risco geral (media 1-4);").append(formatarNumero(d.getRiscoGeralMedia())).append(QUEBRA_LINHA);
        sb.append("Risco geral (nivel);").append(csvEscape(d.getRiscoGeralNivel())).append(QUEBRA_LINHA);
        sb.append(QUEBRA_LINHA);

        sb.append("Risco por dimensao").append(QUEBRA_LINHA);
        sb.append("Dimensao;Media;Nivel").append(QUEBRA_LINHA);
        for (DimensaoRiscoResponse item : d.getPorDimensao()) {
            sb.append(csvEscape(item.getNome())).append(';')
                    .append(formatarNumero(item.getMedia())).append(';')
                    .append(csvEscape(item.getNivel())).append(QUEBRA_LINHA);
        }
        sb.append(QUEBRA_LINHA);

        sb.append("Risco por departamento").append(QUEBRA_LINHA);
        sb.append("Departamento;Media;Nivel").append(QUEBRA_LINHA);
        for (DepartamentoRiscoResponse item : d.getPorDepartamento()) {
            sb.append(csvEscape(item.getNome())).append(';')
                    .append(formatarNumero(item.getMedia())).append(';')
                    .append(csvEscape(item.getNivel())).append(QUEBRA_LINHA);
        }
        sb.append(QUEBRA_LINHA);

        sb.append("Risco por pergunta (media geral, sem quebra por departamento)").append(QUEBRA_LINHA);
        sb.append("Dimensao;Pergunta;Media;Nivel").append(QUEBRA_LINHA);
        for (PerguntaRiscoResponse item : d.getPorPergunta()) {
            sb.append(csvEscape(item.getBlocoNome())).append(';')
                    .append(csvEscape(item.getTexto())).append(';')
                    .append(formatarNumero(item.getMedia())).append(';')
                    .append(csvEscape(item.getNivel())).append(QUEBRA_LINHA);
        }

        return sb.toString();
    }

    private String formatarNumero(Double valor) {
        if (valor == null) {
            return "";
        }
        return String.format(Locale.ROOT, "%.2f", valor).replace('.', ',');
    }

    private String csvEscape(String valor) {
        if (valor == null) {
            return "";
        }
        boolean precisaAspas = valor.contains(";") || valor.contains("\"") || valor.contains("\n") || valor.contains("\r");
        String escapado = valor.replace("\"", "\"\"");
        return precisaAspas ? "\"" + escapado + "\"" : escapado;
    }
}
