package com.pesquisanr1.backend.service.report;

/** Um grafico da Secao 5 (Caracterizacao da Amostra), ex: "Distribuição por Unidade". */
public record AmostraCategoria(String titulo, byte[] graficoPng) {
}
