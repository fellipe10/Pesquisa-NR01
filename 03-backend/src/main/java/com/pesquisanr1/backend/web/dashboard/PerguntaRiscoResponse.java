package com.pesquisanr1.backend.web.dashboard;

import lombok.Getter;

/**
 * Risco medio de uma pergunta especifica. departamentoId/departamentoNome
 * ficam nulos na visao "todos os departamentos" (media geral da pergunta);
 * quando preenchidos, representam a media da pergunta so naquele
 * departamento (usado pelo filtro cruzado departamento x pergunta).
 */
@Getter
public class PerguntaRiscoResponse {
    private final Long perguntaId;
    private final String texto;
    private final String blocoNome;
    private final Long departamentoId;
    private final String departamentoNome;
    private final Double media;
    private final String nivel;

    public PerguntaRiscoResponse(
            Long perguntaId,
            String texto,
            String blocoNome,
            Long departamentoId,
            String departamentoNome,
            Double media,
            String nivel) {
        this.perguntaId = perguntaId;
        this.texto = texto;
        this.blocoNome = blocoNome;
        this.departamentoId = departamentoId;
        this.departamentoNome = departamentoNome;
        this.media = media;
        this.nivel = nivel;
    }
}
