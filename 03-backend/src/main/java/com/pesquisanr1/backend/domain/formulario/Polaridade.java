package com.pesquisanr1.backend.domain.formulario;

/**
 * Indica se a pergunta foi redigida na forma positiva ou negativa. As opcoes
 * de resposta (OpcaoResposta.valor) ja vem reordenadas na origem (planilha
 * Modelo_Questionario_NR1.xlsx) para que o valor numerico seja sempre 1=menor
 * risco / 4=maior risco, independente da polaridade - ver CONTEXTO.md.
 */
public enum Polaridade {
    POSITIVA,
    NEGATIVA
}
