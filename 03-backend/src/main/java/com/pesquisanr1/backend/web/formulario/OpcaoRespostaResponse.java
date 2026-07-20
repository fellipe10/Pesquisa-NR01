package com.pesquisanr1.backend.web.formulario;

import com.pesquisanr1.backend.domain.formulario.OpcaoResposta;
import lombok.Getter;

@Getter
public class OpcaoRespostaResponse {
    private final Long id;
    private final String texto;
    private final Short valor;
    private final Short ordem;

    public OpcaoRespostaResponse(OpcaoResposta o) {
        this.id = o.getId();
        this.texto = o.getTexto();
        this.valor = o.getValor();
        this.ordem = o.getOrdem();
    }
}
