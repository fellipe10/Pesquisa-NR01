package com.pesquisanr1.backend.service.report;

import java.util.List;
import java.util.Locale;

/**
 * Fase C: geracao de texto 100% templatado (sem IA/LLM) para as secoes do
 * relatorio que exigiriam redacao livre - interpretacao por pergunta,
 * sintese por dimensao, "Consideracoes Tecnicas" (9.1) e "Conclusao" (11).
 * Cada metodo monta o paragrafo a partir de numeros ja calculados (medias,
 * percentuais, listas de nomes de dimensao), trocando apenas trechos fixos
 * conforme faixas pre-definidas - nao ha geracao de linguagem natural livre.
 */
public final class TextoRelatorioTemplates {

    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");

    private TextoRelatorioTemplates() {
    }

    /**
     * Paragrafo de interpretacao de uma pergunta fechada (Secao 7.x),
     * baseado na opcao mais votada e no percentual de respostas concentrado
     * nas duas opcoes de maior valor (3 e 4 na escala 1-4, ou seja, maior
     * frequencia/risco do fator investigado).
     */
    public static String interpretacaoPergunta(String opcaoMaisVotada, double percentualOpcaoMaisVotada, double percentualAltoRisco) {
        StringBuilder texto = new StringBuilder();
        texto.append(String.format(PT_BR,
                "A opção mais indicada pelos colaboradores foi \"%s\", representando %.0f%% das respostas válidas. ",
                opcaoMaisVotada, percentualOpcaoMaisVotada));

        if (percentualAltoRisco >= 40) {
            texto.append(String.format(PT_BR,
                    "Chama atenção o percentual de %.0f%% de respostas concentradas nas opções de maior frequência, "
                            + "o que indica um ponto que merece acompanhamento mais próximo pela gestão.",
                    percentualAltoRisco));
        } else if (percentualAltoRisco >= 20) {
            texto.append(String.format(PT_BR,
                    "Uma parcela relevante das respostas (%.0f%%) aponta para situações de maior atenção, "
                            + "recomendando-se monitoramento contínuo deste aspecto.",
                    percentualAltoRisco));
        } else {
            texto.append("A distribuição das respostas indica um cenário predominantemente favorável nesta questão.");
        }
        return texto.toString();
    }

    /**
     * Sintese tecnica de uma dimensao (final de cada subsecao 7.x). Fase G:
     * alem da media, cita explicitamente os percentuais de respostas
     * favoraveis (Ótimo/Bom) e desfavoraveis (Regular/Ruim) - mesmos dois
     * numeros mostrados no dashboard - para deixar claro que respostas
     * menos favoraveis nao ficam "escondidas" atras de uma media boa.
     * percentualOtimoBom/percentualRegularRuim podem vir null (dimensao sem
     * respostas suficientes para calcular; nesse caso o metodo nem e
     * chamado - ver ReportService), entao aqui so cobre o caso com dados.
     */
    public static String sinteseTecnicaDimensao(
            String nomeDimensao, double media, String situacao,
            Double percentualOtimoBom, Double percentualRegularRuim) {
        String qualificador;
        if (situacao.equals("Muito Favorável")) {
            qualificador = "consistentemente favorável";
        } else if (situacao.equals("Favorável")) {
            qualificador = "favorável, com poucos pontos de atenção";
        } else if (situacao.equals("Atenção")) {
            qualificador = "heterogênea, com sinais que merecem acompanhamento";
        } else {
            qualificador = "concentrada em respostas de maior risco, exigindo atenção prioritária";
        }
        String prioridade = ClassificacaoRisco.prioridade(media);
        String fraseResultado = String.format(PT_BR,
                "A dimensão \"%s\" apresentou média de %.2f, classificação %s e prioridade %s.",
                nomeDimensao, media, situacao, prioridade.toLowerCase(PT_BR));
        String textoBase = fraseResultado + " " + String.format(PT_BR,
                "A análise revela uma percepção %s por parte dos colaboradores (escala de 1 a 4). %s",
                qualificador, recomendacaoPorSituacao(situacao));
        if (percentualOtimoBom == null || percentualRegularRuim == null) {
            return textoBase;
        }
        String textoFavorabilidade = String.format(PT_BR,
                " Em termos absolutos, %.0f%% das respostas desta dimensão ficaram concentradas nas opções mais "
                        + "favoráveis da escala (Ótimo/Bom), enquanto %.0f%% ficaram nas opções que indicam maior "
                        + "frequência do fator avaliado (Regular/Ruim) - números apresentados separadamente, e não "
                        + "apenas como média, justamente para não diluir eventuais respostas menos favoráveis.",
                percentualOtimoBom, percentualRegularRuim);
        return textoBase + textoFavorabilidade;
    }

    private static String recomendacaoPorSituacao(String situacao) {
        if (situacao.equals("Muito Favorável")) {
            return "Recomenda-se a manutenção das práticas atuais e o monitoramento periódico dos indicadores.";
        }
        if (situacao.equals("Favorável")) {
            return "Recomenda-se a continuidade das práticas existentes, associada ao acompanhamento periódico "
                    + "de seus indicadores.";
        }
        if (situacao.equals("Atenção")) {
            return "Recomenda-se a implementação de medidas preventivas voltadas ao fortalecimento desta "
                    + "dimensão, com acompanhamento sistemático.";
        }
        return "Recomenda-se que esta dimensão seja priorizada no Plano de Ação, mediante análise detalhada "
                + "de suas possíveis causas e definição de medidas corretivas.";
    }

    /** Secao 9.1 - Consideracoes Tecnicas da Empresa Avaliada. */
    public static String consideracoesTecnicas(List<String> melhoresDimensoes, List<String> dimensoesAtencao) {
        StringBuilder texto = new StringBuilder();
        texto.append("Com base nos resultados obtidos nesta investigação, observa-se que a organização apresenta, "
                + "de forma geral, um panorama consolidado a partir das dez dimensões avaliadas pela Metodologia "
                + "DHI® de Investigação Psicossocial Organizacional.\n\n");
        texto.append("Destacam-se como fatores protetivos: ").append(listar(melhoresDimensoes)).append(".\n\n");
        if (dimensoesAtencao.isEmpty()) {
            texto.append("Não foram identificadas dimensões classificadas como Atenção ou Preocupante neste ciclo, "
                    + "o que indica um cenário predominantemente favorável no período avaliado.\n\n");
        } else {
            texto.append("Por outro lado, foram identificadas oportunidades de melhoria relacionadas a ")
                    .append(listar(dimensoesAtencao))
                    .append(", recomendando-se a implementação de ações preventivas direcionadas ao fortalecimento "
                            + "desses aspectos, bem como o acompanhamento periódico dos indicadores correspondentes.\n\n");
        }
        texto.append("De forma geral, os resultados indicam que a organização reúne tanto pontos fortes "
                + "consolidados quanto oportunidades objetivas de melhoria, servindo como importante subsídio para "
                + "o processo de Gerenciamento de Riscos Ocupacionais (GRO), para o aperfeiçoamento das práticas de "
                + "gestão organizacional e para a promoção de ambientes de trabalho psicologicamente seguros, "
                + "saudáveis e sustentáveis.");
        return texto.toString();
    }

    /** Secao 11 - Conclusao. */
    public static String conclusao(List<String> melhoresDimensoes, List<String> dimensoesAtencao) {
        String sintese;
        if (dimensoesAtencao.isEmpty()) {
            sintese = "predominância de fatores protetivos em todas as dimensões avaliadas";
        } else if (dimensoesAtencao.size() <= 2) {
            sintese = "equilíbrio entre as dimensões avaliadas, com oportunidades pontuais de melhoria em "
                    + listar(dimensoesAtencao);
        } else {
            sintese = "necessidade de intervenções prioritárias em algumas dimensões, especialmente em "
                    + listar(dimensoesAtencao);
        }

        StringBuilder texto = new StringBuilder();
        texto.append("Os resultados obtidos evidenciam que a organização apresenta ").append(sintese)
                .append(", possibilitando direcionar ações organizacionais fundamentadas em evidências coletivas e "
                        + "alinhadas às diretrizes do Gerenciamento de Riscos Ocupacionais (GRO).\n\n");
        texto.append("Destacam-se como principais fatores protetivos ").append(listar(melhoresDimensoes))
                .append(", demonstrando aspectos positivos da organização que contribuem para a promoção de um "
                        + "ambiente de trabalho saudável, seguro e psicologicamente favorável.\n\n");
        if (dimensoesAtencao.isEmpty()) {
            texto.append("Não foram identificadas, neste ciclo, dimensões classificadas como Atenção ou "
                    + "Preocupante que demandem intervenção prioritária.");
        } else {
            texto.append("Por outro lado, a investigação identificou oportunidades de aprimoramento relacionadas a ")
                    .append(listar(dimensoesAtencao))
                    .append(", recomendando-se a implementação das medidas preventivas apresentadas neste relatório, "
                            + "bem como o monitoramento contínuo de sua eficácia.");
        }
        return texto.toString();
    }

    /**
     * Fallback determinístico do Plano de Ação (Secao 10), usado quando a IA
     * nao esta configurada ou falha (ver RelatorioIaService). Um item por
     * dimensao de atencao (ou, se nenhuma, um item de manutencao por
     * dimensao destacada como fator protetivo) - texto generico, ja que sem
     * IA nao ha como sugerir uma acao especifica por empresa.
     */
    public static List<ItemPlanoAcao> planoDeAcaoPadrao(List<String> dimensoesAtencao, List<String> melhoresDimensoes) {
        if (!dimensoesAtencao.isEmpty()) {
            return dimensoesAtencao.stream()
                    .map(dimensao -> new ItemPlanoAcao(dimensao,
                            "Elaborar e implementar ações preventivas específicas para esta dimensão, a definir "
                                    + "pelo consultor em conjunto com a empresa.",
                            "Redução da média desta dimensão no próximo ciclo de avaliação."))
                    .toList();
        }
        return melhoresDimensoes.stream()
                .map(dimensao -> new ItemPlanoAcao(dimensao,
                        "Manter e reforçar as práticas atuais relacionadas a esta dimensão.",
                        "Média da dimensão mantida em nível Favorável ou superior no próximo ciclo."))
                .toList();
    }

    private static String listar(List<String> itens) {
        if (itens == null || itens.isEmpty()) {
            return "nenhuma dimensão neste ciclo";
        }
        if (itens.size() == 1) {
            return itens.get(0);
        }
        return String.join(", ", itens.subList(0, itens.size() - 1)) + " e " + itens.get(itens.size() - 1);
    }
}
