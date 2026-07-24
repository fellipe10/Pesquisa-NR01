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
        String conclusaoTexto,
        // Fase E: itens sugeridos do Plano de Ação (Secao 10) - so AÇÃO e
        // INDICADOR; RESPONSÁVEL/PRAZO/STATUS ficam sempre em branco no .docx.
        List<ItemPlanoAcao> planoDeAcao,
        // Fase E: true quando os textos vieram da API da Anthropic (Claude);
        // false quando caiu no fallback determinístico (TextoRelatorioTemplates)
        // por falta de chave configurada ou falha na chamada de IA. Vale tanto
        // para 9.1/11/plano quanto para a síntese técnica de cada dimensão
        // dentro de blocos() (ver ReportService).
        boolean textosGeradosPorIa) {
}
