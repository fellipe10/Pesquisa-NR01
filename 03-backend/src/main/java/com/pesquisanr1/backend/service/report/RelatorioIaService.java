package com.pesquisanr1.backend.service.report;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Fase E: geracao das secoes mais interpretativas/analiticas do Relatorio
 * Tecnico Final usando IA (via API da Anthropic ou da OpenAI, configuravel -
 * ver `app.ia.provider`) - a pedido explicito do consultor depois de ver o
 * relatorio 100% determinístico da Fase C, porque segundo ele a analise por
 * IA "acerta mais" ao olhar o conjunto de dados de cada empresa. Cobre,
 * numa unica chamada de API (para nao multiplicar custo/latencia por
 * dimensao):
 * - Secao 7.x: "Síntese Técnica da Dimensão" de cada dimensao avaliada;
 * - Secao 9.1: "Considerações Técnicas da Empresa Avaliada";
 * - Secao 10: sugestao de itens do "Plano de Ação" (coluna AÇÃO/INDICADOR -
 *   RESPONSÁVEL/PRAZO/STATUS ficam sempre em branco no .docx, sao decisao
 *   organizacional que a IA nao tem como saber);
 * - Secao 11: "Conclusão".
 *
 * O provedor escolhido pelo Fellipe para producao e o Claude (Anthropic,
 * `app.ia.provider=anthropic`, padrao). Suporte a OpenAI foi adicionado
 * so para o Fellipe conseguir testar com credito que ja tinha na conta da
 * OpenAI antes de criar uma conta paga na Anthropic - configurar via
 * `app.ia.provider=openai` + `OPENAI_API_KEY`. O prompt e a logica de
 * parsing/fallback sao identicos para os dois provedores; so a chamada
 * HTTP (`chamarAnthropic`/`chamarOpenAi`) muda, ja que os formatos de
 * requisicao/resposta das duas APIs sao diferentes.
 *
 * Isso substitui a decisao anterior ("zero IA em qualquer parte do
 * sistema") *so* nessas secoes. O restante continua 100% determinístico:
 * interpretacao por pergunta (TextoRelatorioTemplates.interpretacaoPergunta)
 * e a Secao 8 de categorizacao das respostas abertas
 * (ClassificadorTextoAberto, por dicionario de palavras-chave) - essa
 * ultima continua sem IA porque lida com texto literal do colaborador,
 * inclusive quando identificado.
 *
 * Se a chamada de IA falhar por qualquer motivo (sem chave configurada, sem
 * internet, erro/timeout da API, resposta em formato inesperado), cai
 * automaticamente para o texto templatado - a geracao do relatorio nunca
 * trava por causa da IA. A cobertura de sinteses por dimensao e itens do
 * plano de acao degrada por item: se a IA nao devolver (ou devolver de
 * forma invalida) a sintese de uma dimensao especifica, so aquela dimensao
 * cai no texto determinístico, sem descartar o resto da resposta da IA.
 */
@Service
public class RelatorioIaService {

    private static final Logger log = LoggerFactory.getLogger(RelatorioIaService.class);
    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");
    private static final String URL_API_ANTHROPIC = "https://api.anthropic.com/v1/messages";
    private static final String VERSAO_API_ANTHROPIC = "2023-06-01";
    private static final String URL_API_OPENAI = "https://api.openai.com/v1/chat/completions";
    private static final int MAX_TOKENS_RESPOSTA = 4000;

    private static final String PROMPT_SISTEMA =
            "Você é um assistente que auxilia um psicólogo do trabalho (responsável técnico com registro no CRP) "
            + "na redação de partes de um Relatório Técnico de Riscos Psicossociais (NR-1, Metodologia "
            + "DHI(R)/MDIPO). Baseie-se exclusivamente nos dados agregados fornecidos pelo usuário - médias por "
            + "dimensão, classificação de risco, taxa de participação e temas identificados nas respostas "
            + "abertas. Não invente números, não cite nomes de pessoas, não presuma informações que não foram "
            + "fornecidas. Escreva em português formal, terceira pessoa, tom técnico-profissional.\n\n"
            + "Você deve gerar quatro peças:\n"
            + "1. \"sintesesPorDimensao\": um item por dimensão listada pelo usuário (use o nome exatamente como "
            + "fornecido), com um parágrafo de síntese técnica dessa dimensão (equivalente ao fechamento da "
            + "subseção 7.x do relatório) - 1 parágrafo por dimensão. Cada dimensão vem com dois percentuais: "
            + "\"Ótimo/Bom\" (% de respostas nas opções mais favoráveis) e \"Regular/Ruim\" (% nas opções menos "
            + "favoráveis) - use esses dois números, com mais detalhe que uma simples repetição deles, para "
            + "explicar de forma acessível o que eles significam nessa dimensão específica (ex.: se Regular/Ruim "
            + "for alto mesmo com média favorável, explique que isso indica um grupo relevante de colaboradores "
            + "insatisfeitos que a média sozinha não deixaria evidente). Não use só a média - os dois percentuais "
            + "são o dado principal a comentar.\n"
            + "2. \"consideracoesTecnicas\": a seção 9.1 \"Considerações Técnicas da Empresa Avaliada\", "
            + "2 a 4 parágrafos, olhando o conjunto de todas as dimensões.\n"
            + "3. \"planoDeAcao\": de 2 a 4 itens sugeridos para a seção 10 \"Plano de Ação\", priorizando as "
            + "dimensões classificadas como Atenção ou Preocupante (se não houver nenhuma, sugira ações de "
            + "manutenção para os fatores protetivos identificados); cada item tem \"dimensao\" (nome exato), "
            + "\"acao\" (uma ação preventiva/corretiva objetiva) e \"indicador\" (um indicador de acompanhamento "
            + "mensurável). Não defina responsável nem prazo - esses campos ficam para o consultor definir com a "
            + "empresa.\n"
            + "4. \"conclusao\": a seção 11 \"Conclusão\", 2 a 4 parágrafos, olhando o conjunto de todas as "
            + "dimensões.\n\n"
            + "Responda apenas com um objeto JSON válido, sem nenhum texto antes ou depois, sem cercas de "
            + "markdown, no formato exato: {\"sintesesPorDimensao\": [{\"dimensao\": \"...\", \"sintese\": "
            + "\"...\"}], \"consideracoesTecnicas\": \"...\", \"planoDeAcao\": [{\"dimensao\": \"...\", "
            + "\"acao\": \"...\", \"indicador\": \"...\"}], \"conclusao\": \"...\"}";

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final HttpClient httpClient;
    private final String provider;
    private final String anthropicApiKey;
    private final String anthropicModel;
    private final String openaiApiKey;
    private final String openaiModel;
    private final Duration timeout;

    public RelatorioIaService(
            @Value("${app.ia.provider:anthropic}") String provider,
            @Value("${app.ia.anthropic-api-key:}") String anthropicApiKey,
            @Value("${app.ia.anthropic-model:claude-sonnet-5}") String anthropicModel,
            @Value("${app.ia.openai-api-key:}") String openaiApiKey,
            @Value("${app.ia.openai-model:gpt-5.6-terra}") String openaiModel,
            @Value("${app.ia.timeout-segundos:30}") long timeoutSegundos) {
        this.provider = provider == null ? "anthropic" : provider.trim().toLowerCase(Locale.ROOT);
        this.anthropicApiKey = anthropicApiKey;
        this.anthropicModel = anthropicModel;
        this.openaiApiKey = openaiApiKey;
        this.openaiModel = openaiModel;
        this.timeout = Duration.ofSeconds(timeoutSegundos);
        this.httpClient = HttpClient.newBuilder().connectTimeout(this.timeout).build();
    }

    /** Resultado da geracao: os textos e se vieram de IA (para o rodape de transparencia no .docx). */
    public record TextosGerados(
            List<ItemSinteseDimensao> sintesesPorDimensao,
            String consideracoesTecnicas,
            List<ItemPlanoAcao> planoDeAcao,
            String conclusao,
            boolean geradoPorIa) {
    }

    public TextosGerados gerar(
            String nomeEmpresa, long totalColaboradores, long totalRespondentes, double taxaParticipacao,
            List<BlocoRelatorio> blocos, List<String> melhoresDimensoes, List<String> dimensoesAtencao,
            List<String> aspectosPositivos, List<String> pontosDeAtencao) {

        boolean usaOpenAi = "openai".equals(provider);
        String chaveAtiva = usaOpenAi ? openaiApiKey : anthropicApiKey;
        if (chaveAtiva == null || chaveAtiva.isBlank()) {
            log.info("Chave de IA não configurada para o provedor '{}' (app.ia.provider) - usando texto "
                    + "determinístico para síntese por dimensão / 9.1 / plano de ação / 11.", provider);
            return textoDeterministico(blocos, melhoresDimensoes, dimensoesAtencao);
        }

        try {
            String prompt = montarPrompt(nomeEmpresa, totalColaboradores, totalRespondentes, taxaParticipacao,
                    blocos, melhoresDimensoes, dimensoesAtencao, aspectosPositivos, pontosDeAtencao);
            String respostaBruta = usaOpenAi ? chamarOpenAi(prompt) : chamarAnthropic(prompt);
            JsonNode json = extrairJson(respostaBruta);

            String consideracoes = json.path("consideracoesTecnicas").asText(null);
            String conclusaoTexto = json.path("conclusao").asText(null);
            if (consideracoes == null || consideracoes.isBlank() || conclusaoTexto == null || conclusaoTexto.isBlank()) {
                throw new IOException("Resposta da IA veio sem 'consideracoesTecnicas'/'conclusao'.");
            }

            List<ItemSinteseDimensao> sinteses = lerSintesesPorDimensao(json.path("sintesesPorDimensao"), blocos);
            List<ItemPlanoAcao> plano = lerPlanoDeAcao(json.path("planoDeAcao"));
            if (plano.isEmpty()) {
                plano = TextoRelatorioTemplates.planoDeAcaoPadrao(dimensoesAtencao, melhoresDimensoes);
            }

            return new TextosGerados(sinteses, consideracoes.trim(), plano, conclusaoTexto.trim(), true);
        } catch (Exception e) {
            log.warn("Falha ao gerar textos via IA (provedor '{}') - usando texto determinístico como fallback. "
                    + "Motivo: {}", provider, e.toString());
            return textoDeterministico(blocos, melhoresDimensoes, dimensoesAtencao);
        }
    }

    private TextosGerados textoDeterministico(
            List<BlocoRelatorio> blocos, List<String> melhoresDimensoes, List<String> dimensoesAtencao) {
        List<ItemSinteseDimensao> sinteses = blocos.stream()
                .map(bloco -> new ItemSinteseDimensao(bloco.nome(), bloco.sinteseTecnica()))
                .toList();
        return new TextosGerados(
                sinteses,
                TextoRelatorioTemplates.consideracoesTecnicas(melhoresDimensoes, dimensoesAtencao),
                TextoRelatorioTemplates.planoDeAcaoPadrao(dimensoesAtencao, melhoresDimensoes),
                TextoRelatorioTemplates.conclusao(melhoresDimensoes, dimensoesAtencao),
                false);
    }

    private String montarPrompt(
            String nomeEmpresa, long totalColaboradores, long totalRespondentes, double taxaParticipacao,
            List<BlocoRelatorio> blocos, List<String> melhoresDimensoes, List<String> dimensoesAtencao,
            List<String> aspectosPositivos, List<String> pontosDeAtencao) {
        StringBuilder texto = new StringBuilder();
        texto.append("Empresa avaliada: ").append(nomeEmpresa).append("\n");
        texto.append(String.format(PT_BR,
                "Participação: %d de %d colaboradores responderam (%.1f%%).\n\n",
                totalRespondentes, totalColaboradores, taxaParticipacao));

        texto.append("Resultado por dimensão avaliada (média em escala de 1 a 4, sendo 1 o cenário mais "
                + "favorável e 4 o mais crítico) - gere uma síntese técnica para cada uma destas dimensões:\n");
        for (BlocoRelatorio bloco : blocos) {
            if (bloco.media() == null) {
                texto.append("- ").append(bloco.nome()).append(": sem respostas suficientes neste ciclo.\n");
            } else {
                texto.append(String.format(PT_BR,
                        "- %s: média %.2f, classificação \"%s\", prioridade \"%s\", Ótimo/Bom %.0f%%, "
                                + "Regular/Ruim %.0f%%.\n",
                        bloco.nome(), bloco.media(), bloco.situacao(), bloco.prioridade(),
                        bloco.percentualOtimoBom(), bloco.percentualRegularRuim()));
            }
        }

        texto.append("\nDimensões destacadas como fatores protetivos: ")
                .append(melhoresDimensoes.isEmpty() ? "nenhuma neste ciclo" : String.join(", ", melhoresDimensoes))
                .append(".\n");
        texto.append("Dimensões destacadas como pontos de atenção: ")
                .append(dimensoesAtencao.isEmpty() ? "nenhuma neste ciclo" : String.join(", ", dimensoesAtencao))
                .append(".\n");

        if (!aspectosPositivos.isEmpty()) {
            texto.append("\nTemas positivos identificados nas respostas abertas: ")
                    .append(String.join("; ", aspectosPositivos)).append(".\n");
        }
        if (!pontosDeAtencao.isEmpty()) {
            texto.append("Temas de atenção identificados nas respostas abertas: ")
                    .append(String.join("; ", pontosDeAtencao)).append(".\n");
        }

        texto.append("\nCom base exclusivamente nesses dados agregados, gere as quatro peças pedidas "
                + "(sintesesPorDimensao, consideracoesTecnicas, planoDeAcao, conclusao).");
        return texto.toString();
    }

    private String chamarAnthropic(String prompt) throws IOException, InterruptedException {
        Map<String, Object> corpo = Map.of(
                "model", anthropicModel,
                "max_tokens", MAX_TOKENS_RESPOSTA,
                "system", PROMPT_SISTEMA,
                "messages", List.of(Map.of("role", "user", "content", prompt)));

        String corpoJson = objectMapper.writeValueAsString(corpo);

        HttpRequest requisicao = HttpRequest.newBuilder()
                .uri(URI.create(URL_API_ANTHROPIC))
                .timeout(timeout)
                .header("x-api-key", anthropicApiKey)
                .header("anthropic-version", VERSAO_API_ANTHROPIC)
                .header("content-type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(corpoJson))
                .build();

        HttpResponse<String> resposta = httpClient.send(requisicao, HttpResponse.BodyHandlers.ofString());
        if (resposta.statusCode() != 200) {
            throw new IOException("API da Anthropic retornou status " + resposta.statusCode() + ": " + resposta.body());
        }

        JsonNode raiz = objectMapper.readTree(resposta.body());
        JsonNode conteudo = raiz.path("content");
        if (!conteudo.isArray() || conteudo.isEmpty()) {
            throw new IOException("Resposta da API da Anthropic sem o campo 'content' esperado: " + resposta.body());
        }
        return conteudo.get(0).path("text").asText("");
    }

    /**
     * Chat Completions da OpenAI - formato de requisicao/resposta diferente
     * da Anthropic (auth via "Authorization: Bearer", "messages" com role
     * "system" em vez de campo "system" separado, "max_completion_tokens"
     * em vez de "max_tokens" nos modelos de raciocinio GPT-5.x, resposta em
     * "choices[0].message.content" em vez de "content[0].text").
     */
    private String chamarOpenAi(String prompt) throws IOException, InterruptedException {
        Map<String, Object> corpo = Map.of(
                "model", openaiModel,
                "max_completion_tokens", MAX_TOKENS_RESPOSTA,
                "messages", List.of(
                        Map.of("role", "system", "content", PROMPT_SISTEMA),
                        Map.of("role", "user", "content", prompt)));

        String corpoJson = objectMapper.writeValueAsString(corpo);

        HttpRequest requisicao = HttpRequest.newBuilder()
                .uri(URI.create(URL_API_OPENAI))
                .timeout(timeout)
                .header("Authorization", "Bearer " + openaiApiKey)
                .header("content-type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(corpoJson))
                .build();

        HttpResponse<String> resposta = httpClient.send(requisicao, HttpResponse.BodyHandlers.ofString());
        if (resposta.statusCode() != 200) {
            throw new IOException("API da OpenAI retornou status " + resposta.statusCode() + ": " + resposta.body());
        }

        JsonNode raiz = objectMapper.readTree(resposta.body());
        JsonNode escolhas = raiz.path("choices");
        if (!escolhas.isArray() || escolhas.isEmpty()) {
            throw new IOException("Resposta da API da OpenAI sem o campo 'choices' esperado: " + resposta.body());
        }
        return escolhas.get(0).path("message").path("content").asText("");
    }

    /** O modelo pode envolver o JSON em texto extra ou cercas de markdown; extrai so o objeto JSON. */
    private JsonNode extrairJson(String textoResposta) throws IOException {
        String texto = textoResposta.trim();
        int inicio = texto.indexOf('{');
        int fim = texto.lastIndexOf('}');
        if (inicio < 0 || fim < 0 || fim < inicio) {
            throw new IOException("Não foi possível localizar um objeto JSON na resposta da IA: " + textoResposta);
        }
        return objectMapper.readTree(texto.substring(inicio, fim + 1));
    }

    /**
     * Casa a lista "sintesesPorDimensao" devolvida pela IA com os blocos
     * reais da pesquisa pelo nome da dimensao. Cobertura garantida: toda
     * dimensao de "blocos" aparece no resultado, usando o texto da IA
     * quando disponivel e valido, e a sintese ja determinística
     * (bloco.sinteseTecnica(), calculada antes da chamada de IA) como
     * fallback por item - uma dimensao com resposta ruim da IA nao derruba
     * as demais.
     */
    private List<ItemSinteseDimensao> lerSintesesPorDimensao(JsonNode array, List<BlocoRelatorio> blocos) {
        Map<String, String> porDimensao = new LinkedHashMap<>();
        if (array.isArray()) {
            for (JsonNode item : array) {
                String dimensao = item.path("dimensao").asText(null);
                String sintese = item.path("sintese").asText(null);
                if (dimensao != null && !dimensao.isBlank() && sintese != null && !sintese.isBlank()) {
                    porDimensao.put(dimensao.trim(), sintese.trim());
                }
            }
        }
        List<ItemSinteseDimensao> resultado = new ArrayList<>();
        for (BlocoRelatorio bloco : blocos) {
            String sintese = porDimensao.getOrDefault(bloco.nome(), bloco.sinteseTecnica());
            resultado.add(new ItemSinteseDimensao(bloco.nome(), sintese));
        }
        return resultado;
    }

    /** Le "planoDeAcao"; itens sem os 3 campos preenchidos sao descartados. Lista vazia = usar fallback padrao. */
    private List<ItemPlanoAcao> lerPlanoDeAcao(JsonNode array) {
        List<ItemPlanoAcao> resultado = new ArrayList<>();
        if (!array.isArray()) {
            return resultado;
        }
        for (JsonNode item : array) {
            String dimensao = item.path("dimensao").asText(null);
            String acao = item.path("acao").asText(null);
            String indicador = item.path("indicador").asText(null);
            if (dimensao != null && !dimensao.isBlank()
                    && acao != null && !acao.isBlank()
                    && indicador != null && !indicador.isBlank()) {
                resultado.add(new ItemPlanoAcao(dimensao.trim(), acao.trim(), indicador.trim()));
            }
        }
        return resultado;
    }
}
