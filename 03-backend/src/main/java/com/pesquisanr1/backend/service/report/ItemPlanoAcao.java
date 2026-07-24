package com.pesquisanr1.backend.service.report;

/**
 * Um item sugerido do Plano de Ação (Secao 10) - so as colunas AÇÃO e
 * INDICADOR vem preenchidas (por IA ou, em fallback, por template); as
 * colunas RESPONSÁVEL/PRAZO/STATUS ficam sempre em branco no .docx para o
 * consultor definir junto com a empresa, ja que dependem da estrutura
 * organizacional de cada cliente - informacao que nao esta nos dados da
 * pesquisa.
 */
public record ItemPlanoAcao(String dimensao, String acao, String indicador) {
}
