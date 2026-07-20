package com.pesquisanr1.backend.web.dashboard;

import com.pesquisanr1.backend.web.formulario.BlocoResponse;
import java.util.List;
import lombok.Getter;

/**
 * Payload da tela "Detalhes por pergunta": a estrutura do formulario
 * (blocos > perguntas > opcoes, para saber quais opcoes existem mesmo quando
 * ninguem marcou alguma delas) mais as respostas brutas, que o frontend
 * filtra/agrupa por pergunta e por segmentacao.
 */
@Getter
public class RespostasDetalhadasResponse {
    private final List<BlocoResponse> estrutura;
    private final List<RespostaDetalheResponse> respostas;

    public RespostasDetalhadasResponse(List<BlocoResponse> estrutura, List<RespostaDetalheResponse> respostas) {
        this.estrutura = estrutura;
        this.respostas = respostas;
    }
}
