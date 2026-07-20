package com.pesquisanr1.backend.web.formulario;

import com.pesquisanr1.backend.domain.formulario.Pergunta;
import java.util.List;
import lombok.Getter;

@Getter
public class PerguntaResponse {
    private final Long id;
    private final String texto;
    private final String tipo;
    private final String polaridade;
    private final Short ordem;
    private final boolean obrigatoria;
    private final List<OpcaoRespostaResponse> opcoes;

    public PerguntaResponse(Pergunta p, List<OpcaoRespostaResponse> opcoes) {
        this.id = p.getId();
        this.texto = p.getTexto();
        this.tipo = p.getTipo().name();
        this.polaridade = p.getPolaridade() != null ? p.getPolaridade().name() : null;
        this.ordem = p.getOrdem();
        this.obrigatoria = p.isObrigatoria();
        this.opcoes = opcoes;
    }
}
