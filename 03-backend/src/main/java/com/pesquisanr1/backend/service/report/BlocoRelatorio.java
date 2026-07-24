package com.pesquisanr1.backend.service.report;

import java.util.List;

/**
 * Uma dimensao (bloco) do questionario, ja com media/situacao/prioridade
 * calculadas. percentualOtimoBom/percentualRegularRuim (Fase G) sao os
 * mesmos dois percentuais mostrados no dashboard - % de respostas
 * favoraveis (valor 1-2) vs desfavoraveis (valor 3-4) - usados aqui como
 * insumo para a Síntese Técnica da Dimensão (7.x) tambem citar esses
 * numeros, nao so a media.
 */
public record BlocoRelatorio(
        String nome,
        Double media,
        String situacao,
        String prioridade,
        Double percentualOtimoBom,
        Double percentualRegularRuim,
        List<PerguntaRelatorio> perguntas,
        String sinteseTecnica) {
}
