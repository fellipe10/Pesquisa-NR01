package com.pesquisanr1.backend.service.report;

/**
 * Fase B: classificacao de 4 niveis usada no Relatorio Tecnico Final
 * (Painel Geral das Dimensoes Avaliadas - secoes 6.1 e 9.1), diferente da
 * classificacao de 3 niveis (BAIXO/MEDIO/ALTO) usada no dashboard interno
 * (DashboardService.classificar).
 *
 * Faixas propostas (escala 1-4, sendo 1 = menor risco e 4 = maior risco),
 * mantendo os mesmos limiares ja usados no dashboard (2.0 e 3.0) e apenas
 * subdividindo a faixa intermediaria em Favoravel/Atencao:
 *   - Muito Favoravel: media <= 2.0
 *   - Favoravel:        2.0 <  media <= 2.5
 *   - Atencao:           2.5 <  media <= 3.0
 *   - Preocupante:       media  > 3.0
 *
 * Prioridade de intervencao deriva diretamente da situacao.
 */
public final class ClassificacaoRisco {

    private ClassificacaoRisco() {
    }

    public static String situacao(Double media) {
        if (media == null) {
            return null;
        }
        if (media <= 2.0) {
            return "Muito Favorável";
        }
        if (media <= 2.5) {
            return "Favorável";
        }
        if (media <= 3.0) {
            return "Atenção";
        }
        return "Preocupante";
    }

    public static String prioridade(Double media) {
        String situacao = situacao(media);
        if (situacao == null) {
            return null;
        }
        if (situacao.equals("Muito Favorável") || situacao.equals("Favorável")) {
            return "Baixa";
        }
        if (situacao.equals("Atenção")) {
            return "Média";
        }
        return "Alta";
    }
}
