package com.pesquisanr1.backend.web.dashboard;

import lombok.Getter;

@Getter
public class DimensaoRiscoResponse {
    private final Long blocoId;
    private final String nome;
    private final Double media;
    private final String nivel;
    // Percentual de TODAS as respostas desta dimensao (todas as perguntas,
    // nao so uma amostra) que ficaram nas opcoes mais favoraveis (valor 1-2)
    // e nas menos favoraveis (valor 3-4) - somam ~100%. Pedido do consultor:
    // mostrar os dois numeros reais lado a lado, em vez de so a media unica,
    // para nao dar a impressao de que respostas ruins foram "escondidas"
    // atras de uma media favoravel.
    private final Double percentualOtimoBom;
    private final Double percentualRegularRuim;

    public DimensaoRiscoResponse(
            Long blocoId, String nome, Double media, String nivel,
            Double percentualOtimoBom, Double percentualRegularRuim) {
        this.blocoId = blocoId;
        this.nome = nome;
        this.media = media;
        this.nivel = nivel;
        this.percentualOtimoBom = percentualOtimoBom;
        this.percentualRegularRuim = percentualRegularRuim;
    }
}
