package com.pesquisanr1.backend.service.report;

import com.pesquisanr1.backend.domain.empresa.Empresa;
import com.pesquisanr1.backend.domain.pesquisa.Pesquisa;
import java.util.List;

/**
 * Estrutura com tudo que o DocxRelatorioBuilder precisa para montar o
 * Relatorio Tecnico Final - ja calculado/agregado pelo ReportService, sem
 * nenhuma logica de negocio no builder (que so formata/escreve no .docx).
 */
public record RelatorioDados(
        Empresa empresa,
        Pesquisa pesquisa,
        long totalColaboradores,
        long totalRespondentes,
        double taxaParticipacao,
        byte[] graficoParticipacao,
        List<AmostraCategoria> amostraCategorias,
        List<BlocoRelatorio> blocos,
        List<String> melhoresDimensoes,
        List<String> dimensoesAtencao,
        List<String> aspectosPositivos,
        List<String> pontosDeAtencao,
        String consideracoesTecnicas,
        String conclusaoTexto) {
}
