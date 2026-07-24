package com.pesquisanr1.backend.service.report;

/**
 * Uma pergunta fechada, com o grafico ja renderizado (PNG) e a interpretacao
 * templatada. "numero" e a posicao sequencial da pergunta no questionario
 * inteiro (1, 2, 3... contando TODAS as perguntas, inclusive as abertas,
 * na ordem bloco > pergunta) - mesma numeracao usada na tela "Detalhes por
 * pergunta" do dashboard (RespostasPorPergunta.jsx), para que "pergunta 12"
 * signifique a mesma coisa em todo o sistema.
 */
public record PerguntaRelatorio(int numero, String texto, byte[] graficoPng, String interpretacao) {
}
