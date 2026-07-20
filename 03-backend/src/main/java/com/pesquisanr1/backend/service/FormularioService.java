package com.pesquisanr1.backend.service;

import com.pesquisanr1.backend.domain.formulario.Bloco;
import com.pesquisanr1.backend.domain.formulario.FormularioVersao;
import com.pesquisanr1.backend.domain.formulario.OpcaoResposta;
import com.pesquisanr1.backend.domain.formulario.Pergunta;
import com.pesquisanr1.backend.repository.BlocoRepository;
import com.pesquisanr1.backend.repository.FormularioVersaoRepository;
import com.pesquisanr1.backend.repository.OpcaoRespostaRepository;
import com.pesquisanr1.backend.repository.PerguntaRepository;
import com.pesquisanr1.backend.web.common.RecursoNaoEncontradoException;
import com.pesquisanr1.backend.web.formulario.BlocoResponse;
import com.pesquisanr1.backend.web.formulario.FormularioVersaoResponse;
import com.pesquisanr1.backend.web.formulario.OpcaoRespostaResponse;
import com.pesquisanr1.backend.web.formulario.PerguntaResponse;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Monta a estrutura completa (blocos > perguntas > opcoes) de uma versao de
 * formulario, tanto para a tela de construtor (autenticado) quanto para o
 * link publico de resposta (ver RespostaPublicaController).
 */
@Service
@RequiredArgsConstructor
public class FormularioService {

    private final FormularioVersaoRepository formularioVersaoRepository;
    private final BlocoRepository blocoRepository;
    private final PerguntaRepository perguntaRepository;
    private final OpcaoRespostaRepository opcaoRespostaRepository;

    @Transactional(readOnly = true)
    public FormularioVersaoResponse carregarEstrutura(Long formularioVersaoId) {
        FormularioVersao versao = formularioVersaoRepository.findById(formularioVersaoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Versao de formulario " + formularioVersaoId + " nao encontrada"));
        return montar(versao);
    }

    @Transactional(readOnly = true)
    public FormularioVersaoResponse montar(FormularioVersao versao) {
        List<Bloco> blocos = blocoRepository.findByFormularioVersaoIdOrderByOrdemAsc(versao.getId());
        List<BlocoResponse> blocosResponse = blocos.stream().map(this::montarBloco).toList();
        return new FormularioVersaoResponse(versao, blocosResponse);
    }

    private BlocoResponse montarBloco(Bloco bloco) {
        List<Pergunta> perguntas = perguntaRepository.findByBlocoIdOrderByOrdemAsc(bloco.getId());
        List<PerguntaResponse> perguntasResponse = perguntas.stream().map(this::montarPergunta).toList();
        return new BlocoResponse(bloco, perguntasResponse);
    }

    private PerguntaResponse montarPergunta(Pergunta pergunta) {
        List<OpcaoResposta> opcoes = opcaoRespostaRepository.findByPerguntaIdOrderByOrdemAsc(pergunta.getId());
        List<OpcaoRespostaResponse> opcoesResponse = opcoes.stream().map(OpcaoRespostaResponse::new).toList();
        return new PerguntaResponse(pergunta, opcoesResponse);
    }
}
