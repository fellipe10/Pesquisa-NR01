package com.pesquisanr1.backend.repository;

public interface RiscoPorPerguntaDepartamentoProjection {
    Long getPerguntaId();
    String getTexto();
    String getBlocoNome();
    Long getDepartamentoId();
    String getDepartamentoNome();
    Double getMedia();
}
