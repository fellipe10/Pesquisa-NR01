package com.pesquisanr1.backend.service;

import com.pesquisanr1.backend.domain.empresa.Empresa;
import com.pesquisanr1.backend.domain.pesquisa.Pesquisa;
import com.pesquisanr1.backend.repository.ColaboradorRepository;
import com.pesquisanr1.backend.repository.FavorabilidadePorDimensaoProjection;
import com.pesquisanr1.backend.repository.RespostaItemRepository;
import com.pesquisanr1.backend.repository.RespostaRepository;
import com.pesquisanr1.backend.repository.RiscoPorDepartamentoProjection;
import com.pesquisanr1.backend.repository.RiscoPorDimensaoProjection;
import com.pesquisanr1.backend.repository.RiscoPorPerguntaDepartamentoProjection;
import com.pesquisanr1.backend.repository.RiscoPorPerguntaProjection;
import com.pesquisanr1.backend.web.dashboard.DashboardResponse;
import com.pesquisanr1.backend.web.dashboard.DepartamentoRiscoResponse;
import com.pesquisanr1.backend.web.dashboard.DimensaoRiscoResponse;
import com.pesquisanr1.backend.web.dashboard.PerguntaRiscoResponse;
import com.pesquisanr1.backend.web.dashboard.RespostaDetalheResponse;
import com.pesquisanr1.backend.web.dashboard.RespostasDetalhadasResponse;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Dashboard basico de risco (escopo 5.5): media por dimensao psicossocial,
 * media por departamento, media por pergunta, taxa de adesao. Comparacao
 * historica entre ciclos e exportacao PDF/Excel ficam para a Fase 2.
 *
 * Classificacao de nivel de risco (limiares assumidos, a validar com o
 * consultor): media <= 2.0 = BAIXO, <= 3.0 = MEDIO, acima = ALTO
 * (escala 1-4, sendo 1 = menor risco e 4 = maior risco).
 */
@Service
@RequiredArgsConstructor
public class DashboardService {

    private final PesquisaService pesquisaService;
    private final RespostaRepository respostaRepository;
    private final RespostaItemRepository respostaItemRepository;
    private final ColaboradorRepository colaboradorRepository;
    private final FormularioService formularioService;

    @Transactional(readOnly = true)
    public DashboardResponse gerar(Long pesquisaId) {
        // pesquisaService.buscar() e chamado de dentro desta transacao (que ja
        // esta ativa aqui em gerar()), entao ele so participa dela (propagation
        // REQUIRED) em vez de abrir/fechar a propria - por isso e seguro acessar
        // pesquisa.getEmpresa() (lazy) mais abaixo, sem LazyInitializationException.
        Pesquisa pesquisa = pesquisaService.buscar(pesquisaId);
        Empresa empresa = pesquisa.getEmpresa();

        DashboardResponse response = new DashboardResponse();
        response.setPesquisaId(pesquisaId);

        long totalRespostas = respostaRepository.countByPesquisaId(pesquisaId);
        long concluidas = respostaRepository.countByPesquisaIdAndConcluidoEmIsNotNull(pesquisaId);

        // Headcount: prioriza o valor informado manualmente na empresa (mais
        // confiavel quando nem todo mundo esta cadastrado como colaborador,
        // ex.: pesquisas majoritariamente anonimas). Sem isso, empresas com
        // poucos colaboradores cadastrados tinham a adesao sempre ~100%.
        Integer headcountInformado = empresa.getQuantidadeColaboradores();
        long colaboradoresAtivos = (headcountInformado != null && headcountInformado > 0)
                ? headcountInformado
                : colaboradorRepository.countByEmpresaIdAndAtivoTrue(empresa.getId());

        response.setTotalRespostas(totalRespostas);
        response.setRespondentesConcluidos(concluidas);
        response.setColaboradoresAtivos(colaboradoresAtivos);
        response.setTaxaAdesao(colaboradoresAtivos > 0 ? (double) concluidas / colaboradoresAtivos : null);

        Double mediaGeral = respostaItemRepository.mediaRiscoGeral(pesquisaId);
        response.setRiscoGeralMedia(mediaGeral);
        response.setRiscoGeralNivel(classificar(mediaGeral));

        Map<Long, FavorabilidadePorDimensaoProjection> favorabilidadePorBloco =
                respostaItemRepository.favorabilidadePorDimensao(pesquisaId).stream()
                        .collect(Collectors.toMap(FavorabilidadePorDimensaoProjection::getBlocoId, f -> f));

        response.setPorDimensao(respostaItemRepository.mediaRiscoPorDimensao(pesquisaId).stream()
                .map(p -> mapDimensao(p, favorabilidadePorBloco.get(p.getBlocoId())))
                .toList());

        response.setPorDepartamento(respostaItemRepository.mediaRiscoPorDepartamento(pesquisaId).stream()
                .map(this::mapDepartamento)
                .toList());

        response.setPorPergunta(respostaItemRepository.mediaRiscoPorPergunta(pesquisaId).stream()
                .map(this::mapPergunta)
                .toList());

        response.setPorPerguntaDepartamento(respostaItemRepository.mediaRiscoPorPerguntaEDepartamento(pesquisaId).stream()
                .map(this::mapPerguntaDepartamento)
                .toList());

        return response;
    }

    /**
     * Dados brutos para a tela "Detalhes por pergunta" (escopo: distribuicao
     * literal das respostas por pergunta, estilo Google Forms, com filtro
     * combinavel por toda a segmentacao). A estrutura (blocos > perguntas >
     * opcoes) vem do mesmo formulario_versao usado pela pesquisa, para que o
     * frontend saiba mostrar todas as opcoes de cada pergunta fechada mesmo
     * quando alguma delas nao foi escolhida por ninguem ainda.
     */
    @Transactional(readOnly = true)
    public RespostasDetalhadasResponse gerarRespostasDetalhadas(Long pesquisaId) {
        Pesquisa pesquisa = pesquisaService.buscar(pesquisaId);

        var estrutura = formularioService.carregarEstrutura(pesquisa.getFormularioVersao().getId()).getBlocos();
        var respostas = respostaItemRepository.respostasDetalhadasPorPesquisa(pesquisaId).stream()
                .map(RespostaDetalheResponse::new)
                .toList();

        return new RespostasDetalhadasResponse(estrutura, respostas);
    }

    private DimensaoRiscoResponse mapDimensao(RiscoPorDimensaoProjection p, FavorabilidadePorDimensaoProjection favorabilidade) {
        Double percentualOtimoBom = null;
        Double percentualRegularRuim = null;
        if (favorabilidade != null && favorabilidade.getTotal() != null && favorabilidade.getTotal() > 0) {
            percentualOtimoBom = 100.0 * favorabilidade.getFavoraveis() / favorabilidade.getTotal();
            percentualRegularRuim = 100.0 * favorabilidade.getDesfavoraveis() / favorabilidade.getTotal();
        }
        return new DimensaoRiscoResponse(
                p.getBlocoId(), p.getNome(), p.getMedia(), classificar(p.getMedia()),
                percentualOtimoBom, percentualRegularRuim);
    }

    private DepartamentoRiscoResponse mapDepartamento(RiscoPorDepartamentoProjection p) {
        return new DepartamentoRiscoResponse(p.getDepartamentoId(), p.getNome(), p.getMedia(), classificar(p.getMedia()));
    }

    private PerguntaRiscoResponse mapPergunta(RiscoPorPerguntaProjection p) {
        return new PerguntaRiscoResponse(
                p.getPerguntaId(), p.getTexto(), p.getBlocoNome(), null, null, p.getMedia(), classificar(p.getMedia()));
    }

    private PerguntaRiscoResponse mapPerguntaDepartamento(RiscoPorPerguntaDepartamentoProjection p) {
        return new PerguntaRiscoResponse(
                p.getPerguntaId(), p.getTexto(), p.getBlocoNome(), p.getDepartamentoId(), p.getDepartamentoNome(),
                p.getMedia(), classificar(p.getMedia()));
    }

    private String classificar(Double media) {
        if (media == null) {
            return null;
        }
        if (media <= 2.0) {
            return "BAIXO";
        }
        if (media <= 3.0) {
            return "MEDIO";
        }
        return "ALTO";
    }
}
