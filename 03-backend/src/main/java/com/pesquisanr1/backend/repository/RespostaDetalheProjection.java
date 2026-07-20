package com.pesquisanr1.backend.repository;

/**
 * Uma linha por resposta_item de uma pesquisa, com a segmentacao completa da
 * resposta a que pertence. Usado pela tela "Detalhes por pergunta" (estilo
 * Google Forms: pizza com as opcoes literais por pergunta fechada, lista de
 * textos por pergunta aberta), com filtro combinavel no frontend por
 * qualquer um dos campos de segmentacao abaixo - ver CONTEXTO.md.
 */
public interface RespostaDetalheProjection {
    Long getPerguntaId();

    Long getOpcaoRespostaId();

    String getTextoLivre();

    Long getDepartamentoId();

    String getDepartamentoNome();

    String getUnidadeCodigo();

    String getUnidadeDescricao();

    String getGheCodigo();

    String getGheDescricao();

    Short getGrupoOcupacionalId();

    String getGrupoOcupacionalDescricao();

    Short getSexoId();

    String getSexoDescricao();

    Short getFaixaEtariaId();

    String getFaixaEtariaDescricao();

    Short getTempoEmpresaId();

    String getTempoEmpresaDescricao();
}
