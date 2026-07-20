package com.pesquisanr1.backend.web.colaborador;

import java.util.List;
import lombok.Getter;

/** Resumo de uma importacao em massa de colaboradores via CSV. */
@Getter
public class ImportacaoColaboradoresResponse {
    private final int totalLinhas;
    private final int criados;
    private final int pulados;
    private final List<String> avisos;

    public ImportacaoColaboradoresResponse(int totalLinhas, int criados, int pulados, List<String> avisos) {
        this.totalLinhas = totalLinhas;
        this.criados = criados;
        this.pulados = pulados;
        this.avisos = avisos;
    }
}
