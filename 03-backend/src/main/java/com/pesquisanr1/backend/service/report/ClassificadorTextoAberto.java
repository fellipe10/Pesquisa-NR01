package com.pesquisanr1.backend.service.report;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Component;

/**
 * Fase C / Secao 8 do relatorio ("Analise Qualitativa das Manifestacoes dos
 * Colaboradores"): decisao explicita do Fellipe de nao usar IA/LLM em nenhum
 * ponto do sistema, ja que o objetivo do projeto e justamente eliminar o
 * fluxo manual do consultor (copiar respostas para o GPT analisar).
 *
 * Em vez de categorizacao tematica por IA, classificamos cada resposta
 * aberta em "Aspectos Positivos" / "Pontos de Atencao" por casamento de
 * palavras-chave (dicionario fixo, sem aprendizado/API externa). E uma
 * aproximacao mais simples que uma leitura humana ou de IA - respostas sem
 * nenhum termo do dicionario ficam de fora das duas listas (o consultor pode
 * revisar o bruto na tela "Detalhes por pergunta" antes de finalizar o
 * relatorio, como ja faz hoje).
 */
@Component
public class ClassificadorTextoAberto {

    private static final Set<String> TERMOS_POSITIVOS = Set.of(
            "orgulho", "reconhecimento", "reconhecido", "reconhecida",
            "bom relacionamento", "otimo relacionamento", "otima relacao",
            "gosto de trabalhar", "gosto muito", "ambiente bom", "ambiente agradavel",
            "ambiente otimo", "satisfeito", "satisfeita", "satisfacao",
            "pertencimento", "valorizado", "valorizada", "valorizacao",
            "confianca", "apoio da lideranca", "boa lideranca", "otima lideranca",
            "feliz", "motivado", "motivada", "motivacao", "equipe unida",
            "colaboracao", "respeito", "crescimento profissional", "oportunidade de crescimento",
            "parabens", "excelente empresa", "empresa excelente", "gratidao", "grato", "grata"
    );

    private static final Set<String> TERMOS_ATENCAO = Set.of(
            "sobrecarga", "sobrecarregado", "sobrecarregada", "conflito", "conflitos",
            "assedio", "pressao", "estresse", "stress", "falta de comunicacao",
            "falta de reconhecimento", "falta de apoio", "desrespeito", "favoritismo",
            "injustica", "cansaco", "exaustao", "burnout", "medo", "ansiedade",
            "falta de estrutura", "falta de material", "salario baixo", "sem reconhecimento",
            "cobranca excessiva", "hostil", "toxico", "toxica", "discriminacao",
            "humilhacao", "adoecimento", "perseguicao", "injusto", "injusta",
            "sem apoio", "mal organizado", "desorganizado", "desorganizacao",
            "falta de dialogo", "sem dialogo", "gritar", "gritos", "grosseria"
    );

    // Respostas curtas/genericas sem conteudo real (apos normalizar) - ficam
    // de fora das duas listas mesmo sem termo nenhum, para nao poluir a
    // Secao 8 do relatorio com "nao"/"n/a" etc.
    private static final Set<String> RESPOSTAS_IGNORADAS = Set.of(
            "nao", "na", "n a", "n/a", "nada", "nenhum", "nenhuma", "nenhuma observacao",
            "ok", "sem comentario", "sem comentarios", "sem observacao", "sem observacoes",
            "tudo bem", "tudo ok", "nulo", "-", "."
    );

    public record Resultado(List<String> aspectosPositivos, List<String> pontosDeAtencao) {
    }

    public Resultado classificar(List<String> respostas) {
        List<String> positivos = new ArrayList<>();
        List<String> atencao = new ArrayList<>();

        for (String resposta : respostas) {
            if (resposta == null || resposta.isBlank()) {
                continue;
            }
            String normalizado = normalizar(resposta);
            if (RESPOSTAS_IGNORADAS.contains(normalizado)) {
                continue;
            }

            boolean temAtencao = contemAlgumTermo(normalizado, TERMOS_ATENCAO);
            boolean temPositivo = contemAlgumTermo(normalizado, TERMOS_POSITIVOS);

            // Quando os dois tipos de termo aparecem na mesma resposta, o ponto
            // de atencao tem prioridade (nao "esconder" um relato sensivel só
            // porque a mesma frase tambem elogia algo).
            if (temAtencao) {
                atencao.add(resposta.trim());
            } else if (temPositivo) {
                positivos.add(resposta.trim());
            }
        }

        return new Resultado(positivos, atencao);
    }

    private boolean contemAlgumTermo(String textoNormalizado, Set<String> termos) {
        for (String termo : termos) {
            if (textoNormalizado.contains(termo)) {
                return true;
            }
        }
        return false;
    }

    private String normalizar(String texto) {
        String semAcento = Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        String semPontuacaoFinal = semAcento.trim().replaceAll("[.,;!?]+$", "");
        return semPontuacaoFinal.toLowerCase();
    }
}
