package com.pesquisanr1.backend.repository;

/**
 * Contagem de respostas favoraveis (valor normalizado 1-2, ex.: "Nunca"/
 * "Raramente") vs desfavoraveis (valor 3-4, ex.: "Frequentemente"/"Sempre")
 * por dimensao - base para o par "Ótimo/Bom" / "Regular/Ruim" mostrado no
 * dashboard, a pedido do consultor: em vez de uma media unica (que pode
 * "esconder" quem respondeu mal atras de uma media favoravel), mostra os
 * dois percentuais reais lado a lado. O valor ja vem normalizado por
 * polaridade desde a Fase 1 (ver Formulario NR-1 no CONTEXTO.md) - 1 e
 * sempre a opcao mais favoravel e 4 a menos favoravel, independente de a
 * pergunta ser redigida na positiva ou na negativa.
 */
public interface FavorabilidadePorDimensaoProjection {
    Long getBlocoId();
    String getNome();
    Long getFavoraveis();
    Long getDesfavoraveis();
    Long getTotal();
}
