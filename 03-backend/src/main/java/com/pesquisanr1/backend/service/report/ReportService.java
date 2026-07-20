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
 * Fase C: monta os dados e gera o "RELATORIO TECNICO FINAL" (.docx) a partir
 * dos resultados de uma pesquisa - sem nenhuma chamada de IA/LLM, decisao
 * explicita do Fellipe (o sistema precisa substituir o fluxo manual do
 * consultor de colar respostas no GPT, nao reproduzi-lo). Tudo aqui e
 * calculo/agregacao determinística + texto templatado (ver TextoRelatorio*).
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

        for (BlocoResponse bloco : estrutura) {
            nomeDoBloco.put(bloco.getId(), bloco.getNome());
            for (PerguntaResponse pergunta : bloco.getPerguntas()) {
                blocoDaPergunta.put(pergunta.getId(), bloco.getId());
                tipoDaPergunta.put(pergunta.getId(), pergunta.getTipo());
                textoDaPergunta.put(pergunta.getId(), pergunta.getTexto());
                opcoesDaPergunta.put(pergunta.getId(), pergunta.getOpcoes());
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
            }
        }

        // Monta um BlocoRelatorio por dimensao (media, situacao, prioridade,
        // graficos/interpretacao por pergunta e sintese tecnica templatada).
        List<BlocoRelatorio> blocosRelatorio = new ArrayList<>();
        for (BlocoResponse bloco : estrutura) {
            Double media = contagemPorBloco.getOrDefault(bloco.getId(), 0) > 0
                    ? somaPorBloco.get(bloco.getId()) / contagemPorBloco.get(bloco.getId())
                    : null;
            String situacao = ClassificacaoRisco.situacao(media);
            String prioridade = ClassificacaoRisco.prioridade(media);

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

                perguntasRelatorio.add(new PerguntaRelatorio(pergunta.getTexto(), graficoPng, interpretacao));
            }

            String sinteseTecnica = media != null
                    ? TextoRelatorioTemplates.sinteseTecnicaDimensao(bloco.getNome(), media, situacao)
                    : "Não houve respostas suficientes nesta dimensão para calcular uma média neste ciclo.";

            blocosRelatorio.add(new BlocoRelatorio(
                    bloco.getNome(), media, situacao, prioridade, perguntasRelatorio, sinteseTecnica));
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

        String consideracoesTecnicas = TextoRelatorioTemplates.consideracoesTecnicas(melhoresDimensoes, dimensoesAtencao);
        String conclusaoTexto = TextoRelatorioTemplates.conclusao(melhoresDimensoes, dimensoesAtencao);

        return new RelatorioDados(
                empresa, pesquisa, totalColaboradores, totalRespondentes, taxaParticipacao,
                graficoParticipacao, amostraCategorias, blocosRelatorio,
                melhoresDimensoes, dimensoesAtencao,
                qualitativo.aspectosPositivos(), qualitativo.pontosDeAtencao(),
                consideracoesTecnicas, conclusaoTexto);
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
