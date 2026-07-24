package com.pesquisanr1.backend.service.report;

import com.pesquisanr1.backend.domain.empresa.Empresa;
import com.pesquisanr1.backend.domain.pesquisa.Pesquisa;
import com.pesquisanr1.backend.repository.ColaboradorRepository;
import com.pesquisanr1.backend.repository.RespostaAmostraProjection;
import com.pesquisanr1.backend.repository.RespostaItemRepository;
import com.pesquisanr1.backend.repository.RespostaRepository;
import com.pesquisanr1.backend.service.FormularioService;
import com.pesquisanr1.backend.service.PesquisaService;
import com.pesquisanr1.backend.web.dashboard.RespostaDetalheResponse;
import com.pesquisanr1.backend.web.formulario.BlocoResponse;
import com.pesquisanr1.backend.web.formulario.OpcaoRespostaResponse;
import com.pesquisanr1.backend.web.formulario.PerguntaResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Fase C/E: monta os dados e gera o "RELATORIO TECNICO FINAL" (.docx) a
 * partir dos resultados de uma pesquisa. A maior parte e calculo/agregacao
 * determinística + texto templatado (ver TextoRelatorio*, decisao original
 * do Fellipe de nao depender de IA para o sistema como um todo). A partir
 * da Fase E, as secoes 9.1 e 11 (as mais interpretativas do relatorio) sao
 * geradas via IA (Claude, ver RelatorioIaService), a pedido do consultor -
 * com fallback automatico para o texto templatado se a IA nao estiver
 * disponivel.
 */
@Service
@RequiredArgsConstructor
public class ReportService {

    private static final String TIPO_TEXTO_ABERTO = "TEXTO_ABERTO";
    // Numero de dimensoes citadas como "fatores protetivos" / "dimensoes que
    // demandam atencao" nos paragrafos templatados (9.1/11) - evita listar as
    // 10 dimensoes inteiras num paragrafo de prosa.
    private static final int MAX_DIMENSOES_DESTACADAS = 3;

    private final PesquisaService pesquisaService;
    private final FormularioService formularioService;
    private final RespostaItemRepository respostaItemRepository;
    private final RespostaRepository respostaRepository;
    private final ColaboradorRepository colaboradorRepository;
    private final GraficoImagemService graficoImagemService;
    private final ClassificadorTextoAberto classificadorTextoAberto;
    private final RelatorioIaService relatorioIaService;

    @Transactional(readOnly = true)
    public byte[] gerarRelatorio(Long pesquisaId) throws IOException {
        RelatorioDados dados = coletarDados(pesquisaId);
        return new DocxRelatorioBuilder().construir(dados);
    }

    private RelatorioDados coletarDados(Long pesquisaId) {
        Pesquisa pesquisa = pesquisaService.buscar(pesquisaId);
        Empresa empresa = pesquisa.getEmpresa();

        List<BlocoResponse> estrutura = formularioService.carregarEstrutura(pesquisa.getFormularioVersao().getId())
                .getBlocos();
        List<RespostaDetalheResponse> respostas = respostaItemRepository.respostasDetalhadasPorPesquisa(pesquisaId)
                .stream()
                .map(RespostaDetalheResponse::new)
                .toList();

        long totalRespondentes = respostaRepository.countByPesquisaIdAndConcluidoEmIsNotNull(pesquisaId);
        Integer headcountInformado = empresa.getQuantidadeColaboradores();
        long totalColaboradores = (headcountInformado != null && headcountInformado > 0)
                ? headcountInformado
                : colaboradorRepository.countByEmpresaIdAndAtivoTrue(empresa.getId());
        double taxaParticipacao = totalColaboradores > 0 ? (100.0 * totalRespondentes / totalColaboradores) : 0.0;

        // Mapas auxiliares construidos a partir da estrutura do formulario:
        // perguntaId -> blocoId/tipo/texto, opcaoId -> (texto, valor).
        Map<Long, Long> blocoDaPergunta = new LinkedHashMap<>();
        Map<Long, String> nomeDoBloco = new LinkedHashMap<>();
        Map<Long, String> tipoDaPergunta = new LinkedHashMap<>();
        Map<Long, String> textoDaPergunta = new LinkedHashMap<>();
        Map<Long, List<OpcaoRespostaResponse>> opcoesDaPergunta = new LinkedHashMap<>();
        Map<Long, Short> valorDaOpcao = new LinkedHashMap<>();
        // Numero sequencial da pergunta no questionario inteiro (1, 2, 3...),
        // contando TODAS as perguntas (inclusive abertas) na ordem bloco >
        // pergunta - mesma numeracao da tela "Detalhes por pergunta"
        // (RespostasPorPergunta.jsx), pedido do consultor para "pergunta 12"
        // significar a mesma coisa em toda parte do sistema.
        Map<Long, Integer> numeroDaPergunta = new LinkedHashMap<>();

        int contadorPergunta = 0;
        for (BlocoResponse bloco : estrutura) {
            nomeDoBloco.put(bloco.getId(), bloco.getNome());
            for (PerguntaResponse pergunta : bloco.getPerguntas()) {
                contadorPergunta++;
                blocoDaPergunta.put(pergunta.getId(), bloco.getId());
                tipoDaPergunta.put(pergunta.getId(), pergunta.getTipo());
                textoDaPergunta.put(pergunta.getId(), pergunta.getTexto());
                opcoesDaPergunta.put(pergunta.getId(), pergunta.getOpcoes());
                numeroDaPergunta.put(pergunta.getId(), contadorPergunta);
                for (OpcaoRespostaResponse opcao : pergunta.getOpcoes()) {
                    valorDaOpcao.put(opcao.getId(), opcao.getValor());
                }
            }
        }

        // Contagem por opcao (perguntaId -> opcaoId -> quantidade) e textos
        // livres coletados (para a Secao 8), calculados numa unica passada
        // sobre a lista bruta de respostas.
        Map<Long, Map<Long, Integer>> contagemPorPergunta = new LinkedHashMap<>();
        List<String> textosAbertos = new ArrayList<>();
        Map<Long, Double> somaPorBloco = new LinkedHashMap<>();
        Map<Long, Integer> contagemPorBloco = new LinkedHashMap<>();
        // Contagem de respostas favoraveis (valor 1-2) vs desfavoraveis
        // (valor 3-4) por dimensao - mesma logica do dashboard
        // (RespostaItemRepository.favorabilidadePorDimensao), so que
        // calculada aqui em memoria a partir dos dados ja carregados, sem
        // query nova. Pedido do consultor: a sintese tecnica de cada
        // dimensao (7.x) tambem deve citar esses dois percentuais reais, em
        // vez de so a media, pelo mesmo motivo do dashboard (nao "esconder"
        // quem respondeu mal atras de uma media favoravel).
        Map<Long, Integer> favoraveisPorBloco = new LinkedHashMap<>();
        Map<Long, Integer> desfavoraveisPorBloco = new LinkedHashMap<>();

        for (RespostaDetalheResponse r : respostas) {
            Long perguntaId = r.getPerguntaId();
            String tipo = tipoDaPergunta.get(perguntaId);
            if (TIPO_TEXTO_ABERTO.equals(tipo)) {
                if (r.getTextoLivre() != null && !r.getTextoLivre().isBlank()) {
                    textosAbertos.add(r.getTextoLivre());
                }
                continue;
            }
            if (r.getOpcaoRespostaId() == null) {
                continue;
            }
            contagemPorPergunta.computeIfAbsent(perguntaId, k -> new LinkedHashMap<>())
                    .merge(r.getOpcaoRespostaId(), 1, Integer::sum);

            Short valor = valorDaOpcao.get(r.getOpcaoRespostaId());
            Long blocoId = blocoDaPergunta.get(perguntaId);
            if (valor != null && blocoId != null) {
                somaPorBloco.merge(blocoId, (double) valor, Double::sum);
                contagemPorBloco.merge(blocoId, 1, Integer::sum);
                if (valor <= 2) {
                    favoraveisPorBloco.merge(blocoId, 1, Integer::sum);
                } else {
                    desfavoraveisPorBloco.merge(blocoId, 1, Integer::sum);
                }
            }
        }

        // Monta um BlocoRelatorio por dimensao (media, situacao, prioridade,
        // graficos/interpretacao por pergunta e sintese tecnica templatada).
        List<BlocoRelatorio> blocosRelatorio = new ArrayList<>();
        for (BlocoResponse bloco : estrutura) {
            int totalRespostasBloco = contagemPorBloco.getOrDefault(bloco.getId(), 0);
            Double media = totalRespostasBloco > 0
                    ? somaPorBloco.get(bloco.getId()) / totalRespostasBloco
                    : null;
            String situacao = ClassificacaoRisco.situacao(media);
            String prioridade = ClassificacaoRisco.prioridade(media);
            Double percentualOtimoBom = totalRespostasBloco > 0
                    ? 100.0 * favoraveisPorBloco.getOrDefault(bloco.getId(), 0) / totalRespostasBloco
                    : null;
            Double percentualRegularRuim = totalRespostasBloco > 0
                    ? 100.0 * desfavoraveisPorBloco.getOrDefault(bloco.getId(), 0) / totalRespostasBloco
                    : null;

            List<PerguntaRelatorio> perguntasRelatorio = new ArrayList<>();
            for (PerguntaResponse pergunta : bloco.getPerguntas()) {
                if (TIPO_TEXTO_ABERTO.equals(pergunta.getTipo())) {
                    continue;
                }
                Map<Long, Integer> contagemOpcoes = contagemPorPergunta.getOrDefault(pergunta.getId(), Map.of());
                int totalRespostasPergunta = contagemOpcoes.values().stream().mapToInt(Integer::intValue).sum();

                Map<String, Integer> valoresPorLabel = new LinkedHashMap<>();
                String opcaoMaisVotada = null;
                int maiorContagem = -1;
                int contagemAltoRisco = 0;
                for (OpcaoRespostaResponse opcao : pergunta.getOpcoes()) {
                    int quantidade = contagemOpcoes.getOrDefault(opcao.getId(), 0);
                    valoresPorLabel.put(opcao.getTexto(), quantidade);
                    if (quantidade > maiorContagem) {
                        maiorContagem = quantidade;
                        opcaoMaisVotada = opcao.getTexto();
                    }
                    if (opcao.getValor() != null && opcao.getValor() >= 3) {
                        contagemAltoRisco += quantidade;
                    }
                }

                byte[] graficoPng = graficoImagemService.gerarPizzaPng(valoresPorLabel, 420, 320);
                String interpretacao;
                if (totalRespostasPergunta == 0 || opcaoMaisVotada == null) {
                    interpretacao = "Não houve respostas suficientes para esta questão neste ciclo.";
                } else {
                    double percentualMaisVotada = 100.0 * maiorContagem / totalRespostasPergunta;
                    double percentualAltoRisco = 100.0 * contagemAltoRisco / totalRespostasPergunta;
                    interpretacao = TextoRelatorioTemplates.interpretacaoPergunta(
                            opcaoMaisVotada, percentualMaisVotada, percentualAltoRisco);
                }

                int numero = numeroDaPergunta.getOrDefault(pergunta.getId(), 0);
                perguntasRelatorio.add(new PerguntaRelatorio(numero, pergunta.getTexto(), graficoPng, interpretacao));
            }

            String sinteseTecnica = media != null
                    ? TextoRelatorioTemplates.sinteseTecnicaDimensao(
                            bloco.getNome(), media, situacao, percentualOtimoBom, percentualRegularRuim)
                    : "Não houve respostas suficientes nesta dimensão para calcular uma média neste ciclo.";

            blocosRelatorio.add(new BlocoRelatorio(
                    bloco.getNome(), media, situacao, prioridade, percentualOtimoBom, percentualRegularRuim,
                    perguntasRelatorio, sinteseTecnica));
        }

        // Dimensoes destacadas nos paragrafos templatados (9.1/11): melhores =
        // maior media (mais favoraveis); atencao = situacao Atencao/Preocupante.
        List<BlocoRelatorio> comMedia = blocosRelatorio.stream().filter(b -> b.media() != null).toList();
        List<String> melhoresDimensoes = comMedia.stream()
                .sorted((a, b) -> Double.compare(a.media(), b.media()))
                .limit(MAX_DIMENSOES_DESTACADAS)
                .map(BlocoRelatorio::nome)
                .toList();
        List<String> dimensoesAtencao = comMedia.stream()
                .filter(b -> "Atenção".equals(b.situacao()) || "Preocupante".equals(b.situacao()))
                .sorted((a, b) -> Double.compare(b.media(), a.media()))
                .limit(MAX_DIMENSOES_DESTACADAS)
                .map(BlocoRelatorio::nome)
                .toList();

        ClassificadorTextoAberto.Resultado qualitativo = classificadorTextoAberto.classificar(textosAbertos);

        // Secao 5 - Caracterizacao da Amostra: uma linha por submissao (nao
        // por pergunta), agregada por categoria de segmentacao.
        List<RespostaAmostraProjection> amostraBruta = respostaRepository.respostasParaAmostra(pesquisaId);
        Map<String, Integer> participacao = new LinkedHashMap<>();
        participacao.put("Responderam", (int) totalRespondentes);
        participacao.put("Ainda não responderam", (int) Math.max(totalColaboradores - totalRespondentes, 0));
        byte[] graficoParticipacao = graficoImagemService.gerarPizzaPng(participacao, 420, 320);

        List<AmostraCategoria> amostraCategorias = List.of(
                new AmostraCategoria("Distribuição por Unidade",
                        graficoImagemService.gerarPizzaPng(contarPor(amostraBruta, RespostaAmostraProjection::getUnidadeDescricao), 420, 320)),
                new AmostraCategoria("Distribuição por Grupo de Exposição (GHE)",
                        graficoImagemService.gerarPizzaPng(contarPor(amostraBruta, RespostaAmostraProjection::getGheDescricao), 420, 320)),
                new AmostraCategoria("Distribuição por Grupo Ocupacional",
                        graficoImagemService.gerarPizzaPng(contarPor(amostraBruta, RespostaAmostraProjection::getGrupoOcupacionalDescricao), 420, 320)),
                new AmostraCategoria("Tempo de Empresa",
                        graficoImagemService.gerarPizzaPng(contarPor(amostraBruta, RespostaAmostraProjection::getTempoEmpresaDescricao), 420, 320)),
                new AmostraCategoria("Sexo dos Participantes",
                        graficoImagemService.gerarPizzaPng(contarPor(amostraBruta, RespostaAmostraProjection::getSexoDescricao), 420, 320)),
                new AmostraCategoria("Faixa Etária dos Participantes",
                        graficoImagemService.gerarPizzaPng(contarPor(amostraBruta, RespostaAmostraProjection::getFaixaEtariaDescricao), 420, 320)));

        // Fase E: síntese por dimensão (7.x) / 9.1 / plano de ação (10) / 11
        // via IA (Claude), numa única chamada, com fallback automático para o
        // texto templatado se a chave não estiver configurada ou a chamada
        // falhar - ver RelatorioIaService.
        RelatorioIaService.TextosGerados textosIa = relatorioIaService.gerar(
                empresa.getNomeFantasia() != null ? empresa.getNomeFantasia() : empresa.getRazaoSocial(),
                totalColaboradores, totalRespondentes, taxaParticipacao,
                blocosRelatorio, melhoresDimensoes, dimensoesAtencao,
                qualitativo.aspectosPositivos(), qualitativo.pontosDeAtencao());

        // Substitui a sintese tecnica (deterministica ate aqui) pela versao
        // da IA quando disponivel, casando pelo nome do bloco - degrada por
        // dimensao caso a IA nao tenha devolvido aquela em especifico (ver
        // RelatorioIaService.lerSintesesPorDimensao). Nao afeta media/
        // situacao/prioridade/perguntas, ja calculados/desenhados antes.
        Map<String, String> sinteseIaPorDimensao = new LinkedHashMap<>();
        for (ItemSinteseDimensao item : textosIa.sintesesPorDimensao()) {
            sinteseIaPorDimensao.put(item.dimensao(), item.sintese());
        }
        List<BlocoRelatorio> blocosFinal = blocosRelatorio.stream()
                .map(bloco -> new BlocoRelatorio(
                        bloco.nome(), bloco.media(), bloco.situacao(), bloco.prioridade(),
                        bloco.percentualOtimoBom(), bloco.percentualRegularRuim(), bloco.perguntas(),
                        sinteseIaPorDimensao.getOrDefault(bloco.nome(), bloco.sinteseTecnica())))
                .toList();

        return new RelatorioDados(
                empresa, pesquisa, totalColaboradores, totalRespondentes, taxaParticipacao,
                graficoParticipacao, amostraCategorias, blocosFinal,
                melhoresDimensoes, dimensoesAtencao,
                qualitativo.aspectosPositivos(), qualitativo.pontosDeAtencao(),
                textosIa.consideracoesTecnicas(), textosIa.conclusao(), textosIa.planoDeAcao(),
                textosIa.geradoPorIa());
    }

    /** Conta ocorrencias por valor (ignorando nulos/vazios) preservando a ordem de primeira aparicao. */
    private Map<String, Integer> contarPor(
            List<RespostaAmostraProjection> linhas, java.util.function.Function<RespostaAmostraProjection, String> extrator) {
        Map<String, Integer> contagem = new LinkedHashMap<>();
        for (RespostaAmostraProjection linha : linhas) {
            String valor = extrator.apply(linha);
            if (valor != null && !valor.isBlank()) {
                contagem.merge(valor, 1, Integer::sum);
            }
        }
        return contagem;
    }
}
