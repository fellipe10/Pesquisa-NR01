package com.pesquisanr1.backend.service.report;

import java.util.List;

/** Uma dimensao (bloco) do questionario, ja com media/situacao/prioridade calculadas. */
public record BlocoRelatorio(
        String nome,
        Double media,
        String situacao,
        String prioridade,
        List<PerguntaRelatorio> perguntas,
        String sinteseTecnica) {
}
