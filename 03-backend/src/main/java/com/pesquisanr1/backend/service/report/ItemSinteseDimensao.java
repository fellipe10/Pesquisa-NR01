package com.pesquisanr1.backend.service.report;

/**
 * Texto de "Síntese Técnica da Dimensão" (final de cada subseção 7.x) para
 * uma dimensão especifica, identificada pelo nome do bloco (igual a
 * BlocoRelatorio.nome()). Usado para casar a resposta da IA (ou o fallback
 * determinístico) de volta com o bloco correspondente em ReportService.
 */
public record ItemSinteseDimensao(String dimensao, String sintese) {
}
