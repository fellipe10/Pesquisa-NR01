package com.pesquisanr1.backend.repository;

/**
 * Uma linha = uma submissao (Resposta), nao um item de resposta - usado para
 * a "Caracterizacao da Amostra" (Secao 5 do Relatorio Tecnico Final), que
 * precisa contar PESSOAS/submissoes por categoria, nao respostas de pergunta
 * (diferente de RespostaDetalheProjection, que e por RespostaItem).
 */
public interface RespostaAmostraProjection {
    String getUnidadeDescricao();
    String getGheDescricao();
    String getGrupoOcupacionalDescricao();
    String getTempoEmpresaDescricao();
    String getSexoDescricao();
    String getFaixaEtariaDescricao();
}
