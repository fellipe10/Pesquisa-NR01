package com.pesquisanr1.backend.service.report;

/** Uma pergunta fechada, com o grafico ja renderizado (PNG) e a interpretacao templatada. */
public record PerguntaRelatorio(String texto, byte[] graficoPng, String interpretacao) {
}
