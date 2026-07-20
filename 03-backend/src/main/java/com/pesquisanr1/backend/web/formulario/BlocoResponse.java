package com.pesquisanr1.backend.web.formulario;

import com.pesquisanr1.backend.domain.formulario.Bloco;
import java.util.List;
import lombok.Getter;

@Getter
public class BlocoResponse {
    private final Long id;
    private final String nome;
    private final Short ordem;
    private final List<PerguntaResponse> perguntas;

    public BlocoResponse(Bloco b, List<PerguntaResponse> perguntas) {
        this.id = b.getId();
        this.nome = b.getNome();
        this.ordem = b.getOrdem();
        this.perguntas = perguntas;
    }
}
