package com.pesquisanr1.backend.web.dashboard;

import lombok.Getter;

@Getter
public class DimensaoRiscoResponse {
    private final Long blocoId;
    private final String nome;
    private final Double media;
    private final String nivel;

    public DimensaoRiscoResponse(Long blocoId, String nome, Double media, String nivel) {
        this.blocoId = blocoId;
        this.nome = nome;
        this.media = media;
        this.nivel = nivel;
    }
}
