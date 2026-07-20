package com.pesquisanr1.backend.web.dashboard;

import lombok.Getter;

@Getter
public class DepartamentoRiscoResponse {
    private final Long departamentoId;
    private final String nome;
    private final Double media;
    private final String nivel;

    public DepartamentoRiscoResponse(Long departamentoId, String nome, Double media, String nivel) {
        this.departamentoId = departamentoId;
        this.nome = nome;
        this.media = media;
        this.nivel = nivel;
    }
}
