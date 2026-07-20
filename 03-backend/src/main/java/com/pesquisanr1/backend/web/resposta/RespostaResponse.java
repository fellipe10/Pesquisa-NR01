package com.pesquisanr1.backend.web.resposta;

import com.pesquisanr1.backend.domain.resposta.Resposta;
import java.time.OffsetDateTime;
import lombok.Getter;

@Getter
public class RespostaResponse {
    private final Long id;
    private final boolean identificado;
    private final OffsetDateTime concluidoEm;

    public RespostaResponse(Resposta r) {
        this.id = r.getId();
        this.identificado = r.isIdentificado();
        this.concluidoEm = r.getConcluidoEm();
    }
}
